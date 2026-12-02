package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.model.StatusTarefa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - FilaExecucaoService")
class ExecutionQueueServiceTest {

    private FilaExecucaoService executionQueueService;

    @BeforeEach
    void setUp() {
        executionQueueService = new FilaExecucaoService();
    }

    @Test
    @DisplayName("Deve iniciar sem tarefas aguardando execução e lançar exceção ao consultar ou executar vazia")
    void shouldHandleEmptyQueue() {
        assertFalse(executionQueueService.existemTarefasPendentes());
        assertEquals(0, executionQueueService.tamanhoFila());
        assertTrue(executionQueueService.listarTarefasNaFila().isEmpty());
        assertThrows(NoSuchElementException.class, () -> executionQueueService.espiarProximaTarefa());
        assertThrows(NoSuchElementException.class, () -> executionQueueService.executarProximaTarefa());
    }

    @Test
    @DisplayName("Deve executar tarefas respeitando a maior prioridade e ordem de chegada em empates")
    void shouldExecuteTasksByPriorityAndTieBreakByFifo() {
        Tarefa low = new Tarefa(1L, "Baixa", Prioridade.LOW);
        Tarefa highFirst = new Tarefa(2L, "Alta 1", Prioridade.HIGH);
        Tarefa urgent = new Tarefa(3L, "Urgente", Prioridade.URGENT);
        Tarefa highSecond = new Tarefa(4L, "Alta 2", Prioridade.HIGH);

        executionQueueService.enfileirarTarefa(low);
        executionQueueService.enfileirarTarefa(highFirst);
        executionQueueService.enfileirarTarefa(urgent);
        executionQueueService.enfileirarTarefa(highSecond);

        assertTrue(executionQueueService.existemTarefasPendentes());
        assertEquals(4, executionQueueService.tamanhoFila());
        assertEquals(urgent, executionQueueService.espiarProximaTarefa());

        List<Tarefa> queued = executionQueueService.listarTarefasNaFila();
        assertEquals(List.of(urgent, highFirst, highSecond, low), queued);
        assertEquals(4, executionQueueService.tamanhoFila());

        Tarefa firstExecuted = executionQueueService.executarProximaTarefa();
        assertEquals(urgent, firstExecuted);
        assertEquals(StatusTarefa.COMPLETED, firstExecuted.obterStatus());

        assertEquals(highFirst, executionQueueService.executarProximaTarefa());
        assertEquals(highSecond, executionQueueService.executarProximaTarefa());
        assertEquals(low, executionQueueService.executarProximaTarefa());
        assertFalse(executionQueueService.existemTarefasPendentes());
    }

    @Test
    @DisplayName("Deve rejeitar tarefa nula ou já concluída ao enfileirar")
    void shouldRejectNullOrCompletedTaskOnEnqueue() {
        assertThrows(NullPointerException.class, () -> executionQueueService.enfileirarTarefa(null));

        Tarefa completed = new Tarefa(1L, "Finalizada", "Desc", Prioridade.HIGH, StatusTarefa.COMPLETED);
        assertThrows(IllegalArgumentException.class, () -> executionQueueService.enfileirarTarefa(completed));
    }
}
