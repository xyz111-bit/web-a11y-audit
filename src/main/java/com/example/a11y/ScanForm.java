package com.example.a11y;

import jakarta.validation.constraints.NotBlank;

public class ScanForm {
    @NotBlank(message = "请输入本地测试页地址。")
    private String url;

    public ScanForm() {
    }

    public ScanForm(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
