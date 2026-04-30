package com.nginxlens.highlight;

import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.HighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.psi.tree.IElementType;
import com.nginxlens.catalog.NginxCatalog;
import com.nginxlens.lang.NginxLexer;
import com.nginxlens.lang.NginxTypes;
import org.jetbrains.annotations.NotNull;

public final class NginxSyntaxHighlighter extends SyntaxHighlighterBase {
    public static final TextAttributesKey DIRECTIVE = TextAttributesKey.createTextAttributesKey("NGINX_DIRECTIVE", DefaultLanguageHighlighterColors.KEYWORD);
    public static final TextAttributesKey CONTEXT = TextAttributesKey.createTextAttributesKey("NGINX_CONTEXT", DefaultLanguageHighlighterColors.CLASS_NAME);
    public static final TextAttributesKey VARIABLE = TextAttributesKey.createTextAttributesKey("NGINX_VARIABLE", DefaultLanguageHighlighterColors.INSTANCE_FIELD);
    public static final TextAttributesKey STRING = TextAttributesKey.createTextAttributesKey("NGINX_STRING", DefaultLanguageHighlighterColors.STRING);
    public static final TextAttributesKey COMMENT = TextAttributesKey.createTextAttributesKey("NGINX_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
    public static final TextAttributesKey NUMBER = TextAttributesKey.createTextAttributesKey("NGINX_NUMBER", DefaultLanguageHighlighterColors.NUMBER);
    public static final TextAttributesKey REGEX = TextAttributesKey.createTextAttributesKey("NGINX_REGEX", DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE);
    public static final TextAttributesKey BRACES = TextAttributesKey.createTextAttributesKey("NGINX_BRACES", DefaultLanguageHighlighterColors.BRACES);
    public static final TextAttributesKey SEMICOLON = TextAttributesKey.createTextAttributesKey("NGINX_SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON);
    public static final TextAttributesKey BAD = TextAttributesKey.createTextAttributesKey("NGINX_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER);

    @Override
    public @NotNull Lexer getHighlightingLexer() {
        return new NginxLexer();
    }

    @Override
    public TextAttributesKey @NotNull [] getTokenHighlights(IElementType tokenType) {
        if (tokenType == NginxTypes.COMMENT) return pack(COMMENT);
        if (tokenType == NginxTypes.STRING) return pack(STRING);
        if (tokenType == NginxTypes.VARIABLE) return pack(VARIABLE);
        if (tokenType == NginxTypes.NUMBER) return pack(NUMBER);
        if (tokenType == NginxTypes.REGEX) return pack(REGEX);
        if (tokenType == NginxTypes.LBRACE || tokenType == NginxTypes.RBRACE || tokenType == NginxTypes.LPAREN || tokenType == NginxTypes.RPAREN) return pack(BRACES);
        if (tokenType == NginxTypes.SEMICOLON) return pack(SEMICOLON);
        if (tokenType == NginxTypes.BAD_CHARACTER) return pack(BAD);
        return TextAttributesKey.EMPTY_ARRAY;
    }

    public static TextAttributesKey[] keysForWord(String word) {
        if (NginxCatalog.isContext(word)) return pack(CONTEXT);
        if (NginxCatalog.directive(word) != null) return pack(DIRECTIVE);
        return TextAttributesKey.EMPTY_ARRAY;
    }
}
