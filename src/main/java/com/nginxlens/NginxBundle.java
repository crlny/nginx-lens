package com.nginxlens;

import org.jetbrains.annotations.PropertyKey;

import com.nginxlens.settings.NginxSettings;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class NginxBundle {
    private static final String BUNDLE = "messages.NginxLensBundle";

    private NginxBundle() {
    }

    public static String message(@PropertyKey(resourceBundle = BUNDLE) String key, Object... params) {
        String value = ResourceBundle.getBundle(BUNDLE, selectedLocale()).getString(key);
        return params.length == 0 ? value : MessageFormat.format(value, params);
    }

    public static String messageOrDefault(String key, String fallback, Object... params) {
        try {
            String value = ResourceBundle.getBundle(BUNDLE, selectedLocale()).getString(key);
            return params.length == 0 ? value : MessageFormat.format(value, params);
        } catch (MissingResourceException ignored) {
            return fallback;
        }
    }

    public static String documentationMessage(@PropertyKey(resourceBundle = BUNDLE) String key, Object... params) {
        return message(key, params);
    }

    public static boolean isChinese() {
        return selectedLocale().getLanguage().equals(Locale.CHINESE.getLanguage());
    }

    private static Locale selectedLocale() {
        try {
            String language = normalizeLanguage(NginxSettings.getInstance().getState().documentationLanguage);
            return switch (language) {
                case "Chinese" -> Locale.SIMPLIFIED_CHINESE;
                case "English" -> Locale.ENGLISH;
                default -> Locale.getDefault();
            };
        } catch (Throwable ignored) {
            return Locale.getDefault();
        }
    }

    private static String normalizeLanguage(String language) {
        return switch (language) {
            case "English", "英文" -> "English";
            case "Chinese", "中文" -> "Chinese";
            case "Auto", "自动", "auto" -> "auto";
            default -> language;
        };
    }
}
