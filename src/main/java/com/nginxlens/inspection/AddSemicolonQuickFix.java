package com.nginxlens.inspection;

import com.intellij.codeInsight.intention.IntentionAction;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import com.nginxlens.NginxBundle;
import org.jetbrains.annotations.NotNull;

public final class AddSemicolonQuickFix implements IntentionAction {
    private final int offset;

    public AddSemicolonQuickFix(int offset) {
        this.offset = offset;
    }

    @Override
    public @NotNull String getText() {
        return NginxBundle.message("quickfix.addSemicolon");
    }

    @Override
    public @NotNull String getFamilyName() {
        return getText();
    }

    @Override
    public boolean isAvailable(@NotNull Project project, Editor editor, PsiFile file) {
        return editor != null && offset >= 0 && offset <= editor.getDocument().getTextLength();
    }

    @Override
    public void invoke(@NotNull Project project, Editor editor, PsiFile file) {
        WriteCommandAction.runWriteCommandAction(project, getText(), null, () -> editor.getDocument().insertString(offset, ";"));
    }

    @Override
    public boolean startInWriteAction() {
        return false;
    }
}
