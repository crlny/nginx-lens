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
import com.nginxlens.format.NginxFormatter;
import org.jetbrains.annotations.NotNull;

public final class NginxFormatAction extends AnAction {
    public NginxFormatAction() {
        getTemplatePresentation().setText(NginxBundle.message("action.format"));
        getTemplatePresentation().setDescription(NginxBundle.message("action.format.description"));
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        if (project == null || editor == null || !NginxActionUtil.isNginxContext(event)) {
            return;
        }
        Document document = editor.getDocument();
        String formatted = NginxFormatter.format(document.getText());
        WriteCommandAction.runWriteCommandAction(project, NginxBundle.message("action.format.command"), null, () -> document.setText(formatted));
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        event.getPresentation().setText(NginxBundle.message("action.format"));
        event.getPresentation().setDescription(NginxBundle.message("action.format.description"));
        event.getPresentation().setEnabledAndVisible(NginxActionUtil.isNginxContext(event));
    }
}
