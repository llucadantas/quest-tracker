package com.ads.quest_tracker.structures.priorityqueue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;

public class FilaDePrioridade<T> {
    private static final int CAPACIDADE_PADRAO = 16;

    private Object[] heap;
    private int tamanho;
    private long proximaSequencia;
    private final Comparator<? super T> comparador;

    private record EntradaHeap<T>(T elemento, long sequencia) {}

    public record NoHeap<T>(int indice, T elemento, long sequencia) {}

    @SuppressWarnings("unchecked")
    public FilaDePrioridade() {
        this((a, b) -> {
            if (!(a instanceof Comparable)) {
                throw new ClassCastException(
                        "O elemento fornecido não implementa Comparable e nenhum Comparator foi definido."
                );
            }
            return ((Comparable<? super T>) a).compareTo(b);
        });
    }

    public FilaDePrioridade(Comparator<? super T> comparador) {
        this.comparador = Objects.requireNonNull(comparador, "O comparador não pode ser nulo.");
        this.heap = new Object[CAPACIDADE_PADRAO];
        this.tamanho = 0;
        this.proximaSequencia = 0L;
    }

    private FilaDePrioridade(FilaDePrioridade<T> origem) {
        this.comparador = origem.comparador;
        this.tamanho = origem.tamanho;
        this.proximaSequencia = origem.proximaSequencia;
        this.heap = Arrays.copyOf(origem.heap, Math.max(origem.tamanho, CAPACIDADE_PADRAO));
    }

    public void inserir(T elemento) {
        Objects.requireNonNull(elemento, "O elemento a ser inserido não pode ser nulo.");
        if (tamanho == 0) {
            comparador.compare(elemento, elemento);
        }

        garantirCapacidade();
        heap[tamanho] = new EntradaHeap<>(elemento, proximaSequencia++);
        subirNoHeap(tamanho);
        tamanho++;
    }

    public T remover() {
        if (estaVazia()) {
            throw new NoSuchElementException("Não é possível remover de uma fila de prioridades vazia.");
        }

        T elementoRaiz = obterEntrada(0).elemento();
        tamanho--;
        heap[0] = (tamanho > 0) ? heap[tamanho] : null;
        heap[tamanho] = null;

        if (tamanho > 0) {
            descerNoHeap(0);
        }

        return elementoRaiz;
    }

    public T espiar() {
        if (estaVazia()) {
            throw new NoSuchElementException("A fila de prioridades está vazia.");
        }
        return obterEntrada(0).elemento();
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public int tamanho() {
        return tamanho;
    }

    public boolean contem(T elemento) {
        if (elemento == null) {
            return false;
        }
        return contemSe(item -> Objects.equals(item, elemento));
    }

    public boolean contemSe(Predicate<? super T> filtro) {
        Objects.requireNonNull(filtro, "O filtro de busca não pode ser nulo.");
        for (int i = 0; i < tamanho; i++) {
            if (filtro.test(obterEntrada(i).elemento())) {
                return true;
            }
        }
        return false;
    }

    public boolean removerSe(Predicate<? super T> filtro) {
        Objects.requireNonNull(filtro, "O filtro de remoção não pode ser nulo.");
        int indiceEscrita = 0;
        for (int indiceLeitura = 0; indiceLeitura < tamanho; indiceLeitura++) {
            EntradaHeap<T> entrada = obterEntrada(indiceLeitura);
            if (!filtro.test(entrada.elemento())) {
                heap[indiceEscrita++] = entrada;
            }
        }

        if (indiceEscrita == tamanho) {
            return false;
        }

        Arrays.fill(heap, indiceEscrita, tamanho, null);
        tamanho = indiceEscrita;

        reorganizarHeap();
        return true;
    }

    public void reorganizarHeap() {
        for (int i = (tamanho / 2) - 1; i >= 0; i--) {
            descerNoHeap(i);
        }
    }

    public void limpar() {
        Arrays.fill(heap, 0, tamanho, null);
        tamanho = 0;
        proximaSequencia = 0L;
    }

    public List<T> listar() {
        if (estaVazia()) {
            return Collections.emptyList();
        }

        List<T> ordenados = new ArrayList<>(tamanho);
        FilaDePrioridade<T> copia = new FilaDePrioridade<>(this);
        while (!copia.estaVazia()) {
            ordenados.add(copia.remover());
        }
        return Collections.unmodifiableList(ordenados);
    }

    public List<NoHeap<T>> exportarHeap() {
        if (estaVazia()) {
            return Collections.emptyList();
        }

        List<NoHeap<T>> snapshot = new ArrayList<>(tamanho);
        for (int i = 0; i < tamanho; i++) {
            EntradaHeap<T> entrada = obterEntrada(i);
            snapshot.add(new NoHeap<>(i, entrada.elemento(), entrada.sequencia()));
        }
        return Collections.unmodifiableList(snapshot);
    }

    private void subirNoHeap(int indice) {
        EntradaHeap<T> alvo = obterEntrada(indice);
        int atual = indice;

        while (atual > 0) {
            int indicePai = (atual - 1) / 2;
            EntradaHeap<T> pai = obterEntrada(indicePai);

            if (compararEntradas(alvo, pai) <= 0) {
                break;
            }

            heap[atual] = pai;
            atual = indicePai;
        }

        heap[atual] = alvo;
    }

    private void descerNoHeap(int indice) {
        EntradaHeap<T> alvo = obterEntrada(indice);
        int atual = indice;
        int metade = tamanho / 2;

        while (atual < metade) {
            int indiceEsquerdo = (2 * atual) + 1;
            int indiceDireito = indiceEsquerdo + 1;

            int indiceMelhorFilho = indiceEsquerdo;
            EntradaHeap<T> melhorFilho = obterEntrada(indiceEsquerdo);

            if (indiceDireito < tamanho) {
                EntradaHeap<T> filhoDireito = obterEntrada(indiceDireito);
                if (compararEntradas(filhoDireito, melhorFilho) > 0) {
                    indiceMelhorFilho = indiceDireito;
                    melhorFilho = filhoDireito;
                }
            }

            if (compararEntradas(alvo, melhorFilho) >= 0) {
                break;
            }

            heap[atual] = melhorFilho;
            atual = indiceMelhorFilho;
        }

        heap[atual] = alvo;
    }

    private void garantirCapacidade() {
        if (tamanho == heap.length) {
            heap = Arrays.copyOf(heap, heap.length * 2);
        }
    }

    private int compararEntradas(EntradaHeap<T> a, EntradaHeap<T> b) {
        int cmp = comparador.compare(a.elemento(), b.elemento());
        if (cmp != 0) {
            return cmp;
        }
        return Long.compare(b.sequencia(), a.sequencia());
    }

    @SuppressWarnings("unchecked")
    private EntradaHeap<T> obterEntrada(int indice) {
        return (EntradaHeap<T>) heap[indice];
    }

    int capacidade() {
        return heap.length;
    }

    boolean ehMaxHeapValido() {
        for (int i = 0; i < tamanho / 2; i++) {
            EntradaHeap<T> pai = obterEntrada(i);
            int indiceEsquerdo = (2 * i) + 1;
            int indiceDireito = indiceEsquerdo + 1;

            if (indiceEsquerdo < tamanho && compararEntradas(pai, obterEntrada(indiceEsquerdo)) < 0) {
                return false;
            }
            if (indiceDireito < tamanho && compararEntradas(pai, obterEntrada(indiceDireito)) < 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return listar().toString();
    }
}
