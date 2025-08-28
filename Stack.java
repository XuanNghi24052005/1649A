import java.util.ArrayList;
import java.util.List;

public class Stack<T> {
    private final List<T> data = new ArrayList<>();

    public void push(T x) { data.add(x); }
    public T pop() {
        if (data.isEmpty()) throw new RuntimeException("Stack underflow");
        return data.remove(data.size() - 1);
    }
    public T peek() {
        if (data.isEmpty()) throw new RuntimeException("Stack underflow");
        return data.get(data.size() - 1);
    }
    public boolean isEmpty() { return data.isEmpty(); }
    public int size() { return data.size(); }
}
