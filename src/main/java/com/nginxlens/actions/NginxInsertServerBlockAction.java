package com.nginxlens.actions;

public final class NginxInsertServerBlockAction extends NginxInsertSnippetAction {
    private static final String SNIPPET = """
        server {
            listen 80;
            server_name example.local;

            root /var/www/html;
            index index.html index.htm;

            location / {
                try_files $uri $uri/ =404;
            }
        }
        """;

    public NginxInsertServerBlockAction() {
        super("action.insert.server", "action.insert.server.description", SNIPPET);
    }
}
