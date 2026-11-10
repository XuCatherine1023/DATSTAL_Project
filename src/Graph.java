public class Graph {
    public boolean[][] adjMatrix;
    public int numNodes;

    public Graph(int numNodes) {
        this.numNodes = numNodes;
        adjMatrix = new boolean[numNodes][numNodes];
    }

    public void addEdge(int u, int v) {
        adjMatrix[u][v] = true;
        adjMatrix[v][u] = true;
    }
}