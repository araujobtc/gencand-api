package com.gencand.gencand_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.email.enabled", havingValue = "true")
public class BrevoEmailService implements EmailService {
    private final JavaMailSender remetente;
    private final String emailOrigem;

    public BrevoEmailService(JavaMailSender remetente,
        @Value("${app.email.from}") String emailOrigem) {
        this.remetente = remetente;
        this.emailOrigem = emailOrigem;
    }

    @Override
    public void enviar(String destinatario, String assunto, String mensagem) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(emailOrigem);
        email.setTo(destinatario);
        email.setSubject(assunto);
        email.setText(mensagem);
        remetente.send(email);
    }
}
