# Where's the Map: DLSU Manila Campus Pathfinder

A console-based Java application created for our DATSTAL term project. This program helps students, faculty, and visitors navigate the De La Salle University (DLSU) Manila campus by finding the path with the fewest building stops (using Breadth-First Search) and the shortest walking distance in meters (using Dijkstra's algorithm).

Instead of relying on Java's built-in collections like `ArrayList` or `LinkedList`, we wrote our own data structures from scratch.

---

## Features

1. **Load the map file:** Reads `map.txt`, extracts all unique campus buildings, and stores bidirectional walkways along with walking distances and step-by-step gate/plaza directions.
2. **Show all places in A-to-Z order:** Displays a numbered alphabetical directory of all loaded campus buildings using a custom Bubble Sort.
3. **Find a path between 2 places:**
   * **Fewest Building Stops (BFS):** Finds the route passing through the minimum number of buildings.
   * **Shortest Walking Distance (Dijkstra):** Finds the route with the lowest total distance in meters, complete with segment-by-segment breakdowns.
4. **Error Handling:** Prevents crashes by catching missing files, invalid building names, disconnected paths, empty files, and invalid menu inputs.

---

## Project Files

* `Main.java` — Handles the user menu, file reading, linear search, bubble sort, BFS, Dijkstra's algorithm, and route display.
* `CustomList.java` — Custom dynamic array used to store unique building names and temporary edge data during file loading.
* `CustomQueue.java` — Custom circular FIFO queue used to explore buildings level-by-level during BFS.
* `Graph.java` — Custom adjacency matrix storing building distances in meters and reversible walkway directions.
* `map.txt` — Text dataset containing 17 DLSU Manila buildings and 67 bidirectional walkways.

---

## How to Compile and Run

### Requirements
* Java Development Kit (JDK 8 or higher)
* Terminal or Command Prompt (or any Java IDE like IntelliJ IDEA / VS Code)

### Steps
1. Make sure all `.java` files (`Main.java`, `CustomList.java`, `CustomQueue.java`, `Graph.java`) and `map.txt` are in the **same root folder**.
2. Open your terminal/command prompt and navigate to the project folder.
3. Compile all Java source files:
   ```bash
   javac *.java
   ```
4. Run the program:
   ```bash
   java Main
   ```

### Quick Walkthrough
1. Choose **`1`** to load the map, then type `map.txt` when prompted.
2. Choose **`2`** to view all 17 DLSU Manila buildings sorted from A to Z.
3. Choose **`3`** to enter a starting building and destination building (for example, `St_La_Salle_Hall` to `Gokongwei_Hall`).
4. Choose **`4`** to exit the program.

---

## Map File Format (`map.txt`)

Each line in `map.txt` follows a 4-column space-separated format:
```text
Place1 Place2 Meters RouteWaypoints
```
* **Place1 & Place2:** Building names written as single tokens using underscores instead of spaces (e.g., `Henry_Sy_Sr_Hall`).
* **Meters:** Positive integer distance between the two buildings.
* **RouteWaypoints:** Landmarks, gates, and walkways separated by `>` (e.g., `Central_Plaza>SJ_Walkway`). All roads are treated as two-way paths automatically.

---

## Custom Data Structures & Algorithms

* **Dynamic Array (`CustomList.java`):** Wraps a basic `String[]` array and doubles its size automatically whenever capacity is reached.
* **Circular Queue (`CustomQueue.java`):** Uses `front`, `rear`, and `count` pointers with modulo wrap-around to maintain FIFO order for BFS.
* **Adjacency Matrix (`Graph.java`):** Stores symmetric walking distances (`int[][]`) and route descriptions (`String[][]`), reversing waypoint sequences automatically for return trips.
* **Algorithms (`Main.java`):**
  * **Linear Search:** Matches user-entered building names to their list index (case-insensitive).
  * **Bubble Sort:** Sorts building names alphabetically for Option 2.
  * **Breadth-First Search (BFS):** Explores layer-by-layer using `CustomQueue` and backtracks via a parent array to guarantee the fewest stops.
  * **Dijkstra's Algorithm:** Computes the shortest walking distance in meters between buildings.

---

## Team Contributions

All three members collaborated on `Main.java`, debugged edge cases together, and co-wrote the project documentation.

* **Denise:** Built `CustomList.java` with automatic array resizing, co-developed `CustomQueue.java` with Froilene, and implemented the alphabetical Bubble Sort (`bubbleSortBuildings()` and `showBuildingsAtoZ()`) in `Main.java`.
* **Froilene:** Co-developed `CustomQueue.java` with Denise, co-built `Graph.java` with Xu Catherine, and implemented `runBFS()`, `runDijkstra()`, and `printRouteSummary()` in `Main.java`.
* **Xu Catherine:** Created and verified the DLSU Manila dataset in `map.txt`, co-built `Graph.java` with Froilene, and implemented `loadMapFile()` and case-insensitive Linear Search (`findBuildingIndex()`) in `Main.java`.

---

## Notes & Acknowledgments
* Built strictly using standard Java arrays, strings, and `Scanner` I/O without pre-built collection frameworks.
* Campus building names, gates, and walkway routes are based on the DLSU Manila campus layout.
