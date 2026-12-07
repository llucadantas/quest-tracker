package com.ads.quest_tracker.dto;

import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.structures.avl.ArvoreAVL;

import java.util.List;

public record RastreamentoBuscaAVLResponse(
        Long targetId,
        boolean found,
        int comparisons,
        List<Long> visitedIds,
        TarefaResponse task
) {
    public static RastreamentoBuscaAVLResponse de(
            Long targetId,
            ArvoreAVL.ResultadoBuscaAVL<Tarefa> resultado
    ) {
        List<Long> idsVisitados = resultado.caminhoVisitado().stream()
                .map(Tarefa::obterId)
                .toList();
        TarefaResponse tarefa = resultado.foiEncontrado()
                ? TarefaResponse.de(resultado.encontrado())
                : null;

        return new RastreamentoBuscaAVLResponse(
                targetId,
                resultado.foiEncontrado(),
                idsVisitados.size(),
                idsVisitados,
                tarefa
        );
    }
}
