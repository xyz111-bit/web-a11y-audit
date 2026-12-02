# Web 无障碍检测与修复建议系统

基于 Java 17、Spring Boot、Thymeleaf 的毕业设计项目脚手架。

## 当前版本

- Spring Boot Web 应用入口和首页路由
- 简洁响应式首页：扫描入口、WCAG 2.2 AA 标识、检测流程说明
- Thymeleaf 页面模板与独立 CSS
- 扫描表单已提交至后端并校验必填项、HTTP/HTTPS 协议和网址语法；当前不会访问目标网页，检测引擎尚未接入

## 启动

需要 Java 17 和 Maven 3.8+。

```bash
mvn spring-boot:run
```

打开 http://localhost:8080 。

## 目录结构

```text
src/main/java/com/example/a11y/       Java 后端
src/main/resources/templates/          Thymeleaf 页面
src/main/resources/static/css/         页面样式
```
