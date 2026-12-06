package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.structures.priorityqueue.FilaDePrioridade;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class FilaExecucaoService {
    private final FilaDePrioridade<Tarefa> filaExecucao;
    private volatile Runnable aoAlterar;

    public FilaExecucaoService() {
        this.filaExecucao = new FilaDePrioridade<>(
                Comparator.comparingInt(tarefa -> tarefa.obterPrioridade().obterNivel())
        );
    }

    public void definirAoAlterar(Runnable aoAlterar) {
        this.aoAlterar = aoAlterar;
    }

    private void notificarAlteracao() {
        Runnable ouvinte = this.aoAlterar;
        if (ouvinte != null) {
            ouvinte.run();
        }
    }

    public synchronized void enfileirarTarefa(Tarefa tarefa) {
        Objects.requireNonNull(tarefa, "A tarefa a ser enfileirada não pode ser nula.");
        if (tarefa.obterStatus() == StatusTarefa.COMPLETED) {
            throw new IllegalArgumentException(
                    "Não é possível adicionar à fila de execução uma tarefa já concluída."
            );
        }
        if (filaExecucao.contem(tarefa)) {
            throw new IllegalStateException(
                    "A tarefa com identificador " + tarefa.obterId() + " já está na fila de execução."
            );
        }
        filaExecucao.inserir(tarefa);
        notificarAlteracao();
    }

    public synchronized boolean removerTarefaPorId(Long tarefaId) {
        Objects.requireNonNull(tarefaId, "O identificador da tarefa não pode ser nulo.");
        if (tarefaId <= 0) {
            throw new IllegalArgumentException("O identificador da tarefa deve ser positivo.");
        }
        boolean removida = filaExecucao.removerSe(tarefa -> Objects.equals(tarefa.obterId(), tarefaId));
        if (removida) {
            notificarAlteracao();
        }
        return removida;
    }

    public synchronized boolean tarefaEstaNaFila(Long tarefaId) {
        if (tarefaId == null || tarefaId <= 0) {
            return false;
        }
        return filaExecucao.contemSe(tarefa -> Objects.equals(tarefa.obterId(), tarefaId));
    }

    public synchronized void atualizarOrdemFila() {
        filaExecucao.reorganizarHeap();
    }

    public synchronized Tarefa espiarProximaTarefa() {
        return filaExecucao.espiar();
    }

    public synchronized Tarefa executarProximaTarefa() {
        Tarefa proximaTarefa = filaExecucao.espiar();
        if (proximaTarefa.possuiSubtarefasPendentes()) {
            throw new IllegalStateException(
                    "Não é possível concluir a tarefa " + proximaTarefa.obterId()
                            + " enquanto houver subtarefas pendentes."
            );
        }
        filaExecucao.remover();
        proximaTarefa.definirStatus(StatusTarefa.COMPLETED);
        notificarAlteracao();
        return proximaTarefa;
    }

    public synchronized List<Tarefa> listarTarefasNaFila() {
        return filaExecucao.listar();
    }

    public synchronized List<FilaDePrioridade.NoHeap<Tarefa>> obterSnapshotHeap() {
        return filaExecucao.exportarHeap();
    }

    public synchronized boolean existemTarefasPendentes() {
        return !filaExecucao.estaVazia();
    }

    public synchronized int tamanhoFila() {
        return filaExecucao.tamanho();
    }
}
