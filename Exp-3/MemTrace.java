import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

public class MemTrace {

    // ---- object types ----
    static class Point {            // two primitive fields
        int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }
    }

    static class Node {             // primitive + two references
        int value;
        Node next;
        String label;
        Node(int value, String label) { this.value = value; this.label = label; }
    }

    static class Graph {            // holds other objects
        final List<Node> nodes = new ArrayList<>();
        Node head;
        void add(int v) {
            trace("Graph.add(" + v + ")");
            Node n = new Node(v, "n" + v);   // stack: local 'n' -> heap Node
            n.next = head;
            head = n;
            nodes.add(n);
        }
    }

    // keeps the last measured objects alive so jmap can see them
    static Object[] kept;

    // ---- stack tracing ----
    static void trace(String msg) {
        StackTraceElement[] st = Thread.currentThread().getStackTrace();
        // st[0]=getStackTrace, st[1]=trace, st[2]=caller
        int depth = st.length - 1;
        StringBuilder sb = new StringBuilder();
        sb.append("  ".repeat(Math.max(0, depth - 2)));
        sb.append("[stack depth ").append(depth).append("] ").append(msg);
        System.out.println(sb);
    }

    // ---- heap measurement ----
    static long usedHeap() {
        System.gc();
        System.gc();
        Runtime r = Runtime.getRuntime();
        return r.totalMemory() - r.freeMemory();
    }

    static void measure(String label, int count, IntFunction<Object> factory) {
        Object[] keep = new Object[count];
        long before = usedHeap();
        for (int i = 0; i < count; i++) keep[i] = factory.apply(i);
        long after = usedHeap();
        kept = keep;                       // keep alive for jmap
        long bytes = after - before;
        System.out.printf("%-10s  %,8d objects  ~%,6.1f bytes/object (approx)%n",
                label, count, (double) bytes / count);
    }

    public static void main(String[] args) {
        trace("main start");

        System.out.println("\n== Part 1: stack frames and heap references ==");
        Graph g = buildGraph();
        trace("main after buildGraph, graph has " + g.nodes.size() + " nodes");

        System.out.println("\n== Part 2: approximate heap cost per object type ==");
        usedHeap();   // warm-up so the first measurement isn't skewed by startup garbage
        measure("Point", 200_000, i -> new Point(i, i));
        measure("Node", 200_000, i -> new Node(i, "x"));
        measure("int[4]", 200_000, i -> new int[4]);
        System.out.println("(Expected on 64-bit HotSpot with compressed oops: Point ~24 B, Node ~24 B, int[4] ~32 B)");

        System.out.println("\n== Part 3: stack unwinds when methods return ==");
        int result = compute(3);
        System.out.println("result = " + result);
        trace("main end");

        // pause so you can run jmap from another window
        System.out.println("\nPaused. In another window run:  jps -l   then   jmap -histo:live <pid>");
        System.out.println("Press Enter here to exit.");
        new java.util.Scanner(System.in).nextLine();
    }

    static Graph buildGraph() {
        trace("buildGraph start");
        Graph g = new Graph();
        for (int i = 1; i <= 3; i++) g.add(i);
        trace("buildGraph end");
        return g;
    }

    static int compute(int n) {
        trace("compute(" + n + ")");
        if (n == 0) return 0;
        return n + compute(n - 1);
    }
}
