# fnote

[English](README.md) | [中文](README.zh-CN.md)

fnote is a lightweight personal notes and knowledge-base web application built with Spring Boot. It provides Markdown/rich-text articles, a directory tree, file management, site statistics, and basic user/permission management.

This project is open source under the **Apache License 2.0**.

## Features

- **Article management**: create, edit, delete, drafts, source view, and article sharing
- **Two editing modes**: Markdown editor and TinyMCE rich-text editor
- **Directory tree**: organize and browse articles by folder
- **File management**: upload/download files and images, create folders, rename, move, and delete
- **Site statistics**: charts for article count/size/year/length and file count/size
- **Users and permissions**: login, user management, personal settings, IP blacklist
- **Email support**: optional SMTP configuration for dynamic passwords and backup emails
- **Site maintenance**: initialization, configuration management, full-site backup and download

## Tech stack

- Java 17
- Spring Boot 4.0.5
- FreeMarker
- Maven
- Bootstrap 4, jQuery, Vue 3, Axios
- ECharts (statistics charts, Apache-2.0)
- TinyMCE 6 (rich-text editor, MIT)

## Requirements

- JDK 17+
- Maven 3.8+

## Build

```bash
mvn clean package -DskipTests
```

The build output is placed in `target/`:

```text
fnote-web-0.0.5f-SNAPSHOT.jar
```

## Run

fnote loads external configuration from:

```text
${flyRoot}/myBulldozer/.bulldozer/config/fly-common.properties
${flyRoot}/myBulldozer/.bulldozer/config/properties.<profile>/fly.properties
```

The default profile is `dev_online_data`. Prepare the configuration directory for your environment. Never commit email passwords, API keys, or other secrets.

```bash
java -DflyRoot=/path/to/data \
  -jar target/fnote-web-0.0.5f-SNAPSHOT.jar
```

Replace `/path/to/data` with your actual data root. The default URL is:

```text
http://localhost:8080
```

For a new deployment, open `/deploy/toInit` to initialize the site.

> fnote can also run as an embedded web module inside BackTool. Standalone deployments must provide the external configuration described above.

## Project layout

```text
src/main/java/fnote2/          Java source code
src/main/resources/templates/  FreeMarker templates
src/main/resources/static/     Front-end static assets
src/main/resources/spring/     Spring XML configuration
```

## Tests

```bash
mvn test
```

Some tests depend on local configuration or fixtures. Check `src/test/resources/` before running them.

## License

Licensed under the [Apache License 2.0](LICENSE).

Third-party components retain their original licenses. Refer to each component's source or dependency metadata for details.
