package com.ads.quest_tracker.controller;

import com.ads.quest_tracker.model.Subtarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.dto.SubtarefaResponse;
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
    public ResponseEntity<SubtarefaResponse> adicionarSubtarefa(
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
                .body(SubtarefaResponse.de(criada));
    }

    // Listar todas as subtarefas
    @GetMapping
    public ResponseEntity<List<SubtarefaResponse>> listarSubtarefas(
            @PathVariable("taskId") Long tarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        return ResponseEntity.ok(
                subtarefaService.listarSubtarefas(tarefa).stream().map(SubtarefaResponse::de).toList()
        );
    }

    // Listar subtarefas pendentes
    @GetMapping("/pending")
    public ResponseEntity<List<SubtarefaResponse>> listarSubtarefasPendentes(
            @PathVariable("taskId") Long tarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        return ResponseEntity.ok(
                subtarefaService.listarSubtarefasPendentes(tarefa).stream().map(SubtarefaResponse::de).toList()
        );
    }

    // Atualizar subtarefa
    @PutMapping("/{subtaskId}")
    public ResponseEntity<SubtarefaResponse> atualizarSubtarefa(
            @PathVariable("taskId") Long tarefaId,
            @PathVariable("subtaskId") Long subtarefaId,
            @RequestBody RequisicaoSubtarefa requisicao
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        Subtarefa atualizada = subtarefaService.atualizarSubtarefa(
                tarefa,
                subtarefaId,
                requisicao.titulo(),
                requisicao.descricao()
        );

        return ResponseEntity.ok(SubtarefaResponse.de(atualizada));
    }

    // Marcar subtarefa como concluída
    @PatchMapping("/{subtaskId}/complete")
    public ResponseEntity<SubtarefaResponse> marcarComoConcluida(
            @PathVariable("taskId") Long tarefaId,
            @PathVariable("subtaskId") Long subtarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        Subtarefa concluida = subtarefaService.marcarSubtarefaComoConcluida(
                tarefa,
                subtarefaId
        );

        return ResponseEntity.ok(SubtarefaResponse.de(concluida));
    }

    // Alternar status de conclusão da subtarefa
    @PatchMapping("/{subtaskId}/toggle")
    public ResponseEntity<SubtarefaResponse> alternarConclusaoSubtarefa(
            @PathVariable("taskId") Long tarefaId,
            @PathVariable("subtaskId") Long subtarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        Subtarefa atualizada = subtarefaService.alternarConclusaoSubtarefa(
                tarefa,
                subtarefaId
        );

        return ResponseEntity.ok(SubtarefaResponse.de(atualizada));
    }

    // Reabrir subtarefa concluída
    @PatchMapping("/{subtaskId}/reopen")
    public ResponseEntity<SubtarefaResponse> reabrirSubtarefa(
            @PathVariable("taskId") Long tarefaId,
            @PathVariable("subtaskId") Long subtarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        Subtarefa reaberta = subtarefaService.reabrirSubtarefa(
                tarefa,
                subtarefaId
        );

        return ResponseEntity.ok(SubtarefaResponse.de(reaberta));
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
