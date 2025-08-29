package com.example.sqlapp.service;

import com.example.sqlapp.model.GenerateRequest;
import com.example.sqlapp.model.WebhookResponse;
import com.example.sqlapp.util.SqlQueryProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WebhookService {
    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.participant.name}")
    private String name;

    @Value("${app.participant.regNo}")
    private String regNo;

    @Value("${app.participant.email}")
    private String email;

    @Value("${app.endpoints.generate}")
    private String generateEndpoint;

    @Value("${app.auth.preferBearer:false}")
    private boolean preferBearer;

    public void executeFlow() {
        var request = new GenerateRequest(name, regNo, email);
        log.info("Generating webhook for regNo={} via {}", regNo, generateEndpoint);

        ResponseEntity<WebhookResponse> resp = restTemplate.postForEntity(
                generateEndpoint,
                request,
                WebhookResponse.class
        );

        WebhookResponse body = resp.getBody();
        if (body == null || body.getWebhook() == null || body.getAccessToken() == null) {
            throw new IllegalStateException("Invalid response from generateWebhook: " + resp);
        }

        String webhookUrl = body.getWebhook();
        String token = body.getAccessToken();

        log.info("Webhook received: {}", webhookUrl);
        log.info("Access token length: {}", token.length());

        // 2) Get final SQL (Part 3)
        String finalSql = SqlQueryProvider.finalQueryPart3();
        Map<String, String> payload = Map.of("finalQuery", finalSql);

        // 3) Submit with Authorization header (spec shows raw token).
        trySubmit(webhookUrl, token, payload);
    }

    private void trySubmit(String webhookUrl, String token, Map<String, String> payload) {
        boolean tryBearerFirst = preferBearer;

        if (tryBearerFirst) {
            if (attempt(webhookUrl, payload, bearer(token))) return;
            if (attempt(webhookUrl, payload, raw(token))) return;
        } else {
            if (attempt(webhookUrl, payload, raw(token))) return;
            if (attempt(webhookUrl, payload, bearer(token))) return;
        }
        throw new IllegalStateException("Submission failed with both Authorization modes.");
    }

    private boolean attempt(String url, Map<String, String> payload, HttpHeaders headers) {
        try {
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> result = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            log.info("Submission OK (mode={}): {}", headers.getFirst("X-Auth-Mode"), result.getBody());
            return true;
        } catch (HttpClientErrorException e) {
            log.warn("Submission failed (mode={}): {} {}", headers.getFirst("X-Auth-Mode"), e.getStatusCode(), e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            log.warn("Submission error (mode={}): {}", headers.getFirst("X-Auth-Mode"), e.toString());
            return false;
        }
    }

    private HttpHeaders raw(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.add(HttpHeaders.AUTHORIZATION, token);
        h.add("X-Auth-Mode", "RAW");
        return h;
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.setBearerAuth(token);
        h.add("X-Auth-Mode", "BEARER");
        return h;
    }
}
