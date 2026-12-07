package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.structures.avl.ArvoreAVL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TarefaService {
    private final ArvoreAVL<Tarefa> arvoreTarefas;
    private final FilaExecucaoService filaExecucaoService;
    private final AtomicLong geradorId = new AtomicLong(0);
    private volatile Runnable aoAlterar;

    public record EstruturaArvoreTarefas(
            int tamanho,
            int altura,
            ArvoreAVL.NoEstruturaAVL<Tarefa> raiz
    ) {}

    public TarefaService() {
        this(null);
    }

    @Autowired
    public TarefaService(FilaExecucaoService filaExecucaoService) {
        this.arvoreTarefas = new ArvoreAVL<>(Comparator.comparing(Tarefa::obterId));
        this.filaExecucaoService = filaExecucaoService;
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

    public synchronized Tarefa cadastrarTarefa(Tarefa tarefa) {
        Objects.requireNonNull(tarefa, "A tarefa não pode ser nula.");
        boolean inserida = arvoreTarefas.inserir(tarefa);
        if (!inserida) {
            throw new IllegalArgumentException(
                    "Já existe uma tarefa cadastrada com o identificador: " + tarefa.obterId()
            );
        }
        geradorId.updateAndGet(atual -> Math.max(atual, tarefa.obterId()));
        notificarAlteracao();
        return tarefa;
    }

    public synchronized Tarefa cadastrarTarefa(
            Long id,
            String titulo,
            String descricao,
            Prioridade prioridade,
            StatusTarefa status
    ) {
        Long idResolvido = id != null ? id : proximoIdDisponivel();
        StatusTarefa statusResolvido = status != null ? status : StatusTarefa.PENDING;
        Tarefa tarefa = new Tarefa(idResolvido, titulo, descricao, prioridade, statusResolvido);
        return cadastrarTarefa(tarefa);
    }

    private long proximoIdDisponivel() {
        long candidato = geradorId.incrementAndGet();
        while (buscarTarefaPorId(candidato).isPresent()) {
            candidato = geradorId.incrementAndGet();
        }
        return candidato;
    }

    public synchronized Optional<Tarefa> buscarTarefaPorId(Long id) {
        validarId(id);
        Tarefa encontrada = arvoreTarefas.buscarPor(tarefa -> id.compareTo(tarefa.obterId()));
        return Optional.ofNullable(encontrada);
    }

    public synchronized Tarefa obterTarefaPorId(Long id) {
        return buscarTarefaPorId(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Tarefa com identificador " + id + " não encontrada."
                ));
    }

    public synchronized boolean removerTarefa(Long id) {
        Optional<Tarefa> tarefa = buscarTarefaPorId(id);
        if (tarefa.isEmpty()) {
            return false;
        }
        boolean removida = arvoreTarefas.remover(tarefa.get());
        if (removida && filaExecucaoService != null) {
            filaExecucaoService.removerTarefaPorId(id);
        }
        if (removida) {
            notificarAlteracao();
        }
        return removida;
    }

    public synchronized Tarefa atualizarTarefa(
            Long id,
            String titulo,
            String descricao,
            Prioridade prioridade,
            StatusTarefa status
    ) {
        Tarefa existente = obterTarefaPorId(id);

        if (status == StatusTarefa.COMPLETED && existente.possuiSubtarefasPendentes()) {
            throw new IllegalStateException(
                    "Não é possível concluir a tarefa " + id + " enquanto houver subtarefas pendentes."
            );
        }

        boolean prioridadeAlterada = prioridade != null && prioridade != existente.obterPrioridade();

        if (titulo != null) {
            existente.definirTitulo(titulo);
        }
        if (descricao != null) {
            existente.definirDescricao(descricao);
        }
        if (prioridade != null) {
            existente.definirPrioridade(prioridade);
        }
        if (status != null) {
            existente.definirStatus(status);
        }

        if (filaExecucaoService != null) {
            if (existente.obterStatus() == StatusTarefa.COMPLETED) {
                filaExecucaoService.removerTarefaPorId(id);
            } else if (prioridadeAlterada && filaExecucaoService.tarefaEstaNaFila(id)) {
                filaExecucaoService.atualizarOrdemFila();
            }
        }

        notificarAlteracao();
        return existente;
    }

    public synchronized Tarefa atualizarStatusTarefa(Long id, StatusTarefa status) {
        Objects.requireNonNull(status, "O status da tarefa não pode ser nulo.");
        return atualizarTarefa(id, null, null, null, status);
    }

    public synchronized List<Tarefa> listarTodasTarefas() {
        return arvoreTarefas.emOrdem();
    }

    public synchronized EstruturaArvoreTarefas obterEstruturaArvore() {
        return new EstruturaArvoreTarefas(
                arvoreTarefas.tamanho(),
                arvoreTarefas.altura(),
                arvoreTarefas.exportarEstrutura()
        );
    }

    public synchronized ArvoreAVL.ResultadoBuscaAVL<Tarefa> rastrearBuscaPorId(Long id) {
        validarId(id);
        return arvoreTarefas.buscarComRastreamento(tarefa -> id.compareTo(tarefa.obterId()));
    }

    public synchronized List<Tarefa> listarTarefasPendentes() {
        List<Tarefa> pendentes = new ArrayList<>();
        for (Tarefa tarefa : arvoreTarefas.emOrdem()) {
            if (tarefa.estaPendente()) {
                pendentes.add(tarefa);
            }
        }
        return Collections.unmodifiableList(pendentes);
    }

    public synchronized int contarTarefas() {
        return arvoreTarefas.tamanho();
    }

    public synchronized boolean estaVazia() {
        return arvoreTarefas.estaVazia();
    }

    private void validarId(Long id) {
        Objects.requireNonNull(id, "O identificador da tarefa não pode ser nulo.");
        if (id <= 0) {
            throw new IllegalArgumentException("O identificador da tarefa deve ser positivo.");
        }
    }
}
