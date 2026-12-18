package graph;

/** Builds the same small graph with both implementations and prints it. */
public class Demo {
    public static void main(String[] args) {
        Graph<String> edges = new ConcreteEdgesGraph();
        Graph<String> verts = new ConcreteVerticesGraph();
        for (Graph<String> g : java.util.List.of(edges, verts)) {
            g.add("A");
            g.set("A", "B", 5);
            g.set("B", "C", 3);
            g.set("A", "C", 7);
            System.out.println("Update A->B to 9, previous weight = " + g.set("A", "B", 9));
            System.out.println("sources(C) = " + new java.util.TreeMap<>(g.sources("C")));
            System.out.println("targets(A) = " + new java.util.TreeMap<>(g.targets("A")));
            System.out.println("remove(B) = " + g.remove("B"));
            System.out.println(g.getClass().getSimpleName() + ":\n" + g + "\n");
        }
    }
}
