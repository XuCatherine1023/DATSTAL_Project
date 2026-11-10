public class CustomQueue {
    private int[] data;
    private int head, tail, size;

    public CustomQueue(int capacity) {
        data = new int[capacity];
        head = 0; tail = 0; size = 0;
    }

    public void enqueue(int item) {
        data[tail++] = item;
        size++;
    }

    public int dequeue() {
        size--;
        return data[head++];
    }

    public boolean isEmpty() { return size == 0; }
}
