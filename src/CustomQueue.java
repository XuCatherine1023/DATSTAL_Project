public class CustomQueue {
    private int[] data;
    private int front;
    private int rear;
    private int count;

    public CustomQueue(int startSize) {
        data = new int[startSize];
        front = 0;
        rear = 0;
        count = 0;
    }

    public void enqueue(int buildingIndex) {
        if (count == data.length) {
            int[] biggerQueue = new int[data.length * 2];
            for (int i = 0; i < count; i++) {
                int oldSlot = (front + i) % data.length;
                biggerQueue[i] = data[oldSlot];
            }
            data = biggerQueue;
            front = 0;
            rear = count;
        }
        data[rear] = buildingIndex;
        rear = (rear + 1) % data.length;
        count++;
    }

    public int dequeue() {
        if (isEmpty()) {
            return -1;
        }
        int removedIndex = data[front];
        front = (front + 1) % data.length;
        count--;
        return removedIndex;
    }

    public boolean isEmpty() {
        return count == 0;
    }
}