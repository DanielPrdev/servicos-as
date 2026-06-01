package com.example.servicos.service;

import java.time.DayOfWeek;
import java.time.LocalDate;

public enum PeriodoFiltro {
    TODOS("todos"),
    HOJE("hoje"),
    SEMANA("semana"),
    MES("mes");

    private final String valor;

    PeriodoFiltro(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static PeriodoFiltro from(String valor) {
        for (PeriodoFiltro filtro : values()) {
            if (filtro.valor.equalsIgnoreCase(valor)) {
                return filtro;
            }
        }
        return TODOS;
    }

    public LocalDate inicio(LocalDate hoje) {
        return switch (this) {
            case HOJE -> hoje;
            case SEMANA -> hoje.with(DayOfWeek.MONDAY);
            case MES -> hoje.withDayOfMonth(1);
            case TODOS -> LocalDate.MIN;
        };
    }

    public LocalDate fim(LocalDate hoje) {
        return switch (this) {
            case HOJE -> hoje;
            case SEMANA -> hoje.with(DayOfWeek.SUNDAY);
            case MES -> hoje.withDayOfMonth(hoje.lengthOfMonth());
            case TODOS -> LocalDate.MAX;
        };
    }
}
