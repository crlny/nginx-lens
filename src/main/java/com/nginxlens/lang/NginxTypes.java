package com.nginxlens.lang;

import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;

public final class NginxTypes {
    public static final IElementType FILE = new NginxElementType("NGINX_FILE");
    public static final IElementType WORD = new NginxTokenType("WORD");
    public static final IElementType VARIABLE = new NginxTokenType("VARIABLE");
    public static final IElementType STRING = new NginxTokenType("STRING");
    public static final IElementType COMMENT = new NginxTokenType("COMMENT");
    public static final IElementType NUMBER = new NginxTokenType("NUMBER");
    public static final IElementType REGEX = new NginxTokenType("REGEX");
    public static final IElementType LBRACE = new NginxTokenType("LBRACE");
    public static final IElementType RBRACE = new NginxTokenType("RBRACE");
    public static final IElementType SEMICOLON = new NginxTokenType("SEMICOLON");
    public static final IElementType LPAREN = new NginxTokenType("LPAREN");
    public static final IElementType RPAREN = new NginxTokenType("RPAREN");
    public static final IElementType OPERATOR = new NginxTokenType("OPERATOR");
    public static final IElementType BAD_CHARACTER = TokenType.BAD_CHARACTER;

    private NginxTypes() {
    }
}
