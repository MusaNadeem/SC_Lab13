package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph<String> that stores the vertices in a set and
 * the edges as a list of immutable Edge objects.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertices are
    //     the labels in vertices, with an edge from e.getSource() to
    //     e.getTarget() of weight e.getWeight() for every e in edges
    // Representation invariant:
    //   vertices and edges are non-null and contain no null elements
    //   every edge's source and target are in vertices
    //   every edge has weight > 0
    //   no two edges have the same (source, target) pair
    // Safety from rep exposure:
    //   both fields are private and final;
    //   vertices() returns an unmodifiable view, so clients cannot change it;
    //   sources() and targets() return new maps built on each call;
    //   Edge is immutable, so edges can be shared without risk;
    //   String labels are immutable.

    /** Create an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert vertices != null && edges != null;
        Set<String> pairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource()) : "unknown source " + e;
            assert vertices.contains(e.getTarget()) : "unknown target " + e;
            assert e.getWeight() > 0 : "zero-weight edge " + e;
            assert pairs.add(e.getSource() + "\0" + e.getTarget()) : "duplicate " + e;
        }
    }

    @Override
    public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int previous = 0;
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                edges.remove(i);
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(vertices);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * @return the vertices in sorted order, then one edge per line in the
     *         form "source -> target (weight)", e.g.
     *         "Vertices: [a, b]\nEdges:\n  a -> b (5)"
     */
    @Override
    public String toString() {
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);
        List<String> lines = new ArrayList<>();
        for (Edge e : edges) {
            lines.add("  " + e);
        }
        Collections.sort(lines);
        StringBuilder sb = new StringBuilder("Vertices: " + sortedVertices + "\nEdges:");
        for (String line : lines) {
            sb.append('\n').append(line);
        }
        return sb.toString();
    }
}

/**
 * Immutable. A directed, weighted edge from a source vertex to a target
 * vertex, used by ConcreteEdgesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the edge source -> target with the
    //     given weight
    // Representation invariant:
    //   source and target are non-null, weight >= 0
    // Safety from rep exposure:
    //   all fields are private and final; String and int are immutable,
    //   so the getters return values clients cannot use to change the edge.

    /**
     * Create an edge.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null
     * @param weight weight of the edge, nonnegative
     * @throws IllegalArgumentException if source or target is null or weight
     *         is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert source != null && target != null && weight >= 0;
    }

    /** @return the label of the source vertex */
    public String getSource() {
        return source;
    }

    /** @return the label of the target vertex */
    public String getTarget() {
        return target;
    }

    /** @return the weight of the edge */
    public int getWeight() {
        return weight;
    }

    /** @return the edge as "source -> target (weight)" */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
