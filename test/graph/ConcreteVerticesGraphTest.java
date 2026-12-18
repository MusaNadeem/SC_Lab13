/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph...
     */

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   graph has no vertices / vertices but no edges / several edges

    @Test
    public void testToStringEmpty() {
        assertEquals("Vertices: []\nEdges:", emptyInstance().toString());
    }

    @Test
    public void testToStringVerticesNoEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("b");
        graph.add("a");
        assertEquals("Vertices: [a, b]\nEdges:", graph.toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("b", "a", 2);
        graph.set("a", "b", 5);
        assertEquals("Vertices: [a, b]\nEdges:\n  a -> b (5)\n  b -> a (2)", graph.toString());
    }

    /*
     * Testing Vertex...
     */

    // Testing strategy for Vertex
    //   constructor: valid label / null label
    //   setTarget: new target (returns 0) / existing target (returns old weight);
    //              zero or negative weight / null target (illegal)
    //   removeTarget: target present / absent
    //   getTargets: empty / non-empty; result is unmodifiable
    //   toString: label and targets

    @Test
    public void testVertexNew() {
        Vertex v = new Vertex("a");
        assertEquals("a", v.getLabel());
        assertEquals(Collections.emptyMap(), v.getTargets());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    @Test
    public void testVertexSetTargetNewAndUpdate() {
        Vertex v = new Vertex("a");
        assertEquals(0, v.setTarget("b", 4));
        assertEquals(4, v.setTarget("b", 6));
        assertEquals(Map.of("b", 6), v.getTargets());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexSetTargetZeroWeight() {
        new Vertex("a").setTarget("b", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexSetTargetNullTarget() {
        new Vertex("a").setTarget(null, 1);
    }

    @Test
    public void testVertexRemoveTarget() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 4);
        assertEquals(4, v.removeTarget("b"));
        assertEquals(0, v.removeTarget("b"));
        assertEquals(Collections.emptyMap(), v.getTargets());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testVertexGetTargetsUnmodifiable() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 1);
        v.getTargets().put("c", 2);
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("a");
        v.setTarget("c", 2);
        v.setTarget("b", 5);
        assertEquals("a -> {b=5, c=2}", v.toString());
    }
}
