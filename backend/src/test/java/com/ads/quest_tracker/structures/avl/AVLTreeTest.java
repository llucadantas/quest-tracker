package com.ads.quest_tracker.structures.avl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - ArvoreAVL")
class AVLTreeTest {
    private ArvoreAVL<Integer> tree;

    @BeforeEach
    void setUp() {
        tree = new ArvoreAVL<>();
    }

    private <T> void assertAVLInvariants(ArvoreAVL<T> avlTree) {
        assertNodeInvariants(avlTree.obterRaiz(), avlTree);
    }

    private <T> void assertNodeInvariants(NoAVL<T> node, ArvoreAVL<T> avlTree) {
        if (node == null) {
            return;
        }

        int leftHeight = avlTree.obterAlturaNo(node.obterEsquerdo());
        int rightHeight = avlTree.obterAlturaNo(node.obterDireito());
        int expectedHeight = 1 + Math.max(leftHeight, rightHeight);

        assertEquals(expectedHeight, node.obterAltura(),
                "Altura do nó " + node.obterValor() + " inconsistente.");

        int balanceFactor = avlTree.obterFatorBalanceamento(node);
        assertTrue(balanceFactor >= -1 && balanceFactor <= 1,
                "Fator de balanceamento do nó " + node.obterValor() + " violado: " + balanceFactor);

        assertNodeInvariants(node.obterEsquerdo(), avlTree);
        assertNodeInvariants(node.obterDireito(), avlTree);
    }

    @Nested
    @DisplayName("Inicialização e Estado Inicial")
    class InitializationTests {
        @Test
        @DisplayName("Árvore recém-criada deve estar vazia com tamanho e altura zero")
        void shouldInitializeEmptyTree() {
            assertTrue(tree.estaVazia());
            assertEquals(0, tree.tamanho());
            assertEquals(0, tree.altura());
            assertNull(tree.obterRaiz());
        }

        @Test
        @DisplayName("Deve permitir inicialização com Comparator customizado")
        void shouldInitializeWithCustomComparator() {
            ArvoreAVL<String> customTree = new ArvoreAVL<>(Comparator.reverseOrder());
            assertTrue(customTree.estaVazia());

            customTree.inserir("alpha");
            customTree.inserir("beta");

            assertEquals("alpha", customTree.obterRaiz().obterValor());
            assertEquals("beta", customTree.obterRaiz().obterEsquerdo().obterValor());
            assertAVLInvariants(customTree);
        }

        @Test
        @DisplayName("Deve rejeitar inicialização com Comparator nulo")
        void shouldThrowExceptionWhenComparatorIsNull() {
            assertThrows(NullPointerException.class, () -> new ArvoreAVL<Integer>(null));
        }

        @Test
        @DisplayName("Deve lançar ClassCastException se elemento não implementar Comparable e não houver Comparator")
        void shouldThrowExceptionWhenElementNotComparable() {
            class ObjetoNaoComparavel {}
            ArvoreAVL<ObjetoNaoComparavel> invalidTree = new ArvoreAVL<>();
            assertThrows(ClassCastException.class, () -> invalidTree.inserir(new ObjetoNaoComparavel()));
        }
    }

