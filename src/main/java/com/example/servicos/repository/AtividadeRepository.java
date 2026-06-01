package com.example.servicos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.servicos.model.Atividade;
import com.example.servicos.model.Usuario;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByUsuarioOrderByDataAscHoraAsc(Usuario usuario);

    Optional<Atividade> findByIdAndUsuario(Long id, Usuario usuario);

    List<Atividade> findByUsuarioAndDataBetweenOrderByDataAscHoraAsc(Usuario usuario, LocalDate inicio, LocalDate fim);
}
