import java.util.ArrayList;
import java.util.Random;

public class IsacDungeonProcedure {
    static Random rand;

    // If a split ever produces a room smaller than this, it doesn't split and
    //stops the recursive splits. Must be at least 3
    static int minRoomSideLength = 3;

    static int[][] mapOut;

    static int maxRecursiveCalls = 1000;
    static int recursiveCallCount = 0;

    // Used to store the index of every room on the tiles of that room. Walls get -1
    static int[][] roomLabels;

    static int numberOfRooms;

    static int[][] roomPositions;
    static int[][] roomDimensions;

    // Absolute insanity but the idea is: A matrix where each cell has a list of the wall tiles
    //that separate the two connected rooms. The innermost arraylist is null for unconnected rooms
    static ArrayList<ArrayList<ArrayList<int[]>>> adjacencyMatrix;

    public static int[][] generateMap(int ROWS, int COLS, int seed, int mode){
        rand = new Random(seed);

        mapOut = new int[ROWS][COLS];

        // Place border walls
        for(int i = 0; i < COLS; i++){
            mapOut[0][i] = 1;
            mapOut[ROWS-1][i] = 1;
        }

        for(int i = 0; i < ROWS; i++){
            mapOut[i][0] = 1;
            mapOut[i][COLS-1] = 1;
        }

        split(1, 1, COLS-2, ROWS-2);

        labelRooms();

        // Initialize the adjacency matrix with all null arrays
        adjacencyMatrix = new ArrayList<ArrayList<ArrayList<int[]>>>();
        for(int y = 0; y < numberOfRooms; y++){
            adjacencyMatrix.add(new ArrayList<ArrayList<int[]>>());
            for(int x = 0; x < numberOfRooms; x++){
                adjacencyMatrix.get(y).add(null);
            }
        }

        int[][] stepForwardDef = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        int[][] lookWallStepDef = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

        for(int n = 0; n < numberOfRooms; n++){
            int[] loc = roomPositions[n];

            System.out.println("Initial loc: (" + loc[0] + "," + loc[1] + ")");

            for(int i = 0; i < 4; i++){
                // For i 0 and 2 the relevant dimension is x, for 1 and 3 it it y
                int relevantDim = i % 2 == 0 ? roomDimensions[n][0] : roomDimensions[n][1];

                for(int k = 0; k < relevantDim - 1; k++){
                    System.out.println("LOC: " + loc[0] + "," + loc[1]);

                    // Find the neighoring square and determine what room it belongs to
                    int[] lookLoc = loc.clone();

                    lookLoc[0] += lookWallStepDef[i][0] * 2;
                    lookLoc[1] += lookWallStepDef[i][1] * 2;

                    // If statement to check if the place we are looking at is outside the map or a wall, otherwise it should
                    //have a room label
                    if(lookLoc[1] > 0 && lookLoc[1] < roomLabels.length 
                        && lookLoc[0] > 0 && lookLoc[0] < roomLabels[1].length
                        && mapOut[lookLoc[1]][lookLoc[0]] != 1) {
                        int neighborRoomIndex = roomLabels[lookLoc[1]][lookLoc[0]];

                        int index1 = n;
                        int index2 = neighborRoomIndex;

                        if(index1 < index2){
                            int temp = index1;
                            index1 = index2;
                            index2 = temp;
                        }

                        if(adjacencyMatrix.get(index1).get(index2) == null){
                            adjacencyMatrix.get(index1).set(index2, new ArrayList<int[]>());
                        }

                        int[] wallLoc = loc.clone();
                        wallLoc[0] += lookWallStepDef[i][0];
                        wallLoc[1] += lookWallStepDef[i][1];

                        System.out.println("Adding to spot: (" + wallLoc[0] + "," + wallLoc[1] + ") from (" + loc[0] + "," + loc[1] + ")");

                        adjacencyMatrix.get(index1).get(index2).add(wallLoc.clone());
                    }

                    loc[0] += stepForwardDef[i][0];
                    loc[1] += stepForwardDef[i][1];
                }
            }
        }

        if(mode == 0){
            connectRoomsAllAdjacencies();
        } else {
            connectRoomsFullConnectivityOnly();
        }

        return mapOut;
    }

