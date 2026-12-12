public class CustomQueue {
    private int[] data;
    private int front;
    private int rear;
    private int count;

    // initializes an empty circular queue
    public CustomQueue(int startSize) {
        data = new int[startSize];
        front = 0;
        rear = 0;
        count = 0;
    }

    // adds an index to the back and resizes the array if full
    public void enqueue(int buildingIndex) {
        if (count == data.length) {
            int[] biggerQueue = new int[data.length * 2];
            // copy elements in order starting from front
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

    // removes and returns the front item, or -1 if empty
    public int dequeue() {
        if (isEmpty()) {
            return -1;
        }
        int removedIndex = data[front];
        front = (front + 1) % data.length;
        count--;
        return removedIndex;
    }

    // checks if the queue has no items
    public boolean isEmpty() {
        return count == 0;
    }
}
