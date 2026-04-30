package com.nginxlens.format;

import com.nginxlens.lang.NginxLexer;
import com.nginxlens.lang.NginxTypes;
import com.nginxlens.settings.NginxSettings;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;

public final class NginxFormatter {
    private NginxFormatter() {
    }

    public static String format(String text) {
        NginxSettings.StateData settings = NginxSettings.getInstance().getState();
        String indentUnit = settings.useTabs ? "\t" : " ".repeat(Math.max(1, settings.indentSize));
        StringBuilder out = new StringBuilder();
        StringBuilder line = new StringBuilder();
        int indent = 0;

        NginxLexer lexer = new NginxLexer();
        lexer.start(text, 0, text.length(), 0);
        while (lexer.getTokenType() != null) {
            IElementType type = lexer.getTokenType();
            String token = text.substring(lexer.getTokenStart(), lexer.getTokenEnd());
            if (type == TokenType.WHITE_SPACE) {
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.COMMENT) {
                flushLine(out, line, indent, indentUnit);
                out.append(indentUnit.repeat(Math.max(0, indent))).append(token.trim()).append('\n');
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.RBRACE) {
                flushLine(out, line, indent, indentUnit);
                indent = Math.max(0, indent - 1);
                out.append(indentUnit.repeat(indent)).append('}').append('\n');
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.LBRACE) {
                appendToken(line, "{");
                flushLine(out, line, indent, indentUnit);
                indent++;
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.SEMICOLON) {
                line.append(';');
                flushLine(out, line, indent, indentUnit);
                lexer.advance();
                continue;
            }
            appendToken(line, token);
            lexer.advance();
        }
        flushLine(out, line, indent, indentUnit);
        return compressBlankLines(out.toString()).stripTrailing() + "\n";
    }

    private static void appendToken(StringBuilder line, String token) {
        if (!line.isEmpty() && !"(".equals(token) && !")".equals(token) && !",".equals(token)) {
            line.append(' ');
        }
        line.append(token);
    }

    private static void flushLine(StringBuilder out, StringBuilder line, int indent, String indentUnit) {
        String trimmed = line.toString().trim();
        if (!trimmed.isEmpty()) {
            out.append(indentUnit.repeat(Math.max(0, indent))).append(trimmed).append('\n');
            line.setLength(0);
        }
    }

    private static String compressBlankLines(String text) {
        return text.replaceAll("(\\R\\s*){3,}", "\n\n");
    }
}
