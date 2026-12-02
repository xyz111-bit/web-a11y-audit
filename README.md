# Web 无障碍检测与修复建议系统

基于 Java 17、Spring Boot、Thymeleaf 的毕业设计项目。

## 当前版本

- Spring Boot Web 应用入口和首页
- 扫描表单提交与必填校验
- Playwright for Java 在 headless Chromium 中打开系统自带的本地测试页
- 浏览器请求仅放行 `127.0.0.1` 上指定的测试页，其他请求会被拦截
- 当前只验证页面加载，不会运行 axe-core，也不扫描外部网站

## 启动

需要 Java 17 和 Maven 3.8+。

首次使用 Playwright 时，下载项目版本对应的 Chromium 浏览器：

```bash
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

然后启动应用：

```bash
mvn spring-boot:run
```

打开 http://localhost:8080 。首页会预填本地测试页地址。点击“打开测试页”后，后端会使用 Playwright 在无头浏览器中打开该页面。

## 目录结构

```text
src/main/java/com/example/a11y/       Java 后端
src/main/resources/templates/          Thymeleaf 页面
src/main/resources/static/css/         页面样式
src/main/resources/static/test-pages/  本地测试页面
```
