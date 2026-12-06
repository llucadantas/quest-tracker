package com.ads.quest_tracker.controller;

import com.ads.quest_tracker.service.FilaExecucaoService;
import com.ads.quest_tracker.service.SubtarefaService;
import com.ads.quest_tracker.service.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Testes de API - Subtarefas, Regras de Conclusão e Modo Raio-X")
class QuestTrackerApiTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        FilaExecucaoService filaExecucaoService = new FilaExecucaoService();
        TarefaService tarefaService = new TarefaService(filaExecucaoService);
        SubtarefaService subtarefaService = new SubtarefaService();

        mockMvc = MockMvcBuilders.standaloneSetup(
                        new TarefaController(tarefaService),
                        new SubtarefaController(subtarefaService, tarefaService),
                        new FilaExecucaoController(filaExecucaoService, tarefaService)
                )
                .setControllerAdvice(new ManipuladorGlobalExcecoes())
                .build();
    }

    @Test
    @DisplayName("Deve suportar ciclo completo de subtarefas e impedir conclusão com etapas pendentes")
    void shouldHandleSubtaskLifecycleAndEnforceCompletionRule() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 1,
                                  "title": "Quest Principal",
                                  "description": "Fluxo completo",
                                  "priority": "HIGH",
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(post("/api/tasks/1/subtasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 1,
                                  "title": "Etapa inicial",
                                  "description": "Detalhe 1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.completed").value(false));

        mockMvc.perform(post("/api/tasks/1/subtasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 2,
                                  "title": "Etapa final",
                                  "description": "Detalhe 2"
                                }
                                """))
                .andExpect(status().isCreated());

        // Editar subtarefa via PUT
        mockMvc.perform(put("/api/tasks/1/subtasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Etapa inicial editada",
                                  "description": "Detalhe atualizado"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Etapa inicial editada"))
                .andExpect(jsonPath("$.description").value("Detalhe atualizado"));

        // Concluir subtarefa 1 e tentar concluir tarefa pai com subtarefa 2 pendente -> 409 Conflict
        mockMvc.perform(patch("/api/tasks/1/subtasks/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        mockMvc.perform(patch("/api/tasks/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "COMPLETED"}
                                """))
                .andExpect(status().isConflict());

        // Enfileirar e tentar executar pela fila enquanto subtarefa 2 está pendente -> 409 Conflict
        mockMvc.perform(post("/api/execution-queue/1"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/execution-queue/execute"))
                .andExpect(status().isConflict());

        // Alternar subtarefa 2 para concluída -> tarefa continua manual (IN_PROGRESS)
        mockMvc.perform(patch("/api/tasks/1/subtasks/2/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Agora executar próxima tarefa pela fila funciona -> 200 OK e COMPLETED
        mockMvc.perform(post("/api/execution-queue/execute"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Reabrir subtarefa 2 de tarefa concluída -> subtarefa volta para false e tarefa para IN_PROGRESS
        mockMvc.perform(patch("/api/tasks/1/subtasks/2/reopen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(false));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Remover subtarefa 2 (restará apenas subtarefa 1 concluída) e concluir manualmente
        mockMvc.perform(delete("/api/tasks/1/subtasks/2"))
                .andExpect(status().isNoContent());

        mockMvc.perform(patch("/api/tasks/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "COMPLETED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("Deve expor estrutura da ArvoreAVL e caminho de busca no Modo Raio-X")
    void shouldExposeAvlTreeAndSearchTrace() throws Exception {
        mockMvc.perform(get("/api/tasks/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(0))
                .andExpect(jsonPath("$.height").value(0))
                .andExpect(jsonPath("$.root").isEmpty());

        // Inserção 10, 20, 30 provoca rotação à esquerda -> raiz 20
        for (long id : new long[]{10L, 20L, 30L}) {
            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "id": %d,
                                      "title": "Quest %d",
                                      "priority": "MEDIUM"
                                    }
                                    """.formatted(id, id)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/tasks/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(3))
                .andExpect(jsonPath("$.height").value(2))
                .andExpect(jsonPath("$.root.value.id").value(20))
                .andExpect(jsonPath("$.root.height").value(2))
                .andExpect(jsonPath("$.root.balanceFactor").value(0))
                .andExpect(jsonPath("$.root.left.value.id").value(10))
                .andExpect(jsonPath("$.root.right.value.id").value(30));

        mockMvc.perform(get("/api/tasks/30/trace"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetId").value(30))
                .andExpect(jsonPath("$.found").value(true))
                .andExpect(jsonPath("$.comparisons").value(2))
                .andExpect(jsonPath("$.visitedIds[0]").value(20))
                .andExpect(jsonPath("$.visitedIds[1]").value(30))
                .andExpect(jsonPath("$.task.id").value(30));

        mockMvc.perform(get("/api/tasks/25/trace"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetId").value(25))
                .andExpect(jsonPath("$.found").value(false))
                .andExpect(jsonPath("$.comparisons").value(2))
                .andExpect(jsonPath("$.visitedIds[0]").value(20))
                .andExpect(jsonPath("$.visitedIds[1]").value(30))
                .andExpect(jsonPath("$.task").isEmpty());
    }

    @Test
    @DisplayName("Deve expor snapshot estrutural do Heap com índice e sequência FIFO")
    void shouldExposeExecutionQueueHeapSnapshot() throws Exception {
        mockMvc.perform(get("/api/execution-queue/heap"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        String[] payloads = {
                """
                {"id": 1, "title": "Baixa", "priority": "LOW"}
                """,
                """
                {"id": 2, "title": "Alta 1", "priority": "HIGH"}
                """,
                """
                {"id": 3, "title": "Alta 2", "priority": "HIGH"}
                """,
                """
                {"id": 4, "title": "Urgente", "priority": "URGENT"}
                """
        };

        for (String payload : payloads) {
            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isCreated());
        }

        for (long id : new long[]{1L, 2L, 3L, 4L}) {
            mockMvc.perform(post("/api/execution-queue/" + id))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/execution-queue/heap"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].index").value(0))
                .andExpect(jsonPath("$[0].sequence").value(3))
                .andExpect(jsonPath("$[0].task.id").value(4))
                .andExpect(jsonPath("$[1].index").value(1))
                .andExpect(jsonPath("$[1].sequence").value(1))
                .andExpect(jsonPath("$[1].task.id").value(2))
                .andExpect(jsonPath("$[2].index").value(2))
                .andExpect(jsonPath("$[2].sequence").value(2))
                .andExpect(jsonPath("$[2].task.id").value(3))
                .andExpect(jsonPath("$[3].index").value(3))
                .andExpect(jsonPath("$[3].sequence").value(0))
                .andExpect(jsonPath("$[3].task.id").value(1));
    }
}
