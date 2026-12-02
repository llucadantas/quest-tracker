package com.ads.quest_tracker.structures.avl;

import java.util.Objects;

public class NoAVL<T> {
    private T valor;
    private NoAVL<T> esquerdo;
    private NoAVL<T> direito;
    private int altura;

    public NoAVL(T valor) {
        this.valor = Objects.requireNonNull(valor, "O valor do nó não pode ser nulo.");
        this.esquerdo = null;
        this.direito = null;
        this.altura = 1;
    }

    public NoAVL(T valor, NoAVL<T> esquerdo, NoAVL<T> direito) {
        this(valor);
        this.esquerdo = esquerdo;
        this.direito = direito;
    }

    public T obterValor() {
        return valor;
    }

    public void definirValor(T valor) {
        this.valor = Objects.requireNonNull(valor, "O valor do nó não pode ser nulo.");
    }

    public NoAVL<T> obterEsquerdo() {
        return esquerdo;
    }

    public void definirEsquerdo(NoAVL<T> esquerdo) {
        this.esquerdo = esquerdo;
    }

    public NoAVL<T> obterDireito() {
        return direito;
    }

    public void definirDireito(NoAVL<T> direito) {
        this.direito = direito;
    }

    public int obterAltura() {
        return altura;
    }

    public void definirAltura(int altura) {
        if (altura < 1) {
            throw new IllegalArgumentException("A altura do nó deve ser pelo menos 1.");
        }
        this.altura = altura;
    }

    public boolean ehFolha() {
        return this.esquerdo == null && this.direito == null;
    }

    public boolean temEsquerdo() {
        return this.esquerdo != null;
    }

    public boolean temDireito() {
        return this.direito != null;
    }

    @Override
    public String toString() {
        return "NoAVL{" +
                "valor=" + valor +
                ", altura=" + altura +
                ", temEsquerdo=" + temEsquerdo() +
                ", temDireito=" + temDireito() +
                '}';
    }
}
