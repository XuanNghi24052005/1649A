import java.util.LinkedList;
import java.util.Queue;

public class FIFOQueue<T> {
    private final Queue<T> q = new LinkedList<>();

    public void enqueue(T x) { q.add(x); }
    public T dequeue() {
        if (q.isEmpty()) throw new RuntimeException("Queue underflow");
        return q.remove();
    }
    public T front() {
        if (q.isEmpty()) throw new RuntimeException("Queue underflow");
        return q.element();
    }
    public boolean isEmpty() { return q.isEmpty(); }
    public int size() { return q.size(); }
}
