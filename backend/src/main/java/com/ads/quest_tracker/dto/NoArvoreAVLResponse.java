package com.ads.quest_tracker.dto;

import com.ads.quest_tracker.model.Tarefa;
import com.ads.quest_tracker.structures.avl.ArvoreAVL;

public record NoArvoreAVLResponse(
        TarefaResponse value,
        int height,
        int balanceFactor,
        NoArvoreAVLResponse left,
        NoArvoreAVLResponse right
) {
    public static NoArvoreAVLResponse de(ArvoreAVL.NoEstruturaAVL<Tarefa> no) {
        if (no == null) {
            return null;
        }
        return new NoArvoreAVLResponse(
                TarefaResponse.de(no.valor()),
                no.altura(),
                no.fatorBalanceamento(),
                de(no.esquerda()),
                de(no.direita())
        );
    }
}
