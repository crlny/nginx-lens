package com.nginxlens.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.ui.TitledSeparator;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import com.nginxlens.NginxBundle;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public final class NginxSettingsConfigurable implements Configurable {
    private JPanel panel;
    private JBCheckBox syntaxInspectionEnabled;
    private JComboBox<String> ruleLevel;
    private JBTextField ignoredRules;
    private JComboBox<String> defaultContext;
    private JBTextField nginxExecutable;
    private JBTextField mainConfigPath;
    private JBTextField configRoot;
    private JBTextField validationTimeoutSeconds;
    private JBTextField indentSize;
    private JBCheckBox useTabs;
    private JBCheckBox braceOnNewLine;
    private JBCheckBox compressBlankLines;
    private JComboBox<String> commentFormatMode;
    private JBCheckBox sortNamedBlocks;
    private JBCheckBox completeCommonValues;
    private JComboBox<String> documentationLanguage;
    private static final String RULE_WEAK_WARNING = "Weak warning";
    private static final String RULE_WARNING = "Warning";
    private static final String RULE_ERROR = "Error";
    private static final String DOC_AUTO = "auto";
    private static final String DOC_ENGLISH = "English";
    private static final String DOC_CHINESE = "Chinese";
    private static final String COMMENT_OWN_LINE = "Own line";
    private static final String COMMENT_KEEP_INLINE = "Keep inline";
    private static final String COMMENT_REMOVE = "Remove";
    private static final String CONTEXT_AUTO = "auto";
    private static final String CONTEXT_MAIN = "main";
    private static final String CONTEXT_HTTP = "http";
    private static final String CONTEXT_SERVER = "server";
    private static final String CONTEXT_LOCATION = "location";
    private static final String CONTEXT_STREAM = "stream";

    @Override
    public @Nls(capitalization = Nls.Capitalization.Title) String getDisplayName() {
        return NginxBundle.message("settings.displayName");
    }

    @Override
    public @Nullable JComponent createComponent() {
        panel = new JPanel(new GridBagLayout());
        syntaxInspectionEnabled = new JBCheckBox(NginxBundle.message("settings.syntaxInspectionEnabled"));
        ruleLevel = new JComboBox<>(new String[]{
            NginxBundle.message("settings.weakWarning"),
            NginxBundle.message("settings.warning"),
            NginxBundle.message("settings.error")
        });
        ignoredRules = new JBTextField();
        defaultContext = new JComboBox<>(new String[]{
            NginxBundle.message("settings.auto"),
            "main",
            "http",
            "server",
            "location",
            "stream"
        });
        nginxExecutable = new JBTextField();
        mainConfigPath = new JBTextField();
        configRoot = new JBTextField();
        validationTimeoutSeconds = new JBTextField();
        indentSize = new JBTextField();
        useTabs = new JBCheckBox(NginxBundle.message("settings.useTabs"));
        braceOnNewLine = new JBCheckBox(NginxBundle.message("settings.braceOnNewLine"));
        compressBlankLines = new JBCheckBox(NginxBundle.message("settings.compressBlankLines"));
        commentFormatMode = new JComboBox<>(new String[]{
            NginxBundle.message("settings.commentOwnLine"),
            NginxBundle.message("settings.commentKeepInline"),
            NginxBundle.message("settings.commentRemove")
        });
        sortNamedBlocks = new JBCheckBox(NginxBundle.message("settings.sortNamedBlocks"));
        completeCommonValues = new JBCheckBox(NginxBundle.message("settings.completeCommonValues"));
        documentationLanguage = new JComboBox<>(new String[]{
            NginxBundle.message("settings.auto"),
            NginxBundle.message("settings.english"),
            NginxBundle.message("settings.chinese")
        });

        int row = 0;
        addSection(row++, NginxBundle.message("settings.section.inspection"));
        addFull(row++, syntaxInspectionEnabled);
        add(row++, NginxBundle.message("settings.ruleLevel"), ruleLevel);
        add(row++, NginxBundle.message("settings.ignoredInspectionRules"), ignoredRules);
        add(row++, NginxBundle.message("settings.defaultContext"), defaultContext);

        addSection(row++, NginxBundle.message("settings.section.validation"));
        add(row++, NginxBundle.message("settings.nginxExecutable"), nginxExecutable);
        add(row++, NginxBundle.message("settings.mainConfigPath"), mainConfigPath);
        add(row++, NginxBundle.message("settings.configRoot"), configRoot);
        add(row++, NginxBundle.message("settings.validationTimeoutSeconds"), validationTimeoutSeconds);

        addSection(row++, NginxBundle.message("settings.section.formatting"));
        add(row++, NginxBundle.message("settings.indentSize"), indentSize);
        addFull(row++, useTabs);
        addFull(row++, braceOnNewLine);
        addFull(row++, compressBlankLines);
        add(row++, NginxBundle.message("settings.commentFormatMode"), commentFormatMode);
        addFull(row++, sortNamedBlocks);
        addFull(row++, completeCommonValues);

        addSection(row++, NginxBundle.message("settings.section.documentation"));
        add(row, NginxBundle.message("settings.documentationLanguage"), documentationLanguage);
        reset();
        return panel;
    }

    @Override
    public boolean isModified() {
        NginxSettings.StateData state = NginxSettings.getInstance().getState();
        return state.syntaxInspectionEnabled != syntaxInspectionEnabled.isSelected()
            || !state.ruleLevel.equals(toStoredRuleLevel(selected(ruleLevel)))
            || !state.ignoredRules.equals(ignoredRules.getText())
            || !state.defaultContext.equals(toStoredDefaultContext(selected(defaultContext)))
            || !state.nginxExecutable.equals(nginxExecutable.getText())
            || !state.mainConfigPath.equals(mainConfigPath.getText())
            || !state.configRoot.equals(configRoot.getText())
            || state.validationTimeoutSeconds != parsePositiveInt(validationTimeoutSeconds, 15)
            || state.indentSize != parseIndent()
            || state.useTabs != useTabs.isSelected()
            || state.braceOnNewLine != braceOnNewLine.isSelected()
            || state.compressBlankLines != compressBlankLines.isSelected()
            || !state.commentFormatMode.equals(toStoredCommentMode(selected(commentFormatMode)))
            || state.sortNamedBlocks != sortNamedBlocks.isSelected()
            || state.completeCommonValues != completeCommonValues.isSelected()
            || !state.documentationLanguage.equals(toStoredDocumentationLanguage(selected(documentationLanguage)));
    }

    @Override
    public void apply() {
        NginxSettings.StateData state = NginxSettings.getInstance().getState();
        state.syntaxInspectionEnabled = syntaxInspectionEnabled.isSelected();
        state.ruleLevel = toStoredRuleLevel(selected(ruleLevel));
        state.ignoredRules = ignoredRules.getText();
        state.defaultContext = toStoredDefaultContext(selected(defaultContext));
        state.nginxExecutable = nginxExecutable.getText();
        state.mainConfigPath = mainConfigPath.getText();
        state.configRoot = configRoot.getText();
        state.validationTimeoutSeconds = parsePositiveInt(validationTimeoutSeconds, 15);
        state.indentSize = parseIndent();
        state.useTabs = useTabs.isSelected();
        state.braceOnNewLine = braceOnNewLine.isSelected();
        state.compressBlankLines = compressBlankLines.isSelected();
        state.commentFormatMode = toStoredCommentMode(selected(commentFormatMode));
        state.sortNamedBlocks = sortNamedBlocks.isSelected();
        state.completeCommonValues = completeCommonValues.isSelected();
        state.documentationLanguage = toStoredDocumentationLanguage(selected(documentationLanguage));
    }

    @Override
    public void reset() {
        NginxSettings.StateData state = NginxSettings.getInstance().getState();
        syntaxInspectionEnabled.setSelected(state.syntaxInspectionEnabled);
        ruleLevel.setSelectedItem(toDisplayRuleLevel(state.ruleLevel));
        ignoredRules.setText(state.ignoredRules);
        defaultContext.setSelectedItem(toDisplayDefaultContext(state.defaultContext));
        nginxExecutable.setText(state.nginxExecutable);
        mainConfigPath.setText(state.mainConfigPath);
        configRoot.setText(state.configRoot);
        validationTimeoutSeconds.setText(Integer.toString(state.validationTimeoutSeconds));
        indentSize.setText(Integer.toString(state.indentSize));
        useTabs.setSelected(state.useTabs);
        braceOnNewLine.setSelected(state.braceOnNewLine);
        compressBlankLines.setSelected(state.compressBlankLines);
        commentFormatMode.setSelectedItem(toDisplayCommentMode(state.commentFormatMode));
        sortNamedBlocks.setSelected(state.sortNamedBlocks);
        completeCommonValues.setSelected(state.completeCommonValues);
        documentationLanguage.setSelectedItem(toDisplayDocumentationLanguage(state.documentationLanguage));
    }

    @Override
    public void disposeUIResources() {
        panel = null;
    }

    private void add(int row, String label, JComponent component) {
        GridBagConstraints labelConstraints = constraints(0, row, 0);
        panel.add(new JBLabel(label), labelConstraints);
        GridBagConstraints fieldConstraints = constraints(1, row, 1);
        panel.add(component, fieldConstraints);
    }

    private void addFull(int row, JComponent component) {
        GridBagConstraints constraints = constraints(0, row, 1);
        constraints.gridwidth = 2;
        panel.add(component, constraints);
    }

    private void addSection(int row, String title) {
        GridBagConstraints constraints = constraints(0, row, 1);
        constraints.gridwidth = 2;
        constraints.insets = new Insets(row == 0 ? 0 : 12, 4, 4, 4);
        panel.add(new TitledSeparator(title), constraints);
    }

    private GridBagConstraints constraints(int x, int y, double weightx) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.weightx = weightx;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(4, 4, 4, 4);
        return constraints;
    }

    private int parseIndent() {
        return parsePositiveInt(indentSize, 4);
    }

    private int parsePositiveInt(JBTextField field, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(field.getText().trim()));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private String selected(JComboBox<String> comboBox) {
        Object item = comboBox.getSelectedItem();
        return item == null ? "" : item.toString();
    }

    private String toStoredRuleLevel(String value) {
        if (value.equals(NginxBundle.message("settings.weakWarning"))) return RULE_WEAK_WARNING;
        if (value.equals(NginxBundle.message("settings.warning"))) return RULE_WARNING;
        if (value.equals(NginxBundle.message("settings.error"))) return RULE_ERROR;
        return value;
    }

    private String toDisplayRuleLevel(String value) {
        return switch (value) {
            case RULE_WEAK_WARNING -> NginxBundle.message("settings.weakWarning");
            case RULE_WARNING -> NginxBundle.message("settings.warning");
            case RULE_ERROR -> NginxBundle.message("settings.error");
            default -> value;
        };
    }

    private String toStoredDocumentationLanguage(String value) {
        if (value.equals(DOC_AUTO) || value.equals("Auto") || value.equals("自动") || value.equals(NginxBundle.message("settings.auto"))) {
            return DOC_AUTO;
        }
        if (value.equals("English") || value.equals("英文") || value.equals(NginxBundle.message("settings.english"))) {
            return DOC_ENGLISH;
        }
        if (value.equals("Chinese") || value.equals("中文") || value.equals(NginxBundle.message("settings.chinese"))) {
            return DOC_CHINESE;
        }
        return value;
    }

    private String toDisplayDocumentationLanguage(String value) {
        return switch (toStoredDocumentationLanguage(value)) {
            case DOC_AUTO -> NginxBundle.message("settings.auto");
            case DOC_ENGLISH -> NginxBundle.message("settings.english");
            case DOC_CHINESE -> NginxBundle.message("settings.chinese");
            default -> value;
        };
    }

    private String toStoredCommentMode(String value) {
        if (value.equals(COMMENT_OWN_LINE) || value.equals(NginxBundle.message("settings.commentOwnLine")) || value.equals("注释独占一行")) {
            return COMMENT_OWN_LINE;
        }
        if (value.equals(COMMENT_KEEP_INLINE) || value.equals(NginxBundle.message("settings.commentKeepInline")) || value.equals("保留行尾注释")) {
            return COMMENT_KEEP_INLINE;
        }
        if (value.equals(COMMENT_REMOVE) || value.equals(NginxBundle.message("settings.commentRemove")) || value.equals("移除注释")) {
            return COMMENT_REMOVE;
        }
        return value;
    }

    private String toDisplayCommentMode(String value) {
        return switch (toStoredCommentMode(value)) {
            case COMMENT_KEEP_INLINE -> NginxBundle.message("settings.commentKeepInline");
            case COMMENT_REMOVE -> NginxBundle.message("settings.commentRemove");
            default -> NginxBundle.message("settings.commentOwnLine");
        };
    }

    private String toStoredDefaultContext(String value) {
        if (value.equals(NginxBundle.message("settings.auto")) || value.equals("Auto") || value.equals("自动")) {
            return CONTEXT_AUTO;
        }
        return switch (value) {
            case CONTEXT_MAIN, CONTEXT_HTTP, CONTEXT_SERVER, CONTEXT_LOCATION, CONTEXT_STREAM -> value;
            default -> CONTEXT_AUTO;
        };
    }

    private String toDisplayDefaultContext(String value) {
        return switch (toStoredDefaultContext(value)) {
            case CONTEXT_MAIN -> CONTEXT_MAIN;
            case CONTEXT_HTTP -> CONTEXT_HTTP;
            case CONTEXT_SERVER -> CONTEXT_SERVER;
            case CONTEXT_LOCATION -> CONTEXT_LOCATION;
            case CONTEXT_STREAM -> CONTEXT_STREAM;
            default -> NginxBundle.message("settings.auto");
        };
    }
}
