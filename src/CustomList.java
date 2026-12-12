public class CustomList {
    private String[] items;
    private int count;

    // sets up the array with the starting size
    public CustomList(int startSize) {
        items = new String[startSize];
        count = 0;
    }

    // adds a new string and doubles the array if it gets full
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

    // returns the item at the index, or null if out of bounds
    public String get(int index) {
        if (index < 0 || index >= count) {
            return null;
        }
        return items[index];
    }

    // returns how many items are currently stored
    public int size() {
        return count;
    }
}