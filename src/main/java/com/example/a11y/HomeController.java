package com.example.a11y;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "网页无障碍检测");
        model.addAttribute("scanForm", new ScanForm());
        return "index";
    }

    @PostMapping("/scan")
    public String submitScan(@Valid @ModelAttribute("scanForm") ScanForm scanForm,
                             BindingResult bindingResult,
                             Model model) {
        String url = scanForm.getUrl() == null ? "" : scanForm.getUrl().trim();
        scanForm.setUrl(url);
        if (!bindingResult.hasErrors()) {
            validateWebAddress(url, bindingResult);
        }

        model.addAttribute("pageTitle", "网页无障碍检测");
        if (bindingResult.hasErrors()) {
            model.addAttribute("formError", bindingResult.getFieldError("url").getDefaultMessage());
        } else {
            model.addAttribute("formNotice", "地址格式有效。当前版本尚未接入扫描引擎，因此没有访问或扫描该网页。");
        }
        return "index";
    }

    private void validateWebAddress(String value, BindingResult bindingResult) {
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if (!(scheme.equals("http") || scheme.equals("https"))) {
                bindingResult.rejectValue("url", "url.scheme", "地址必须以 http:// 或 https:// 开头。");
            } else if (uri.getHost() == null || uri.getHost().isBlank() || uri.getUserInfo() != null) {
                bindingResult.rejectValue("url", "url.host", "请输入有效的网址，不要在地址中包含用户名或密码。");
            }
        } catch (URISyntaxException exception) {
            bindingResult.rejectValue("url", "url.syntax", "网址格式不正确，请检查后重试。");
        }
    }
}
