package com.ads.quest_tracker.structures.linkedlist;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - Node")
class NodeTest {

    @Test
    @DisplayName("Deve inicializar nó com valor e próximo nulo")
    void shouldInitializeNodeWithValueOnly() {
        No<String> node = new No<>("item");

        assertEquals("item", node.obterValor());
        assertNull(node.obterProximo());
        assertFalse(node.temProximo());
    }

    @Test
    @DisplayName("Deve inicializar nó com valor e referência ao próximo nó")
    void shouldInitializeNodeWithValueAndNext() {
        No<String> nextNode = new No<>("proximo");
        No<String> firstNode = new No<>("primeiro", nextNode);

        assertEquals("primeiro", firstNode.obterValor());
        assertEquals(nextNode, firstNode.obterProximo());
        assertTrue(firstNode.temProximo());
    }

    @Test
    @DisplayName("Deve alterar valor e próximo através de setters")
    void shouldUpdateValueAndNextViaSetters() {
        No<Integer> node = new No<>(1);
        node.definirValor(2);
        No<Integer> next = new No<>(3);
        node.definirProximo(next);

        assertEquals(2, node.obterValor());
        assertEquals(next, node.obterProximo());
        assertTrue(node.temProximo());
    }

    @Test
    @DisplayName("toString deve formatar dados do nó adequadamente")
    void toStringShouldFormatNodeData() {
        No<String> node = new No<>("teste");
        String repr = node.toString();

        assertTrue(repr.contains("teste"));
        assertTrue(repr.contains("temProximo=false"));
    }
}
