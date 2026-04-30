package com.nginxlens.actions;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import com.nginxlens.NginxBundle;
import org.jetbrains.annotations.NotNull;

abstract class NginxInsertSnippetAction extends AnAction {
    private final String textKey;
    private final String descriptionKey;
    private final String snippet;

    protected NginxInsertSnippetAction(String textKey, String descriptionKey, String snippet) {
        this.textKey = textKey;
        this.descriptionKey = descriptionKey;
        this.snippet = snippet;
        getTemplatePresentation().setText(NginxBundle.message(textKey));
        getTemplatePresentation().setDescription(NginxBundle.message(descriptionKey));
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        if (project == null || editor == null || !NginxActionUtil.isNginxContext(event)) {
            return;
        }

        Document document = editor.getDocument();
        int offset = editor.getCaretModel().getOffset();
        String text = insertionText(document, offset);
        WriteCommandAction.runWriteCommandAction(project, NginxBundle.message(textKey), null, () -> {
            document.insertString(offset, text);
            editor.getCaretModel().moveToOffset(offset + text.length());
        });
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        event.getPresentation().setText(NginxBundle.message(textKey));
        event.getPresentation().setDescription(NginxBundle.message(descriptionKey));
        event.getPresentation().setEnabledAndVisible(NginxActionUtil.isNginxContext(event));
    }

    private String insertionText(Document document, int offset) {
        String prefix = "";
        if (offset > 0) {
            char previous = document.getCharsSequence().charAt(offset - 1);
            if (previous != '\n' && previous != '\r') {
                prefix = "\n";
            }
        }
        String suffix = "";
        if (offset < document.getTextLength()) {
            char next = document.getCharsSequence().charAt(offset);
            if (next != '\n' && next != '\r') {
                suffix = "\n";
            }
        }
        return prefix + snippet + suffix;
    }
}
