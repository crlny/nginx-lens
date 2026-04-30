package com.nginxlens.actions;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.nginxlens.lang.NginxLanguage;

final class NginxActionUtil {
    private NginxActionUtil() {
    }

    static boolean isNginxContext(AnActionEvent event) {
        PsiFile file = event.getData(CommonDataKeys.PSI_FILE);
        if (file != null && file.getLanguage() == NginxLanguage.INSTANCE) {
            return true;
        }
        VirtualFile virtualFile = event.getData(CommonDataKeys.VIRTUAL_FILE);
        return isNginxFile(virtualFile);
    }

    static boolean isNginxFile(VirtualFile file) {
        if (file == null || file.isDirectory()) {
            return false;
        }
        String name = file.getName();
        return name.equals("nginx.conf") || name.endsWith(".conf");
    }
}
