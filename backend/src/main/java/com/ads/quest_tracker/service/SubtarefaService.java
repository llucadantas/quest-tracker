package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.structures.linkedlist.ListaEncadeada;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

@Service
public class SubtarefaService {
    private volatile Runnable aoAlterar;

    public void definirAoAlterar(Runnable aoAlterar) {
        this.aoAlterar = aoAlterar;
    }

    private void notificarAlteracao() {
        Runnable ouvinte = this.aoAlterar;
        if (ouvinte != null) {
            ouvinte.run();
        }
    }

    public Subtarefa adicionarSubtarefa(Tarefa tarefa, Subtarefa subtarefa) {
        Objects.requireNonNull(tarefa, "A tarefa principal não pode ser nula.");
        Objects.requireNonNull(subtarefa, "A subtarefa não pode ser nula.");

        synchronized (tarefa) {
            ListaEncadeada<Subtarefa> subtarefas = tarefa.obterSubtarefas();
            if (buscarSubtarefaPorId(subtarefas, subtarefa.obterId()).isPresent()) {
                throw new IllegalArgumentException(
                        "Já existe uma subtarefa com o identificador " + subtarefa.obterId() + " nesta tarefa."
                );
            }

            subtarefas.adicionar(subtarefa);
            notificarAlteracao();
            return subtarefa;
        }
    }

    public Subtarefa adicionarSubtarefa(Tarefa tarefa, Long id, String titulo, String descricao) {
        Objects.requireNonNull(tarefa, "A tarefa principal não pode ser nula.");

        synchronized (tarefa) {
            Long idResolvido = id != null ? id : proximoIdSubtarefa(tarefa.obterSubtarefas());
            Subtarefa subtarefa = new Subtarefa(idResolvido, titulo, descricao);
            return adicionarSubtarefa(tarefa, subtarefa);
        }
    }

    private long proximoIdSubtarefa(ListaEncadeada<Subtarefa> subtarefas) {
        long maiorId = 0L;
        for (Subtarefa atual : subtarefas) {
            if (atual.obterId() > maiorId) {
                maiorId = atual.obterId();
            }
        }
        return maiorId + 1L;
    }

    public List<Subtarefa> listarSubtarefas(Tarefa tarefa) {
        Objects.requireNonNull(tarefa, "A tarefa principal não pode ser nula.");

        synchronized (tarefa) {
            return tarefa.obterResumoSubtarefas();
        }
    }

    public Subtarefa marcarSubtarefaComoConcluida(Tarefa tarefa, Long subtarefaId) {
        Objects.requireNonNull(tarefa, "A tarefa principal não pode ser nula.");
        Objects.requireNonNull(subtarefaId, "O identificador da subtarefa não pode ser nulo.");
        if (subtarefaId <= 0) {
            throw new IllegalArgumentException("O identificador da subtarefa deve ser positivo.");
        }

        synchronized (tarefa) {
            Subtarefa alvo = buscarSubtarefaPorId(tarefa.obterSubtarefas(), subtarefaId)
                    .orElseThrow(() -> new NoSuchElementException(
                            "Subtarefa com identificador " + subtarefaId + " não encontrada na tarefa " + tarefa.obterId() + "."
                    ));

            alvo.marcarComoConcluida();
            notificarAlteracao();
            return alvo;
        }
    }

    public boolean removerSubtarefa(Tarefa tarefa, Long subtarefaId) {
        Objects.requireNonNull(tarefa, "A tarefa principal não pode ser nula.");
        Objects.requireNonNull(subtarefaId, "O identificador da subtarefa não pode ser nulo.");
        if (subtarefaId <= 0) {
            throw new IllegalArgumentException("O identificador da subtarefa deve ser positivo.");
        }

        synchronized (tarefa) {
            Optional<Subtarefa> alvo = buscarSubtarefaPorId(tarefa.obterSubtarefas(), subtarefaId);
            if (alvo.isEmpty()) {
                return false;
            }
            boolean removida = tarefa.obterSubtarefas().remover(alvo.get());
            if (removida) {
                notificarAlteracao();
            }
            return removida;
        }
    }

    public List<Subtarefa> listarSubtarefasPendentes(Tarefa tarefa) {
        Objects.requireNonNull(tarefa, "A tarefa principal não pode ser nula.");

        synchronized (tarefa) {
            List<Subtarefa> pendentes = new ArrayList<>();
            for (Subtarefa subtarefa : tarefa.obterSubtarefas()) {
                if (!subtarefa.estaConcluida()) {
                    pendentes.add(subtarefa);
                }
            }
            return Collections.unmodifiableList(pendentes);
        }
    }

    private Optional<Subtarefa> buscarSubtarefaPorId(ListaEncadeada<Subtarefa> subtarefas, Long subtarefaId) {
        for (Subtarefa atual : subtarefas) {
            if (Objects.equals(atual.obterId(), subtarefaId)) {
                return Optional.of(atual);
            }
        }
        return Optional.empty();
    }
}
