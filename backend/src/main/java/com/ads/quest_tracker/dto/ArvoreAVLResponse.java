package com.ads.quest_tracker.dto;

import com.ads.quest_tracker.service.TarefaService;

public record ArvoreAVLResponse(
        int size,
        int height,
        NoArvoreAVLResponse root
) {
    public static ArvoreAVLResponse de(TarefaService.EstruturaArvoreTarefas estrutura) {
        return new ArvoreAVLResponse(
                estrutura.tamanho(),
                estrutura.altura(),
                NoArvoreAVLResponse.de(estrutura.raiz())
        );
    }
}
