public class Graph {
    public int[][] distances;
    public String[][] routes;
    public int buildingCount;

    public Graph(int buildingCount) {
        this.buildingCount = buildingCount;
        distances = new int[buildingCount][buildingCount];
        routes = new String[buildingCount][buildingCount];
    }

    public void addRoad(int first, int second, int meters, String pathText) {
        if (first < 0 || second < 0 || first >= buildingCount
                || second >= buildingCount || first == second) {
            return;
        }

        if (distances[first][second] == 0
                || meters < distances[first][second]) {
            distances[first][second] = meters;
            distances[second][first] = meters;
            routes[first][second] = pathText;
            routes[second][first] = reverseWaypoints(pathText);
        }
    }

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

    public boolean hasRoad(int first, int second) {
        return distances[first][second] > 0;
    }

    public int getDistance(int first, int second) {
        return distances[first][second];
    }

    public String getRoute(int first, int second) {
        if (routes[first][second] == null) {
            return "Campus_Walkway";
        }

        return routes[first][second];
    }
}