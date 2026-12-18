package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph<String> that stores a list of mutable Vertex
 * objects, each of which records its own outgoing edges.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertices are
    //     v.getLabel() for every v in vertices, with an edge from v to t of
    //     weight w for every entry (t, w) in v.getTargets()
    // Representation invariant:
    //   vertices is non-null and contains no null elements
    //   no two Vertex objects have the same label
    //   every target of every vertex is the label of some vertex in vertices
    //   (each Vertex checks its own weights are > 0)
    // Safety from rep exposure:
    //   the field is private and final;
    //   Vertex is mutable, so Vertex objects are never returned to clients;
    //   vertices(), sources() and targets() return new collections of
    //   immutable Strings and Integers.

    /** Create an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            assert labels.add(v.getLabel()) : "duplicate vertex " + v.getLabel();
        }
        for (Vertex v : vertices) {
            assert labels.containsAll(v.getTargets().keySet()) : "dangling edge from " + v.getLabel();
        }
    }

    /** @return the Vertex with the given label, or null if there is none */
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    /** @return the Vertex with the given label, creating it if needed */
    private Vertex findOrAdd(String label) {
        Vertex v = find(label);
        if (v == null) {
            v = new Vertex(label);
            vertices.add(v);
        }
        return v;
    }

    @Override
    public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int previous;
        if (weight == 0) {
            Vertex s = find(source);
            previous = (s == null) ? 0 : s.removeTarget(target);
        } else {
            Vertex s = findOrAdd(source);
            findOrAdd(target);
            previous = s.setTarget(target, weight);
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return v == null ? new HashMap<>() : new HashMap<>(v.getTargets());
    }

    /**
     * @return the vertices in sorted order, then one edge per line in the
     *         form "source -> target (weight)", e.g.
     *         "Vertices: [a, b]\nEdges:\n  a -> b (5)"
     */
    @Override
    public String toString() {
        List<String> labels = new ArrayList<>();
        List<String> lines = new ArrayList<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
            for (Map.Entry<String, Integer> e : v.getTargets().entrySet()) {
                lines.add("  " + v.getLabel() + " -> " + e.getKey() + " (" + e.getValue() + ")");
            }
        }
        Collections.sort(labels);
        Collections.sort(lines);
        StringBuilder sb = new StringBuilder("Vertices: " + labels + "\nEdges:");
        for (String line : lines) {
            sb.append('\n').append(line);
        }
        return sb.toString();
    }
}

/**
 * Mutable. A labeled vertex together with its outgoing weighted edges, used
 * by ConcreteVerticesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = the vertex named label, with an outgoing edge to
    //     t of weight w for every entry (t, w) in targets
    // Representation invariant:
    //   label is non-null; targets has no null keys and every weight is > 0
    // Safety from rep exposure:
    //   both fields are private and final; getTargets() returns an
    //   unmodifiable view, and the map holds only immutable Strings and
    //   Integers.

    /**
     * Create a vertex with no outgoing edges.
     *
     * @param label the vertex label, not null
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        this.label = label;
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null && e.getValue() > 0;
        }
    }

    /** @return the label of this vertex */
    public String getLabel() {
        return label;
    }

    /** @return an unmodifiable map from each target label to the edge weight */
    public Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(targets);
    }

    /**
     * Add or update the edge from this vertex to target.
     *
     * @param target label of the target, not null
     * @param weight positive weight
     * @return the previous weight, or 0 if there was no such edge
     * @throws IllegalArgumentException if target is null or weight <= 0
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight <= 0) {
            throw new IllegalArgumentException("need non-null target and positive weight");
        }
        Integer previous = targets.put(target, weight);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /**
     * Remove the edge from this vertex to target, if it exists.
     *
     * @param target label of the target
     * @return the previous weight, or 0 if there was no such edge
     */
    public int removeTarget(String target) {
        Integer previous = targets.remove(target);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /** @return the label followed by its outgoing edges, e.g. "a -> {b=5}" */
    @Override
    public String toString() {
        return label + " -> " + new java.util.TreeMap<>(targets);
    }
}
