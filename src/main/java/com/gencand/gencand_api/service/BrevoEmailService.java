package com.gencand.gencand_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service("emailProvider")
@ConditionalOnProperty(name = "app.email.enabled", havingValue = "true")
public class BrevoEmailService implements EmailService {
    private final RestClient client;
    private final String apiUrl;
    private final String apiKey;
    private final String remetente;
    private final String nomeRemetente;
    private final EmailTemplateService templates;

    public BrevoEmailService(
        @Value("${app.brevo.url}") String apiUrl,
        @Value("${app.brevo.api-key:}") String apiKey,
        @Value("${app.email.from:}") String remetente,
        @Value("${app.brevo.sender-name:GenCand}") String nomeRemetente,
        @Value("${app.brevo.timeout-connect:5s}") Duration connectTimeout,
        @Value("${app.brevo.timeout-read:10s}") Duration readTimeout,
        EmailTemplateService templates
    ) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(connectTimeout).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);
        this.client = RestClient.builder().requestFactory(requestFactory).build();
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.remetente = remetente;
        this.nomeRemetente = nomeRemetente;
        this.templates = templates;
    }

    @Override
    public void enviar(String destinatario, String assunto, String mensagem) {
        if (apiKey.isBlank() || remetente.isBlank()) {
            throw new IllegalStateException("Configure BREVO_API_KEY e BREVO_REMETENTE_EMAIL para enviar e-mails.");
        }
        Map<String, Object> payload = Map.of(
            "sender", Map.of("name", nomeRemetente, "email", remetente),
            "to", List.of(Map.of("email", destinatario)),
            "subject", assunto,
            "textContent", mensagem,
            "htmlContent", templates.renderizar(assunto, mensagem)
        );
        client.post().uri(apiUrl).header("api-key", apiKey)
            .contentType(MediaType.APPLICATION_JSON).body(payload)
            .retrieve().toBodilessEntity();
    }
}
