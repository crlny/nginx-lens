package com.nginxlens.lang;

import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.psi.FileViewProvider;
import com.nginxlens.NginxBundle;
import org.jetbrains.annotations.NotNull;

public final class NginxFile extends PsiFileBase {
    public NginxFile(@NotNull FileViewProvider viewProvider) {
        super(viewProvider, NginxLanguage.INSTANCE);
    }

    @Override
    public @NotNull NginxFileType getFileType() {
        return NginxFileType.INSTANCE;
    }

    @Override
    public String toString() {
        return NginxBundle.message("file.description");
    }
}