    @Nested
    @DisplayName("Operações de Inserção e Política de Duplicados")
    class InsertionTests {
        @Test
        @DisplayName("Deve inserir o primeiro elemento como raiz com altura 1")
        void shouldInsertRootElement() {
            boolean inserted = tree.inserir(50);

            assertTrue(inserted);
            assertFalse(tree.estaVazia());
            assertEquals(1, tree.tamanho());
            assertEquals(1, tree.altura());
            assertNotNull(tree.obterRaiz());
            assertEquals(50, tree.obterRaiz().obterValor());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Deve inserir múltiplos elementos respeitando as propriedades de ordenação")
        void shouldInsertMultipleElements() {
            assertTrue(tree.inserir(50));
            assertTrue(tree.inserir(30));
            assertTrue(tree.inserir(70));

            assertEquals(3, tree.tamanho());
            assertEquals(50, tree.obterRaiz().obterValor());
            assertEquals(30, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(70, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Deve rejeitar elementos duplicados retornando false sem alterar o tamanho")
        void shouldRejectDuplicates() {
            assertTrue(tree.inserir(50));
            assertTrue(tree.inserir(30));
            assertEquals(2, tree.tamanho());

            assertFalse(tree.inserir(50));
            assertFalse(tree.inserir(30));

            assertEquals(2, tree.tamanho());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Deve lançar NullPointerException ao tentar inserir valor nulo")
        void shouldThrowExceptionOnNullInsert() {
            assertThrows(NullPointerException.class, () -> tree.inserir(null));
        }
    }

    @Nested
    @DisplayName("Operações de Busca e Verificação de Existência")
    class SearchTests {
        @BeforeEach
        void populateTree() {
            tree.inserir(50);
            tree.inserir(25);
            tree.inserir(75);
            tree.inserir(10);
            tree.inserir(30);
        }

        @Test
        @DisplayName("Deve encontrar elemento existente usando search e contains")
        void shouldFindExistingElement() {
            assertEquals(25, tree.buscar(25));
            assertTrue(tree.contem(25));
            assertEquals(75, tree.buscar(75));
            assertTrue(tree.contem(75));
        }

        @Test
        @DisplayName("Deve retornar null e false para elemento inexistente")
        void shouldReturnNullForNonExistingElement() {
            assertNull(tree.buscar(999));
            assertFalse(tree.contem(999));
        }

        @Test
        @DisplayName("Deve lançar NullPointerException ao buscar elemento nulo")
        void shouldThrowExceptionOnNullSearch() {
            assertThrows(NullPointerException.class, () -> tree.buscar(null));
            assertThrows(NullPointerException.class, () -> tree.contem(null));
        }
    }

    @Nested
    @DisplayName("Operações de Remoção")
    class DeletionTests {
        @Test
        @DisplayName("Deve retornar false ao tentar remover de árvore vazia")
        void shouldReturnFalseWhenDeletingFromEmptyTree() {
            assertFalse(tree.remover(10));
            assertEquals(0, tree.tamanho());
        }

        @Test
        @DisplayName("Deve retornar false ao tentar remover elemento inexistente")
        void shouldReturnFalseWhenElementNotFound() {
            tree.inserir(50);
            tree.inserir(30);

            assertFalse(tree.remover(100));
            assertEquals(2, tree.tamanho());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Caso 1: Deve remover nó folha corretamente")
        void shouldDeleteLeafNode() {
            tree.inserir(50);
            tree.inserir(20);
            tree.inserir(80);

            assertTrue(tree.remover(20));
            assertEquals(2, tree.tamanho());
            assertFalse(tree.contem(20));
            assertNull(tree.obterRaiz().obterEsquerdo());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Caso 2: Deve remover nó com 1 filho à esquerda")
        void shouldDeleteNodeWithLeftChildOnly() {
            tree.inserir(50);
            tree.inserir(25);
            tree.inserir(75);
            tree.inserir(10);

            assertTrue(tree.remover(25));
            assertEquals(3, tree.tamanho());
            assertFalse(tree.contem(25));
            assertEquals(10, tree.obterRaiz().obterEsquerdo().obterValor());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Caso 2: Deve remover nó com 1 filho à direita")
        void shouldDeleteNodeWithRightChildOnly() {
            tree.inserir(50);
            tree.inserir(25);
            tree.inserir(75);
            tree.inserir(85);

            assertTrue(tree.remover(75));
            assertEquals(3, tree.tamanho());
            assertFalse(tree.contem(75));
            assertEquals(85, tree.obterRaiz().obterDireito().obterValor());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Caso 3: Deve remover nó com 2 filhos substituindo pelo sucessor in-order")
        void shouldDeleteNodeWithTwoChildrenUsingSuccessor() {
            tree.inserir(50);
            tree.inserir(25);
            tree.inserir(75);
            tree.inserir(60);
            tree.inserir(85);
            tree.inserir(65);

            assertTrue(tree.remover(75));
            assertEquals(5, tree.tamanho());
            assertFalse(tree.contem(75));
            assertTrue(tree.contem(60));
            assertTrue(tree.contem(85));
            assertTrue(tree.contem(65));
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Deve remover a raiz com sucesso e atualizar estrutura")
        void shouldDeleteRootNode() {
            tree.inserir(50);
            tree.inserir(25);
            tree.inserir(75);

            assertTrue(tree.remover(50));
            assertEquals(2, tree.tamanho());
            assertFalse(tree.contem(50));
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Alias remove(T) deve funcionar de forma equivalente a delete(T)")
        void shouldSupportRemoveAlias() {
            tree.inserir(100);
            assertTrue(tree.remover(100));
            assertTrue(tree.estaVazia());
        }

        @Test
        @DisplayName("Deve lançar NullPointerException ao tentar remover valor nulo")
        void shouldThrowExceptionOnNullDelete() {
            assertThrows(NullPointerException.class, () -> tree.remover(null));
        }
    }

    @Nested
    @DisplayName("ETAPA 4 - Rotações e Mecanismos de Balanceamento")
    class RotationAndBalancingTests {
        @Test
        @DisplayName("Caso LL: Rotação Simples à Direita na Inserção")
        void shouldExecuteRightRotationLLOnInsert() {
            tree.inserir(30);
            tree.inserir(20);
            tree.inserir(10);

            assertEquals(20, tree.obterRaiz().obterValor());
            assertEquals(10, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(30, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Caso RR: Rotação Simples à Esquerda na Inserção")
        void shouldExecuteLeftRotationRROnInsert() {
            tree.inserir(10);
            tree.inserir(20);
            tree.inserir(30);

            assertEquals(20, tree.obterRaiz().obterValor());
            assertEquals(10, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(30, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Caso LR: Rotação Dupla Esquerda-Direita na Inserção")
        void shouldExecuteDoubleRotationLROnInsert() {
            tree.inserir(30);
            tree.inserir(10);
            tree.inserir(20);

            assertEquals(20, tree.obterRaiz().obterValor());
            assertEquals(10, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(30, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Caso RL: Rotação Dupla Direita-Esquerda na Inserção")
        void shouldExecuteDoubleRotationRLOnInsert() {
            tree.inserir(10);
            tree.inserir(30);
            tree.inserir(20);

            assertEquals(20, tree.obterRaiz().obterValor());
            assertEquals(10, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(30, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Balanceamento após Remoção gerando Rotação LL")
        void shouldRebalanceAfterDeletionTriggeringLL() {
            tree.inserir(50);
            tree.inserir(30);
            tree.inserir(70);
            tree.inserir(20);

            assertTrue(tree.remover(70));

            assertEquals(30, tree.obterRaiz().obterValor());
            assertEquals(20, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(50, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Balanceamento após Remoção gerando Rotação RR")
        void shouldRebalanceAfterDeletionTriggeringRR() {
            tree.inserir(50);
            tree.inserir(30);
            tree.inserir(70);
            tree.inserir(80);

            assertTrue(tree.remover(30));

            assertEquals(70, tree.obterRaiz().obterValor());
            assertEquals(50, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(80, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Balanceamento após Remoção gerando Rotação LR")
        void shouldRebalanceAfterDeletionTriggeringLR() {
            tree.inserir(50);
            tree.inserir(30);
            tree.inserir(70);
            tree.inserir(40);

            assertTrue(tree.remover(70));

            assertEquals(40, tree.obterRaiz().obterValor());
            assertEquals(30, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(50, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Balanceamento após Remoção gerando Rotação RL")
        void shouldRebalanceAfterDeletionTriggeringRL() {
            tree.inserir(50);
            tree.inserir(30);
            tree.inserir(70);
            tree.inserir(60);

            assertTrue(tree.remover(30));

            assertEquals(60, tree.obterRaiz().obterValor());
            assertEquals(50, tree.obterRaiz().obterEsquerdo().obterValor());
            assertEquals(70, tree.obterRaiz().obterDireito().obterValor());
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Deve manter a árvore balanceada após inserções massivas sequenciais")
        void shouldMaintainBalanceOnSequentialMassInsertions() {
            for (int i = 1; i <= 63; i++) {
                assertTrue(tree.inserir(i));
            }

            assertEquals(63, tree.tamanho());
            assertEquals(6, tree.altura());
            assertAVLInvariants(tree);

            for (int i = 1; i <= 30; i++) {
                assertTrue(tree.remover(i));
                assertAVLInvariants(tree);
            }

            assertEquals(33, tree.tamanho());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("Cálculo correto do fator de balanceamento para nós nulos e nós folha")
        void shouldCalculateBalanceFactorCorrectly() {
            assertEquals(0, tree.obterFatorBalanceamento(null));

            tree.inserir(50);
            assertEquals(0, tree.obterFatorBalanceamento(tree.obterRaiz()));

            tree.inserir(30);
            assertEquals(1, tree.obterFatorBalanceamento(tree.obterRaiz()));

            tree.inserir(70);
            assertEquals(0, tree.obterFatorBalanceamento(tree.obterRaiz()));
        }
    }

    @Nested
    @DisplayName("Operações de Consulta de Altura e Limpeza")
    class HeightAndClearTests {
        @Test
        @DisplayName("Altura deve ser atualizada corretamente após inserções e remoções")
        void shouldUpdateHeightCorrectly() {
            assertEquals(0, tree.altura());

            tree.inserir(50);
            assertEquals(1, tree.altura());

            tree.inserir(30);
            assertEquals(2, tree.altura());

            tree.inserir(70);
            assertEquals(2, tree.altura());

            tree.inserir(20);
            assertEquals(3, tree.altura());

            tree.remover(20);
            assertEquals(2, tree.altura());
            assertAVLInvariants(tree);
        }

        @Test
        @DisplayName("clear() deve esvaziar a árvore completamente")
        void shouldClearTree() {
            tree.inserir(10);
            tree.inserir(20);
            tree.inserir(30);
            assertEquals(3, tree.tamanho());

            tree.limpar();

            assertTrue(tree.estaVazia());
            assertEquals(0, tree.tamanho());
            assertEquals(0, tree.altura());
            assertNull(tree.obterRaiz());
            assertFalse(tree.contem(10));
        }
    }

    @Nested
    @DisplayName("ETAPA 5 - Percursos e Operações Auxiliares")
    class TraversalsAndAuxiliaryTests {
        @Test
        @DisplayName("Percursos em árvore vazia devem retornar listas vazias imutáveis")
        void shouldReturnEmptyListsOnEmptyTree() {
            assertTrue(tree.emOrdem().isEmpty());
            assertTrue(tree.preOrdem().isEmpty());
            assertTrue(tree.posOrdem().isEmpty());
            assertTrue(tree.emNivel().isEmpty());
            assertTrue(tree.obterElementosOrdenados().isEmpty());
            assertNull(tree.minimo());
            assertNull(tree.maximo());
            assertNull(tree.obterValorRaiz());
        }

        @Test
        @DisplayName("Deve executar percursos tradicionais com ordem matemática exata")
        void shouldExecuteAllTraversalsAccurately() {
            tree.inserir(50);
            tree.inserir(20);
            tree.inserir(70);
            tree.inserir(10);
            tree.inserir(30);
            tree.inserir(60);
            tree.inserir(80);

            assertEquals(java.util.List.of(10, 20, 30, 50, 60, 70, 80), tree.emOrdem());

            assertEquals(java.util.List.of(50, 20, 10, 30, 70, 60, 80), tree.preOrdem());

            assertEquals(java.util.List.of(10, 30, 20, 60, 80, 70, 50), tree.posOrdem());

            assertEquals(java.util.List.of(50, 20, 70, 10, 30, 60, 80), tree.emNivel());

            assertEquals(tree.emOrdem(), tree.obterElementosOrdenados());
        }

        @Test
        @DisplayName("Deve identificar corretamente os extremos (menor, maior e raiz)")
        void shouldIdentifyMinMaxAndRoot() {
            tree.inserir(40);
            tree.inserir(20);
            tree.inserir(60);
            tree.inserir(5);
            tree.inserir(95);

            assertEquals(5, tree.minimo());
            assertEquals(95, tree.maximo());
            assertEquals(40, tree.obterValorRaiz());
        }

        @Test
        @DisplayName("Listas retornadas pelos percursos devem ser imutáveis e proteger a árvore")
        void returnedListsShouldBeUnmodifiable() {
            tree.inserir(10);
            java.util.List<Integer> list = tree.emOrdem();

            assertThrows(UnsupportedOperationException.class, () -> list.add(999));
        }

        @Test
        @DisplayName("Consultas não devem alterar o tamanho, altura ou estrutura da árvore")
        void queriesShouldNotMutateState() {
            tree.inserir(50);
            tree.inserir(25);
            tree.inserir(75);

            int sizeBefore = tree.tamanho();
            int heightBefore = tree.altura();

            tree.emOrdem();
            tree.preOrdem();
            tree.posOrdem();
            tree.emNivel();
            tree.minimo();
            tree.maximo();
            tree.obterValorRaiz();
            tree.obterElementosOrdenados();

            assertEquals(sizeBefore, tree.tamanho());
            assertEquals(heightBefore, tree.altura());
            assertAVLInvariants(tree);
        }
    }
}
