import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.Random;
import java.util.Vector;

import javax.swing.*;

public class Main {

    static final int ROWS = 20;
    static final int COLS = 40;
    static final int TILE = 30;

    static int[][] map = new int[ROWS][COLS];

    static JPanel panel;

    //simulation logic
    static int[] robotPos = {-1, -1};
    static int nSteps = 5000;

    static boolean gameOver;

    static int[][] discoveryMap = new int[ROWS][COLS];

    // 0 = dumb, 1 = smart
    static int robotMode = 1;

    static int mapMode = 0;

    // This line is only for the smart robot
    // false for 
    static boolean[][] allNeighborsDiscoveredMap = new boolean[ROWS][COLS];

    static Vector<double[]> yellowDots = new Vector<double[]>();
    static Vector<double[]> redDots = new Vector<double[]>();
    static Vector<double[]> blueDots = new Vector<double[]>();

    static boolean debug = true;
    static int[] debugPoint = {13, 7};

    static Random rand;

    static int seed = 67;

    static boolean rewardActive = true;
    static int[] rewardLocation = {15, 3};

    // Stores if a square is visible each update, and clears after each update
    static boolean[][] squareCurrentlyVisible = new boolean[ROWS][COLS];

    // Stores how "visible" and thus "visited" a square has been over a run
    static double[][] visitationMap = new double[ROWS][COLS];

    static final DecimalFormat df = new DecimalFormat("0.00");

    public static void main(String[] args) {
        generateMap(seed);

        rand = new Random(seed);

        // If the starting position is set to -1, -1, we set it somewhere randomly not inside a wall
        if(robotPos[0] == -1 && robotPos[1] == -1){
            while(true){
                int x = rand.nextInt(0, COLS);
                int y = rand.nextInt(0, ROWS);

                if(map[y][x] != 1){
                    robotPos[0] = x;
                    robotPos[1] = y;
                    break;
                }
            }
        }

        if(rewardActive){
            if(rewardLocation[0] == -1 && rewardLocation[1] == -1 ){
                while(true){
                    int x = rand.nextInt(0, COLS);
                    int y = rand.nextInt(0, ROWS);

                    if(map[y][x] != 1 && map[y][x] != 2){
                        rewardLocation[0] = x;
                        rewardLocation[1] = y;
                        break;
                    }
                }
            }
        }

        SwingUtilities.invokeLater(Main::openWindow);
    }

