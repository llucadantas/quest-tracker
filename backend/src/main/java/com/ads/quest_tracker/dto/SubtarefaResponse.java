package com.ads.quest_tracker.dto;

import com.ads.quest_tracker.model.Subtarefa;

public record SubtarefaResponse(Long id, String title, String description, boolean completed) {
    public static SubtarefaResponse de(Subtarefa subtarefa) {
        return new SubtarefaResponse(
                subtarefa.obterId(),
                subtarefa.obterTitulo(),
                subtarefa.obterDescricao(),
                subtarefa.estaConcluida()
        );
    }
}
