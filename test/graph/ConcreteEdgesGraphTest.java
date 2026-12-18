/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph...
     */

    // Testing strategy for ConcreteEdgesGraph.toString()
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
     * Testing Edge...
     */

    // Testing strategy for Edge
    //   constructor: valid input; null source; null target; negative weight;
    //                weight 0 (boundary, allowed); source == target
    //   getSource, getTarget, getWeight: return constructor values
    //   toString: "source -> target (weight)"

    @Test
    public void testEdgeGetters() {
        Edge edge = new Edge("a", "b", 3);
        assertEquals("a", edge.getSource());
        assertEquals("b", edge.getTarget());
        assertEquals(3, edge.getWeight());
    }

    @Test
    public void testEdgeSelfLoopAndZeroWeight() {
        Edge edge = new Edge("a", "a", 0);
        assertEquals("a", edge.getSource());
        assertEquals("a", edge.getTarget());
        assertEquals(0, edge.getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("a -> b (3)", new Edge("a", "b", 3).toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "b", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("a", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("a", "b", -1);
    }
}
