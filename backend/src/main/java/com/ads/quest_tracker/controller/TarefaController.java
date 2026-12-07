package com.ads.quest_tracker.controller;

import com.ads.quest_tracker.dto.ArvoreAVLResponse;
import com.ads.quest_tracker.dto.RastreamentoBuscaAVLResponse;
import com.ads.quest_tracker.dto.TarefaResponse;
import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.service.TarefaService;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    public record RequisicaoTarefa(
            @JsonProperty("id") Long id,
            @JsonProperty("title") String titulo,
            @JsonProperty("description") String descricao,
            @JsonProperty("priority") Prioridade prioridade,
            @JsonProperty("status") StatusTarefa status
    ) {}

    public record RequisicaoStatusTarefa(@JsonProperty("status") StatusTarefa status) {}

    // Cadastrar tarefa
    @PostMapping
    public ResponseEntity<TarefaResponse> cadastrarTarefa(@RequestBody RequisicaoTarefa requisicao) {
        Tarefa criada = tarefaService.cadastrarTarefa(
                requisicao.id(),
                requisicao.titulo(),
                requisicao.descricao(),
                requisicao.prioridade(),
                requisicao.status()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(TarefaResponse.de(criada));
    }

    // Listar todas as tarefas
    @GetMapping
    public ResponseEntity<List<TarefaResponse>> listarTodasTarefas() {
        return ResponseEntity.ok(tarefaService.listarTodasTarefas().stream().map(TarefaResponse::de).toList());
    }

    // Exportar estrutura da árvore AVL (Modo Raio-X)
    @GetMapping("/tree")
    public ResponseEntity<ArvoreAVLResponse> obterEstruturaArvore() {
        return ResponseEntity.ok(ArvoreAVLResponse.de(tarefaService.obterEstruturaArvore()));
    }

    // Rastrear caminho de busca na árvore AVL por ID
    @GetMapping("/{id}/trace")
    public ResponseEntity<RastreamentoBuscaAVLResponse> rastrearBuscaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(RastreamentoBuscaAVLResponse.de(id, tarefaService.rastrearBuscaPorId(id)));
    }

    // Buscar tarefa por ID
    @GetMapping("/{id}")
    public ResponseEntity<TarefaResponse> buscarTarefaPorId(@PathVariable Long id) {
        return tarefaService.buscarTarefaPorId(id)
                .map(TarefaResponse::de)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Listar tarefas pendentes
    @GetMapping("/pending")
    public ResponseEntity<List<TarefaResponse>> listarTarefasPendentes() {
        return ResponseEntity.ok(tarefaService.listarTarefasPendentes().stream().map(TarefaResponse::de).toList());
    }

    // Atualizar tarefa
    @PutMapping("/{id}")
    public ResponseEntity<TarefaResponse> atualizarTarefa(
            @PathVariable Long id,
            @RequestBody RequisicaoTarefa requisicao
    ) {
        Tarefa atualizada = tarefaService.atualizarTarefa(
                id,
                requisicao.titulo(),
                requisicao.descricao(),
                requisicao.prioridade(),
                requisicao.status()
        );
        return ResponseEntity.ok(TarefaResponse.de(atualizada));
    }

    // Alterar status da tarefa
    @PatchMapping("/{id}/status")
    public ResponseEntity<TarefaResponse> atualizarStatusTarefa(
            @PathVariable Long id,
            @RequestBody RequisicaoStatusTarefa requisicao
    ) {
        Tarefa atualizada = tarefaService.atualizarStatusTarefa(id, requisicao.status());
        return ResponseEntity.ok(TarefaResponse.de(atualizada));
    }

    // Remover tarefa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerTarefa(@PathVariable Long id) {
        boolean removida = tarefaService.removerTarefa(id);

        if (!removida) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Contar tarefas
    @GetMapping("/count")
    public ResponseEntity<Integer> contarTarefas() {
        return ResponseEntity.ok(tarefaService.contarTarefas());
    }

    // Verificar se está vazio
    @GetMapping("/empty")
    public ResponseEntity<Boolean> estaVazia() {
        return ResponseEntity.ok(tarefaService.estaVazia());
    }
}
