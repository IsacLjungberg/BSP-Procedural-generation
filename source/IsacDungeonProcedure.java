import java.util.Random;

public class IsacDungeonProcedure {
    static Random rand;

    // If a split ever produces a room smaller than this, it doesn't split and
    //stops the recursive splits. Must be at least 3
    static int minRoomSideLength = 3;

    static int[][] mapOut;

    static int maxRecursiveCalls = 1000;
    static int recursiveCallCount = 0;

    public static int[][] generateMap(int ROWS, int COLS, int seed){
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

            System.out.println("Splitting room: " + xStart + "," + yStart + " --- " + xDim + "," + yDim);

            if(splitAxis == 0){
                splitDimensionLength = yDim;

                if(splitDimensionLength < minRoomSideLength){
                    System.out.println("Horiz SPLIT REJECTED early");
                    continue;
                }

                splitPoint = rand.nextInt(1, yDim-1);
                stepDef[0] = 1;
                splitWallLength = xDim;
                wallPointPos[0] = xStart;
                wallPointPos[1] = yStart + splitPoint;

                System.out.println("Test, horiz split " + recursiveCallCount + ": " + splitPoint + " / " + yDim);
            }

            if(splitAxis == 1){
                splitDimensionLength = xDim;

                if(splitDimensionLength < minRoomSideLength){
                    System.out.println("Vert SPLIT REJECTED early");
                    continue;
                }

                splitPoint = rand.nextInt(1, xDim-1);
                stepDef[1] = 1;
                splitWallLength = yDim;
                wallPointPos[0] = xStart + splitPoint;
                wallPointPos[1] = yStart;

                System.out.println("Test, vert split " + recursiveCallCount + ": " + splitPoint + " / " + xDim);
            }

            if(splitPoint < minRoomSideLength || splitDimensionLength - splitPoint - 1 < minRoomSideLength) {
                System.out.println("SPLIT REJECTED late");
                System.out.println(splitDimensionLength);
                System.out.println(splitPoint);
                System.out.println(splitDimensionLength - splitPoint - 1);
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
}
