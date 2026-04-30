package com.nginxlens.lang;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileTypes.LanguageFileType;
import com.intellij.openapi.util.NlsContexts;
import com.nginxlens.NginxBundle;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Icon;

public final class NginxFileType extends LanguageFileType {
    public static final NginxFileType INSTANCE = new NginxFileType();

    private NginxFileType() {
        super(NginxLanguage.INSTANCE);
    }

    @Override
    public @NonNls @NotNull String getName() {
        return "Nginx";
    }

    @Override
    public @NlsContexts.Label @NotNull String getDescription() {
        return NginxBundle.message("fileType.description");
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "conf";
    }

    @Override
    public @Nullable Icon getIcon() {
        return AllIcons.FileTypes.Config;
    }
}
