package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.StatusTarefa;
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
        validarParametrosSubtarefa(tarefa, subtarefaId);

        synchronized (tarefa) {
            Subtarefa alvo = obterSubtarefaPorId(tarefa, subtarefaId);
            alvo.marcarComoConcluida();
            notificarAlteracao();
            return alvo;
        }
    }

    public Subtarefa atualizarSubtarefa(Tarefa tarefa, Long subtarefaId, String titulo, String descricao) {
        validarParametrosSubtarefa(tarefa, subtarefaId);

        synchronized (tarefa) {
            Subtarefa alvo = obterSubtarefaPorId(tarefa, subtarefaId);
            if (titulo != null) {
                alvo.definirTitulo(titulo);
            }
            if (descricao != null) {
                alvo.definirDescricao(descricao);
            }
            notificarAlteracao();
            return alvo;
        }
    }

    public Subtarefa alternarConclusaoSubtarefa(Tarefa tarefa, Long subtarefaId) {
        validarParametrosSubtarefa(tarefa, subtarefaId);

        synchronized (tarefa) {
            Subtarefa alvo = obterSubtarefaPorId(tarefa, subtarefaId);
            boolean novoEstado = !alvo.estaConcluida();
            alvo.definirConcluida(novoEstado);
            if (!novoEstado) {
                reverterConclusaoTarefaSeNecessario(tarefa);
            }
            notificarAlteracao();
            return alvo;
        }
    }

    public Subtarefa reabrirSubtarefa(Tarefa tarefa, Long subtarefaId) {
        validarParametrosSubtarefa(tarefa, subtarefaId);

        synchronized (tarefa) {
            Subtarefa alvo = obterSubtarefaPorId(tarefa, subtarefaId);
            alvo.definirConcluida(false);
            reverterConclusaoTarefaSeNecessario(tarefa);
            notificarAlteracao();
            return alvo;
        }
    }

    public boolean removerSubtarefa(Tarefa tarefa, Long subtarefaId) {
        validarParametrosSubtarefa(tarefa, subtarefaId);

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

    private void validarParametrosSubtarefa(Tarefa tarefa, Long subtarefaId) {
        Objects.requireNonNull(tarefa, "A tarefa principal não pode ser nula.");
        Objects.requireNonNull(subtarefaId, "O identificador da subtarefa não pode ser nulo.");
        if (subtarefaId <= 0) {
            throw new IllegalArgumentException("O identificador da subtarefa deve ser positivo.");
        }
    }

    private Subtarefa obterSubtarefaPorId(Tarefa tarefa, Long subtarefaId) {
        return buscarSubtarefaPorId(tarefa.obterSubtarefas(), subtarefaId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Subtarefa com identificador " + subtarefaId + " não encontrada na tarefa " + tarefa.obterId() + "."
                ));
    }

    private void reverterConclusaoTarefaSeNecessario(Tarefa tarefa) {
        if (tarefa.obterStatus() == StatusTarefa.COMPLETED) {
            tarefa.definirStatus(StatusTarefa.IN_PROGRESS);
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
