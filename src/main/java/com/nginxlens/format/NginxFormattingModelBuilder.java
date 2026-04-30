package com.nginxlens.format;

import com.intellij.formatting.Alignment;
import com.intellij.formatting.Block;
import com.intellij.formatting.ChildAttributes;
import com.intellij.formatting.FormattingModel;
import com.intellij.formatting.FormattingModelBuilder;
import com.intellij.formatting.FormattingModelProvider;
import com.intellij.formatting.Indent;
import com.intellij.formatting.Spacing;
import com.intellij.formatting.Wrap;
import com.intellij.lang.ASTNode;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public final class NginxFormattingModelBuilder implements FormattingModelBuilder {
    @Override
    public @NotNull FormattingModel createModel(@NotNull com.intellij.formatting.FormattingContext formattingContext) {
        PsiFile file = formattingContext.getContainingFile();
        return FormattingModelProvider.createFormattingModelForPsiFile(file, new RootBlock(file.getNode()), formattingContext.getCodeStyleSettings());
    }

    private static final class RootBlock implements Block {
        private final ASTNode node;

        private RootBlock(ASTNode node) {
            this.node = node;
        }

        public @NotNull ASTNode getNode() {
            return node;
        }

        @Override
        public @NotNull TextRange getTextRange() {
            return node.getTextRange();
        }

        @Override
        public @NotNull List<Block> getSubBlocks() {
            return Collections.emptyList();
        }

        @Override
        public @Nullable Wrap getWrap() {
            return null;
        }

        @Override
        public @Nullable Alignment getAlignment() {
            return null;
        }

        @Override
        public @Nullable Indent getIndent() {
            return Indent.getNoneIndent();
        }

        @Override
        public @Nullable Spacing getSpacing(@Nullable Block child1, @NotNull Block child2) {
            return Spacing.getReadOnlySpacing();
        }

        @Override
        public @NotNull ChildAttributes getChildAttributes(int newChildIndex) {
            return new ChildAttributes(Indent.getNoneIndent(), null);
        }

        @Override
        public boolean isIncomplete() {
            return false;
        }

        @Override
        public boolean isLeaf() {
            return true;
        }
    }
}
