package com.nginxlens.catalog;

import com.nginxlens.NginxBundle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NginxCatalog {
    public static final Set<String> CONTEXTS = Set.of("main", "events", "http", "server", "location", "upstream", "if", "limit_except", "mail", "stream");
    public static final List<String> VARIABLES = List.of(
        "$host", "$uri", "$request_uri", "$remote_addr", "$remote_port", "$proxy_add_x_forwarded_for",
        "$scheme", "$server_name", "$server_port", "$request_method", "$args", "$query_string",
        "$http_user_agent", "$http_referer", "$http_origin", "$request_filename", "$document_root",
        "$upstream_addr", "$upstream_status", "$time_local", "$body_bytes_sent", "$status"
    );
    public static final List<String> COMMON_VALUES = List.of(
        "on", "off", "http", "https", "default_server", "ssl", "http2", "reuseport", "backup",
        "down", "max_fails=3", "fail_timeout=30s", "weight=1", "always"
    );
    public static final List<String> MIME_TYPES = List.of(
        "text/plain", "text/css", "text/html", "application/json", "application/javascript",
        "application/xml", "image/svg+xml", "image/png", "image/jpeg", "font/woff2"
    );

    private static final Map<String, NginxDirective> DIRECTIVES = new LinkedHashMap<>();
    private static final Map<String, String> VARIABLE_DOCS = new LinkedHashMap<>();
    private static final Map<String, String> DIRECTIVE_DOCS_ZH = new LinkedHashMap<>();
    private static final Map<String, String> VARIABLE_DOCS_ZH = new LinkedHashMap<>();

    static {
        add("events", "main", 0, 0, "events { ... }", "-", "Configures connection processing.", true);
        add("http", "main", 0, 0, "http { ... }", "-", "Configures HTTP servers and shared HTTP settings.", true);
        add("server", "http,stream", 0, 0, "server { ... }", "-", "Defines a virtual server.", true);
        add("location", "server,location", 1, -1, "location [=|~|~*|^~] uri { ... }", "-", "Defines request URI matching rules.", true);
        add("upstream", "http", 1, 1, "upstream name { ... }", "-", "Defines a group of upstream servers.", true);
        add("if", "server,location", 1, -1, "if (condition) { ... }", "-", "Conditional configuration block.", true);
        add("limit_except", "location", 1, -1, "limit_except method ... { ... }", "-", "Limits allowed HTTP methods.", true);

        add("listen", "server", 1, -1, "listen address[:port] [parameters];", "80", "Sets the address and port for a server.", false);
        add("server_name", "server", 1, -1, "server_name name ...;", "''", "Sets names of a virtual server.", false);
        add("root", "http,server,location,if", 1, 1, "root path;", "html", "Sets the root directory for requests.", false);
        add("alias", "location", 1, 1, "alias path;", "-", "Defines a replacement for the specified location.", false);
        add("index", "http,server,location", 1, -1, "index file ...;", "index.html", "Defines files used as an index.", false);
        add("include", "any", 1, 1, "include file | mask;", "-", "Includes another configuration file.", false);
        add("proxy_pass", "location,if", 1, 1, "proxy_pass URL;", "-", "Sets the proxied server protocol and address.", false);
        add("proxy_set_header", "http,server,location", 2, 2, "proxy_set_header field value;", "Host $proxy_host", "Redefines request headers passed to an upstream.", false);
        add("proxy_buffering", "http,server,location", 1, 1, "proxy_buffering on | off;", "on", "Enables or disables response buffering.", false);
        add("proxy_buffers", "http,server,location", 2, 2, "proxy_buffers number size;", "8 4k|8k", "Sets number and size of proxy buffers.", false);
        add("server_tokens", "http,server,location", 1, 1, "server_tokens on | off | build | string;", "on", "Controls emitting the Nginx version.", false);
        add("autoindex", "http,server,location", 1, 1, "autoindex on | off;", "off", "Enables directory listing output.", false);
        add("add_header", "http,server,location,if", 2, -1, "add_header name value [always];", "-", "Adds a response header.", false);
        add("return", "server,location,if", 1, -1, "return code [text|URL];", "-", "Stops processing and returns a code.", false);
        add("rewrite", "server,location,if", 2, 3, "rewrite regex replacement [flag];", "-", "Changes request URI using a regular expression.", false);
        add("try_files", "server,location", 2, -1, "try_files file ... uri;", "-", "Checks file existence and internally redirects.", false);
        add("access_log", "http,server,location,if", 1, 3, "access_log path [format [buffer=size] [gzip[=level]] [flush=time] [if=condition]];", "logs/access.log combined", "Configures access logging.", false);
        add("error_log", "main,http,mail,stream,server,location", 1, 2, "error_log file [level];", "logs/error.log error", "Configures error logging.", false);
        add("log_format", "http", 2, -1, "log_format name [escape=default|json|none] string ...;", "combined ...", "Defines an access log format.", false);
        add("sendfile", "http,server,location", 1, 1, "sendfile on | off;", "off", "Enables efficient file transmission.", false);
        add("tcp_nopush", "http,server,location", 1, 1, "tcp_nopush on | off;", "off", "Enables TCP_CORK on Linux when sendfile is used.", false);
        add("tcp_nodelay", "http,server,location", 1, 1, "tcp_nodelay on | off;", "on", "Enables TCP_NODELAY.", false);
        add("keepalive_timeout", "http,server,location", 1, 2, "keepalive_timeout timeout [header_timeout];", "75s", "Sets keep-alive timeout.", false);
        add("keepalive", "upstream", 1, 1, "keepalive connections;", "-", "Caches upstream keepalive connections.", false);
        add("worker_processes", "main", 1, 1, "worker_processes number | auto;", "1", "Defines the number of worker processes.", false);
        add("worker_connections", "events", 1, 1, "worker_connections number;", "512", "Sets maximum simultaneous connections for a worker.", false);
        add("gzip", "http,server,location,if", 1, 1, "gzip on | off;", "off", "Enables gzip compression.", false);
        add("gzip_types", "http,server,location", 1, -1, "gzip_types mime-type ...;", "text/html", "Enables gzip for listed MIME types.", false);
        add("gzip_comp_level", "http,server,location", 1, 1, "gzip_comp_level level;", "1", "Sets gzip compression level.", false);
        add("expires", "http,server,location,if", 1, 2, "expires [modified] time | epoch | max | off;", "off", "Controls Expires and Cache-Control headers.", false);
        add("ssl_certificate", "http,server", 1, 1, "ssl_certificate file;", "-", "Sets the certificate file.", false);
        add("ssl_certificate_key", "http,server", 1, 1, "ssl_certificate_key file;", "-", "Sets the certificate key file.", false);
        add("ssl_protocols", "http,server", 1, -1, "ssl_protocols protocol ...;", "TLSv1.2 TLSv1.3", "Enables SSL/TLS protocols.", false);
        add("ssl_ciphers", "http,server", 1, -1, "ssl_ciphers ciphers;", "HIGH:!aNULL:!MD5", "Configures enabled cipher suites.", false);
        add("server", "upstream", 1, -1, "server address [parameters];", "-", "Defines an upstream server.", false);

        addOfficialDirectives();

        VARIABLE_DOCS.put("$host", "Host name from the request line or Host header.");
        VARIABLE_DOCS.put("$uri", "Current normalized URI.");
        VARIABLE_DOCS.put("$request_uri", "Original full request URI with arguments.");
        VARIABLE_DOCS.put("$remote_addr", "Client IP address.");
        VARIABLE_DOCS.put("$proxy_add_x_forwarded_for", "Adds the client address to X-Forwarded-For.");
        VARIABLE_DOCS.put("$scheme", "Request scheme, usually http or https.");
        VARIABLE_DOCS.put("$upstream_addr", "Address of the upstream server used for the request.");

        addZh("events", "配置连接处理相关参数。");
        addZh("http", "配置 HTTP 服务器及共享的 HTTP 参数。");
        addZh("server", "定义一个虚拟服务器。");
        addZh("location", "定义请求 URI 的匹配规则。");
        addZh("upstream", "定义一组上游服务器。");
        addZh("if", "条件配置块。");
        addZh("limit_except", "限制允许的 HTTP 方法。");
        addZh("listen", "设置服务器监听的地址和端口。");
        addZh("server_name", "设置虚拟服务器名称。");
        addZh("root", "设置请求文件的根目录。");
        addZh("alias", "为指定 location 定义替换路径。");
        addZh("index", "定义索引文件。");
        addZh("include", "包含另一个配置文件。");
        addZh("proxy_pass", "设置被代理服务器的协议和地址。");
        addZh("proxy_set_header", "重新定义传递给上游服务器的请求头。");
        addZh("proxy_buffering", "启用或禁用代理响应缓冲。");
        addZh("proxy_buffers", "设置代理缓冲区的数量和大小。");
        addZh("server_tokens", "控制是否输出 Nginx 版本信息。");
        addZh("autoindex", "启用目录列表输出。");
        addZh("add_header", "添加响应头。");
        addZh("return", "停止处理并返回指定状态码或内容。");
        addZh("rewrite", "使用正则表达式改写请求 URI。");
        addZh("try_files", "按顺序检查文件是否存在，并执行内部跳转。");
        addZh("access_log", "配置访问日志。");
        addZh("error_log", "配置错误日志。");
        addZh("log_format", "定义访问日志格式。");
        addZh("sendfile", "启用高效文件传输。");
        addZh("tcp_nopush", "在使用 sendfile 时启用 Linux TCP_CORK。");
        addZh("tcp_nodelay", "启用 TCP_NODELAY。");
        addZh("keepalive_timeout", "设置 keep-alive 超时时间。");
        addZh("keepalive", "缓存上游 keepalive 连接。");
        addZh("worker_processes", "定义工作进程数量。");
        addZh("worker_connections", "设置每个工作进程的最大并发连接数。");
        addZh("gzip", "启用 gzip 压缩。");
        addZh("gzip_types", "为列出的 MIME 类型启用 gzip。");
        addZh("gzip_comp_level", "设置 gzip 压缩等级。");
        addZh("expires", "控制 Expires 和 Cache-Control 响应头。");
        addZh("ssl_certificate", "设置证书文件。");
        addZh("ssl_certificate_key", "设置证书私钥文件。");
        addZh("ssl_protocols", "启用指定的 SSL/TLS 协议。");
        addZh("ssl_ciphers", "配置启用的加密套件。");

        VARIABLE_DOCS_ZH.put("$host", "请求行或 Host 请求头中的主机名。");
        VARIABLE_DOCS_ZH.put("$uri", "当前规范化后的 URI。");
        VARIABLE_DOCS_ZH.put("$request_uri", "原始完整请求 URI，包含参数。");
        VARIABLE_DOCS_ZH.put("$remote_addr", "客户端 IP 地址。");
        VARIABLE_DOCS_ZH.put("$proxy_add_x_forwarded_for", "向 X-Forwarded-For 追加客户端地址。");
        VARIABLE_DOCS_ZH.put("$scheme", "请求协议，通常是 http 或 https。");
        VARIABLE_DOCS_ZH.put("$upstream_addr", "处理请求的上游服务器地址。");
    }

    private NginxCatalog() {
    }

    public static List<NginxDirective> directives() {
        return new ArrayList<>(DIRECTIVES.values());
    }

    public static NginxDirective directive(String name) {
        return DIRECTIVES.get(name);
    }

    public static boolean isContext(String name) {
        NginxDirective directive = directive(name);
        return directive != null && directive.block();
    }

    public static String variableDoc(String variable) {
        if (NginxBundle.isChinese() && VARIABLE_DOCS_ZH.containsKey(variable)) {
            return VARIABLE_DOCS_ZH.get(variable);
        }
        return VARIABLE_DOCS.get(variable);
    }

    public static String directiveDoc(NginxDirective directive) {
        if (NginxBundle.isChinese() && DIRECTIVE_DOCS_ZH.containsKey(directive.name())) {
            return DIRECTIVE_DOCS_ZH.get(directive.name());
        }
        return directive.description();
    }

    public static String directiveModule(NginxDirective directive) {
        if (!directive.relaxed()) {
            return "";
        }
        String description = directive.description();
        String prefix = "Official NGINX directive";
        if (description.startsWith(prefix)) {
            String module = description.substring(prefix.length()).trim();
            if (module.startsWith("from ")) {
                module = module.substring("from ".length());
            }
            return module.replace(".", "");
        }
        return "";
    }

    private static void add(String name, String contexts, int minArgs, int maxArgs, String syntax, String defaultValue, String description, boolean block) {
        DIRECTIVES.put(name + (name.equals("server") && contexts.equals("upstream") ? "#upstream" : ""), new NginxDirective(
            name,
            Set.of(contexts.split(",")),
            minArgs,
            maxArgs,
            syntax,
            defaultValue,
            description,
            "https://nginx.org/en/docs/",
            block
        ));
        if (!name.equals("server") || !contexts.equals("upstream")) {
            DIRECTIVES.put(name, DIRECTIVES.get(name + (name.equals("server") && contexts.equals("upstream") ? "#upstream" : "")));
        }
    }

    private static void addZh(String name, String description) {
        DIRECTIVE_DOCS_ZH.put(name, description);
    }

    private static void addOfficialDirectives() {
        for (NginxOfficialDirectiveIndex.Entry entry : NginxOfficialDirectiveIndex.ENTRIES) {
            if (DIRECTIVES.containsKey(entry.name())) {
                continue;
            }
            String modules = entry.modules();
            String description = modules.equals("NGINX official directive")
                ? "Official NGINX directive."
                : "Official NGINX directive from " + modules + ".";
            DIRECTIVES.put(entry.name(), new NginxDirective(
                entry.name(),
                Set.of("any"),
                0,
                -1,
                entry.name() + " ...;",
                "-",
                description,
                entry.url(),
                false,
                true
            ));
            String zh = modules.equals("NGINX official directive")
                ? "NGINX 官方指令。"
                : "NGINX 官方指令，来源模块：" + modules + "。";
            addZh(entry.name(), zh);
        }
    }
}
