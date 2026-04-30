package com.nginxlens.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

@State(name = "NginxLensSettings", storages = @Storage("nginxLens.xml"))
public final class NginxSettings implements PersistentStateComponent<NginxSettings.StateData> {
    private StateData state = new StateData();

    public static NginxSettings getInstance() {
        return ApplicationManager.getApplication().getService(NginxSettings.class);
    }

    @Override
    public @NotNull StateData getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull StateData state) {
        this.state = state;
    }

    public static final class StateData {
        public boolean syntaxInspectionEnabled = true;
        public boolean saveValidationEnabled = false;
        public String ruleLevel = "Warning";
        public String ignoredRules = "";
        public String nginxExecutable = "nginx";
        public String mainConfigPath = "";
        public String configRoot = "";
        public String nginxVersion = "auto";
        public String distributionMode = "Nginx";
        public int validationTimeoutSeconds = 15;
        public int indentSize = 4;
        public boolean useTabs = false;
        public boolean braceOnNewLine = false;
        public boolean compressBlankLines = true;
        public String commentFormatMode = "Own line";
        public boolean sortNamedBlocks = false;
        public boolean completeCommonValues = true;
        public String documentationLanguage = "auto";
    }
}
