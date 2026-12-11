package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.CandidaturaContato;
import com.gencand.gencand_api.entity.Contato;
import java.util.UUID;

public record ContatoResponse(
    UUID id, String nome, String cargo, String email, String telefone, String linkedin, String observacao
) {
    public static ContatoResponse de(CandidaturaContato vinculo) {
        Contato contato = vinculo.getContato();
        return new ContatoResponse(contato.getId(), contato.getNome(), contato.getCargo(),
            contato.getEmail(), contato.getTelefone(), contato.getLinkedin(), vinculo.getObservacao());
    }
}
