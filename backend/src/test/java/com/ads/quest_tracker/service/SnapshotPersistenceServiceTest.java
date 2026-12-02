package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - PersistenciaSnapshotService")
class SnapshotPersistenceServiceTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Deve persistir e restaurar tarefas, subtarefas e fila de execução entre reinicializações")
    void shouldPersistAndRestoreSnapshotAcrossRestarts() {
        Path snapshotFile = tempDir.resolve("questtracker-snapshot.json");

        FilaExecucaoService queue1 = new FilaExecucaoService();
        TarefaService tasks1 = new TarefaService(queue1);
        SubtarefaService subtasks1 = new SubtarefaService();
        PersistenciaSnapshotService persistence1 = new PersistenciaSnapshotService(
                tasks1, subtasks1, queue1, snapshotFile
        );
        persistence1.inicializar();

        Tarefa t1 = tasks1.cadastrarTarefa(null, "Documentar \"API\"", "Linha 1\nLinha 2", Prioridade.LOW, StatusTarefa.PENDING);
        Tarefa t2 = tasks1.cadastrarTarefa(null, "Corrigir bug", "Urgente", Prioridade.URGENT, StatusTarefa.IN_PROGRESS);
        subtasks1.adicionarSubtarefa(t1, null, "Escrever README", "Com exemplos");
        Subtarefa completedSub = subtasks1.adicionarSubtarefa(t1, null, "Revisar", "");
        subtasks1.marcarSubtarefaComoConcluida(t1, completedSub.obterId());

        queue1.enfileirarTarefa(t1);
        queue1.enfileirarTarefa(t2);

        assertTrue(Files.exists(snapshotFile));

        // Simula reinicialização com novos services em memória
        FilaExecucaoService queue2 = new FilaExecucaoService();
        TarefaService tasks2 = new TarefaService(queue2);
        SubtarefaService subtasks2 = new SubtarefaService();
        PersistenciaSnapshotService persistence2 = new PersistenciaSnapshotService(
                tasks2, subtasks2, queue2, snapshotFile
        );
        persistence2.inicializar();

        assertEquals(2, tasks2.contarTarefas());
        Tarefa restoredT1 = tasks2.buscarTarefaPorId(t1.obterId()).orElseThrow();
        assertEquals("Documentar \"API\"", restoredT1.obterTitulo());
        assertEquals("Linha 1\nLinha 2", restoredT1.obterDescricao());
        assertEquals(2, restoredT1.obterResumoSubtarefas().size());
        assertFalse(restoredT1.obterResumoSubtarefas().get(0).estaConcluida());
        assertTrue(restoredT1.obterResumoSubtarefas().get(1).estaConcluida());

        Tarefa restoredT2 = tasks2.buscarTarefaPorId(t2.obterId()).orElseThrow();
        assertEquals(StatusTarefa.IN_PROGRESS, restoredT2.obterStatus());

        assertEquals(List.of(restoredT2, restoredT1), queue2.listarTarefasNaFila());

        // Garante que novos IDs gerados após o restart não colidem
        Tarefa t3 = tasks2.cadastrarTarefa(null, "Nova pós-restart", "", Prioridade.MEDIUM, null);
        assertEquals(3L, t3.obterId());
    }
}
