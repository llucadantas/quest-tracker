package com.ads.quest_tracker.structures.avl;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.function.ToIntFunction;

public class ArvoreAVL<T> {
    private NoAVL<T> raiz;
    private int tamanho;
    private final Comparator<? super T> comparador;

    public record NoEstruturaAVL<T>(
            T valor,
            int altura,
            int fatorBalanceamento,
            NoEstruturaAVL<T> esquerda,
            NoEstruturaAVL<T> direita
    ) {}

    public record ResultadoBuscaAVL<T>(
            T encontrado,
            List<T> caminhoVisitado
    ) {
        public boolean foiEncontrado() {
            return encontrado != null;
        }
    }

    @SuppressWarnings("unchecked")
    public ArvoreAVL() {
        this((a, b) -> {
            if (!(a instanceof Comparable)) {
                throw new ClassCastException("O elemento fornecido não implementa Comparable e nenhum Comparator foi definido.");
            }
            return ((Comparable<? super T>) a).compareTo(b);
        });
    }

    public ArvoreAVL(Comparator<? super T> comparador) {
        this.comparador = Objects.requireNonNull(comparador, "O comparador não pode ser nulo.");
        this.raiz = null;
        this.tamanho = 0;
    }

    public boolean inserir(T elemento) {
        Objects.requireNonNull(elemento, "O elemento a ser inserido não pode ser nulo.");
        if (raiz == null) {
            comparador.compare(elemento, elemento);
        }
        int tamanhoAnterior = tamanho;
        raiz = inserirRecursivo(raiz, elemento);
        return tamanho > tamanhoAnterior;
    }

    private NoAVL<T> inserirRecursivo(NoAVL<T> no, T elemento) {
        if (no == null) {
            tamanho++;
            return new NoAVL<>(elemento);
        }

        int comparacao = comparador.compare(elemento, no.obterValor());
        if (comparacao < 0) {
            no.definirEsquerdo(inserirRecursivo(no.obterEsquerdo(), elemento));
        } else if (comparacao > 0) {
            no.definirDireito(inserirRecursivo(no.obterDireito(), elemento));
        } else {
            return no;
        }

        return balancear(no);
    }

    public T buscar(T elemento) {
        Objects.requireNonNull(elemento, "O elemento de busca não pode ser nulo.");
        return buscarPor(valor -> comparador.compare(elemento, valor));
    }

    public T buscarPor(ToIntFunction<? super T> comparadorChave) {
        Objects.requireNonNull(comparadorChave, "O comparador de chave não pode ser nulo.");
        NoAVL<T> atual = raiz;
        while (atual != null) {
            int comparacao = comparadorChave.applyAsInt(atual.obterValor());
            if (comparacao < 0) {
                atual = atual.obterEsquerdo();
            } else if (comparacao > 0) {
                atual = atual.obterDireito();
            } else {
                return atual.obterValor();
            }
        }
        return null;
    }

    public ResultadoBuscaAVL<T> buscarComRastreamento(T elemento) {
        Objects.requireNonNull(elemento, "O elemento de busca não pode ser nulo.");
        return buscarComRastreamento(valor -> comparador.compare(elemento, valor));
    }

    public ResultadoBuscaAVL<T> buscarComRastreamento(ToIntFunction<? super T> comparadorChave) {
        Objects.requireNonNull(comparadorChave, "O comparador de chave não pode ser nulo.");
        List<T> caminho = new ArrayList<>();
        NoAVL<T> atual = raiz;
        T encontrado = null;

        while (atual != null) {
            T valorAtual = atual.obterValor();
            caminho.add(valorAtual);
            int comparacao = comparadorChave.applyAsInt(valorAtual);
            if (comparacao < 0) {
                atual = atual.obterEsquerdo();
            } else if (comparacao > 0) {
                atual = atual.obterDireito();
            } else {
                encontrado = valorAtual;
                break;
            }
        }

        return new ResultadoBuscaAVL<>(encontrado, Collections.unmodifiableList(caminho));
    }

    public NoEstruturaAVL<T> exportarEstrutura() {
        return exportarNoRecursivo(raiz);
    }

    private NoEstruturaAVL<T> exportarNoRecursivo(NoAVL<T> no) {
        if (no == null) {
            return null;
        }
        return new NoEstruturaAVL<>(
                no.obterValor(),
                no.obterAltura(),
                obterFatorBalanceamento(no),
                exportarNoRecursivo(no.obterEsquerdo()),
                exportarNoRecursivo(no.obterDireito())
        );
    }

    public boolean contem(T elemento) {
        return buscar(elemento) != null;
    }

    public boolean remover(T elemento) {
        Objects.requireNonNull(elemento, "O elemento a ser removido não pode ser nulo.");
        int tamanhoAnterior = tamanho;
        raiz = removerRecursivo(raiz, elemento);
        return tamanho < tamanhoAnterior;
    }

    private NoAVL<T> removerRecursivo(NoAVL<T> no, T elemento) {
        if (no == null) {
            return null;
        }

        int comparacao = comparador.compare(elemento, no.obterValor());
        if (comparacao < 0) {
            no.definirEsquerdo(removerRecursivo(no.obterEsquerdo(), elemento));
        } else if (comparacao > 0) {
            no.definirDireito(removerRecursivo(no.obterDireito(), elemento));
        } else {
            if (no.obterEsquerdo() == null) {
                tamanho--;
                return no.obterDireito();
            } else if (no.obterDireito() == null) {
                tamanho--;
                return no.obterEsquerdo();
            }

            NoAVL<T> sucessor = encontrarMenorNo(no.obterDireito());
            no.definirValor(sucessor.obterValor());
            no.definirDireito(removerRecursivo(no.obterDireito(), sucessor.obterValor()));
        }

        return balancear(no);
    }

