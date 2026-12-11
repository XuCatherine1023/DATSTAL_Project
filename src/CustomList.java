public class CustomList {
    private String[] items;
    private int count;

    public CustomList(int startSize) {
        items = new String[startSize];
        count = 0;
    }

    public void add(String text) {
        if (count == items.length) {
            String[] biggerList = new String[items.length * 2];
            for (int i = 0; i < count; i++) {
                biggerList[i] = items[i];
            }
            items = biggerList;
        }
        items[count] = text;
        count++;
    }

    public String get(int index) {
        if (index < 0 || index >= count) {
            return null;
        }
        return items[index];
    }

    public int size() {
        return count;
    }
}