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

    // asks user for start and end buildings then runs BFS and Dijkstra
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

        boolean found = runBFS(start, end);
        if (found) {
            runDijkstra(start, end);
        }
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
        printRouteSummary(reversePath, length);
        return true;
    }

    // Dijkstra algorithm to find the shortest distance in meters
    private static void runDijkstra(int start, int end) {
        int total = campusGraph.buildingCount;
        int[] shortestMeters = new int[total];
        boolean[] visited = new boolean[total];
        int[] parentBuilding = new int[total];
        int maxDistance = 999999999;

        for (int i = 0; i < total; i++) {
            shortestMeters[i] = maxDistance;
            visited[i] = false;
            parentBuilding[i] = -1;
        }

        shortestMeters[start] = 0;

        // pick the closest unvisited building each round
        for (int round = 0; round < total - 1; round++) {
            int closest = -1;
            int minMeters = maxDistance;

            for (int i = 0; i < total; i++) {
                if (!visited[i] && shortestMeters[i] < minMeters) {
                    minMeters = shortestMeters[i];
                    closest = i;
                }
            }

            if (closest == -1) {
                break;
            }

            visited[closest] = true;

            // check neighbors and update shorter paths
            for (int next = 0; next < total; next++) {
                int roadMeters = campusGraph.getDistance(closest, next);
                if (!visited[next] && roadMeters > 0) {
                    int newMeters = shortestMeters[closest] + roadMeters;
                    if (newMeters < shortestMeters[next]) {
                        shortestMeters[next] = newMeters;
                        parentBuilding[next] = closest;
                    }
                }
            }
        }

        if (shortestMeters[end] == maxDistance) {
            return;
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

        System.out.println("\n--- Shortest Distance Route (Dijkstra) ---");
        printRouteSummary(reversePath, length);
    }

    // prints stops, full walkway directions, and distance per leg
    private static void printRouteSummary(int[] reversePath, int length) {
        System.out.print("Building Stops: ");
        for (int i = length - 1; i >= 0; i--) {
            System.out.print(buildingList.get(reversePath[i]));
            if (i > 0) {
                System.out.print(" -> ");
            }
        }
        System.out.println();

        System.out.print("Full Directions: "
                + buildingList.get(reversePath[length - 1]));
        for (int i = length - 1; i > 0; i--) {
            int from = reversePath[i];
            int to = reversePath[i - 1];
            String rawRoute = campusGraph.getRoute(from, to);
            String arrowRoute = formatArrows(rawRoute);
            System.out.print(" -> " + arrowRoute + " -> "
                    + buildingList.get(to));
        }
        System.out.println();

        int totalMeters = 0;
        System.out.println("Segment Breakdown:");
        for (int i = length - 1; i > 0; i--) {
            int from = reversePath[i];
            int to = reversePath[i - 1];
            int legMeters = campusGraph.getDistance(from, to);
            double legKm = legMeters / 1000.0;
            String arrowRoute = formatArrows(campusGraph.getRoute(from, to));
            totalMeters = totalMeters + legMeters;
            System.out.println("  " + buildingList.get(from) + " -> "
                    + arrowRoute + " -> " + buildingList.get(to)
                    + " (" + legMeters + " m / "
                    + String.format("%.3f", legKm) + " km)");
        }

        double totalKm = totalMeters / 1000.0;
        System.out.println("Number of building stops: " + (length - 1));
        System.out.println("Total distance: " + totalMeters + " meters ("
                + String.format("%.3f", totalKm) + " km)");
    }

    // makes route text easier to read by replacing > and _
    private static String formatArrows(String rawRoute) {
        return rawRoute.replace(">", " -> ").replace("_", " ");
    }
}