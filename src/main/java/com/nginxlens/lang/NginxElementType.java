package com.nginxlens.lang;

import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;

public class NginxElementType extends IElementType {
    public NginxElementType(@NonNls @NotNull String debugName) {
        super(debugName, NginxLanguage.INSTANCE);
    }
}
