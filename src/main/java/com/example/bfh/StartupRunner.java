package com.example.bfh;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Configuration
public class StartupRunner {
    private static final Logger log = LoggerFactory.getLogger(StartupRunner.class);

    @Bean
    WebClient webClient() {
        return WebClient.builder().build();
    }

    @Bean
    CommandLineRunner run(AppProperties props, WebClient client) {
        return args -> {
            try {
                // 1) Generate webhook
                String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
                WebhookGenerateRequest req = new WebhookGenerateRequest(
                        props.getCandidate().getName(),
                        props.getCandidate().getRegNo(),
                        props.getCandidate().getEmail()
                );

                log.info("Generating webhook for regNo={} ...", props.getCandidate().getRegNo());
                WebhookGenerateResponse resp = client.post()
                        .uri(generateUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(req)
                        .retrieve()
                        .bodyToMono(WebhookGenerateResponse.class)
                        .doOnError(e -> log.error("Failed to generate webhook: {}", e.toString()))
                        .onErrorResume(e -> Mono.empty())
                        .block();

                if (resp == null || resp.accessToken == null) {
                    log.error("No response or accessToken from generateWebhook. Aborting submit.");
                    return;
                }

                String token = resp.accessToken;
                String dynamicWebhook = resp.webhookUrl;
                log.info("Received token (len={}), webhook={}", token.length(), dynamicWebhook);

                // 2) Resolve final SQL (from property or file)
                String finalSql = props.getFinalSql();
                if (finalSql == null || finalSql.isBlank()) {
                    Path sqlPath = Path.of("src", "main", "resources", "final-sql.sql");
                    if (Files.exists(sqlPath)) {
                        finalSql = Files.readString(sqlPath).trim();
                        log.info("Loaded final SQL from {}", sqlPath);
                    } else {
                        log.error("No final SQL provided. Set app.final-sql or create src/main/resources/final-sql.sql");
                        return;
                    }
                }

                // 3) Submit
                String submitUrl = (dynamicWebhook != null && !dynamicWebhook.isBlank())
                        ? dynamicWebhook
                        : props.getSubmit().getStaticWebhook();

                log.info("Submitting final query to {}", submitUrl);

                WebClient.RequestBodySpec spec = client.post()
                        .uri(submitUrl)
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON);

                SubmitPayload payload = new SubmitPayload(finalSql);

                Map<String, Object> result = spec
                        .bodyValue(payload)
                        .retrieve()
                        .bodyToMono(Map.class)
                        .doOnError(e -> log.error("Submit failed: {}", e.toString()))
                        .onErrorResume(e -> Mono.empty())
                        .block();

                log.info("Submission completed. Response: {}", result);
            } catch (Exception e) {
                log.error("Startup flow failed", e);
            }
        };
    }
}
