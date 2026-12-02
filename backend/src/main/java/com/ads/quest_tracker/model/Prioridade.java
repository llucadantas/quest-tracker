package com.ads.quest_tracker.model;

public enum Prioridade {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    URGENT(4);

    private final int nivel;

    Prioridade(int nivel) {
        this.nivel = nivel;
    }

    public int obterNivel() {
        return nivel;
    }
}
