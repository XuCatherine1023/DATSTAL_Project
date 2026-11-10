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
            places = new CustomList(10);
            CustomList edgesU = new CustomList(20);
            CustomList edgesV = new CustomList(20);
        } catch (FileNotFoundException e) {
            System.out.println("File not found.");
        }
    }
}