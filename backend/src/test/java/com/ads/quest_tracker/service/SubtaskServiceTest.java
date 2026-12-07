package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - SubtarefaService")
class SubtaskServiceTest {

    private SubtarefaService subtaskService;
    private Tarefa parentTask;

    @BeforeEach
    void setUp() {
        subtaskService = new SubtarefaService();
        parentTask = new Tarefa(1L, "Preparar entrega", Prioridade.HIGH);
    }

    @Test
    @DisplayName("Deve adicionar e listar subtarefas usando a ListaEncadeada da tarefa principal")
    void shouldAddAndListSubtasks() {
        Subtarefa s1 = new Subtarefa(1L, "Escrever testes");
        Subtarefa s2 = new Subtarefa(2L, "Revisar código", "Checar padrão");

        subtaskService.adicionarSubtarefa(parentTask, s1);
        subtaskService.adicionarSubtarefa(parentTask, s2);

        List<Subtarefa> subtasks = subtaskService.listarSubtarefas(parentTask);
        assertEquals(List.of(s1, s2), subtasks);
        assertEquals(2, parentTask.obterSubtarefas().tamanho());
    }

    @Test
    @DisplayName("Deve marcar subtarefa como concluída e consultar subtarefas pendentes")
    void shouldCompleteSubtaskAndListPending() {
        Subtarefa s1 = new Subtarefa(1L, "Passo 1");
        Subtarefa s2 = new Subtarefa(2L, "Passo 2");
        Subtarefa s3 = new Subtarefa(3L, "Passo 3");

        subtaskService.adicionarSubtarefa(parentTask, s1);
        subtaskService.adicionarSubtarefa(parentTask, s2);
        subtaskService.adicionarSubtarefa(parentTask, s3);

        Subtarefa completed = subtaskService.marcarSubtarefaComoConcluida(parentTask, 2L);
        assertTrue(completed.estaConcluida());

        List<Subtarefa> pending = subtaskService.listarSubtarefasPendentes(parentTask);
        assertEquals(List.of(s1, s3), pending);
    }

    @Test
    @DisplayName("Deve validar duplicidade de ID, nulos e subtarefa inexistente")
    void shouldValidateErrorsInSubtaskOperations() {
        assertThrows(NullPointerException.class, () -> subtaskService.adicionarSubtarefa(null, new Subtarefa(1L, "A")));
        assertThrows(NullPointerException.class, () -> subtaskService.adicionarSubtarefa(parentTask, null));

        subtaskService.adicionarSubtarefa(parentTask, new Subtarefa(10L, "Sub 10"));
        assertThrows(IllegalArgumentException.class,
                () -> subtaskService.adicionarSubtarefa(parentTask, new Subtarefa(10L, "Duplicada")));

        assertThrows(NoSuchElementException.class,
                () -> subtaskService.marcarSubtarefaComoConcluida(parentTask, 999L));
        assertThrows(IllegalArgumentException.class,
                () -> subtaskService.marcarSubtarefaComoConcluida(parentTask, 0L));
    }

    @Test
    @DisplayName("Deve editar título e descrição de subtarefa mantendo o estado atual")
    void shouldUpdateSubtaskTitleAndDescription() {
        subtaskService.adicionarSubtarefa(parentTask, new Subtarefa(1L, "Original", "Desc original"));
        subtaskService.marcarSubtarefaComoConcluida(parentTask, 1L);

        Subtarefa updated = subtaskService.atualizarSubtarefa(parentTask, 1L, "  Novo Título  ", "Nova descrição");

        assertEquals("Novo Título", updated.obterTitulo());
        assertEquals("Nova descrição", updated.obterDescricao());
        assertTrue(updated.estaConcluida());

        Subtarefa partial = subtaskService.atualizarSubtarefa(parentTask, 1L, null, "Apenas descrição");
        assertEquals("Novo Título", partial.obterTitulo());
        assertEquals("Apenas descrição", partial.obterDescricao());
    }

    @Test
    @DisplayName("Deve alternar e reabrir subtarefa, mantendo conclusão manual da tarefa pai")
    void shouldToggleAndReopenSubtasksAndKeepManualTaskCompletion() {
        parentTask.definirStatus(StatusTarefa.IN_PROGRESS);
        subtaskService.adicionarSubtarefa(parentTask, new Subtarefa(1L, "Etapa 1"));
        subtaskService.adicionarSubtarefa(parentTask, new Subtarefa(2L, "Etapa 2"));

        Subtarefa firstToggled = subtaskService.alternarConclusaoSubtarefa(parentTask, 1L);
        assertTrue(firstToggled.estaConcluida());

        Subtarefa secondToggled = subtaskService.alternarConclusaoSubtarefa(parentTask, 2L);
        assertTrue(secondToggled.estaConcluida());
        assertFalse(parentTask.possuiSubtarefasPendentes());
        assertEquals(StatusTarefa.IN_PROGRESS, parentTask.obterStatus());

        Subtarefa toggledBack = subtaskService.alternarConclusaoSubtarefa(parentTask, 2L);
        assertFalse(toggledBack.estaConcluida());
        assertTrue(parentTask.possuiSubtarefasPendentes());

        subtaskService.marcarSubtarefaComoConcluida(parentTask, 2L);
        parentTask.definirStatus(StatusTarefa.COMPLETED);

        Subtarefa reopened = subtaskService.reabrirSubtarefa(parentTask, 1L);
        assertFalse(reopened.estaConcluida());
        assertEquals(StatusTarefa.IN_PROGRESS, parentTask.obterStatus());
    }

    @Test
    @DisplayName("Deve remover subtarefa e validar erros nas novas operações")
    void shouldRemoveSubtaskAndValidateErrorsOnUpdateToggleReopen() {
        subtaskService.adicionarSubtarefa(parentTask, new Subtarefa(1L, "Etapa 1"));
        assertTrue(subtaskService.removerSubtarefa(parentTask, 1L));
        assertFalse(subtaskService.removerSubtarefa(parentTask, 1L));
        assertTrue(subtaskService.listarSubtarefas(parentTask).isEmpty());

        subtaskService.adicionarSubtarefa(parentTask, new Subtarefa(2L, "Etapa 2"));
        assertThrows(IllegalArgumentException.class,
                () -> subtaskService.atualizarSubtarefa(parentTask, 2L, "   ", "Desc"));
        assertThrows(NoSuchElementException.class,
                () -> subtaskService.atualizarSubtarefa(parentTask, 99L, "Titulo", "Desc"));
        assertThrows(NoSuchElementException.class,
                () -> subtaskService.alternarConclusaoSubtarefa(parentTask, 99L));
        assertThrows(NoSuchElementException.class,
                () -> subtaskService.reabrirSubtarefa(parentTask, 99L));
        assertThrows(IllegalArgumentException.class,
                () -> subtaskService.reabrirSubtarefa(parentTask, -1L));
        assertThrows(NullPointerException.class,
                () -> subtaskService.alternarConclusaoSubtarefa(null, 2L));
    }
}
