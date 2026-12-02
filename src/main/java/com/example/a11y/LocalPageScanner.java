package com.example.a11y;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.ServiceWorkerPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Duration;

@Service
public class LocalPageScanner {
    private static final String FIXTURE_PATH = "/test-pages/sample.html";
    private final int serverPort;

    public LocalPageScanner(@Value("${server.port:8080}") int serverPort) {
        this.serverPort = serverPort;
    }

    public String fixtureUrl() {
        return "http://127.0.0.1:" + serverPort + FIXTURE_PATH;
    }

    public boolean isAllowedFixture(String value) {
        try {
            URI uri = URI.create(value);
            return "http".equalsIgnoreCase(uri.getScheme())
                    && "127.0.0.1".equals(uri.getHost())
                    && uri.getPort() == serverPort
                    && FIXTURE_PATH.equals(uri.getPath())
                    && uri.getRawQuery() == null
                    && uri.getRawFragment() == null
                    && uri.getRawUserInfo() == null;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public ScanResult openFixture(String value) {
        if (!isAllowedFixture(value)) {
            throw new IllegalArgumentException("当前版本只允许打开系统自带的本地测试页面。");
        }

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(true));
            try (BrowserContext context = browser.newContext(
                    new Browser.NewContextOptions().setServiceWorkers(ServiceWorkerPolicy.BLOCK))) {
                context.route("**/*", route -> {
                    if (isAllowedFixture(route.request().url())) {
                        route.resume();
                    } else {
                        route.abort();
                    }
                });
                Page page = context.newPage();
                page.setDefaultNavigationTimeout(Duration.ofSeconds(10).toMillis());
                var response = page.navigate(value, new Page.NavigateOptions()
                        .setWaitUntil(com.microsoft.playwright.options.WaitUntilState.DOMCONTENTLOADED));
                int status = response == null ? 0 : response.status();
                return new ScanResult(value, page.title(), status);
            } finally {
                browser.close();
            }
        }
    }
}
