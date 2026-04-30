package com.nginxlens.actions;

public final class NginxInsertLocationBlockAction extends NginxInsertSnippetAction {
    private static final String SNIPPET = """
        location / {
            try_files $uri $uri/ =404;
        }
        """;

    public NginxInsertLocationBlockAction() {
        super("action.insert.location", "action.insert.location.description", SNIPPET);
    }
}
