package com.example.a11y;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {
    private final LocalPageScanner localPageScanner;

    public HomeController(LocalPageScanner localPageScanner) {
        this.localPageScanner = localPageScanner;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "网页无障碍检测");
        model.addAttribute("scanForm", new ScanForm(localPageScanner.fixtureUrl()));
        return "index";
    }

    @PostMapping("/scan")
    public String submitScan(@Valid @ModelAttribute("scanForm") ScanForm scanForm,
                             BindingResult bindingResult,
                             Model model) {
        String url = scanForm.getUrl() == null ? "" : scanForm.getUrl().trim();
        scanForm.setUrl(url);
        if (!bindingResult.hasErrors() && !localPageScanner.isAllowedFixture(url)) {
            bindingResult.rejectValue("url", "url.fixture",
                    "当前版本只允许扫描页面中预填的本地测试页地址。");
        }

        model.addAttribute("pageTitle", "网页无障碍检测");
        if (bindingResult.hasErrors()) {
            model.addAttribute("formError", bindingResult.getFieldError("url").getDefaultMessage());
        } else {
            try {
                ScanResult result = localPageScanner.openFixture(url);
                model.addAttribute("formNotice", "Playwright 已在受控浏览器中打开本地页面："
                        + result.pageTitle() + "”（HTTP " + result.httpStatus()
                        + "）。当前仅验证页面加载，尚未执行无障碍检测。");
            } catch (RuntimeException exception) {
                model.addAttribute("formError",
                        "无法启动本地浏览器。请先安装项目对应的 Playwright Chromium 浏览器，再重试。");
            }
        }
        return "index";
    }
}
