package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.Candidatura;
import com.gencand.gencand_api.entity.StatusCandidatura;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.LembreteEntrevistaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class AlertaAgendadoService {
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final List<StatusCandidatura> STATUS_EM_ANDAMENTO = List.of(
        StatusCandidatura.CANDIDATADA, StatusCandidatura.ATIVIDADE_PENDENTE,
        StatusCandidatura.ATIVIDADE_REALIZADA, StatusCandidatura.ENTREVISTADA,
        StatusCandidatura.AGUARDANDO_RESULTADO
    );
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final UsuarioRepository usuarios;
    private final CandidaturaRepository candidaturas;
    private final LembreteEntrevistaRepository lembretes;
    private final EmailService emailService;
    private final boolean emailHabilitado;

    public AlertaAgendadoService(UsuarioRepository usuarios, CandidaturaRepository candidaturas,
        LembreteEntrevistaRepository lembretes, EmailService emailService,
        @Value("${app.email.enabled:false}") boolean emailHabilitado) {
        this.usuarios = usuarios;
        this.candidaturas = candidaturas;
        this.lembretes = lembretes;
        this.emailService = emailService;
        this.emailHabilitado = emailHabilitado;
    }

    @Scheduled(cron = "0 0 9 * * *", zone = "America/Sao_Paulo")
    @Transactional
    public void enviarResumoDiario() {
        if (!emailHabilitado) return;
        LocalDate hoje = LocalDate.now(FUSO);
        for (var usuario : usuarios.findAll()) {
            if (!usuario.isEmailConfirmado() || !deveEnviarHoje(usuario.getFreqEmail(), usuario.getDiaSemanaResumo(), hoje)) {
                continue;
            }
            Instant limite = Instant.now().minusSeconds(usuario.getDiasParaParada() * 86400L);
            List<Candidatura> paradas = candidaturas.buscarParadas(usuario.getId(), limite, STATUS_EM_ANDAMENTO);
            List<Candidatura> semStatus = candidaturas.buscarSemStatus(usuario.getId());
            if (paradas.isEmpty() && semStatus.isEmpty()) continue;
            emailService.enviar(usuario.getEmail(), "Resumo de candidaturas - " + hoje.format(DATA),
                montarResumo(paradas, semStatus, usuario.getDiasParaParada()));
        }
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void enviarLembretesDeEntrevista() {
        if (!emailHabilitado) return;
        for (var lembrete : lembretes.buscarPendentesDeEnvio()) {
            var usuario = lembrete.getEntrevista().getCandidatura().getUsuario();
            if (!usuario.isEmailConfirmado() || "DESATIVADA".equals(usuario.getFreqEmail())) continue;
            var entrevista = lembrete.getEntrevista();
            String assunto = "Lembrete de entrevista: " + entrevista.getCandidatura().getEmpresa();
            String mensagem = "Você tem uma entrevista agendada.\n\nEmpresa: " +
                entrevista.getCandidatura().getEmpresa() + "\nVaga: " +
                entrevista.getCandidatura().getTitulo() + "\nData e hora: " +
                entrevista.getDataHora().atZone(FUSO).format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")) +
                "\nTipo: " + entrevista.getTipo() +
                (entrevista.getLinkChamada() == null ? "" : "\nLink: " + entrevista.getLinkChamada());
            emailService.enviar(usuario.getEmail(), assunto, mensagem);
            lembrete.setEnviado(true);
        }
    }

    private boolean deveEnviarHoje(String frequencia, String diaSemana, LocalDate hoje) {
        if ("DESATIVADA".equals(frequencia)) return false;
        if ("DIARIA".equals(frequencia)) return true;
        return diaSemana.equals(diaPortugues(hoje.getDayOfWeek()));
    }

    private String diaPortugues(DayOfWeek dia) {
        return switch (dia) {
            case MONDAY -> "SEGUNDA";
            case TUESDAY -> "TERCA";
            case WEDNESDAY -> "QUARTA";
            case THURSDAY -> "QUINTA";
            case FRIDAY -> "SEXTA";
            case SATURDAY -> "SABADO";
            case SUNDAY -> "DOMINGO";
        };
    }

    private String montarResumo(List<Candidatura> paradas, List<Candidatura> semStatus, int dias) {
        StringBuilder texto = new StringBuilder("Este é o seu resumo de acompanhamento.\n");
        if (!paradas.isEmpty()) {
            texto.append("\nCANDIDATURAS SEM ATUALIZAÇÃO HÁ PELO MENOS ")
                .append(dias).append(" DIAS:\n");
            paradas.forEach(c -> texto.append("- ").append(c.getEmpresa()).append(" — ")
                .append(c.getTitulo()).append(" (").append(c.getStatus()).append("), última atualização: ")
                .append(c.getDataAtualizacao().atZone(FUSO).format(DATA)).append("\n"));
        }
        if (!semStatus.isEmpty()) {
            texto.append("\nCANDIDATURAS SEM STATUS:\n");
            semStatus.forEach(c -> texto.append("- ").append(c.getEmpresa()).append(" — ")
                .append(c.getTitulo()).append(", candidatura em ")
                .append(c.getDataCandidatura().format(DATA)).append("\n"));
        }
        return texto.toString();
    }
}
