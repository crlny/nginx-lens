package com.nginxlens.model;

import com.intellij.openapi.util.TextRange;

import java.util.ArrayList;
import java.util.List;

public final class NginxStatement {
    public final String name;
    public final List<String> arguments = new ArrayList<>();
    public final List<NginxStatement> children = new ArrayList<>();
    public final NginxStatement parent;
    public final TextRange nameRange;
    public TextRange range;
    public boolean block;
    public boolean terminated;

    public NginxStatement(String name, TextRange nameRange, NginxStatement parent) {
        this.name = name;
        this.nameRange = nameRange;
        this.parent = parent;
        this.range = nameRange;
    }

    public String contextName() {
        if (parent == null) {
            return "main";
        }
        return parent.name;
    }
}
