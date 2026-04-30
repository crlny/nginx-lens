package com.nginxlens.lang;

import com.intellij.lang.Language;

public final class NginxLanguage extends Language {
    public static final NginxLanguage INSTANCE = new NginxLanguage();

    private NginxLanguage() {
        super("Nginx");
    }
}
