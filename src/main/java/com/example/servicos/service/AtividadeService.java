package com.example.servicos.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.servicos.model.Atividade;
import com.example.servicos.model.Usuario;
import com.example.servicos.repository.AtividadeRepository;

@Service
public class AtividadeService {

    private final AtividadeRepository atividadeRepository;

    public AtividadeService(AtividadeRepository atividadeRepository) {
        this.atividadeRepository = atividadeRepository;
    }

    @Transactional
    public Atividade salvar(String cliente, String endereco, BigDecimal valor, String descricao, LocalDate data,
            LocalTime hora, Usuario usuario) {
        Atividade atividade = new Atividade(cliente.trim(), endereco.trim(), valor, descricao, data, hora, usuario);
        return atividadeRepository.save(atividade);
    }

    @Transactional
    public boolean excluir(Long id, Usuario usuario) {
        return atividadeRepository.findByIdAndUsuario(id, usuario)
                .map(atividade -> {
                    atividadeRepository.delete(atividade);
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<Atividade> listar(Usuario usuario, PeriodoFiltro periodo) {
        List<Atividade> atividades;
        if (periodo == PeriodoFiltro.TODOS) {
            atividades = atividadeRepository.findByUsuarioOrderByDataAscHoraAsc(usuario);
        } else {
            LocalDate hoje = LocalDate.now();
            atividades = atividadeRepository.findByUsuarioAndDataBetweenOrderByDataAscHoraAsc(usuario,
                    periodo.inicio(hoje), periodo.fim(hoje));
        }

        return atividades.stream()
                .sorted(Comparator.comparing(Atividade::getData).thenComparing(Atividade::getHora))
                .toList();
    }
}
