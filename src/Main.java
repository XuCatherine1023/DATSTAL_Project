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
                showBuildingsAtoZ();
            } else if (choice.equals("3")) {
                findPath(input);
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

    // copies building names to an array, sorts them, and prints A-Z
    private static void showBuildingsAtoZ() {
        if (buildingList == null || buildingList.size() == 0) {
            System.out.println("Please load the map file first.");
            return;
        }

        String[] sortedNames = new String[buildingList.size()];
        for (int i = 0; i < buildingList.size(); i++) {
            sortedNames[i] = buildingList.get(i);
        }

        bubbleSortBuildings(sortedNames);

        System.out.println("\nAll Campus Buildings (A-to-Z):");
        for (int i = 0; i < sortedNames.length; i++) {
            System.out.println((i + 1) + ". " + sortedNames[i]);
        }
    }

    // simple bubble sort ignoring uppercase/lowercase
    private static void bubbleSortBuildings(String[] names) {
        int total = names.length;
        for (int pass = 0; pass < total - 1; pass++) {
            for (int i = 0; i < total - pass - 1; i++) {
                if (names[i].compareToIgnoreCase(names[i + 1]) > 0) {
                    String swapName = names[i];
                    names[i] = names[i + 1];
                    names[i + 1] = swapName;
                }
            }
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

    // asks user for start and end buildings then runs pathfinding
    private static void findPath(Scanner input) {
        if (campusGraph == null || buildingList == null
                || buildingList.size() == 0) {
            System.out.println("Please load the map file first.");
            return;
        }

        System.out.print("Enter starting building: ");
        String startName = input.nextLine().trim();
        System.out.print("Enter destination building: ");
        String endName = input.nextLine().trim();

        int start = findBuildingIndex(buildingList, startName);
        int end = findBuildingIndex(buildingList, endName);

        if (start == -1 || end == -1) {
            System.out.println("Error: One or both building names are wrong.");
            return;
        }

        // handle case where start and destination are the same
        if (start == end) {
            System.out.println("\nBuilding Route: " + buildingList.get(start));
            System.out.println("Number of building stops: 0");
            System.out.println("Total distance: 0 meters (0.000 km)");
            return;
        }

        runBFS(start, end);
    }

    // BFS to find the route with the fewest building stops
    private static boolean runBFS(int start, int end) {
        int total = campusGraph.buildingCount;
        CustomQueue buildingQueue = new CustomQueue(total);
        boolean[] visited = new boolean[total];
        int[] parentBuilding = new int[total];

        for (int i = 0; i < total; i++) {
            parentBuilding[i] = -1;
        }

        buildingQueue.enqueue(start);
        visited[start] = true;

        while (!buildingQueue.isEmpty()) {
            int current = buildingQueue.dequeue();
            if (current == end) {
                break;
            }
            for (int next = 0; next < total; next++) {
                if (campusGraph.hasRoad(current, next) && !visited[next]) {
                    visited[next] = true;
                    parentBuilding[next] = current;
                    buildingQueue.enqueue(next);
                }
            }
        }

        if (!visited[end]) {
            System.out.println("Error: There is no path between these places.");
            return false;
        }

        // backtrack from destination to start
        int[] reversePath = new int[total];
        int length = 0;
        int step = end;

        while (step != -1) {
            reversePath[length] = step;
            length++;
            step = parentBuilding[step];
        }

        System.out.println("\n--- Fewest Building Stops Route (BFS) ---");
        System.out.print("Building Stops: ");
        for (int i = length - 1; i >= 0; i--) {
            System.out.print(buildingList.get(reversePath[i]));
            if (i > 0) {
                System.out.print(" -> ");
            }
        }
        System.out.println("\nNumber of building stops: " + (length - 1));
        return true;
    }
}