    static int splitTries = 2;

    private static void split(int xStart, int yStart, int xDim, int yDim){
        recursiveCallCount++;
        if(recursiveCallCount >= maxRecursiveCalls) return;

        for(int n = 0; n < splitTries; n++){
            // 0 for horizontal (along x axis), 1 for vertical (along y axis)
            int splitAxis = rand.nextInt(0,2);

            int splitPoint = 0;
            int[] stepDef = {0, 0};
            int splitWallLength = 0;
            int[] wallPointPos = {0, 0};
            int splitDimensionLength = 0;

            //System.out.println("Splitting room: " + xStart + "," + yStart + " --- " + xDim + "," + yDim);

            if(splitAxis == 0){
                splitDimensionLength = yDim;

                if(splitDimensionLength < minRoomSideLength){
                    //System.out.println("Horiz SPLIT REJECTED early");
                    continue;
                }

                splitPoint = rand.nextInt(1, yDim-1);
                stepDef[0] = 1;
                splitWallLength = xDim;
                wallPointPos[0] = xStart;
                wallPointPos[1] = yStart + splitPoint;

                //System.out.println("Test, horiz split " + recursiveCallCount + ": " + splitPoint + " / " + yDim);
            }

            if(splitAxis == 1){
                splitDimensionLength = xDim;

                if(splitDimensionLength < minRoomSideLength){
                    //System.out.println("Vert SPLIT REJECTED early");
                    continue;
                }

                splitPoint = rand.nextInt(1, xDim-1);
                stepDef[1] = 1;
                splitWallLength = yDim;
                wallPointPos[0] = xStart + splitPoint;
                wallPointPos[1] = yStart;

                //System.out.println("Test, vert split " + recursiveCallCount + ": " + splitPoint + " / " + xDim);
            }

            if(splitPoint < minRoomSideLength || splitDimensionLength - splitPoint - 1 < minRoomSideLength) {
                //System.out.println("SPLIT REJECTED late");
                continue;
            }

            for(int i = 0; i < splitWallLength; i++){
                mapOut[wallPointPos[1]][wallPointPos[0]] = 1;
                wallPointPos[0] += stepDef[0];
                wallPointPos[1] += stepDef[1];
            }

            if(splitAxis == 0){
                split(xStart, yStart, xDim, splitPoint);
                split(xStart, yStart + splitPoint + 1, xDim, yDim - splitPoint - 1);
                break;
            }

            if(splitAxis == 1){
                split(xStart, yStart, splitPoint, yDim);
                split(xStart + splitPoint + 1, yStart, xDim - splitPoint - 1, yDim);
                break;
            }
        }

        System.out.println("Split call fully rejected");
    }

