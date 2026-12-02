package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class PersistenciaSnapshotService {
    private static final Logger REGISTRADOR = Logger.getLogger(PersistenciaSnapshotService.class.getName());

    private final TarefaService tarefaService;
    private final SubtarefaService subtarefaService;
    private final FilaExecucaoService filaExecucaoService;
    private final Path caminhoSnapshot;
    private final ObjectMapper mapeadorJson;

    private record SnapshotDados(List<SnapshotTarefa> tasks, List<Long> executionQueueTaskIds) {}

    private record SnapshotTarefa(
            Long id,
            String title,
            String description,
            Prioridade priority,
            StatusTarefa status,
            List<SnapshotSubtarefa> subtasks
    ) {}

    private record SnapshotSubtarefa(Long id, String title, String description, boolean completed) {}

    @Autowired
    public PersistenciaSnapshotService(
            TarefaService tarefaService,
            SubtarefaService subtarefaService,
            FilaExecucaoService filaExecucaoService,
            @Value("${questtracker.snapshot-path:data/questtracker-snapshot.json}") String caminhoSnapshot
    ) {
        this(tarefaService, subtarefaService, filaExecucaoService, Paths.get(caminhoSnapshot));
    }

    public PersistenciaSnapshotService(
            TarefaService tarefaService,
            SubtarefaService subtarefaService,
            FilaExecucaoService filaExecucaoService,
            Path caminhoSnapshot
    ) {
        this.tarefaService = tarefaService;
        this.subtarefaService = subtarefaService;
        this.filaExecucaoService = filaExecucaoService;
        this.caminhoSnapshot = caminhoSnapshot;
        this.mapeadorJson = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .build();
    }

    @PostConstruct
    public void inicializar() {
        carregarSnapshot();
        tarefaService.definirAoAlterar(this::salvarSnapshot);
        subtarefaService.definirAoAlterar(this::salvarSnapshot);
        filaExecucaoService.definirAoAlterar(this::salvarSnapshot);
    }

    public synchronized void salvarSnapshot() {
        try {
            Path diretorioPai = caminhoSnapshot.getParent();
            if (diretorioPai != null) {
                Files.createDirectories(diretorioPai);
            }

            SnapshotDados dados = montarSnapshot();
            String json = mapeadorJson.writeValueAsString(dados);
            Path arquivoTemporario = diretorioPai != null
                    ? Files.createTempFile(diretorioPai, "questtracker-", ".tmp")
                    : Files.createTempFile("questtracker-", ".tmp");

            Files.writeString(arquivoTemporario, json, StandardCharsets.UTF_8);
            Files.move(arquivoTemporario, caminhoSnapshot, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            REGISTRADOR.log(Level.WARNING, "Falha ao salvar snapshot do QuestTracker.", ex);
        }
    }

    public synchronized void carregarSnapshot() {
        if (!Files.exists(caminhoSnapshot)) {
            return;
        }

        try {
            String conteudo = Files.readString(caminhoSnapshot, StandardCharsets.UTF_8);
            if (conteudo.isBlank()) {
                return;
            }

            SnapshotDados dados = mapeadorJson.readValue(conteudo, SnapshotDados.class);
            if (dados == null) {
                return;
            }

            if (dados.tasks() != null) {
                for (SnapshotTarefa item : dados.tasks()) {
                    Tarefa tarefa = new Tarefa(
                            item.id(),
                            item.title(),
                            item.description(),
                            item.priority(),
                            item.status()
                    );
                    tarefaService.cadastrarTarefa(tarefa);

                    if (item.subtasks() != null) {
                        for (SnapshotSubtarefa subItem : item.subtasks()) {
                            Subtarefa subtarefa = new Subtarefa(subItem.id(), subItem.title(), subItem.description());
                            subtarefa.definirConcluida(subItem.completed());
                            subtarefaService.adicionarSubtarefa(tarefa, subtarefa);
                        }
                    }
                }
            }

            if (dados.executionQueueTaskIds() != null) {
                for (Long tarefaId : dados.executionQueueTaskIds()) {
                    if (tarefaId == null) {
                        continue;
                    }
                    tarefaService.buscarTarefaPorId(tarefaId).ifPresent(tarefa -> {
                        if (tarefa.obterStatus() != StatusTarefa.COMPLETED
                                && !filaExecucaoService.tarefaEstaNaFila(tarefaId)) {
                            filaExecucaoService.enfileirarTarefa(tarefa);
                        }
                    });
                }
            }
        } catch (Exception ex) {
            REGISTRADOR.log(Level.WARNING, "Falha ao carregar snapshot do QuestTracker.", ex);
        }
    }

    private SnapshotDados montarSnapshot() {
        List<SnapshotTarefa> tarefas = tarefaService.listarTodasTarefas().stream()
                .map(t -> new SnapshotTarefa(
                        t.obterId(),
                        t.obterTitulo(),
                        t.obterDescricao(),
                        t.obterPrioridade(),
                        t.obterStatus(),
                        t.obterResumoSubtarefas().stream()
                                .map(s -> new SnapshotSubtarefa(
                                        s.obterId(),
                                        s.obterTitulo(),
                                        s.obterDescricao(),
                                        s.estaConcluida()
                                ))
                                .toList()
                ))
                .toList();

        List<Long> idsFila = filaExecucaoService.listarTarefasNaFila().stream()
                .map(Tarefa::obterId)
                .toList();

        return new SnapshotDados(tarefas, idsFila);
    }
}
