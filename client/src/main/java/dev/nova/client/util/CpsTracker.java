package dev.nova.client.util;

import java.util.ArrayDeque;
import java.util.Deque;

/** Son 1 saniyedeki tiklamalari sayar. MouseMixin tarafindan beslenir. */
public final class CpsTracker {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    private CpsTracker() {}

    public static synchronized void click(int glfwButton) {
        long now = System.currentTimeMillis();
        if (glfwButton == 0) LEFT.addLast(now);
        else if (glfwButton == 1) RIGHT.addLast(now);
    }

    public static synchronized int left() { return count(LEFT); }
    public static synchronized int right() { return count(RIGHT); }

    private static int count(Deque<Long> q) {
        long cutoff = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peekFirst() < cutoff) q.pollFirst();
        return q.size();
    }
}