    // Labels the rooms of the map in the roomLabels grid, for rooms that are all square with no holes
    //or doors
    public static void labelRooms(){
        roomLabels = new int[mapOut.length][mapOut[0].length];

        // Init all to -2
        for(int y = 0; y < roomLabels.length; y++){
            for(int x = 0; x < roomLabels[0].length; x++){
                roomLabels[y][x] = -2;
            }
        }

        int roomNumber = 0;

        ArrayList<int[]> roomPositionsVec = new ArrayList<int[]>();
        ArrayList<int[]> roomDimensionsVec = new ArrayList<int[]>();

        for(int y = 0; y < roomLabels.length; y++){
            for(int x = 0; x < roomLabels[0].length; x++){
                //System.out.println("Maybe running tile: (" + x + "," + y + ")");

                // If the tile does not have the initial value of -2, it has already
                //been touched and we continue
                if(roomLabels[y][x] != -2){
                    continue;
                }

                if(mapOut[y][x] == 1){
                    roomLabels[y][x] = -1;
                    continue;
                }

                int[] loc = {x, y};

                int count = 0;
                while(mapOut[loc[1]][loc[0]] != 1){
                    //System.out.println("X step: (" + loc[0] + "," + loc[1] + ")");
                    count++;
                    loc[0] += 1;
                }

                int dimX = count;
                loc[0] = x;

                count = 0;
                while(mapOut[loc[1]][loc[0]] != 1){
                    //System.out.println("Y step: (" + loc[0] + "," + loc[1] + ")");
                    count++;
                    loc[1] += 1;
                }

                int dimY = count;

                //We have acquired the dimensions of the room, now we set all tiles within to belong to that room¨
                for(int y0 = y; y0 < y + dimY; y0++){
                    for(int x0 = x; x0 < x + dimX; x0++){
                        roomLabels[y0][x0] = roomNumber;
                    }
                }

                //System.out.println("Ran for tile: (" + x + "," + y + ")");

                int[] roomPos = {x, y};
                int[] roomDim = {dimX, dimY};
                roomPositionsVec.add(roomPos.clone());
                roomDimensionsVec.add(roomDim.clone());

                roomNumber++;
            }
        }

        System.out.println("Room labeling complete, " + roomNumber + " rooms");

        numberOfRooms = roomNumber;

        roomPositions = new int[roomPositionsVec.size()][2];
        for(int i = 0; i < roomPositionsVec.size(); i++){
            roomPositions[i] = roomPositionsVec.get(i).clone();
        }

        roomDimensions = new int[roomDimensionsVec.size()][2];
        for(int i = 0; i < roomDimensionsVec.size(); i++){
            roomDimensions[i] = roomDimensionsVec.get(i).clone();
        }

        //System.out.println("Test tile 1, type " + mapOut[1][1] + ": " + roomLabels[1][1]);

        //System.out.println("Test tile 1, type " + mapOut[3][3] + ": " + roomLabels[3][3]);
    }

    static void connectRoomsAllAdjacencies(){
        for(int y = 0; y < adjacencyMatrix.size(); y++){
            for(int x = 0; x < adjacencyMatrix.get(0).size(); x++){
                ArrayList<int[]> wallTilesList = adjacencyMatrix.get(y).get(x);

                if(wallTilesList == null) continue;

                /* 
                for(int i = 0; i < wallTilesList.size(); i++){
                    mapOut[wallTilesList.get(i)[1]][wallTilesList.get(i)[0]] = 2;
                    System.out.println("SETTING");
                }
                */

                int wallTileToOpen = rand.nextInt(0, wallTilesList.size());

                mapOut[wallTilesList.get(wallTileToOpen)[1]][wallTilesList.get(wallTileToOpen)[0]] = 2;
            }
        }
    }

    static void connectRoomsFullConnectivityOnly(){
        boolean[] roomConnected = new boolean[numberOfRooms];

        // Set one random room as the starting point
        roomConnected[rand.nextInt(0, numberOfRooms)] = true;

        outerLoop:
        while(true){
            boolean allConnected = true;

            for(int i = 0; i < roomConnected.length; i++){
                if(!roomConnected[i]){
                    allConnected = false;
                }
            }

            if(allConnected){
                break;
            }

            int roomIndex = rand.nextInt(0, numberOfRooms);

            for(int i = 0; i < numberOfRooms; i++){
                // Pick a random number to start and then cycle until a connected room is found

                if(roomConnected[roomIndex]){
                    int roomIndexInner = rand.nextInt(0, numberOfRooms);

                    for(int k = 0; k < numberOfRooms; k++){
                        // If the second room is already connected, don't connect it again
                        if(roomConnected[roomIndexInner]) continue;

                        int index1 = roomIndex;
                        int index2 = roomIndexInner;

                        if(index1 < index2){
                            int temp = index1;
                            index1 = index2;
                            index2 = temp;
                        }

                        if(adjacencyMatrix.get(index1).get(index2) != null){
                            int doorIndex = rand.nextInt(0, adjacencyMatrix.get(index1).get(index2).size());

                            int[] doorPos = adjacencyMatrix.get(index1).get(index2).get(doorIndex);

                            mapOut[doorPos[1]][doorPos[0]] = 2;

                            roomConnected[roomIndexInner] = true;

                            continue outerLoop;
                        }

                        roomIndexInner = (roomIndexInner + 1) % numberOfRooms;
                    }

                }

                roomIndex = (roomIndex + 1) % numberOfRooms;
            }
        }
        
    }
}
