package com.ads.quest_tracker.controller;

import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.service.FilaExecucaoService;
import com.ads.quest_tracker.service.TarefaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/execution-queue")
public class FilaExecucaoController {

    private final FilaExecucaoService filaExecucaoService;
    private final TarefaService tarefaService;

    public FilaExecucaoController(
            FilaExecucaoService filaExecucaoService,
            TarefaService tarefaService
    ) {
        this.filaExecucaoService = filaExecucaoService;
        this.tarefaService = tarefaService;
    }

    // Adicionar tarefa à fila
    @PostMapping("/{taskId}")
    public ResponseEntity<Void> enfileirarTarefa(
            @PathVariable("taskId") Long tarefaId
    ) {
        Tarefa tarefa = tarefaService.obterTarefaPorId(tarefaId);

        filaExecucaoService.enfileirarTarefa(tarefa);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Consultar próxima tarefa
    @GetMapping("/next")
    public ResponseEntity<Tarefa> espiarProximaTarefa() {
        if (!filaExecucaoService.existemTarefasPendentes()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(filaExecucaoService.espiarProximaTarefa());
    }

    // Executar próxima tarefa
    @PostMapping("/execute")
    public ResponseEntity<Tarefa> executarProximaTarefa() {
        if (!filaExecucaoService.existemTarefasPendentes()) {
            return ResponseEntity.noContent().build();
        }

        Tarefa executada = filaExecucaoService.executarProximaTarefa();

        return ResponseEntity.ok(executada);
    }

    // Listar tarefas na fila
    @GetMapping
    public ResponseEntity<List<Tarefa>> listarTarefasNaFila() {
        return ResponseEntity.ok(
                filaExecucaoService.listarTarefasNaFila()
        );
    }

    // Consultar quantidade de tarefas
    @GetMapping("/size")
    public ResponseEntity<Integer> tamanhoFila() {
        return ResponseEntity.ok(
                filaExecucaoService.tamanhoFila()
        );
    }

    // Verificar se existem tarefas pendentes
    @GetMapping("/pending")
    public ResponseEntity<Boolean> existemTarefasPendentes() {
        return ResponseEntity.ok(
                filaExecucaoService.existemTarefasPendentes()
        );
    }
}
