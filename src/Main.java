import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {
    static CustomList places;
    static Graph campusGraph;

    private static void loadMap(Scanner sc) {
        System.out.print("Enter filename: ");
        String filename = sc.nextLine();
        try {
            Scanner fileSc = new Scanner(new File(filename));
            places = new CustomList(10); // Reset places list on new load
            CustomList edgesU = new CustomList(20);
            CustomList edgesV = new CustomList(20);

            while (fileSc.hasNext()) {
                String p1 = fileSc.next();
                String p2 = fileSc.next();
                edgesU.add(p1);
                edgesV.add(p2);
                if (linearSearch(p1) == -1) places.add(p1);
                if (linearSearch(p2) == -1) places.add(p2);
            }
            fileSc.close();

            campusGraph = new Graph(places.size());
            for (int i = 0; i < edgesU.size(); i++) {
                int u = linearSearch(edgesU.get(i));
                int v = linearSearch(edgesV.get(i));
                campusGraph.addEdge(u, v);
            }
            System.out.println("Map loaded successfully!");
        } catch (FileNotFoundException e) {
            System.out.println("File not found.");
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n----- Where's the Map?: Your interactive pathfinder for lost Lasallians -----");
            System.out.println("A. Load the map file");
            System.out.println("B. Show all places in A-to-Z order");
            System.out.println("C. Find a path between 2 places");
            System.out.println("D. Quit");
            System.out.println("-----------------------------------------------------------------------------");
            System.out.print("Enter your choice: ");
            String choice = sc.nextLine();

            if (choice.equals("A")) loadMap(sc);
            else if (choice.equals("B")) sortAndPrintPlaces();
            else if (choice.equals("C")) findPathMenu(sc);
            else if (choice.equals("D")) break;
            else System.out.println("Invalid choice!");
        }
        sc.close();
    }

    private static void sortAndPrintPlaces() {
        if (places == null || places.size() == 0) {
            System.out.println("Load map first.");
            return;
        }

        String[] arr = new String[places.size()];
        for (int i = 0; i < places.size(); i++) arr[i] = places.get(i);
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = 0; j < arr.length - i - 1; j++) {
                if (arr[j].compareToIgnoreCase(arr[j + 1]) > 0) {
                    String temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
        System.out.println("\nPlaces (A-Z):");
        for (String s : arr) System.out.println(s);
    }

    private static int linearSearch(String name) {
        if (places == null) return -1;
        for (int i = 0; i < places.size(); i++) {
            if (places.get(i).equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    private static void findPathMenu(Scanner sc) {
        if (campusGraph == null) {
            System.out.println("Please load the map first.");
            return;
        }
        System.out.print("Start place: ");
        String start = sc.nextLine();
        System.out.print("Destination: ");
        String end = sc.nextLine();
        int s = linearSearch(start);
        int e = linearSearch(end);

        if (s == -1 || e == -1) {
            System.out.println("One or both place names are wrong.");
            return;
        }
        if (s == e) {
            System.out.println("Path: " + places.get(s) + "\nNumber of stops: 0");
            return;
        }
        CustomQueue q = new CustomQueue(places.size());
        int[] parent = new int[campusGraph.numNodes];
        boolean[] visited = new boolean[campusGraph.numNodes];
        for (int i = 0; i < parent.length; i++) parent[i] = -1;

        q.enqueue(s);
        visited[s] = true;

        while (!q.isEmpty()) {
            int curr = q.dequeue();
            if (curr == e) break;
            for (int i = 0; i < campusGraph.numNodes; i++) {
                if (campusGraph.adjMatrix[curr][i] && !visited[i]) {
                    visited[i] = true;
                    parent[i] = curr;
                    q.enqueue(i);
                }
            }
        }

        if (!visited[e]) {
            System.out.println("There is no path between these two places.");
            return;
        }
        CustomList path = new CustomList(places.size());
        int curr = e;
        while (curr != -1) {
            path.add(places.get(curr));
            curr = parent[curr];
        }
        System.out.print("Path: ");
        for (int i = path.size() - 1; i >= 0; i--) {
            System.out.print(path.get(i) + (i == 0 ? "" : " -> "));
        }
        System.out.println("\nNumber of stops: " + (path.size() - 1));
    }
}
