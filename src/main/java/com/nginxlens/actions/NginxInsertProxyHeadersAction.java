package com.nginxlens.actions;

public final class NginxInsertProxyHeadersAction extends NginxInsertSnippetAction {
    private static final String SNIPPET = """
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        """;

    public NginxInsertProxyHeadersAction() {
        super("action.insert.proxyHeaders", "action.insert.proxyHeaders.description", SNIPPET);
    }
}
