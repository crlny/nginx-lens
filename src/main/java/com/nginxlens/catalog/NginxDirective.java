package com.nginxlens.catalog;

import java.util.Set;

public record NginxDirective(
    String name,
    Set<String> contexts,
    int minArgs,
    int maxArgs,
    String syntax,
    String defaultValue,
    String description,
    String url,
    boolean block,
    boolean relaxed
) {
    public NginxDirective(String name, Set<String> contexts, int minArgs, int maxArgs, String syntax, String defaultValue, String description, String url, boolean block) {
        this(name, contexts, minArgs, maxArgs, syntax, defaultValue, description, url, block, false);
    }

    public boolean acceptsArgCount(int count) {
        return count >= minArgs && (maxArgs < 0 || count <= maxArgs);
    }
}
