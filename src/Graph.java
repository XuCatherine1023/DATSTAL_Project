public class Graph {
    public int[][] distances;
    public int buildingCount;

    public Graph(int buildingCount) {
        this.buildingCount = buildingCount;
        distances = new int[buildingCount][buildingCount];
    }

    public void addRoad(int first, int second, int meters) {
        if (first < 0 || second < 0 || first >= buildingCount
                || second >= buildingCount || first == second) {
            return;
        }

        if (distances[first][second] == 0
                || meters < distances[first][second]) {
            distances[first][second] = meters;
            distances[second][first] = meters;
        }
    }

    public boolean hasRoad(int first, int second) {
        return distances[first][second] > 0;
    }

    public int getDistance(int first, int second) {
        return distances[first][second];
    }
}