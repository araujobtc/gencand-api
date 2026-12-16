package com.gencand.gencand_api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EmailEnvioListener {
    private static final Logger log = LoggerFactory.getLogger(EmailEnvioListener.class);
    private final EmailService provedor;

    public EmailEnvioListener(@Qualifier("emailProvider") EmailService provedor) {
        this.provedor = provedor;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void enviar(EmailSolicitadoEvent evento) {
        try {
            provedor.enviar(evento.destinatario(), evento.assunto(), evento.mensagem());
        } catch (RuntimeException exception) {
            log.error("Falha ao enviar e-mail transacional pelo provedor configurado.", exception);
        }
    }
}
