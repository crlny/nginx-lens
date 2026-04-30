package com.nginxlens.model;

import com.intellij.openapi.util.TextRange;

import java.util.ArrayList;
import java.util.List;

public final class NginxParseResult {
    public final NginxStatement root = new NginxStatement("main", TextRange.EMPTY_RANGE, null);
    public final List<NginxStatement> statements = new ArrayList<>();
    public final List<TextRange> unmatchedClosingBraces = new ArrayList<>();
    public final List<NginxStatement> unclosedBlocks = new ArrayList<>();
}
