/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //   add(vertex):
    //     graph has 0 / >0 vertices; vertex is new / already present
    //   set(source, target, weight):
    //     weight = 0 / > 0 / < 0 (illegal)
    //     edge exists / does not exist
    //     source and target exist / one or both are new
    //     source == target (self-loop) / source != target
    //     return value: 0 (new edge) / previous weight
    //   remove(vertex):
    //     vertex present / absent
    //     vertex has no edges / incoming edges / outgoing edges / self-loop
    //   vertices():
    //     graph has 0 / 1 / >1 vertices; result cannot be modified
    //   sources(target), targets(source):
    //     vertex absent / has 0 / 1 / >1 edges in that direction;
    //     edges in the other direction are not reported;
    //     returned map does not alias the graph

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // ---- creating a new graph and vertices() ----

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    @Test
    public void testVerticesMultiple() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        graph.add("c");
        assertEquals(Set.of("a", "b", "c"), graph.vertices());
    }

    @Test
    public void testVerticesCannotModifyGraph() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        Set<String> vertices = graph.vertices();
        try {
            vertices.add("b");
        } catch (UnsupportedOperationException e) {
            // an unmodifiable result is acceptable
        }
        assertEquals(Set.of("a"), graph.vertices());
    }

    // ---- add ----

    @Test
    public void testAddNewVertex() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("a"));
        assertEquals(Set.of("a"), graph.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.set("a", "b", 4);
        assertFalse("expected duplicate add to return false", graph.add("a"));
        assertEquals(Set.of("a", "b"), graph.vertices());
        assertEquals("duplicate add must not touch edges", Map.of("b", 4), graph.targets("a"));
    }

    // ---- set ----

    @Test
    public void testSetNewEdgeAddsVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "b", 5));
        assertEquals(Set.of("a", "b"), graph.vertices());
        assertEquals(Map.of("b", 5), graph.targets("a"));
        assertEquals(Map.of("a", 5), graph.sources("b"));
    }

    @Test
    public void testSetNewEdgeExistingVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertEquals(0, graph.set("a", "b", 2));
        assertEquals(Set.of("a", "b"), graph.vertices());
        assertEquals(Map.of("b", 2), graph.targets("a"));
    }

    @Test
    public void testSetUpdatesWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals("expected previous weight", 5, graph.set("a", "b", 7));
        assertEquals(Map.of("b", 7), graph.targets("a"));
        assertEquals(Map.of("a", 7), graph.sources("b"));
    }

    @Test
    public void testSetIsDirected() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        assertEquals(0, graph.set("b", "a", 2));
        assertEquals(Map.of("b", 1), graph.targets("a"));
        assertEquals(Map.of("a", 2), graph.targets("b"));
    }

    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals(5, graph.set("a", "b", 0));
        assertEquals(Collections.emptyMap(), graph.targets("a"));
        assertEquals(Collections.emptyMap(), graph.sources("b"));
        assertEquals("vertices stay after edge removal", Set.of("a", "b"), graph.vertices());
    }

    @Test
    public void testSetZeroNoEdgeDoesNothing() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals(0, graph.set("a", "b", 0));
        assertEquals("zero weight must not add vertices", Set.of("a"), graph.vertices());
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "a", 3));
        assertEquals(Set.of("a"), graph.vertices());
        assertEquals(Map.of("a", 3), graph.targets("a"));
        assertEquals(Map.of("a", 3), graph.sources("a"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetNegativeWeight() {
        emptyInstance().set("a", "b", -1);
    }

    // ---- remove ----

    @Test
    public void testRemoveAbsentVertex() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        assertFalse(graph.remove("c"));
        assertEquals(Set.of("a", "b"), graph.vertices());
        assertEquals(Map.of("b", 1), graph.targets("a"));
    }

    @Test
    public void testRemoveIsolatedVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertTrue(graph.remove("a"));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    @Test
    public void testRemoveVertexRemovesEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);   // outgoing from b's view: incoming
        graph.set("b", "c", 2);   // outgoing from b
        graph.set("b", "b", 3);   // self-loop
        graph.set("a", "c", 4);   // unrelated edge
        assertTrue(graph.remove("b"));
        assertEquals(Set.of("a", "c"), graph.vertices());
        assertEquals(Map.of("c", 4), graph.targets("a"));
        assertEquals(Map.of("a", 4), graph.sources("c"));
        assertEquals(Collections.emptyMap(), graph.targets("b"));
        assertEquals(Collections.emptyMap(), graph.sources("b"));
    }

    // ---- sources and targets ----

    @Test
    public void testSourcesTargetsAbsentVertex() {
        Graph<String> graph = emptyInstance();
        assertEquals(Collections.emptyMap(), graph.sources("x"));
        assertEquals(Collections.emptyMap(), graph.targets("x"));
    }

    @Test
    public void testSourcesMultiple() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "c", 1);
        graph.set("b", "c", 2);
        graph.set("c", "d", 3);   // outgoing edge must not appear
        assertEquals(Map.of("a", 1, "b", 2), graph.sources("c"));
    }

    @Test
    public void testTargetsMultiple() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("a", "c", 2);
        graph.set("d", "a", 3);   // incoming edge must not appear
        assertEquals(Map.of("b", 1, "c", 2), graph.targets("a"));
    }

    @Test
    public void testSourcesTargetsNoAliasing() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        Map<String, Integer> targets = graph.targets("a");
        Map<String, Integer> sources = graph.sources("b");
        try {
            targets.put("z", 9);
            sources.put("z", 9);
        } catch (UnsupportedOperationException e) {
            // an unmodifiable result is acceptable
        }
        assertEquals(Map.of("b", 1), graph.targets("a"));
        assertEquals(Map.of("a", 1), graph.sources("b"));
        assertEquals(Set.of("a", "b"), graph.vertices());
    }
}
