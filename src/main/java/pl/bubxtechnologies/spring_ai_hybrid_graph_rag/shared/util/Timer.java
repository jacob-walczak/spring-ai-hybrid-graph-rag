package pl.bubxtechnologies.spring_ai_hybrid_graph_rag.shared.util;

public class Timer {

    private long start;

    public static Timer start() {
        Timer t = new Timer();
        t.start = System.currentTimeMillis();
        return t;
    }

    public long elapsedMs() {
        return System.currentTimeMillis() - start;
    }
}
