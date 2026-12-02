package com.ads.quest_tracker.dto;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.StatusTarefa;
import com.ads.quest_tracker.model.Tarefa;

import java.util.List;

public record TarefaResponse(
        Long id,
        String title,
        String description,
        Prioridade priority,
        StatusTarefa status,
        List<SubtarefaResponse> subtasks
) {
    public static TarefaResponse de(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.obterId(),
                tarefa.obterTitulo(),
                tarefa.obterDescricao(),
                tarefa.obterPrioridade(),
                tarefa.obterStatus(),
                tarefa.obterResumoSubtarefas().stream().map(SubtarefaResponse::de).toList()
        );
    }
}
