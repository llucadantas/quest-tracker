package com.ads.quest_tracker.model;

import java.util.Objects;

public class Subtarefa {
    private final Long id;
    private String titulo;
    private String descricao;
    private boolean concluida;

    public Subtarefa(Long id, String titulo) {
        this(id, titulo, "");
    }

    public Subtarefa(
            Long id,
            String titulo,
            String descricao
    ) {
        this.id = validarId(id);
        this.titulo = validarTitulo(titulo);
        this.descricao = descricao != null ? descricao : "";
        this.concluida = false;
    }

    private static Long validarId(Long id) {
        Objects.requireNonNull(id, "O identificador da subtarefa não pode ser nulo.");
        if (id <= 0) {
            throw new IllegalArgumentException("O identificador da subtarefa deve ser positivo.");
        }
        return id;
    }

    private static String validarTitulo(String titulo) {
        Objects.requireNonNull(titulo, "O título da subtarefa não pode ser nulo.");
        if (titulo.isBlank()) {
            throw new IllegalArgumentException("O título da subtarefa não pode estar em branco.");
        }
        return titulo.trim();
    }

    public Long obterId() {
        return id;
    }

    public String obterTitulo() {
        return titulo;
    }

    public void definirTitulo(String titulo) {
        this.titulo = validarTitulo(titulo);
    }

    public String obterDescricao() {
        return descricao;
    }

    public void definirDescricao(String descricao) {
        this.descricao = descricao != null ? descricao : "";
    }

    public boolean estaConcluida() {
        return concluida;
    }

    public void definirConcluida(boolean concluida) {
        this.concluida = concluida;
    }

    public void marcarComoConcluida() {
        this.concluida = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Subtarefa subtarefa)) {
            return false;
        }
        return Objects.equals(id, subtarefa.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Subtarefa{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", concluida=" + concluida +
                '}';
    }
}
