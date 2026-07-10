public class CircularQueue {
    private Request[] data;
    private int front;
    private int rear;
    private int size;

    public CircularQueue(int capacity) {
        data = new Request[capacity];
        front = 0;
        rear = -1;
        size = 0;
    }

    public boolean isFull() {
        // TODO 1: Return true when size equals the array capacity.
        return size == data.length;
    }

    public boolean isEmpty() {
        // TODO 2: Return true when the queue has no items.
        return size == 0;
    }

    public boolean enqueue(Request request) {
        // TODO 3: If full, return false.
        // TODO 4: Move rear using modulo arithmetic and insert the request.
        // Formula: rear = (rear + 1) % data.length
        // TODO 5: Increase size and return true.
        if (isFull()) {
            return false;
        }
        rear = (rear + 1) % data.length;
        data[rear] = request;
        size++;
        return true;
    }

    public Request dequeue() {
        // TODO 6: If empty, return null.
        // TODO 7: Save the front item, clear the old slot, move front using modulo, reduce size and return item.
        if (isEmpty()) {
            return null;
        }
        Request request = data[front];
        data[front] = null;
        front = (front + 1) % data.length;
        size--;
        return request;
    }

    public Request peek() {
        // TODO 8: Return the front request without removing it.
        if (isEmpty()) {
            return null;
        }
        return data[front];
    }

    public int size() {
        return size;
    }

    public int frontIndex() {
        return front;
    }

    public int rearIndex() {
        return rear;
    }

    @Override
public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("[");
    for (int i = 0; i < size; i++) {
        int idx = (front + i) % data.length;
        sb.append(data[idx]);
        if (i < size - 1) {
            sb.append(", ");
        }
    }
    sb.append("]");
    return sb.toString();
}

}
