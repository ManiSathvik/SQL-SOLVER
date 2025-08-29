package com.example.bfh;

public class WebhookGenerateRequest {
    public String name;
    public String regNo;
    public String email;

    public WebhookGenerateRequest(String name, String regNo, String email) {
        this.name = name;
        this.regNo = regNo;
        this.email = email;
    }
}

class WebhookGenerateResponse {
    public String webhookUrl;
    public String accessToken;
}

class SubmitPayload {
    public String finalQuery;
    public SubmitPayload(String finalQuery) {
        this.finalQuery = finalQuery;
    }
}
