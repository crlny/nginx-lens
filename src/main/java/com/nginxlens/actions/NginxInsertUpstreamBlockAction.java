package com.nginxlens.actions;

public final class NginxInsertUpstreamBlockAction extends NginxInsertSnippetAction {
    private static final String SNIPPET = """
        upstream backend {
            server 127.0.0.1:3000 max_fails=3 fail_timeout=30s;
            keepalive 32;
        }
        """;

    public NginxInsertUpstreamBlockAction() {
        super("action.insert.upstream", "action.insert.upstream.description", SNIPPET);
    }
}
