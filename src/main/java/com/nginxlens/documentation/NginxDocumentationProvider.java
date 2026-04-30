package com.nginxlens.documentation;

import com.intellij.lang.documentation.AbstractDocumentationProvider;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.nginxlens.NginxBundle;
import com.nginxlens.catalog.NginxCatalog;
import com.nginxlens.catalog.NginxDirective;
import com.nginxlens.lang.NginxLanguage;
import org.jetbrains.annotations.Nullable;

public final class NginxDocumentationProvider extends AbstractDocumentationProvider {
    @Override
    public @Nullable PsiElement getCustomDocumentationElement(com.intellij.openapi.editor.Editor editor, PsiFile file, PsiElement contextElement, int targetOffset) {
        if (file == null || file.getLanguage() != NginxLanguage.INSTANCE) {
            return null;
        }
        String word = wordAt(file.getText(), targetOffset);
        if (NginxCatalog.directive(word) != null || NginxCatalog.variableDoc(word) != null) {
            PsiElement elementAt = file.findElementAt(elementOffset(file.getText(), targetOffset));
            return elementAt != null ? elementAt : contextElement;
        }
        return null;
    }

    @Override
    public @Nullable String generateDoc(PsiElement element, @Nullable PsiElement originalElement) {
        if (element == null) {
            return null;
        }
        String text = documentationText(element, originalElement);
        NginxDirective directive = NginxCatalog.directive(text);
        if (directive != null) {
            String module = NginxCatalog.directiveModule(directive);
            return "<b>" + directive.name() + "</b><br/>"
                + escape(NginxCatalog.directiveDoc(directive)) + "<br/><br/>"
                + "<b>" + NginxBundle.message("documentation.syntax") + ":</b> <code>" + escape(directive.syntax()) + "</code><br/>"
                + "<b>" + NginxBundle.message("documentation.context") + ":</b> " + escape(String.join(", ", directive.contexts())) + "<br/>"
                + (module.isBlank() ? "" : "<b>" + NginxBundle.message("documentation.module") + ":</b> " + escape(module) + "<br/>")
                + "<b>" + NginxBundle.message("documentation.default") + ":</b> " + escape(directive.defaultValue()) + "<br/><br/>"
                + "<a href=\"" + directive.url() + "\">" + NginxBundle.message("documentation.official") + "</a>";
        }
        String variableDoc = NginxCatalog.variableDoc(text);
        if (variableDoc != null) {
            return "<b>" + escape(text) + "</b><br/>" + escape(variableDoc);
        }
        return null;
    }

    private String documentationText(PsiElement element, @Nullable PsiElement originalElement) {
        String direct = trimToken(element.getText());
        if (NginxCatalog.directive(direct) != null || NginxCatalog.variableDoc(direct) != null) {
            return direct;
        }
        if (originalElement != null) {
            String original = trimToken(originalElement.getText());
            if (NginxCatalog.directive(original) != null || NginxCatalog.variableDoc(original) != null) {
                return original;
            }
            PsiFile file = originalElement.getContainingFile();
            if (file != null) {
                String atOffset = wordAt(file.getText(), originalElement.getTextOffset());
                if (NginxCatalog.directive(atOffset) != null || NginxCatalog.variableDoc(atOffset) != null) {
                    return atOffset;
                }
            }
        }
        return direct;
    }

    private String wordAt(String text, int offset) {
        if (text.isEmpty()) {
            return "";
        }
        int index = Math.max(0, Math.min(offset, text.length() - 1));
        if (!isWordChar(text.charAt(index)) && index > 0 && isWordChar(text.charAt(index - 1))) {
            index--;
        }
        if (!isWordChar(text.charAt(index))) {
            return "";
        }
        int start = index;
        while (start > 0 && isWordChar(text.charAt(start - 1))) {
            start--;
        }
        int end = index + 1;
        while (end < text.length() && isWordChar(text.charAt(end))) {
            end++;
        }
        return text.substring(start, end);
    }

    private int elementOffset(String text, int offset) {
        if (text.isEmpty()) {
            return 0;
        }
        int index = Math.max(0, Math.min(offset, text.length() - 1));
        if (!isWordChar(text.charAt(index)) && index > 0 && isWordChar(text.charAt(index - 1))) {
            return index - 1;
        }
        return index;
    }

    private boolean isWordChar(char ch) {
        return Character.isLetterOrDigit(ch) || ch == '_' || ch == '$';
    }

    private String trimToken(String text) {
        return text == null ? "" : text.trim();
    }

    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
