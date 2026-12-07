package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.model.StatusTarefa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - TarefaService")
class TaskServiceTest {
    private TarefaService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TarefaService();
    }

    @Test
    @DisplayName("Deve cadastrar e buscar tarefa pelo identificador usando ArvoreAVL")
    void shouldRegisterAndFindTaskById() {
        Tarefa task = new Tarefa(10L, "Implementar Heap", "Criar FilaDePrioridade", Prioridade.HIGH);

        Tarefa registered = taskService.cadastrarTarefa(task);

        assertEquals(task, registered);
        assertEquals(1, taskService.contarTarefas());
        assertFalse(taskService.estaVazia());

        Optional<Tarefa> found = taskService.buscarTarefaPorId(10L);
        assertTrue(found.isPresent());
        assertEquals("Implementar Heap", found.get().obterTitulo());
        assertTrue(taskService.buscarTarefaPorId(999L).isEmpty());
    }

    @Test
    @DisplayName("Deve rejeitar cadastro de tarefa nula ou com identificador duplicado")
    void shouldRejectNullOrDuplicateTask() {
        assertThrows(NullPointerException.class, () -> taskService.cadastrarTarefa(null));

        taskService.cadastrarTarefa(new Tarefa(1L, "Tarefa 1", Prioridade.LOW));
        assertThrows(IllegalArgumentException.class,
                () -> taskService.cadastrarTarefa(new Tarefa(1L, "Duplicada", Prioridade.HIGH)));
    }

    @Test
    @DisplayName("Deve validar identificador inválido na busca e remoção")
    void shouldValidateInvalidIds() {
        assertThrows(NullPointerException.class, () -> taskService.buscarTarefaPorId(null));
        assertThrows(IllegalArgumentException.class, () -> taskService.buscarTarefaPorId(0L));
        assertThrows(IllegalArgumentException.class, () -> taskService.removerTarefa(-5L));
    }

    @Test
    @DisplayName("Deve remover tarefa pelo identificador")
    void shouldRemoveTaskById() {
        taskService.cadastrarTarefa(new Tarefa(5L, "T5", Prioridade.MEDIUM));
        taskService.cadastrarTarefa(new Tarefa(2L, "T2", Prioridade.LOW));

        assertTrue(taskService.removerTarefa(5L));
        assertFalse(taskService.removerTarefa(5L));
        assertEquals(1, taskService.contarTarefas());
        assertTrue(taskService.buscarTarefaPorId(5L).isEmpty());
        assertTrue(taskService.buscarTarefaPorId(2L).isPresent());
    }

    @Test
    @DisplayName("Deve listar todas as tarefas e filtrar apenas as pendentes")
    void shouldListAllAndPendingTasks() {
        Tarefa t1 = new Tarefa(3L, "T3", Prioridade.LOW);
        Tarefa t2 = new Tarefa(1L, "T1", "Desc", Prioridade.HIGH, StatusTarefa.COMPLETED);
        Tarefa t3 = new Tarefa(2L, "T2", "Desc", Prioridade.URGENT, StatusTarefa.IN_PROGRESS);
        Tarefa t4 = new Tarefa(4L, "T4", Prioridade.MEDIUM);

        taskService.cadastrarTarefa(t1);
        taskService.cadastrarTarefa(t2);
        taskService.cadastrarTarefa(t3);
        taskService.cadastrarTarefa(t4);

        List<Tarefa> all = taskService.listarTodasTarefas();
        assertEquals(List.of(t2, t3, t1, t4), all);

        List<Tarefa> pending = taskService.listarTarefasPendentes();
        assertEquals(List.of(t1, t4), pending);
    }

    @Test
    @DisplayName("Deve impedir conclusão da tarefa enquanto houver subtarefas pendentes e permitir após todas concluídas")
    void shouldBlockCompletionWhenSubtasksArePending() {
        Tarefa task = taskService.cadastrarTarefa(10L, "Quest principal", "Original", Prioridade.MEDIUM, StatusTarefa.IN_PROGRESS);
        Subtarefa sub1 = new Subtarefa(1L, "Etapa 1");
        Subtarefa sub2 = new Subtarefa(2L, "Etapa 2");
        task.obterSubtarefas().adicionar(sub1);
        task.obterSubtarefas().adicionar(sub2);

        sub1.marcarComoConcluida();

        assertThrows(IllegalStateException.class,
                () -> taskService.atualizarStatusTarefa(10L, StatusTarefa.COMPLETED));
        assertThrows(IllegalStateException.class,
                () -> taskService.atualizarTarefa(10L, "Alterado", "Nova desc", Prioridade.HIGH, StatusTarefa.COMPLETED));

        assertEquals("Quest principal", task.obterTitulo());
        assertEquals(Prioridade.MEDIUM, task.obterPrioridade());
        assertEquals(StatusTarefa.IN_PROGRESS, task.obterStatus());

        sub2.marcarComoConcluida();
        Tarefa completed = taskService.atualizarStatusTarefa(10L, StatusTarefa.COMPLETED);
        assertEquals(StatusTarefa.COMPLETED, completed.obterStatus());

        Tarefa taskWithoutSubtasks = taskService.cadastrarTarefa(20L, "Sem etapas", "", Prioridade.LOW, StatusTarefa.PENDING);
        assertEquals(StatusTarefa.COMPLETED, taskService.atualizarStatusTarefa(20L, StatusTarefa.COMPLETED).obterStatus());
    }
}
