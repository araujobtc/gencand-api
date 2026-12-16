package com.gencand.gencand_api.service;

/**
 * Evento transitório: o token pode existir na memória durante o envio,
 * mas nunca é persistido em texto puro nem incluído em logs.
 */
public record EmailSolicitadoEvent(String destinatario, String assunto, String mensagem) {
}
