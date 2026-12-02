package com.example.a11y;

import jakarta.validation.constraints.NotBlank;

public class ScanForm {
    @NotBlank(message = "请输入要检查的网页地址。")
    private String url;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
