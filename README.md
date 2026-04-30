# Nginx Lens

[English](README.md) | [中文](README.zh-CN.md)

Nginx Lens is a JetBrains IDE plugin for editing, formatting, documenting, and validating Nginx configuration files.

## Plugin Information

- Plugin name: `Nginx Lens`
- Plugin ID: `com.agomuseum.nginxlens`
- Vendor: `CarlRenny`
- Supported files: `.conf`, `nginx.conf`
- Settings page: `Settings | Editor | Nginx Lens`

Nginx Lens associates `.conf` files with its Nginx language support while keeping the JetBrains IDE built-in configuration file icon. The plugin icon uses a transparent background.

## Features

- Syntax highlighting for Nginx directives, contexts, variables, strings, comments, numbers, regexes, braces, and semicolons.
- Diagnostics for common configuration mistakes, including `proxy_pass` URLs, `root` / `alias` misuse, SSL certificate pairs, upstream references, and missing semicolons.
- Official NGINX directive index coverage for completion and hover documentation.
- Quick Fix support for adding a missing semicolon.
- Completion for directives, variables, MIME types, and common argument values.
- Hover documentation for known directives and built-in variables.
- Formatting through the IDE formatter and the Nginx Lens context menu.
- Configurable `nginx -t` validation.
- Context menu snippets for common Nginx blocks.
- English, Chinese, and IDE-language-following UI text.

## Settings

Open:

```text
Settings | Editor | Nginx Lens
```

Available sections:

- Inspections
  - Enable syntax inspections
  - Rule level
  - Ignored inspection rules
  - Default config context for full files or included snippets
- `nginx -t` validation
  - Nginx executable
  - Main config path
  - Config root
  - Validation timeout
- Formatting and completion
  - Indent size
  - Use tabs for formatting
  - Opening brace placement
  - Blank line compression
  - Comment formatting mode
  - Consecutive `location` / `server` / `upstream` block sorting
  - Complete common argument values
- Language
  - Plugin, diagnostics, and documentation language
  - Options: Auto, English, Chinese

`Auto` follows the IDE language where possible. Choosing `English` or `Chinese` applies that language to settings, context menu actions, diagnostics, and documentation.

The default config context can be left as `Auto`. In auto mode, `nginx.conf` is treated as a full config file, while common snippet paths such as `conf.d`, `sites-enabled`, `sites-available`, and `default.conf` are treated as HTTP-level includes.

## Context Menu

Right-click inside an Nginx configuration file:

```text
Nginx Lens
  Format Nginx File
  Validate with nginx -t
  Insert server block
  Insert location block
  Insert upstream block
  Insert proxy headers
```

The plugin does not bind a custom formatting shortcut by default. Use the IDE built-in action:

```text
Code | Reformat Code
```

The default shortcut on Windows and Linux is usually:

```text
Ctrl+Alt+L
```

## Sample Configs

Sample files are stored in:

```text
sample-conf/
```

Valid examples:

- `normal-basic-site.conf`
- `normal-cors-preflight.conf`
- `normal-custom-logs.conf`
- `normal-map-rewrite.conf`
- `normal-rate-limit.conf`
- `normal-reverse-proxy.conf`
- `normal-ssl-cache.conf`
- `normal-static-spa.conf`
- `normal-stream-tcp.conf`

Invalid examples:

- `invalid-argument-count.conf`
- `invalid-advanced-inspections.conf`
- `invalid-block-shape.conf`
- `invalid-context-and-args.conf`
- `invalid-context-misuse.conf`
- `invalid-duplicate-listen-server-name.conf`
- `invalid-include-upstream.conf`
- `invalid-missing-semicolon.conf`
- `invalid-proxy-upstream-reference.conf`
- `invalid-regex-and-quotes.conf`
- `invalid-security-warnings.conf`
- `invalid-unknown-directive.conf`
- `invalid-unmatched-braces.conf`

The invalid examples are intentionally broken and include Chinese comments explaining what is wrong. They are useful for testing inspections, diagnostics, formatting, and language switching.

## Build

Build with the Gradle wrapper:

```powershell
.\gradlew.bat buildPlugin
```

The ZIP package is generated under:

```text
build/distributions/
```

## Install Locally

1. Run `.\gradlew.bat buildPlugin`.
2. Open a JetBrains IDE.
3. Go to `Settings | Plugins`.
4. Click the gear icon.
5. Choose `Install Plugin from Disk...`.
6. Select the ZIP from `build/distributions/`.
7. Restart the IDE.

## Run and Debug

Run the IDE sandbox:

```powershell
.\gradlew.bat runIde
```

Debug from IntelliJ IDEA:

1. Open this project.
2. Wait for Gradle import to finish.
3. Open the Gradle tool window.
4. Run or debug `Tasks | intellij platform | runIde`.

Remote debugging:

```powershell
.\gradlew.bat runIde --debug-jvm
```

Attach to:

```text
localhost:5005
```
