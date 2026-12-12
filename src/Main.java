import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {
    static CustomList buildingList;
    static Graph campusGraph;

    // main menu loop
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== DLSU Manila Campus Map Finder ===");
            System.out.println("1. Load the map file");
            System.out.println("2. Show all places in A-to-Z order");
            System.out.println("3. Find a path between 2 places");
            System.out.println("4. Quit");
            System.out.println("=====================================");
            System.out.print("Enter your choice (1-4): ");
            String choice = input.nextLine().trim();

            if (choice.equals("1")) {
                loadMapFile(input);
            } else if (choice.equals("2")) {
                sortAndPrintPlaces();
            } else if (choice.equals("3")) {
                findPathMenu(input);
            } else if (choice.equals("4")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice. Enter 1 to 4.");
            }
        }
        input.close();
    }

    // reads the map file and loads buildings, meters, and waypoints
    private static void loadMapFile(Scanner input) {
        System.out.print("Enter map filename: ");
        String fileName = input.nextLine().trim();

        try {
            Scanner fileScanner = new Scanner(new File(fileName));
            CustomList tempBuildings = new CustomList(40);
            CustomList fromList = new CustomList(80);
            CustomList toList = new CustomList(80);
            CustomList meterList = new CustomList(80);
            CustomList pathList = new CustomList(80);

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                // skip blank lines
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 2) {
                    continue;
                }

                String firstBuilding = parts[0];
                String secondBuilding = parts[1];
                int meters = 1;
                String routeWaypoints = "Campus_Walkway";

                // parse distance if included in the line
                if (parts.length >= 3) {
                    try {
                        meters = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    if (meters <= 0) {
                        continue;
                    }
                }

                // get custom walkway route if present
                if (parts.length >= 4) {
                    routeWaypoints = parts[3];
                }

                fromList.add(firstBuilding);
                toList.add(secondBuilding);
                meterList.add(String.valueOf(meters));
                pathList.add(routeWaypoints);

                if (findBuildingIndex(tempBuildings, firstBuilding) == -1) {
                    tempBuildings.add(firstBuilding);
                }
                if (findBuildingIndex(tempBuildings, secondBuilding) == -1) {
                    tempBuildings.add(secondBuilding);
                }
            }
            fileScanner.close();

            if (tempBuildings.size() == 0) {
                System.out.println("Error: Map file is empty or invalid.");
                return;
            }

            buildingList = tempBuildings;
            campusGraph = new Graph(buildingList.size());

            // connect all roads in the graph
            for (int i = 0; i < fromList.size(); i++) {
                int first = findBuildingIndex(buildingList, fromList.get(i));
                int second = findBuildingIndex(buildingList, toList.get(i));
                int meters = Integer.parseInt(meterList.get(i));
                String routeWaypoints = pathList.get(i);
                campusGraph.addRoad(first, second, meters, routeWaypoints);
            }

            System.out.println("Map loaded! (" + buildingList.size()
                    + " buildings, " + fromList.size() + " roads)");
        } catch (FileNotFoundException e) {
            System.out.println("Error: Map file not found.");
        }
    }

    // linear search for building name, replaces spaces with underscores
    private static int findBuildingIndex(CustomList list, String target) {
        if (list == null || target == null) {
            return -1;
        }
        String cleanTarget = target.trim().replaceAll("\\s+", "_");
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equalsIgnoreCase(cleanTarget)) {
                return i;
            }
        }
        return -1;
    }

    private static void sortAndPrintPlaces() {
        if (buildingList == null || buildingList.size() == 0) {
            System.out.println("Load map first.");
            return;
        }

        String[] arr = new String[buildingList.size()];
        for (int i = 0; i < buildingList.size(); i++) {
            arr[i] = buildingList.get(i);
        }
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
        for (String s : arr) {
            System.out.println(s);
        }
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
        int s = findBuildingIndex(buildingList, start);
        int e = findBuildingIndex(buildingList, end);

        if (s == -1 || e == -1) {
            System.out.println("One or both place names are wrong.");
            return;
        }
        if (s == e) {
            System.out.println("Path: " + buildingList.get(s)
                    + "\nNumber of stops: 0");
            return;
        }
        CustomQueue q = new CustomQueue(buildingList.size());
        int[] parent = new int[campusGraph.buildingCount];
        boolean[] visited = new boolean[campusGraph.buildingCount];
        for (int i = 0; i < parent.length; i++) {
            parent[i] = -1;
        }

        q.enqueue(s);
        visited[s] = true;

        while (!q.isEmpty()) {
            int curr = q.dequeue();
            if (curr == e) {
                break;
            }
            for (int i = 0; i < campusGraph.buildingCount; i++) {
                if (campusGraph.hasRoad(curr, i) && !visited[i]) {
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
        CustomList path = new CustomList(buildingList.size());
        int curr = e;
        while (curr != -1) {
            path.add(buildingList.get(curr));
            curr = parent[curr];
        }
        System.out.print("Path: ");
        for (int i = path.size() - 1; i >= 0; i--) {
            System.out.print(path.get(i) + (i == 0 ? "" : " -> "));
        }
        System.out.println("\nNumber of stops: " + (path.size() - 1));
    }
}
