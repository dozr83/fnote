# fnote

[English](README.md) | [中文](README.zh-CN.md)

fnote 是一个基于 Spring Boot 的轻量级个人笔记与知识库 Web 应用，支持 Markdown/富文本文章、目录树、文件管理、站点统计以及简单的用户与权限管理。

项目使用 **Apache License 2.0** 开源。

## 功能

- **文章管理**：新建、编辑、删除、草稿、源码查看、文章分享
- **两种编辑方式**：Markdown 编辑器、TinyMCE 富文本编辑器
- **目录树**：按目录组织文章，支持文章目录浏览
- **文件管理**：文件/图片上传、下载、新建目录、重命名、移动、删除
- **站点统计**：文章数量/体积/年份/长度、文件数量/体积等图表统计
- **用户与权限**：登录、用户管理、个人设置、IP 黑名单
- **邮件能力**：可配置 SMTP，用于动态密码和备份邮件（可选）
- **站点维护**：初始化部署、配置管理、整站备份与下载

## 技术栈

- Java 17
- Spring Boot 4.0.5
- FreeMarker
- Maven
- Bootstrap 4、jQuery、Vue 3、Axios
- ECharts（统计图表，Apache-2.0）
- TinyMCE 6（富文本编辑器，MIT）

## 环境要求

- JDK 17+
- Maven 3.8+

## 构建

```bash
mvn clean package -DskipTests
```

构建产物位于 `target/`，默认文件名类似：

```text
fnote-web-0.0.5f-SNAPSHOT.jar
```

## 运行

fnote 使用外部配置文件，默认读取：

```text
${flyRoot}/myBulldozer/.bulldozer/config/fly-common.properties
${flyRoot}/myBulldozer/.bulldozer/config/properties.<profile>/fly.properties
```

默认 profile 为 `dev_online_data`。请根据实际环境准备配置目录，不要把邮箱密码、API Key 等敏感信息提交到仓库。

```bash
java -DflyRoot=/path/to/data \
  -jar target/fnote-web-0.0.5f-SNAPSHOT.jar
```

将 `/path/to/data` 替换为实际数据根目录。默认访问地址为：

```text
http://localhost:8080
```

首次部署可访问 `/deploy/toInit` 完成站点初始化。

> fnote 也可以作为 BackTool 的内嵌 Web 模块运行；独立运行时需要自行准备上述外部配置。

## 项目结构

```text
src/main/java/fnote2/           Java 源码
src/main/resources/templates/   FreeMarker 页面模板
src/main/resources/static/      前端静态资源
src/main/resources/spring/      Spring XML 配置
```

## 测试

```bash
mvn test
```

部分测试依赖本地配置或测试数据，运行前请先检查 `src/test/resources/`。

## 许可证

本项目使用 [Apache License 2.0](LICENSE)。

项目中使用的第三方组件保留其原始许可证，具体以各组件源码或依赖声明为准。
