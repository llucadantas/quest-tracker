package com.ads.quest_tracker.dto;

import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.structures.priorityqueue.FilaDePrioridade;

public record NoHeapResponse(
        int index,
        long sequence,
        TarefaResponse task
) {
    public static NoHeapResponse de(FilaDePrioridade.NoHeap<Tarefa> no) {
        return new NoHeapResponse(
                no.indice(),
                no.sequencia(),
                TarefaResponse.de(no.elemento())
        );
    }
}
