package com.ads.quest_tracker.structures.linkedlist;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class ListaEncadeada<T> implements Iterable<T> {
    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    public ListaEncadeada() {
        this.inicio = null;
        this.fim = null;
        this.tamanho = 0;
    }

    public void adicionar(T elemento) {
        No<T> novoNo = new No<>(elemento);
        if (estaVazia()) {
            inicio = novoNo;
            fim = novoNo;
        } else {
            fim.definirProximo(novoNo);
            fim = novoNo;
        }
        tamanho++;
    }

    public void adicionarNoInicio(T elemento) {
        No<T> novoNo = new No<>(elemento);
        if (estaVazia()) {
            inicio = novoNo;
            fim = novoNo;
        } else {
            novoNo.definirProximo(inicio);
            inicio = novoNo;
        }
        tamanho++;
    }

    public void adicionar(int indice, T elemento) {
        validarPosicaoInsercao(indice);

        if (indice == 0) {
            adicionarNoInicio(elemento);
            return;
        }

        if (indice == tamanho) {
            adicionar(elemento);
            return;
        }

        No<T> anterior = obterNo(indice - 1);
        No<T> novoNo = new No<>(elemento, anterior.obterProximo());
        anterior.definirProximo(novoNo);
        tamanho++;
    }

    public T removerPrimeiro() {
        if (estaVazia()) {
            throw new NoSuchElementException("Não é possível remover de uma lista vazia.");
        }
        return desvincularProximo(null);
    }

    public T removerUltimo() {
        if (estaVazia()) {
            throw new NoSuchElementException("Não é possível remover de uma lista vazia.");
        }
        if (tamanho == 1) {
            return desvincularProximo(null);
        }
        return desvincularProximo(obterNo(tamanho - 2));
    }

    public T remover(int indice) {
        validarIndiceElemento(indice);
        if (indice == 0) {
            return desvincularProximo(null);
        }
        return desvincularProximo(obterNo(indice - 1));
    }

    public boolean remover(T elemento) {
        if (estaVazia()) {
            return false;
        }

        if (Objects.equals(elemento, inicio.obterValor())) {
            desvincularProximo(null);
            return true;
        }

        No<T> atual = inicio;
        while (atual.obterProximo() != null) {
            if (Objects.equals(elemento, atual.obterProximo().obterValor())) {
                desvincularProximo(atual);
                return true;
            }
            atual = atual.obterProximo();
        }

        return false;
    }

    private T desvincularProximo(No<T> anterior) {
        No<T> alvo = (anterior == null) ? inicio : anterior.obterProximo();
        T valorRemovido = alvo.obterValor();

        if (anterior == null) {
            inicio = alvo.obterProximo();
        } else {
            anterior.definirProximo(alvo.obterProximo());
        }

        if (alvo == fim) {
            fim = anterior;
        }

        alvo.definirValor(null);
        alvo.definirProximo(null);
        tamanho--;
        return valorRemovido;
    }

    public T obter(int indice) {
        validarIndiceElemento(indice);
        return obterNo(indice).obterValor();
    }

    public T obterPrimeiro() {
        if (estaVazia()) {
            throw new NoSuchElementException("A lista está vazia.");
        }
        return inicio.obterValor();
    }

    public T obterUltimo() {
        if (estaVazia()) {
            throw new NoSuchElementException("A lista está vazia.");
        }
        return fim.obterValor();
    }

    public boolean contem(T elemento) {
        return indiceDe(elemento) != -1;
    }

    public int indiceDe(T elemento) {
        int indice = 0;
        for (No<T> atual = inicio; atual != null; atual = atual.obterProximo()) {
            if (Objects.equals(elemento, atual.obterValor())) {
                return indice;
            }
            indice++;
        }
        return -1;
    }

    public int tamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public void limpar() {
        No<T> atual = inicio;
        while (atual != null) {
            No<T> proximo = atual.obterProximo();
            atual.definirValor(null);
            atual.definirProximo(null);
            atual = proximo;
        }
        inicio = null;
        fim = null;
        tamanho = 0;
    }

    private void validarIndiceElemento(int indice) {
        if (indice < 0 || indice >= tamanho) {
            throw new IndexOutOfBoundsException("Índice inválido: " + indice + ", Tamanho atual: " + tamanho);
        }
    }

    private void validarPosicaoInsercao(int indice) {
        if (indice < 0 || indice > tamanho) {
            throw new IndexOutOfBoundsException("Posição inválida para inserção: " + indice + ", Tamanho atual: " + tamanho);
        }
    }

    private No<T> obterNo(int indice) {
        No<T> atual = inicio;
        for (int i = 0; i < indice; i++) {
            atual = atual.obterProximo();
        }
        return atual;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private No<T> atual = inicio;

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("Fim da iteração da lista encadeada.");
                }
                T valor = atual.obterValor();
                atual = atual.obterProximo();
                return valor;
            }
        };
    }

    @Override
    public String toString() {
        if (estaVazia()) {
            return "[]";
        }

        StringBuilder texto = new StringBuilder("[");
        No<T> atual = inicio;
        while (atual != null) {
            texto.append(atual.obterValor());
            if (atual.obterProximo() != null) {
                texto.append(", ");
            }
            atual = atual.obterProximo();
        }
        texto.append("]");
        return texto.toString();
    }
}
