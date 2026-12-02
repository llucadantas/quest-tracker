package com.ads.quest_tracker.controller;

import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.service.SubtarefaService;
import com.ads.quest_tracker.service.TarefaService;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/subtasks")
public class SubtarefaController {

    private final SubtarefaService subtarefaService;
    private final TarefaService tarefaService;

    public SubtarefaController(
            SubtarefaService subtarefaService,
            TarefaService tarefaService
    ) {
        this.subtarefaService = subtarefaService;
        this.tarefaService = tarefaService;
    }

    public record RequisicaoSubtarefa(
            @JsonProperty("id") Long id,
            @JsonProperty("title") String titulo,
            @JsonProperty("description") String descricao
    ) {}

    // Adicionar subtarefa
    @PostMapping
    public ResponseEntity<Subtarefa> adicionarSubtarefa(
            @PathVariable("taskId") Long tarefaId,
            @RequestBody RequisicaoSubtarefa requisicao
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        Subtarefa criada = subtarefaService.adicionarSubtarefa(
                tarefa,
                requisicao.id(),
                requisicao.titulo(),
                requisicao.descricao()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(criada);
    }

    // Listar todas as subtarefas
    @GetMapping
    public ResponseEntity<List<Subtarefa>> listarSubtarefas(
            @PathVariable("taskId") Long tarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        return ResponseEntity.ok(
                subtarefaService.listarSubtarefas(tarefa)
        );
    }

    // Listar subtarefas pendentes
    @GetMapping("/pending")
    public ResponseEntity<List<Subtarefa>> listarSubtarefasPendentes(
            @PathVariable("taskId") Long tarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        return ResponseEntity.ok(
                subtarefaService.listarSubtarefasPendentes(tarefa)
        );
    }

    // Marcar subtarefa como concluída
    @PatchMapping("/{subtaskId}/complete")
    public ResponseEntity<Subtarefa> marcarComoConcluida(
            @PathVariable("taskId") Long tarefaId,
            @PathVariable("subtaskId") Long subtarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        Subtarefa concluida = subtarefaService.marcarSubtarefaComoConcluida(
                tarefa,
                subtarefaId
        );

        return ResponseEntity.ok(concluida);
    }

    // Remover subtarefa
    @DeleteMapping("/{subtaskId}")
    public ResponseEntity<Void> removerSubtarefa(
            @PathVariable("taskId") Long tarefaId,
            @PathVariable("subtaskId") Long subtarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);
        boolean removida = subtarefaService.removerSubtarefa(tarefa, subtarefaId);
        if (!removida) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
