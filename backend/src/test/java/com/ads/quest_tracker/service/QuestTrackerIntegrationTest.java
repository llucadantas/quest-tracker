package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.model.StatusTarefa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes de Integração - Fluxo Completo de Services e Estruturas")
class QuestTrackerIntegrationTest {
    @Test
    @DisplayName("Deve integrar TarefaService (ArvoreAVL), FilaExecucaoService (FilaDePrioridade) e SubtarefaService (ListaEncadeada)")
    void shouldIntegrateAllServicesAndDataStructures() {
        TarefaService taskService = new TarefaService();
        FilaExecucaoService executionQueueService = new FilaExecucaoService();
        SubtarefaService subtaskService = new SubtarefaService();

        Tarefa t1 = new Tarefa(30L, "Criar documentação", Prioridade.LOW);
        Tarefa t2 = new Tarefa(10L, "Corrigir bug crítico", Prioridade.URGENT);
        Tarefa t3 = new Tarefa(20L, "Implementar endpoints", Prioridade.HIGH);

        taskService.cadastrarTarefa(t1);
        taskService.cadastrarTarefa(t2);
        taskService.cadastrarTarefa(t3);

        Tarefa foundTask = taskService.buscarTarefaPorId(20L).orElseThrow();
        subtaskService.adicionarSubtarefa(foundTask, new Subtarefa(1L, "Criar controller"));
        subtaskService.adicionarSubtarefa(foundTask, new Subtarefa(2L, "Validar DTO"));
        subtaskService.marcarSubtarefaComoConcluida(foundTask, 1L);

        assertEquals(2, subtaskService.listarSubtarefas(foundTask).size());
        assertEquals(1, subtaskService.listarSubtarefasPendentes(foundTask).size());

        executionQueueService.enfileirarTarefa(t1);
        executionQueueService.enfileirarTarefa(t2);
        executionQueueService.enfileirarTarefa(t3);

        assertEquals(List.of(t2, t3, t1), executionQueueService.listarTarefasNaFila());

        Tarefa executedFirst = executionQueueService.executarProximaTarefa();
        assertEquals(t2, executedFirst);
        assertEquals(StatusTarefa.COMPLETED, taskService.buscarTarefaPorId(10L).orElseThrow().obterStatus());

        assertEquals(List.of(t3, t1), taskService.listarTarefasPendentes());

        assertTrue(taskService.removerTarefa(10L));
        assertEquals(2, taskService.contarTarefas());
    }
}
