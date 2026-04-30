package com.nginxlens.documentation;

import com.intellij.lang.documentation.AbstractDocumentationProvider;
import com.intellij.psi.PsiElement;
import com.nginxlens.NginxBundle;
import com.nginxlens.catalog.NginxCatalog;
import com.nginxlens.catalog.NginxDirective;
import org.jetbrains.annotations.Nullable;

public final class NginxDocumentationProvider extends AbstractDocumentationProvider {
    @Override
    public @Nullable String generateDoc(PsiElement element, @Nullable PsiElement originalElement) {
        if (element == null) {
            return null;
        }
        String text = element.getText();
        NginxDirective directive = NginxCatalog.directive(text);
        if (directive != null) {
            return "<b>" + directive.name() + "</b><br/>"
                + escape(NginxCatalog.directiveDoc(directive)) + "<br/><br/>"
                + "<b>" + NginxBundle.message("documentation.syntax") + ":</b> <code>" + escape(directive.syntax()) + "</code><br/>"
                + "<b>" + NginxBundle.message("documentation.context") + ":</b> " + escape(String.join(", ", directive.contexts())) + "<br/>"
                + "<b>" + NginxBundle.message("documentation.default") + ":</b> " + escape(directive.defaultValue()) + "<br/><br/>"
                + "<a href=\"" + directive.url() + "\">" + NginxBundle.message("documentation.official") + "</a>";
        }
        String variableDoc = NginxCatalog.variableDoc(text);
        if (variableDoc != null) {
            return "<b>" + escape(text) + "</b><br/>" + escape(variableDoc);
        }
        return null;
    }

    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
