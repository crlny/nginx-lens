package com.nginxlens.lang;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NginxLexer extends LexerBase {
    private CharSequence buffer = "";
    private int startOffset;
    private int endOffset;
    private int tokenStart;
    private int tokenEnd;
    private IElementType tokenType;

    @Override
    public void start(@NotNull CharSequence buffer, int startOffset, int endOffset, int initialState) {
        this.buffer = buffer;
        this.startOffset = startOffset;
        this.endOffset = endOffset;
        this.tokenStart = startOffset;
        locateToken();
    }

    @Override
    public int getState() {
        return 0;
    }

    @Override
    public @Nullable IElementType getTokenType() {
        return tokenType;
    }

    @Override
    public int getTokenStart() {
        return tokenStart;
    }

    @Override
    public int getTokenEnd() {
        return tokenEnd;
    }

    @Override
    public void advance() {
        tokenStart = tokenEnd;
        locateToken();
    }

    @Override
    public @NotNull CharSequence getBufferSequence() {
        return buffer;
    }

    @Override
    public int getBufferEnd() {
        return endOffset;
    }

    private void locateToken() {
        if (tokenStart >= endOffset) {
            tokenType = null;
            tokenEnd = tokenStart;
            return;
        }

        char c = buffer.charAt(tokenStart);
        if (Character.isWhitespace(c)) {
            tokenType = com.intellij.psi.TokenType.WHITE_SPACE;
            tokenEnd = scanWhile(tokenStart, ch -> Character.isWhitespace(ch));
            return;
        }
        if (c == '#') {
            tokenType = NginxTypes.COMMENT;
            tokenEnd = scanUntilLineEnd(tokenStart);
            return;
        }
        if (c == '"' || c == '\'') {
            tokenType = NginxTypes.STRING;
            tokenEnd = scanString(tokenStart, c);
            return;
        }
        if (c == '$') {
            tokenType = NginxTypes.VARIABLE;
            tokenEnd = scanVariable(tokenStart);
            return;
        }
        if (c == '{') {
            tokenType = NginxTypes.LBRACE;
            tokenEnd = tokenStart + 1;
            return;
        }
        if (c == '}') {
            tokenType = NginxTypes.RBRACE;
            tokenEnd = tokenStart + 1;
            return;
        }
        if (c == ';') {
            tokenType = NginxTypes.SEMICOLON;
            tokenEnd = tokenStart + 1;
            return;
        }
        if (c == '(') {
            tokenType = NginxTypes.LPAREN;
            tokenEnd = tokenStart + 1;
            return;
        }
        if (c == ')') {
            tokenType = NginxTypes.RPAREN;
            tokenEnd = tokenStart + 1;
            return;
        }
        if (isOperator(c)) {
            tokenType = NginxTypes.OPERATOR;
            tokenEnd = tokenStart + 1;
            return;
        }
        if (Character.isDigit(c)) {
            tokenType = NginxTypes.NUMBER;
            tokenEnd = scanWhile(tokenStart, this::isValueCharacter);
            return;
        }
        if (c == '~' || c == '^') {
            tokenType = NginxTypes.REGEX;
            tokenEnd = scanWhile(tokenStart, ch -> !Character.isWhitespace(ch) && ch != ';' && ch != '{' && ch != '}');
            return;
        }
        if (isWordStart(c)) {
            tokenType = NginxTypes.WORD;
            tokenEnd = scanWhile(tokenStart, this::isValueCharacter);
            return;
        }

        tokenType = NginxTypes.BAD_CHARACTER;
        tokenEnd = tokenStart + 1;
    }

    private int scanUntilLineEnd(int offset) {
        int index = offset;
        while (index < endOffset && buffer.charAt(index) != '\n' && buffer.charAt(index) != '\r') {
            index++;
        }
        return index;
    }

    private int scanString(int offset, char quote) {
        int index = offset + 1;
        boolean escaped = false;
        while (index < endOffset) {
            char ch = buffer.charAt(index++);
            if (escaped) {
                escaped = false;
            } else if (ch == '\\') {
                escaped = true;
            } else if (ch == quote) {
                break;
            }
        }
        return index;
    }

    private int scanVariable(int offset) {
        int index = offset + 1;
        if (index < endOffset && buffer.charAt(index) == '{') {
            index++;
            while (index < endOffset && buffer.charAt(index) != '}') {
                index++;
            }
            return Math.min(index + 1, endOffset);
        }
        while (index < endOffset) {
            char ch = buffer.charAt(index);
            if (!Character.isLetterOrDigit(ch) && ch != '_') {
                break;
            }
            index++;
        }
        return Math.max(index, offset + 1);
    }

    private int scanWhile(int offset, CharPredicate predicate) {
        int index = offset;
        while (index < endOffset && predicate.test(buffer.charAt(index))) {
            index++;
        }
        return index;
    }

    private boolean isWordStart(char ch) {
        return Character.isLetter(ch) || ch == '/' || ch == '.' || ch == '_' || ch == '-' || ch == ':' || ch == '*';
    }

    private boolean isValueCharacter(char ch) {
        return !Character.isWhitespace(ch) && ch != ';' && ch != '{' && ch != '}' && ch != '(' && ch != ')';
    }

    private boolean isOperator(char ch) {
        return ch == '=' || ch == '!' || ch == '<' || ch == '>' || ch == ',';
    }

    private interface CharPredicate {
        boolean test(char ch);
    }
}
