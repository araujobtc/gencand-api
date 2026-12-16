package com.gencand.gencand_api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service("emailProvider")
@ConditionalOnProperty(name = "app.email.enabled", havingValue = "false", matchIfMissing = true)
public class EmailDesabilitadoService implements EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailDesabilitadoService.class);

    @Override
    public void enviar(String destinatario, String assunto, String mensagem) {
        log.warn("Envio de e-mail ignorado porque app.email.enabled não está habilitado.");
    }
}
