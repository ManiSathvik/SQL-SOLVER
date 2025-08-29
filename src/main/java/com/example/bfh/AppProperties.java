package com.example.bfh;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Candidate candidate = new Candidate();
    private Submit submit = new Submit();
    private String finalSql = "";

    public Candidate getCandidate() { return candidate; }
    public Submit getSubmit() { return submit; }
    public String getFinalSql() { return finalSql; }
    public void setFinalSql(String finalSql) { this.finalSql = finalSql; }

    public static class Candidate {
        private String name;
        private String regNo;
        private String email;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getRegNo() { return regNo; }
        public void setRegNo(String regNo) { this.regNo = regNo; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class Submit {
        private String staticWebhook = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
        public String getStaticWebhook() { return staticWebhook; }
        public void setStaticWebhook(String staticWebhook) { this.staticWebhook = staticWebhook; }
    }
}
