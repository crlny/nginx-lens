package com.nginxlens.lang;

import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;

public class NginxTokenType extends IElementType {
    public NginxTokenType(@NonNls @NotNull String debugName) {
        super(debugName, NginxLanguage.INSTANCE);
    }
}
