package com.gencand.gencand_api.service;

public interface EmailService {
    void enviar(String destinatario, String assunto, String mensagem);
}
