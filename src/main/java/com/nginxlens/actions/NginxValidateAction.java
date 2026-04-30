package com.nginxlens.actions;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.nginxlens.NginxBundle;
import com.nginxlens.settings.NginxSettings;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public final class NginxValidateAction extends AnAction {
    public NginxValidateAction() {
        getTemplatePresentation().setText(NginxBundle.message("action.validate"));
        getTemplatePresentation().setDescription(NginxBundle.message("action.validate.description"));
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        PsiFile file = event.getData(CommonDataKeys.PSI_FILE);
        if (project == null || !NginxActionUtil.isNginxContext(event)) {
            return;
        }

        NginxSettings.StateData settings = NginxSettings.getInstance().getState();
        String config = settings.mainConfigPath;
        VirtualFile virtualFile = file == null ? event.getData(CommonDataKeys.VIRTUAL_FILE) : file.getVirtualFile();
        if (config.isBlank() && virtualFile != null) {
            config = virtualFile.getPath();
        }

        GeneralCommandLine command = new GeneralCommandLine(settings.nginxExecutable);
        command.withCharset(StandardCharsets.UTF_8);
        command.addParameter("-t");
        if (!config.isBlank()) {
            command.addParameter("-c");
            command.addParameter(config);
        }

        try {
            Process process = command.createProcess();
            boolean finished = process.waitFor(Math.max(1, settings.validationTimeoutSeconds), TimeUnit.SECONDS);
            String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            String output = (stdout + "\n" + stderr).trim();
            if (!finished) {
                process.destroyForcibly();
                notify(project, NotificationType.WARNING, NginxBundle.message("notification.validation.timeout"), output);
                return;
            }
            NotificationType type = process.exitValue() == 0 ? NotificationType.INFORMATION : NotificationType.ERROR;
            notify(project, type, process.exitValue() == 0 ? NginxBundle.message("notification.validation.valid") : NginxBundle.message("notification.validation.failed"), output);
        } catch (ExecutionException ex) {
            notify(project, NotificationType.ERROR, NginxBundle.message("notification.validation.unable"), ex.getMessage());
        } catch (Exception ex) {
            notify(project, NotificationType.ERROR, NginxBundle.message("notification.validation.error"), ex.getMessage());
        }
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        event.getPresentation().setText(NginxBundle.message("action.validate"));
        event.getPresentation().setDescription(NginxBundle.message("action.validate.description"));
        event.getPresentation().setEnabledAndVisible(NginxActionUtil.isNginxContext(event));
    }

    private void notify(Project project, NotificationType type, String title, String content) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("Nginx Lens")
            .createNotification(title, content == null ? "" : content, type)
            .notify(project);
    }
}
