package com.nginxlens.completion;

import com.intellij.codeInsight.completion.CompletionContributor;
import com.intellij.codeInsight.completion.CompletionParameters;
import com.intellij.codeInsight.completion.CompletionResultSet;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.nginxlens.NginxBundle;
import com.nginxlens.catalog.NginxCatalog;
import com.nginxlens.catalog.NginxDirective;
import com.nginxlens.lang.NginxLanguage;
import com.nginxlens.settings.NginxSettings;
import org.jetbrains.annotations.NotNull;

public final class NginxCompletionContributor extends CompletionContributor {
    @Override
    public void fillCompletionVariants(@NotNull CompletionParameters parameters, @NotNull CompletionResultSet result) {
        if (parameters.getOriginalFile().getLanguage() != NginxLanguage.INSTANCE) {
            return;
        }

        for (NginxDirective directive : NginxCatalog.directives()) {
            result.addElement(LookupElementBuilder.create(directive.name())
                .withTypeText(directive.syntax(), true)
                .withTailText(directive.block() ? " { ... }" : " ;", true)
                .bold());
        }
        for (String variable : NginxCatalog.VARIABLES) {
            result.addElement(LookupElementBuilder.create(variable).withTypeText(NginxBundle.message("completion.variable"), true));
        }
        for (String mime : NginxCatalog.MIME_TYPES) {
            result.addElement(LookupElementBuilder.create(mime).withTypeText(NginxBundle.message("completion.mimeType"), true));
        }
        if (NginxSettings.getInstance().getState().completeCommonValues) {
            for (String value : NginxCatalog.COMMON_VALUES) {
                result.addElement(LookupElementBuilder.create(value).withTypeText(NginxBundle.message("completion.value"), true));
            }
        }
    }
}
