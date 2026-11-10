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
                edgesU.add(p1); edgesV.add(p2);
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
}