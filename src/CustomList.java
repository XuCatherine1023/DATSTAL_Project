public class CustomList {
    private String[] data;
    private int size;

    public CustomList(int capacity) {
        data = new String[capacity];
        size = 0;
    }

    public void add(String item) {
        if (size == data.length) {
            String[] temp = new String[data.length * 2];
            System.arraycopy(data, 0, temp, 0, size);
            data = temp;
        }
        data[size++] = item;
    }

    public String get(int index) {
        return data[index];
    }

    public int size() {
        return size;
    }
}
