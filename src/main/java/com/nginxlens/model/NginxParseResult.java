package com.nginxlens.model;

import com.intellij.openapi.util.TextRange;

import java.util.ArrayList;
import java.util.List;

public final class NginxParseResult {
    public final NginxStatement root;
    public final List<NginxStatement> statements = new ArrayList<>();
    public final List<TextRange> unmatchedClosingBraces = new ArrayList<>();
    public final List<NginxStatement> unclosedBlocks = new ArrayList<>();

    public NginxParseResult() {
        this("main");
    }

    public NginxParseResult(String rootContext) {
        this.root = new NginxStatement(rootContext, TextRange.EMPTY_RANGE, null);
    }
}