    static void openWindow() {
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                draw(g);
            }
        };
        panel.setPreferredSize(new Dimension(COLS * TILE, ROWS * TILE));

        JFrame frame = new JFrame("Tilemap");
        frame.add(panel);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        startSimDraw();
    }

    static void draw(Graphics g) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int x = col * TILE;
                int y = row * TILE;

                //if(discoveryMap[row][col] > 0){
                    if (map[row][col] == 1) {
                            g.setColor(Color.BLACK);
                    } else if(allNeighborsDiscoveredMap[row][col]){
                        if (map[row][col] == 2) {
                            g.setColor(Color.ORANGE);
                        } else {
                            g.setColor(Color.WHITE);
                        }
                    } else {
                        g.setColor(Color.GREEN);
                    }

                //} else {
                //   g.setColor(Color.darkGray);
                //}

                g.fillRect(x, y, TILE, TILE);

                g.setColor(Color.LIGHT_GRAY);
                g.drawRect(x, y, TILE, TILE);
            }
        }

        g.setColor(Color.RED);
        g.fillRect(robotPos[0] * TILE, robotPos[1] * TILE, TILE, TILE);

        if(rewardActive){
            g.setColor(Color.pink);
            g.fillRect(rewardLocation[0] * TILE, rewardLocation[1] * TILE, TILE, TILE);
        }

        if(debug){
            g.setColor(Color.pink);
            g.fillRect(debugPoint[0] * TILE, debugPoint[1] * TILE, TILE, TILE);

            g.setColor(Color.YELLOW);
            for(int i = 0; i < yellowDots.size(); i++){
                g.fillRect((int) Math.floor(yellowDots.get(i)[0] * TILE) - 1, (int) Math.floor(yellowDots.get(i)[1] * TILE) - 1, 3, 3);
            }

            g.setColor(Color.RED);
            for(int i = 0; i < redDots.size(); i++){
                g.fillRect((int) Math.floor(redDots.get(i)[0] * TILE) - 1, (int) Math.floor(redDots.get(i)[1] * TILE) - 1, 3, 3);
            }

            g.setColor(Color.BLUE);
            for(int i = 0; i < blueDots.size(); i++){
                g.fillRect((int) Math.floor(blueDots.get(i)[0] * TILE) - 1, (int) Math.floor(blueDots.get(i)[1] * TILE) - 1, 3, 3);
            }
        }

        // On game over we switch to drawing the visitation map
        if(gameOver){
            int cRangeStart = 0;

            int cRangeEnd = 255;

            int cRangeDif = cRangeEnd - cRangeStart;

            double valRangeStart = 0;

            double valRangeEnd = 0.75;

            double valRangeDif = valRangeEnd -  valRangeStart;

            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLS; col++) {
                    int x = col * TILE;
                    int y = row * TILE;

                    double valRangePlace = (visitationMap[row][col] - valRangeStart) / valRangeDif;

                    valRangePlace *= cRangeDif;
                    valRangePlace += cRangeStart;

                    System.out.println("VALPLACE: " + valRangePlace);

                    int cRangePlace = (int) Math.floor(valRangePlace);

                    Color c = new Color(cRangePlace);

                    g.setColor(c);
                    g.fillRect(x, y, TILE, TILE);

                    /* 
                    g.setColor(Color.white);
                    g.drawRect(x, y, TILE, TILE);
                    */
                   
                    if(debug){
                        g.setColor(Color.RED);
                        g.drawString(String.valueOf(df.format(visitationMap[row][col])), x, y);
                    }
                }
            }
        }
    }

    static void startSimDraw() {
        final int[] step = {0};

        initialLogicUpdate();
        
        Timer timer = new Timer(100, e -> {
            logicUpdate();

            step[0]++;

            if(step[0] >= nSteps){
                gameOver = true;
            }

            if(gameOver){
                ((Timer)e.getSource()).stop();
            }

            panel.repaint();
        });

        timer.setRepeats(true);
        timer.start();
    }

    static void startSimNonDraw() {
        for(int i = 0; i < nSteps; i++){
            logicUpdate();
        }
    }

    // The robot sees after it takes a step, but it gets to see its environment as it spawns as
    //well
    static void initialLogicUpdate(){
        if(robotMode == 0){
            updateRobotVisionBasic();
        } else {
            updateRobotVisionSmart();
        }
    }

    static void logicUpdate(){
        if(robotMode == 0){
            updateRobotMoveBasic();

            updateRobotVisionBasic();
        } else {
            updateRobotMoveSmart();

            updateRobotVisionSmart();
        }

        // Update visitation map

        int totalNumberVisible = 0;

        for(int y = 0; y < visitationMap.length; y++){
            for(int x = 0; x < visitationMap.length; x++){
                if(squareCurrentlyVisible[y][x]){
                    totalNumberVisible += 1;
                }
            }
        }

        for(int y = 0; y < visitationMap.length; y++){
            for(int x = 0; x < visitationMap.length; x++){
                if(squareCurrentlyVisible[y][x]){
                    visitationMap[y][x] += 1.0 / totalNumberVisible;
                }

                squareCurrentlyVisible[y][x] = false;
            }
        }

        // Check for victory
        if(rewardActive){
            if(robotPos[0] == rewardLocation[0] && robotPos[1] == rewardLocation[1]){
                System.out.println("GOT THE REWARD");
                gameOver = true;
            }
        }
    }

    static boolean[][] visitedMap = new boolean[ROWS][COLS];

    // Just picks a random move direction, but prefers locations it hasn't visited already
    static void updateRobotMoveBasic(){
        //loops over possible moves and sorts them into desirable (unexplored tiles), possible (explored tiles) and impossible (walls)

        int[][] moves = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

        Vector<Integer> desirableMoves = new Vector<Integer>();
        Vector<Integer> undesirableMoves = new Vector<Integer>();

        for(int i = 0; i < 4; i++){
            int[] dest = robotPos.clone();

            dest[0] += moves[i][0];
            dest[1] += moves[i][1];

            // Point outside map
            if(dest[1] < 0 || ROWS <= dest[1]) continue;
            if(dest[0] < 0 || COLS <= dest[0]) continue;

            // Wall
            if(map[dest[1]][dest[0]] == 1) continue;

            if(!visitedMap[dest[1]][dest[0]]){
                desirableMoves.add(i);
            } else {
                undesirableMoves.add(i);
            }

            if(rewardActive){
                if(dest[0] == rewardLocation[0] && dest[1] == rewardLocation[1]){
                    desirableMoves.clear();
                    desirableMoves.add(i);
                    break;
                }
            }
        }

        int moveToMake;

        //System.out.println("Desirable moves: " + desirableMoves.size());
        //System.out.println("Undesirable moves: " + undesirableMoves.size());

        if(desirableMoves.size() != 0){
            int randInt = rand.nextInt(0, desirableMoves.size());
            moveToMake = desirableMoves.get(randInt);
        } else {
            int randInt = rand.nextInt(0, undesirableMoves.size());
            moveToMake = undesirableMoves.get(randInt);
        }

        robotPos[0] += moves[moveToMake][0];
        robotPos[1] += moves[moveToMake][1];
        visitedMap[robotPos[1]][robotPos[0]] = true;
    }

    // Just discovers all cells in line of sight
    static void updateRobotVisionBasic(){
        double stepSize = 0.1;

        yellowDots.clear();
        redDots.clear();
        blueDots.clear();

        for (int y = 0; y < ROWS; y++) {
            for (int x = 0; x < COLS; x++) {
                boolean reachable = true;

                double[] vector = {x - robotPos[0], y - robotPos[1]};

                double magnitude = Math.sqrt(vector[0] * vector[0] + vector[1] * vector[1]);

                double[] normVector = {vector[0] / magnitude, vector[1] / magnitude};

                double dist = 0;
                //We need to start from the center of the square, not the corner
                double[] pos = {robotPos[0] + 0.5, robotPos[1] + 0.5};

                double[] stepVector = {normVector[0] * stepSize, normVector[1] * stepSize};

                while(dist < magnitude){
                    dist += stepSize;

                    pos[0] = pos[0] + stepVector[0];
                    pos[1] = pos[1] + stepVector[1];
      
                    if(debug && x == debugPoint[0] && y == debugPoint[1]){
                        yellowDots.add(pos.clone());
                    }

                    int[] hitPos = {(int) Math.floor(pos[0]), (int) Math.floor(pos[1])};
                    if(map[hitPos[1]][hitPos[0]] == 1){
                        discoveryMap[hitPos[1]][hitPos[0]] = 1;
                        reachable = false;

                        squareCurrentlyVisible[hitPos[1]][hitPos[0]] = true;

                        if(debug) redDots.add(pos.clone());
                        break;
                    } else if(hitPos[0] == x && hitPos[1] == y){
                        reachable = true;
                        if(debug) blueDots.add(pos.clone());
                        break;
                    }
                }

                if(reachable){
                    discoveryMap[y][x] = 1;

                    squareCurrentlyVisible[y][x] = true;
                }
            }
        }
    }

    static int[][][] pathfindMap = new int[ROWS][COLS][2];

    static ArrayDeque<int[]> smartMovePath = new ArrayDeque<int[]>();

    static boolean rewardDiscovered = false;

    // Just picks a random move direction, while not moving into walls and not moving backwards unless it has to
    static void updateRobotMoveSmart(){
        
        // Pathfinding logic. If there is no path, OR if the current path leads to a destination we
        //no longer want to go to, find a new path
        if(smartMovePath.size() == 0 || allNeighborsDiscoveredMap[smartMovePath.getLast()[1]][smartMovePath.getLast()[0]]){

            System.out.println("PATHFINDING from (" + robotPos[0] + "," + robotPos[1] + ")");

            // Clear previous pathfinding map
            for(int y = 0; y < ROWS; y++){
                for(int x = 0; x < COLS; x++){
                    pathfindMap[y][x][0] = -1;
                    pathfindMap[y][x][1] = -1;
                }
            }

            ArrayDeque<int[]> searchQueue = new ArrayDeque<int[]>();

            searchQueue.add(robotPos.clone());

            int[] destination = {-1, -1};
            while(destination[0] == -1){
                int[] loc = searchQueue.poll();
                //loop over all neighboring squares

                int[][] moves = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

                for(int i = 0; i < moves.length; i++){
                    int ix = loc[0] + moves[i][0];
                    int iy = loc[1] + moves[i][1];

                    if(iy < 0 || discoveryMap.length <= iy) continue;

                    if(ix < 0 || discoveryMap[iy].length <= ix) continue;

                    // The square is a wall or is undiscovered, so we shouldn't be pathfinding over or
                    //through it
                    if(discoveryMap[iy][ix] == 0 || map[iy][ix] == 1) continue;

                    if(pathfindMap[iy][ix][0] == -1 && pathfindMap[iy][ix][1] == -1){
                        // No path known to this square, meaning it hasn't been searched, so we add self
                        //as previous part of the path, and add it to the queue to be searched

                        pathfindMap[iy][ix] = loc.clone();

                        // If the reward is discovered it must be a visible square that can be found, meaning the smart
                        //robot sees it and then pathfinds straight towards it rather than continue to explore
                        if(!rewardDiscovered){
                            if(!allNeighborsDiscoveredMap[iy][ix]){
                                destination[0] = ix;
                                destination[1] = iy;

                                System.out.println("DESTINATION FOUND");

                                break;
                            }
                        } else {
                            if(rewardLocation[0] == ix && rewardLocation[1] == iy){
                                destination[0] = ix;
                                destination[1] = iy;

                                System.out.println("REWARD DESTINATION FOUND");

                                break;
                            }
                        }

                        //System.out.println("ADD (" + ix + "," + iy + ")");

                        int[] neighboringSquare = {ix, iy};

                        searchQueue.add(neighboringSquare);
                    }
                
                }
            }

            // We now have a destination and a path to get there, which we just need
            //to follow

            System.out.println("Building path to: (" + destination[0] + "," + destination[1] + ")");

            int[] loc = destination.clone();

            smartMovePath.clear();

            while(true){
                smartMovePath.push(loc.clone());

                //System.out.println("Adding step: (" + loc[0] + "," + loc[1] + ") points to: ");

                loc = pathfindMap[loc[1]][loc[0]];

                //System.out.println("(" + loc[0] + "," + loc[1] + ")");

                // We've traced the path all the way to the robot's position, and have the full movement queue in place
                if(loc[0] == robotPos[0] && loc[1] == robotPos[1]){
                    break;
                }
            }
        }


        // Once we have a path, we only need to follow it
        int[] previousLoc = robotPos;

        System.out.println("Dest? (" + smartMovePath.getLast()[0] + "," + smartMovePath.getLast()[1] + ")");

        robotPos = smartMovePath.pop();

        System.out.println("Stepping from: (" + previousLoc[0] + "," + previousLoc[1] + ") to (" + robotPos[0] + "," + robotPos[1] + ")");
    }

    // Discovers cells in line of sight, but also checks for non-wall cells in line of sight if they are adjacent to a square
    //not in line of sight.
    static void updateRobotVisionSmart(){
        double stepSize = 0.1;

        yellowDots.clear();
        redDots.clear();
        blueDots.clear();

        for (int y = 0; y < ROWS; y++) {
            for (int x = 0; x < COLS; x++) {
                boolean reachable = true;

                double[] vector = {x - robotPos[0], y - robotPos[1]};

                double magnitude = Math.sqrt(vector[0] * vector[0] + vector[1] * vector[1]);

                double[] normVector = {vector[0] / magnitude, vector[1] / magnitude};

                double dist = 0;
                //We need to start from the center of the square, not the corner
                double[] pos = {robotPos[0] + 0.5, robotPos[1] + 0.5};

                double[] stepVector = {normVector[0] * stepSize, normVector[1] * stepSize};

                while(dist < magnitude){
                    dist += stepSize;

                    pos[0] = pos[0] + stepVector[0];
                    pos[1] = pos[1] + stepVector[1];
      
                    if(debug && x == debugPoint[0] && y == debugPoint[1]){
                        yellowDots.add(pos.clone());
                    }

                    int[] hitPos = {(int) Math.floor(pos[0]), (int) Math.floor(pos[1])};
                    if(map[hitPos[1]][hitPos[0]] == 1){
                        discoveryMap[hitPos[1]][hitPos[0]] = 1;
                        
                        squareCurrentlyVisible[hitPos[1]][hitPos[0]] = true;

                        reachable = false;
                        if(debug) redDots.add(pos.clone());
                        break;
                    } else if(hitPos[0] == x && hitPos[1] == y){
                        reachable = true;
                        if(debug) blueDots.add(pos.clone());

                        if(rewardActive && x == rewardLocation[0] && y == rewardLocation[1]){
                            rewardDiscovered = true;
                        }
                        break;
                    }
                }

                // Only updates for not already discovered areas, and also checks if they border undiscovered areas,
                //but only for non-wall tiles
                if(reachable){
                    discoveryMap[y][x] = 1;

                    squareCurrentlyVisible[y][x] = true;

                    // With discovery set, we then check if we need to update the neighborsUndiscovered map
                    if(map[y][x] != 1 && !allNeighborsDiscoveredMap[y][x]){
                        allNeighborsDiscovered(x, y);
                    }
                }
            }
        }
    }

    // Checks if a given tile neighbors an undiscovered tile, and updates the neighborsUndiscovered
    //map accordingly
    static boolean allNeighborsDiscovered(int x, int y){
        //Loops over all neighboring cells to check if they are undiscovered

        int[][] stepsToNeighbors = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

        for(int i = 0; i < stepsToNeighbors.length; i++){
            int ix = x + stepsToNeighbors[i][0];
            int iy = y + stepsToNeighbors[i][1];

            if(iy < 0 || discoveryMap.length <= iy) continue;

            if(ix < 0 || discoveryMap[iy].length <= ix) continue;

            if(discoveryMap[iy][ix] == 0){
                allNeighborsDiscoveredMap[y][x] = false;
                return true;
            }
        }

        allNeighborsDiscoveredMap[y][x] = true;
        return false;
    }

    static void generateMap(int seed){
        if(mapMode == 0){
            map = new GeracaoProcedural(ROWS, COLS, seed).generate();

            while (!new RoomConnectivityValidator(map).isAllRoomsConnected()) {
                System.out.println("Seed " + seed + " has unreachable areas, trying the next one");
                seed++;
                map = new GeracaoProcedural(ROWS, COLS, seed).generate();
            }

            System.out.println("Using seed " + seed);
        }

        if(mapMode == 1){
            map = IsacDungeonProcedure.generateMap(ROWS, COLS, seed, 0);
        }

        if(mapMode == 2){
            map = IsacDungeonProcedure.generateMap(ROWS, COLS, seed, 1);
        }
    }
}