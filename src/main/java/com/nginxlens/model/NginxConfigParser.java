package com.nginxlens.model;

import com.intellij.openapi.util.TextRange;
import com.nginxlens.lang.NginxLexer;
import com.nginxlens.lang.NginxTypes;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;

import java.util.ArrayDeque;
import java.util.Deque;

public final class NginxConfigParser {
    private NginxConfigParser() {
    }

    public static NginxParseResult parse(CharSequence text) {
        return parse(text, "main");
    }

    public static NginxParseResult parse(CharSequence text, String rootContext) {
        NginxParseResult result = new NginxParseResult(rootContext == null || rootContext.isBlank() ? "main" : rootContext);
        Deque<NginxStatement> stack = new ArrayDeque<>();
        stack.push(result.root);
        NginxStatement current = null;

        NginxLexer lexer = new NginxLexer();
        lexer.start(text, 0, text.length(), 0);
        while (lexer.getTokenType() != null) {
            IElementType type = lexer.getTokenType();
            String token = text.subSequence(lexer.getTokenStart(), lexer.getTokenEnd()).toString();
            TextRange range = TextRange.create(lexer.getTokenStart(), lexer.getTokenEnd());

            if (type == TokenType.WHITE_SPACE || type == NginxTypes.COMMENT) {
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.SEMICOLON) {
                if (current != null) {
                    current.terminated = true;
                    current.range = TextRange.create(current.nameRange.getStartOffset(), lexer.getTokenEnd());
                    current = null;
                }
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.LBRACE) {
                if (current != null) {
                    current.block = true;
                    current.range = TextRange.create(current.nameRange.getStartOffset(), lexer.getTokenEnd());
                    stack.push(current);
                    current = null;
                }
                lexer.advance();
                continue;
            }
            if (type == NginxTypes.RBRACE) {
                if (current != null) {
                    current.range = TextRange.create(current.nameRange.getStartOffset(), lexer.getTokenStart());
                    current = null;
                }
                if (stack.size() > 1) {
                    NginxStatement closed = stack.pop();
                    closed.range = TextRange.create(closed.nameRange.getStartOffset(), lexer.getTokenEnd());
                    closed.terminated = true;
                } else {
                    result.unmatchedClosingBraces.add(range);
                }
                lexer.advance();
                continue;
            }

            if (current == null) {
                current = new NginxStatement(token, range, stack.peek());
                stack.peek().children.add(current);
                result.statements.add(current);
            } else {
                current.arguments.add(token);
                current.range = TextRange.create(current.nameRange.getStartOffset(), lexer.getTokenEnd());
            }
            lexer.advance();
        }

        if (current != null) {
            current.range = TextRange.create(current.nameRange.getStartOffset(), text.length());
        }
        while (stack.size() > 1) {
            result.unclosedBlocks.add(stack.pop());
        }
        return result;
    }
}
