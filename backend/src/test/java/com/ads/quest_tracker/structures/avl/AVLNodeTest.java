package com.ads.quest_tracker.structures.avl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - NoAVL")
class AVLNodeTest {

    @Nested
    @DisplayName("Cenários de Inicialização")
    class InitializationTests {

        @Test
        @DisplayName("Deve inicializar um nó folha com altura 1 e filhos nulos")
        void shouldInitializeLeafNodeWithHeightOneAndNullChildren() {
            NoAVL<Integer> node = new NoAVL<>(42);

            assertEquals(42, node.obterValor());
            assertEquals(1, node.obterAltura());
            assertNull(node.obterEsquerdo());
            assertNull(node.obterDireito());
            assertTrue(node.ehFolha());
            assertFalse(node.temEsquerdo());
            assertFalse(node.temDireito());
        }

        @Test
        @DisplayName("Deve inicializar nó com filhos utilizando construtor sobrecarregado")
        void shouldInitializeWithChildren() {
            NoAVL<Integer> leftChild = new NoAVL<>(10);
            NoAVL<Integer> rightChild = new NoAVL<>(30);
            NoAVL<Integer> parent = new NoAVL<>(20, leftChild, rightChild);

            assertEquals(20, parent.obterValor());
            assertEquals(leftChild, parent.obterEsquerdo());
            assertEquals(rightChild, parent.obterDireito());
            assertFalse(parent.ehFolha());
            assertTrue(parent.temEsquerdo());
            assertTrue(parent.temDireito());
        }

        @Test
        @DisplayName("Deve lançar NullPointerException ao instanciar nó com valor nulo")
        void shouldThrowExceptionWhenValueIsNull() {
            assertThrows(NullPointerException.class, () -> new NoAVL<>(null));
        }
    }

    @Nested
    @DisplayName("Cenários de Modificação e Encapsulamento")
    class ModificationTests {

        @Test
        @DisplayName("Deve alterar e recuperar valor corretamente")
        void shouldSetAndGetValue() {
            NoAVL<String> node = new NoAVL<>("inicial");
            node.definirValor("atualizado");

            assertEquals("atualizado", node.obterValor());
        }

        @Test
        @DisplayName("Deve lançar NullPointerException ao definir valor nulo via setter")
        void shouldThrowExceptionWhenSettingNullValue() {
            NoAVL<String> node = new NoAVL<>("valido");
            assertThrows(NullPointerException.class, () -> node.definirValor(null));
        }

        @Test
        @DisplayName("Deve atualizar referências dos filhos esquerdo e direito")
        void shouldUpdateLeftAndRightReferences() {
            NoAVL<Integer> root = new NoAVL<>(50);
            NoAVL<Integer> left = new NoAVL<>(25);
            NoAVL<Integer> right = new NoAVL<>(75);

            root.definirEsquerdo(left);
            assertTrue(root.temEsquerdo());
            assertEquals(left, root.obterEsquerdo());

            root.definirDireito(right);
            assertTrue(root.temDireito());
            assertEquals(right, root.obterDireito());

            assertFalse(root.ehFolha());
        }

        @Test
        @DisplayName("Deve atualizar altura com valor válido")
        void shouldUpdateHeightCorrectly() {
            NoAVL<Integer> node = new NoAVL<>(10);
            node.definirAltura(3);

            assertEquals(3, node.obterAltura());
        }

        @Test
        @DisplayName("Deve lançar IllegalArgumentException para altura inválida (< 1)")
        void shouldThrowExceptionForInvalidHeight() {
            NoAVL<Integer> node = new NoAVL<>(10);

            assertThrows(IllegalArgumentException.class, () -> node.definirAltura(0));
            assertThrows(IllegalArgumentException.class, () -> node.definirAltura(-1));
        }
    }

    @Nested
    @DisplayName("Cenários de Representação em Texto")
    class RepresentationTests {

        @Test
        @DisplayName("toString deve conter informações essenciais do nó")
        void toStringShouldContainEssentialInfo() {
            NoAVL<String> node = new NoAVL<>("teste");
            String repr = node.toString();

            assertTrue(repr.contains("teste"));
            assertTrue(repr.contains("altura=1"));
        }
    }
}
