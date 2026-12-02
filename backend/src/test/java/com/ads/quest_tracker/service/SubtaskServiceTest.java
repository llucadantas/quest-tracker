package com.ads.quest_tracker.service;

import com.ads.quest_tracker.model.Prioridade;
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
}
