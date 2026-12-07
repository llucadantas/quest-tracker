package com.ads.quest_tracker.model;

import com.ads.quest_tracker.structures.linkedlist.ListaEncadeada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Tarefa {
    private final Long id;
    private String titulo;
    private String descricao;
    private Prioridade prioridade;
    private StatusTarefa status;
    private final ListaEncadeada<Subtarefa> subtarefas;

    public Tarefa(Long id, String titulo, Prioridade prioridade) {
        this(id, titulo, "", prioridade, StatusTarefa.PENDING);
    }

    public Tarefa(Long id, String titulo, String descricao, Prioridade prioridade) {
        this(id, titulo, descricao, prioridade, StatusTarefa.PENDING);
    }

    public Tarefa(
            Long id,
            String titulo,
            String descricao,
            Prioridade prioridade,
            StatusTarefa status
    ) {
        this.id = validarId(id);
        this.titulo = validarTitulo(titulo);
        this.descricao = descricao != null ? descricao : "";
        this.prioridade = Objects.requireNonNull(prioridade, "A prioridade da tarefa não pode ser nula.");
        this.status = Objects.requireNonNull(status, "O status da tarefa não pode ser nulo.");
        this.subtarefas = new ListaEncadeada<>();
    }

    private static Long validarId(Long id) {
        Objects.requireNonNull(id, "O identificador da tarefa não pode ser nulo.");
        if (id <= 0) {
            throw new IllegalArgumentException("O identificador da tarefa deve ser positivo.");
        }
        return id;
    }

    private static String validarTitulo(String titulo) {
        Objects.requireNonNull(titulo, "O título da tarefa não pode ser nulo.");
        if (titulo.isBlank()) {
            throw new IllegalArgumentException("O título da tarefa não pode estar em branco.");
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

    public Prioridade obterPrioridade() {
        return prioridade;
    }

    public void definirPrioridade(Prioridade prioridade) {
        this.prioridade = Objects.requireNonNull(prioridade, "A prioridade da tarefa não pode ser nula.");
    }

    public StatusTarefa obterStatus() {
        return status;
    }

    public void definirStatus(StatusTarefa status) {
        this.status = Objects.requireNonNull(status, "O status da tarefa não pode ser nulo.");
    }

    public ListaEncadeada<Subtarefa> obterSubtarefas() {
        return subtarefas;
    }

    public List<Subtarefa> obterResumoSubtarefas() {
        List<Subtarefa> resumo = new ArrayList<>(subtarefas.tamanho());
        for (Subtarefa subtarefa : subtarefas) {
            resumo.add(subtarefa);
        }
        return Collections.unmodifiableList(resumo);
    }

    public boolean estaPendente() {
        return this.status == StatusTarefa.PENDING;
    }

    public boolean possuiSubtarefasPendentes() {
        for (Subtarefa subtarefa : subtarefas) {
            if (!subtarefa.estaConcluida()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tarefa tarefa)) {
            return false;
        }
        return Objects.equals(id, tarefa.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Tarefa{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", prioridade=" + prioridade +
                ", status=" + status +
                ", quantidadeSubtarefas=" + subtarefas.tamanho() +
                '}';
    }
}
