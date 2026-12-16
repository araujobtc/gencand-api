package com.gencand.gencand_api.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class EmailEventPublisherService implements EmailService {
    private final ApplicationEventPublisher events;

    public EmailEventPublisherService(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void enviar(String destinatario, String assunto, String mensagem) {
        events.publishEvent(new EmailSolicitadoEvent(destinatario, assunto, mensagem));
    }
}
