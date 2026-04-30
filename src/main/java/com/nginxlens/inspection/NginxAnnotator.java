package com.nginxlens.inspection;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.nginxlens.NginxBundle;
import com.nginxlens.catalog.NginxCatalog;
import com.nginxlens.catalog.NginxDirective;
import com.nginxlens.highlight.NginxSyntaxHighlighter;
import com.nginxlens.lang.NginxLanguage;
import com.nginxlens.model.NginxConfigParser;
import com.nginxlens.model.NginxParseResult;
import com.nginxlens.model.NginxStatement;
import com.nginxlens.settings.NginxSettings;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NginxAnnotator implements Annotator {
    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        PsiFile file = element.getContainingFile();
        if (file == null || file.getLanguage() != NginxLanguage.INSTANCE || element != file) {
            return;
        }

        NginxSettings.StateData state = NginxSettings.getInstance().getState();
        NginxParseResult parsed = NginxConfigParser.parse(file.getText(), effectiveRootContext(file, state));
        for (NginxStatement statement : parsed.statements) {
            TextAttributesKey key = NginxCatalog.isContext(statement.name)
                ? NginxSyntaxHighlighter.CONTEXT
                : NginxSyntaxHighlighter.DIRECTIVE;
            if (NginxCatalog.directive(statement.name) != null) {
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION).range(statement.nameRange).textAttributes(key).create();
            }
        }

        if (!state.syntaxInspectionEnabled) {
            return;
        }

        Set<String> ignored = parseIgnoredRules();
        for (var range : parsed.unmatchedClosingBraces) {
            if (!ignored.contains("braces")) {
                holder.newAnnotation(HighlightSeverity.ERROR, diagnostic("inspection.unmatchedClosingBrace")).range(range).create();
            }
        }
        for (NginxStatement block : parsed.unclosedBlocks) {
            if (!ignored.contains("braces")) {
                holder.newAnnotation(HighlightSeverity.ERROR, diagnostic("inspection.missingClosingBrace", block.name)).range(block.nameRange).create();
            }
        }

        Map<String, NginxStatement> upstreams = new HashMap<>();
        Map<String, NginxStatement> referencedUpstreams = new LinkedHashMap<>();
        Set<String> serverNames = new HashSet<>();
        Set<String> listenPorts = new HashSet<>();

        for (NginxStatement statement : parsed.statements) {
            NginxDirective directive = NginxCatalog.directive(statement.name);
            if (directive == null) {
                if (!ignored.contains("unknown-directive")) {
                    holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.unknownDirective", statement.name)).range(statement.nameRange).create();
                }
                continue;
            }

            validateStatement(holder, ignored, statement, directive);
            collectDiagnostics(holder, ignored, statement, upstreams, referencedUpstreams, serverNames, listenPorts);
        }

        for (Map.Entry<String, NginxStatement> entry : upstreams.entrySet()) {
            if (!referencedUpstreams.containsKey(entry.getKey()) && !ignored.contains("unused-upstream")) {
                holder.newAnnotation(HighlightSeverity.WEAK_WARNING, diagnostic("inspection.unusedUpstream", entry.getKey())).range(entry.getValue().nameRange).create();
            }
        }
        for (Map.Entry<String, NginxStatement> entry : referencedUpstreams.entrySet()) {
            if (!upstreams.containsKey(entry.getKey()) && !ignored.contains("unknown-upstream")) {
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.unknownUpstreamReference", entry.getKey())).range(entry.getValue().range).create();
            }
        }
        validateSslCertificatePairs(holder, ignored, parsed.statements);
        validateRootAliasPairs(holder, ignored, parsed.statements);
    }

    private void validateStatement(AnnotationHolder holder, Set<String> ignored, NginxStatement statement, NginxDirective directive) {
        if (directive.relaxed()) {
            return;
        }
        if (directive.block() != statement.block && !ignored.contains("block-shape")) {
            String message = directive.block()
                ? diagnostic("inspection.requiresBlock", statement.name)
                : diagnostic("inspection.requiresSemicolon", statement.name);
            holder.newAnnotation(HighlightSeverity.ERROR, message).range(statement.nameRange).create();
        }
        if (!directive.block() && !statement.terminated && !ignored.contains("semicolon")) {
            holder.newAnnotation(HighlightSeverity.ERROR, diagnostic("inspection.missingSemicolon"))
                .range(statement.range)
                .withFix(new AddSemicolonQuickFix(statement.range.getEndOffset()))
                .create();
        }
        if (!directive.acceptsArgCount(statement.arguments.size()) && !ignored.contains("argument-count")) {
            holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.argumentCount", statement.name)).range(statement.nameRange).create();
        }
        if (!directive.contexts().contains("any") && !directive.contexts().contains(statement.contextName()) && !ignored.contains("context")) {
            holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.invalidContext", statement.name, statement.contextName())).range(statement.nameRange).create();
        }
        if (isBooleanDirective(statement.name) && !statement.arguments.isEmpty() && !Set.of("on", "off").contains(statement.arguments.getFirst()) && !ignored.contains("argument-type")) {
            holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.booleanValue")).range(statement.range).create();
        }
        if (statement.name.equals("include") && !statement.arguments.isEmpty() && !hasWildcard(statement.arguments.getFirst()) && !ignored.contains("include-exists")) {
            Path include = Path.of(stripQuotes(statement.arguments.getFirst()));
            if (!include.isAbsolute()) {
                String root = NginxSettings.getInstance().getState().configRoot;
                if (!root.isBlank()) {
                    include = Path.of(root).resolve(include);
                }
            }
            if (include.isAbsolute() && !Files.exists(include)) {
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.includeMissing")).range(statement.range).create();
            }
        }
    }

    private void collectDiagnostics(AnnotationHolder holder, Set<String> ignored, NginxStatement statement, Map<String, NginxStatement> upstreams, Map<String, NginxStatement> referencedUpstreams, Set<String> serverNames, Set<String> listenPorts) {
        if (statement.name.equals("upstream") && !statement.arguments.isEmpty()) {
            upstreams.put(statement.arguments.getFirst(), statement);
            if (statement.children.stream().noneMatch(child -> child.name.equals("server")) && !ignored.contains("empty-upstream")) {
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.emptyUpstream")).range(statement.nameRange).create();
            }
        }
        if (statement.name.equals("proxy_pass") && !statement.arguments.isEmpty()) {
            String argument = stripQuotes(statement.arguments.getFirst());
            if (!isValidProxyPassUrl(argument) && !ignored.contains("proxy-pass-url")) {
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.invalidProxyPassUrl")).range(statement.range).create();
            }
            String target = proxyPassHost(argument);
            if (isLikelyUpstreamName(target)) {
                referencedUpstreams.putIfAbsent(target, statement);
            }
        }
        if (statement.name.equals("server_name")) {
            for (String name : statement.arguments) {
                if (!serverNames.add(name) && !ignored.contains("duplicate-server-name")) {
                    holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.duplicateServerName", name)).range(statement.range).create();
                }
            }
        }
        if (statement.name.equals("listen") && !statement.arguments.isEmpty()) {
            String port = statement.arguments.getFirst();
            if (!listenPorts.add(port) && !ignored.contains("duplicate-listen")) {
                holder.newAnnotation(HighlightSeverity.WEAK_WARNING, diagnostic("inspection.duplicateListen", port)).range(statement.range).create();
            }
        }
        if (statement.name.equals("ssl_protocols") && statement.arguments.stream().anyMatch(arg -> arg.equals("SSLv3") || arg.equals("TLSv1") || arg.equals("TLSv1.1")) && !ignored.contains("weak-tls")) {
            holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.weakTls")).range(statement.range).create();
        }
        if (statement.name.equals("server_tokens") && statement.arguments.contains("on") && !ignored.contains("server-tokens")) {
            holder.newAnnotation(HighlightSeverity.WEAK_WARNING, diagnostic("inspection.serverTokens")).range(statement.range).create();
        }
        if (statement.name.equals("autoindex") && statement.arguments.contains("on") && !ignored.contains("autoindex")) {
            holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.autoindex")).range(statement.range).create();
        }
        if (statement.name.equals("alias") && !statement.arguments.isEmpty() && !ignored.contains("alias-slash")) {
            NginxStatement location = nearestContext(statement);
            if (location != null && !location.arguments.isEmpty() && location.arguments.getFirst().endsWith("/") && !stripQuotes(statement.arguments.getFirst()).endsWith("/")) {
                holder.newAnnotation(HighlightSeverity.WEAK_WARNING, diagnostic("inspection.aliasSlashMismatch")).range(statement.range).create();
            }
        }
        if (statement.name.equals("root") && !statement.arguments.isEmpty() && !ignored.contains("root-alias")) {
            NginxStatement location = nearestContext(statement);
            if (location != null && !location.arguments.isEmpty() && rootRepeatsLocationPrefix(statement.arguments.getFirst(), location.arguments.getFirst())) {
                holder.newAnnotation(HighlightSeverity.WEAK_WARNING, diagnostic("inspection.rootLooksLikeAlias")).range(statement.range).create();
            }
        }
    }

    private void validateSslCertificatePairs(AnnotationHolder holder, Set<String> ignored, List<NginxStatement> statements) {
        if (ignored.contains("ssl-certificate-pair")) {
            return;
        }
        Map<NginxStatement, NginxStatement> certs = new HashMap<>();
        Map<NginxStatement, NginxStatement> keys = new HashMap<>();
        for (NginxStatement statement : statements) {
            NginxStatement scope = nearestSslScope(statement);
            if (statement.name.equals("ssl_certificate")) {
                certs.put(scope, statement);
            }
            if (statement.name.equals("ssl_certificate_key")) {
                keys.put(scope, statement);
            }
        }
        for (Map.Entry<NginxStatement, NginxStatement> entry : certs.entrySet()) {
            if (!keys.containsKey(entry.getKey())) {
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.sslCertificatePair")).range(entry.getValue().range).create();
            }
        }
        for (Map.Entry<NginxStatement, NginxStatement> entry : keys.entrySet()) {
            if (!certs.containsKey(entry.getKey())) {
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.sslCertificatePair")).range(entry.getValue().range).create();
            }
        }
    }

    private void validateRootAliasPairs(AnnotationHolder holder, Set<String> ignored, List<NginxStatement> statements) {
        if (ignored.contains("root-alias-conflict")) {
            return;
        }
        Map<NginxStatement, NginxStatement> roots = new HashMap<>();
        Map<NginxStatement, NginxStatement> aliases = new HashMap<>();
        for (NginxStatement statement : statements) {
            NginxStatement location = nearestContext(statement);
            if (location == null) {
                continue;
            }
            if (statement.name.equals("root")) {
                roots.put(location, statement);
            }
            if (statement.name.equals("alias")) {
                aliases.put(location, statement);
            }
        }
        for (Map.Entry<NginxStatement, NginxStatement> entry : roots.entrySet()) {
            if (aliases.containsKey(entry.getKey())) {
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.rootAliasConflict")).range(entry.getValue().range).create();
                holder.newAnnotation(HighlightSeverity.WARNING, diagnostic("inspection.rootAliasConflict")).range(aliases.get(entry.getKey()).range).create();
            }
        }
    }

    private String diagnostic(String messageKey, Object... params) {
        return NginxBundle.message("inspection.sourcePrefix", NginxBundle.message(messageKey, params));
    }

    private String effectiveRootContext(PsiFile file, NginxSettings.StateData state) {
        if (!state.defaultContext.equals("auto")) {
            return state.defaultContext;
        }
        VirtualFile virtualFile = file.getVirtualFile();
        String name = virtualFile == null ? file.getName() : virtualFile.getName();
        String path = virtualFile == null ? name : virtualFile.getPath().replace('\\', '/');
        if (name.equals("nginx.conf")) {
            return "main";
        }
        if (name.equals("default.conf")
            || path.contains("/conf.d/")
            || path.contains("/sites-enabled/")
            || path.contains("/sites-available/")
            || path.contains("/vhost.d/")) {
            return "http";
        }
        return "main";
    }

    private Set<String> parseIgnoredRules() {
        Set<String> ignored = new HashSet<>();
        for (String rule : NginxSettings.getInstance().getState().ignoredRules.split(",")) {
            if (!rule.isBlank()) {
                ignored.add(rule.trim());
            }
        }
        return ignored;
    }

    private boolean isBooleanDirective(String name) {
        return Set.of("gzip", "sendfile", "tcp_nopush", "tcp_nodelay", "autoindex", "server_tokens", "proxy_buffering").contains(name);
    }

    private boolean hasWildcard(String text) {
        return text.contains("*") || text.contains("?") || text.contains("$");
    }

    private boolean isValidProxyPassUrl(String value) {
        if (value.startsWith("$")) {
            return true;
        }
        return value.matches("https?://[^\\s/;{}]+(?:/[^\\s;{}]*)?");
    }

    private String proxyPassHost(String value) {
        if (!value.startsWith("http://") && !value.startsWith("https://")) {
            return "";
        }
        String target = value.replaceFirst("^https?://", "");
        int slash = target.indexOf('/');
        if (slash >= 0) {
            target = target.substring(0, slash);
        }
        return target;
    }

    private boolean isLikelyUpstreamName(String target) {
        return !target.isBlank()
            && !target.contains(".")
            && !target.contains(":")
            && !target.startsWith("$")
            && target.matches("[A-Za-z_][A-Za-z0-9_-]*");
    }

    private NginxStatement nearestContext(NginxStatement statement) {
        NginxStatement current = statement.parent;
        while (current != null) {
            if (current.name.equals("location")) {
                return current;
            }
            current = current.parent;
        }
        return null;
    }

    private NginxStatement nearestSslScope(NginxStatement statement) {
        NginxStatement current = statement;
        while (current != null) {
            if (current.name.equals("server") || current.name.equals("http")) {
                return current;
            }
            current = current.parent;
        }
        if (statement != null) {
            return statement.parent;
        }
        return null;
    }

    private boolean rootRepeatsLocationPrefix(String root, String location) {
        String normalizedRoot = stripQuotes(root).replace('\\', '/');
        String normalizedLocation = stripQuotes(location);
        if (!normalizedLocation.startsWith("/") || normalizedLocation.equals("/") || normalizedLocation.contains("*") || normalizedLocation.startsWith("~")) {
            return false;
        }
        String locationTail = normalizedLocation.replaceAll("^/+", "").replaceAll("/+$", "");
        return !locationTail.isBlank() && normalizedRoot.replaceAll("/+$", "").endsWith("/" + locationTail);
    }

    private String stripQuotes(String text) {
        if ((text.startsWith("\"") && text.endsWith("\"")) || (text.startsWith("'") && text.endsWith("'"))) {
            return text.substring(1, text.length() - 1);
        }
        return text;
    }
}
