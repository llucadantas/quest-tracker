package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.structures.priorityqueue.FilaDePrioridade;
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

    @Test
    @DisplayName("Deve impedir execução da próxima tarefa quando houver subtarefas pendentes e permitir após conclusão")
    void shouldBlockExecutionWhenTopTaskHasPendingSubtasks() {
        Tarefa task = new Tarefa(10L, "Quest com etapas", Prioridade.URGENT);
        Subtarefa sub = new Subtarefa(1L, "Etapa obrigatória");
        task.obterSubtarefas().adicionar(sub);

        executionQueueService.enfileirarTarefa(task);

        assertThrows(IllegalStateException.class, () -> executionQueueService.executarProximaTarefa());
        assertEquals(1, executionQueueService.tamanhoFila());
        assertEquals(StatusTarefa.PENDING, task.obterStatus());

        sub.marcarComoConcluida();
        Tarefa executed = executionQueueService.executarProximaTarefa();
        assertEquals(task, executed);
        assertEquals(StatusTarefa.COMPLETED, executed.obterStatus());
        assertFalse(executionQueueService.existemTarefasPendentes());
    }

    @Test
    @DisplayName("Deve expor snapshot do heap respeitando ordem do array e sequência FIFO")
    void shouldExposeHeapSnapshotWithArrayOrderAndSequence() {
        assertTrue(executionQueueService.obterSnapshotHeap().isEmpty());

        Tarefa low = new Tarefa(1L, "Baixa", Prioridade.LOW);
        Tarefa high1 = new Tarefa(2L, "Alta 1", Prioridade.HIGH);
        Tarefa high2 = new Tarefa(3L, "Alta 2", Prioridade.HIGH);
        Tarefa urgent = new Tarefa(4L, "Urgente", Prioridade.URGENT);

        executionQueueService.enfileirarTarefa(low);    // seq 0
        executionQueueService.enfileirarTarefa(high1);  // seq 1
        executionQueueService.enfileirarTarefa(high2);  // seq 2
        executionQueueService.enfileirarTarefa(urgent); // seq 3

        List<FilaDePrioridade.NoHeap<Tarefa>> heapSnapshot = executionQueueService.obterSnapshotHeap();
        assertEquals(4, heapSnapshot.size());
        assertEquals(0, heapSnapshot.get(0).indice());
        assertEquals(urgent, heapSnapshot.get(0).elemento());
        assertEquals(3L, heapSnapshot.get(0).sequencia());

        assertEquals(1, heapSnapshot.get(1).indice());
        assertEquals(high1, heapSnapshot.get(1).elemento());
        assertEquals(1L, heapSnapshot.get(1).sequencia());

        assertEquals(2, heapSnapshot.get(2).indice());
        assertEquals(high2, heapSnapshot.get(2).elemento());
        assertEquals(2L, heapSnapshot.get(2).sequencia());

        assertEquals(3, heapSnapshot.get(3).indice());
        assertEquals(low, heapSnapshot.get(3).elemento());
        assertEquals(0L, heapSnapshot.get(3).sequencia());
    }
}
