package com.example.servicos.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.servicos.model.Atividade;
import com.example.servicos.model.Usuario;

class RelatorioPdfServiceTest {

    private final RelatorioPdfService relatorioPdfService = new RelatorioPdfService();

    @Test
    void deveGerarPdfComAtividade() throws Exception {
        Usuario usuario = new Usuario("Teste PDF", "teste@example.com", "senha");
        Atividade atividade = new Atividade("Cliente PDF", "Rua Teste", new BigDecimal("120.50"),
                "Servico teste", LocalDate.now(), LocalTime.of(10, 30), usuario);

        byte[] pdf = relatorioPdfService.gerarCronograma(usuario, PeriodoFiltro.HOJE, List.of(atividade));

        assertTrue(pdf.length > 0);
        assertTrue(new String(pdf, 0, 4).equals("%PDF"));
    }
}
