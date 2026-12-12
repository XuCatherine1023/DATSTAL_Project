public class Graph {
    public int[][] distances;
    public String[][] routes;
    public int buildingCount;

    // creates the distance and route tables for all buildings
    public Graph(int buildingCount) {
        this.buildingCount = buildingCount;
        distances = new int[buildingCount][buildingCount];
        routes = new String[buildingCount][buildingCount];
    }

    // adds a two-way road between two buildings
    public void addRoad(int first, int second, int meters, String pathText) {
        // ignore invalid indexes or self-loops
        if (first < 0 || second < 0 || first >= buildingCount
                || second >= buildingCount || first == second) {
            return;
        }

        // save road if none exists yet or if the new one is shorter
        if (distances[first][second] == 0
                || meters < distances[first][second]) {
            distances[first][second] = meters;
            distances[second][first] = meters;
            routes[first][second] = pathText;
            routes[second][first] = reverseWaypoints(pathText);
        }
    }

    // flips the walkway directions for going the opposite way
    private String reverseWaypoints(String pathText) {
        if (pathText == null || pathText.isEmpty()) {
            return "Campus_Walkway";
        }

        String[] steps = pathText.split(">");
        String reversed = "";
        for (int i = steps.length - 1; i >= 0; i--) {
            reversed = reversed + steps[i];
            if (i > 0) {
                reversed = reversed + ">";
            }
        }
        return reversed;
    }

    // returns true if there is a direct road between the two buildings
    public boolean hasRoad(int first, int second) {
        return distances[first][second] > 0;
    }

    // returns the distance in meters between two buildings
    public int getDistance(int first, int second) {
        return distances[first][second];
    }

    // returns the walkway text, or default if none was saved
    public String getRoute(int first, int second) {
        if (routes[first][second] == null) {
            return "Campus_Walkway";
        }

        return routes[first][second];
    }
}a