package com.nginxlens.template;

import com.intellij.codeInsight.template.TemplateActionContext;
import com.intellij.codeInsight.template.TemplateContextType;
import com.nginxlens.lang.NginxLanguage;
import org.jetbrains.annotations.NotNull;

public final class NginxLiveTemplateContext extends TemplateContextType {
    public NginxLiveTemplateContext() {
        super("NGINX", "Nginx");
    }

    @Override
    public boolean isInContext(@NotNull TemplateActionContext templateActionContext) {
        return templateActionContext.getFile().getLanguage() == NginxLanguage.INSTANCE;
    }
}