    private NoAVL<T> encontrarMenorNo(NoAVL<T> no) {
        NoAVL<T> atual = no;
        while (atual.obterEsquerdo() != null) {
            atual = atual.obterEsquerdo();
        }
        return atual;
    }

    public int altura() {
        return obterAlturaNo(raiz);
    }

    public int tamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public void limpar() {
        raiz = null;
        tamanho = 0;
    }

    int obterAlturaNo(NoAVL<T> no) {
        return no == null ? 0 : no.obterAltura();
    }

    void atualizarAltura(NoAVL<T> no) {
        if (no != null) {
            no.definirAltura(1 + Math.max(obterAlturaNo(no.obterEsquerdo()), obterAlturaNo(no.obterDireito())));
        }
    }

    int obterFatorBalanceamento(NoAVL<T> no) {
        return no == null ? 0 : obterAlturaNo(no.obterEsquerdo()) - obterAlturaNo(no.obterDireito());
    }

    NoAVL<T> rotacionarDireita(NoAVL<T> y) {
        NoAVL<T> x = y.obterEsquerdo();
        NoAVL<T> subarvoreT2 = x.obterDireito();

        x.definirDireito(y);
        y.definirEsquerdo(subarvoreT2);

        atualizarAltura(y);
        atualizarAltura(x);

        return x;
    }

    NoAVL<T> rotacionarEsquerda(NoAVL<T> y) {
        NoAVL<T> x = y.obterDireito();
        NoAVL<T> subarvoreT2 = x.obterEsquerdo();

        x.definirEsquerdo(y);
        y.definirDireito(subarvoreT2);

        atualizarAltura(y);
        atualizarAltura(x);

        return x;
    }

    NoAVL<T> rotacionarEsquerdaDireita(NoAVL<T> no) {
        no.definirEsquerdo(rotacionarEsquerda(no.obterEsquerdo()));
        return rotacionarDireita(no);
    }

    NoAVL<T> rotacionarDireitaEsquerda(NoAVL<T> no) {
        no.definirDireito(rotacionarDireita(no.obterDireito()));
        return rotacionarEsquerda(no);
    }

    protected NoAVL<T> balancear(NoAVL<T> no) {
        if (no == null) {
            return null;
        }

        atualizarAltura(no);
        int fatorBalanceamento = obterFatorBalanceamento(no);

        if (fatorBalanceamento > 1) {
            if (obterFatorBalanceamento(no.obterEsquerdo()) < 0) {
                return rotacionarEsquerdaDireita(no);
            }
            return rotacionarDireita(no);
        }

        if (fatorBalanceamento < -1) {
            if (obterFatorBalanceamento(no.obterDireito()) > 0) {
                return rotacionarDireitaEsquerda(no);
            }
            return rotacionarEsquerda(no);
        }

        return no;
    }

    public List<T> emOrdem() {
        List<T> resultado = new ArrayList<>(tamanho);
        emOrdemRecursivo(raiz, resultado);
        return Collections.unmodifiableList(resultado);
    }

    private void emOrdemRecursivo(NoAVL<T> no, List<T> resultado) {
        if (no != null) {
            emOrdemRecursivo(no.obterEsquerdo(), resultado);
            resultado.add(no.obterValor());
            emOrdemRecursivo(no.obterDireito(), resultado);
        }
    }

    public List<T> preOrdem() {
        List<T> resultado = new ArrayList<>(tamanho);
        preOrdemRecursivo(raiz, resultado);
        return Collections.unmodifiableList(resultado);
    }

    private void preOrdemRecursivo(NoAVL<T> no, List<T> resultado) {
        if (no != null) {
            resultado.add(no.obterValor());
            preOrdemRecursivo(no.obterEsquerdo(), resultado);
            preOrdemRecursivo(no.obterDireito(), resultado);
        }
    }

    public List<T> posOrdem() {
        List<T> resultado = new ArrayList<>(tamanho);
        posOrdemRecursivo(raiz, resultado);
        return Collections.unmodifiableList(resultado);
    }

    private void posOrdemRecursivo(NoAVL<T> no, List<T> resultado) {
        if (no != null) {
            posOrdemRecursivo(no.obterEsquerdo(), resultado);
            posOrdemRecursivo(no.obterDireito(), resultado);
            resultado.add(no.obterValor());
        }
    }

    public List<T> emNivel() {
        List<T> resultado = new ArrayList<>(tamanho);
        if (raiz == null) {
            return Collections.unmodifiableList(resultado);
        }

        Queue<NoAVL<T>> fila = new ArrayDeque<>();
        fila.offer(raiz);

        while (!fila.isEmpty()) {
            NoAVL<T> atual = fila.poll();
            resultado.add(atual.obterValor());

            if (atual.obterEsquerdo() != null) {
                fila.offer(atual.obterEsquerdo());
            }
            if (atual.obterDireito() != null) {
                fila.offer(atual.obterDireito());
            }
        }

        return Collections.unmodifiableList(resultado);
    }

    public T minimo() {
        if (raiz == null) {
            return null;
        }
        return encontrarMenorNo(raiz).obterValor();
    }

    public T maximo() {
        if (raiz == null) {
            return null;
        }
        return encontrarMaiorNo(raiz).obterValor();
    }

    private NoAVL<T> encontrarMaiorNo(NoAVL<T> no) {
        NoAVL<T> atual = no;
        while (atual.obterDireito() != null) {
            atual = atual.obterDireito();
        }
        return atual;
    }

    public T obterValorRaiz() {
        return raiz != null ? raiz.obterValor() : null;
    }

    public List<T> obterElementosOrdenados() {
        return emOrdem();
    }

    NoAVL<T> obterRaiz() {
        return raiz;
    }
}
