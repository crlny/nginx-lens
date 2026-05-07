package com.nginxlens.format;

import com.nginxlens.lang.NginxLexer;
import com.nginxlens.lang.NginxTypes;
import com.nginxlens.settings.NginxSettings;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class NginxFormatter {
    private NginxFormatter() {
    }

    public static String format(String text) {
        NginxSettings.StateData settings = NginxSettings.getInstance().getState();
        String indentUnit = settings.useTabs ? "\t" : repeat(" ", Math.max(1, settings.indentSize));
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
                if ("Remove".equals(settings.commentFormatMode)) {
                    lexer.advance();
                    continue;
                }
                if ("Keep inline".equals(settings.commentFormatMode) && !line.toString().trim().isEmpty()) {
                    line.append(' ').append(token.trim());
                    flushLine(out, line, indent, indentUnit);
                } else {
                    flushLine(out, line, indent, indentUnit);
                    appendIndent(out, indentUnit, indent).append(token.trim()).append('\n');
                }
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.RBRACE) {
                flushLine(out, line, indent, indentUnit);
                indent = Math.max(0, indent - 1);
                appendIndent(out, indentUnit, indent).append('}').append('\n');
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.LBRACE) {
                if (settings.braceOnNewLine) {
                    flushLine(out, line, indent, indentUnit);
                    appendIndent(out, indentUnit, indent).append('{').append('\n');
                } else {
                    appendToken(line, "{");
                    flushLine(out, line, indent, indentUnit);
                }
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
        String formatted = out.toString();
        if (settings.sortNamedBlocks) {
            formatted = sortConsecutiveNamedBlocks(formatted);
        }
        if (settings.compressBlankLines) {
            formatted = compressBlankLines(formatted);
        }
        return formatted.stripTrailing() + "\n";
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
            appendIndent(out, indentUnit, indent).append(trimmed).append('\n');
            line.setLength(0);
        }
    }

    private static StringBuilder appendIndent(StringBuilder out, String indentUnit, int indent) {
        for (int i = 0; i < Math.max(0, indent); i++) {
            out.append(indentUnit);
        }
        return out;
    }

    private static String repeat(String value, int count) {
        StringBuilder builder = new StringBuilder(value.length() * Math.max(0, count));
        builder.append(value.repeat(Math.max(0, count)));
        return builder.toString();
    }

    private static String compressBlankLines(String text) {
        return text.replaceAll("(\\R\\s*){3,}", "\n\n");
    }

    private static String sortConsecutiveNamedBlocks(String text) {
        String[] lines = text.split("\\R", -1);
        List<String> result = new ArrayList<>();
        List<BlockChunk> run = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (isNamedBlockStart(line)) {
                int start = i;
                int balance = braceDelta(line);
                while (i + 1 < lines.length && balance > 0) {
                    i++;
                    balance += braceDelta(lines[i]);
                }
                StringBuilder chunk = new StringBuilder();
                for (int j = start; j <= i; j++) {
                    chunk.append(lines[j]).append('\n');
                }
                run.add(new BlockChunk(lines[start].trim(), chunk.toString()));
                continue;
            }

            flushSortedRun(result, run);
            result.add(line);
        }
        flushSortedRun(result, run);
        return String.join("\n", result);
    }

    private static void flushSortedRun(List<String> result, List<BlockChunk> run) {
        if (run.isEmpty()) {
            return;
        }
        run.sort(Comparator.comparing(BlockChunk::sortKey));
        for (BlockChunk chunk : run) {
            String text = chunk.text().stripTrailing();
            if (!text.isEmpty()) {
                result.addAll(List.of(text.split("\\R", -1)));
            }
        }
        run.clear();
    }

    private static boolean isNamedBlockStart(String line) {
        String trimmed = line.trim();
        return (trimmed.startsWith("location ") || trimmed.startsWith("server ") || trimmed.equals("server {") || trimmed.startsWith("upstream "))
            && trimmed.endsWith("{");
    }

    private static int braceDelta(String line) {
        int delta = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '{') delta++;
            if (c == '}') delta--;
        }
        return delta;
    }

    private record BlockChunk(String sortKey, String text) {
    }
}
