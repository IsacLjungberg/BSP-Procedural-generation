import java.awt.*;
import java.util.ArrayDeque;
import java.util.Random;
import java.util.Vector;

import javax.swing.*;

public class Main {

    static final int ROWS = 60;
    static final int COLS = 100;
    static final int TILE = 15;

    static int[][] map = new int[ROWS][COLS];

    static JPanel panel;

    //simulation logic
    static int[] robotPos = {10,10};
    static int nSteps = 5000;

    static int[][] discoveryMap = new int[ROWS][COLS];

    // 0 = dumb, 1 = smart
    static int robotMode = 0;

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

    public static void main(String[] args) {
        generateMap(seed);

        rand = new Random(seed);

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

                if(discoveryMap[row][col] > 0){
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
                } else {
                    g.setColor(Color.darkGray);
                }

                g.fillRect(x, y, TILE, TILE);

                g.setColor(Color.LIGHT_GRAY);
                g.drawRect(x, y, TILE, TILE);
            }
        }

        g.setColor(Color.RED);
        g.fillRect(robotPos[0] * TILE, robotPos[1] * TILE, TILE, TILE);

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
    }

    static void startSimDraw() {
        final int[] step = {0};

        initialLogicUpdate();
        
        Timer timer = new Timer(100, e -> {
            logicUpdate();
            panel.repaint();
            step[0]++;

            if(step[0] >= nSteps){
                ((Timer)e.getSource()).stop();
            }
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
    }

    static int[] previousMove = {0, 0};

    // Just picks a random move direction, while not moving into walls and not moving backwards unless it has to
    static void updateRobotMoveBasic(){
        int[] newLoc = {0,0};

        while(true){
            int[] moveVec = {0,0};

            int moveInt = rand.nextInt(0, 8);

            boolean[] moveFailed = new boolean[8];

            if(moveFailed[moveInt]){
                boolean validMoveRemains = false;

                for(int i = 0; i < moveFailed.length; i++){
                    if(!moveFailed[i]){
                        validMoveRemains = true;
                        break;
                    }
                }

                if(validMoveRemains){
                    continue;
                } else {
                    moveVec = previousMove.clone();
                    // Should only happen if the robot starts in a location where it can't move at all
                    if(moveVec[0] == 0 && moveVec[1] == 0){
                        System.out.println("ROBOT STUCK! -----------------------------");
                    }
                }
            } else {
                switch (moveInt) {
                    case 0:
                        moveVec[0] = 0; moveVec[1] = -1;
                        break;
                    case 1:
                        moveVec[0] = 1; moveVec[1] = -1;
                        break;
                    case 2:
                        moveVec[0] = 1; moveVec[1] = 0;
                        break;
                    case 3:
                        moveVec[0] = 1; moveVec[1] = 1;
                        break;
                    case 4:
                        moveVec[0] = 0; moveVec[1] = 1;
                        break;
                    case 5:
                        moveVec[0] = -1; moveVec[1] = 1;
                        break;
                    case 6:
                        moveVec[0] = -1; moveVec[1] = 0;
                        break;
                    case 7:
                        moveVec[0] = -1; moveVec[1] = -1;
                        break;
                    default:
                        break;
                }

                if(moveVec[0] == previousMove[0] && moveVec[1] == previousMove[1]){
                    continue;
                }

                newLoc[0] = robotPos[0] + moveVec[0];
                newLoc[1] = robotPos[1] + moveVec[1];
            }

            if(map[newLoc[1]][newLoc[0]] == 1){
                moveFailed[moveInt] = true;
                continue;
            }

            break;
        }

        previousMove = robotPos.clone();
        robotPos = newLoc.clone();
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
                }
            }
        }
    }

    static int[][][] pathfindMap = new int[ROWS][COLS][2];

    static ArrayDeque<int[]> smartMovePath = new ArrayDeque<int[]>();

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
                //System.out.println("Test 1 (" + loc[0] + "," + loc[1] + ")");

                //loop over all neighboring squares
                for(int iy = (loc[1]-1); iy <= (loc[1]+1) && destination[0] == -1; iy++){
                    for(int ix = (loc[0]-1); ix <= (loc[0]+1) && destination[0] == -1; ix++){
                        if(ix == loc[0] && iy == loc[1]) continue;

                        if(iy < 0 || discoveryMap.length <= iy) continue;

                        if(ix < 0 || discoveryMap[iy].length <= ix) continue;

                        // The square is a wall or is undiscovered, so we shouldn't be pathfinding over or
                        //through it
                        if(discoveryMap[iy][ix] == 0 || map[iy][ix] == 1) continue;

                        if(pathfindMap[iy][ix][0] == -1 && pathfindMap[iy][ix][1] == -1){
                            // No path known to this square, meaning it hasn't been searched, so we add self
                            //as previous part of the path, and add it to the queue to be searched

                            pathfindMap[iy][ix] = loc.clone();

                            if(!allNeighborsDiscoveredMap[iy][ix]){
                                destination[0] = ix;
                                destination[1] = iy;

                                System.out.println("DESTINATION FOUND");

                                break;
                            }

                            //System.out.println("ADD (" + ix + "," + iy + ")");

                            int[] neighboringSquare = {ix, iy};

                            searchQueue.add(neighboringSquare);
                        }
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
                        reachable = false;
                        if(debug) redDots.add(pos.clone());
                        break;
                    } else if(hitPos[0] == x && hitPos[1] == y){
                        reachable = true;
                        if(debug) blueDots.add(pos.clone());
                        break;
                    }
                }

                // Only updates for not already discovered areas, and also checks if they border undiscovered areas,
                //but only for non-wall tiles
                if(reachable){
                    discoveryMap[y][x] = 1;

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
        for(int iy = (y-1); iy <= (y+1); iy++){
            for(int ix = (x-1); ix <= (x+1); ix++){
                if(iy == y && ix == x) continue;

                if(iy < 0 || discoveryMap.length <= iy) continue;

                if(ix < 0 || discoveryMap[iy].length <= ix) continue;

                if(discoveryMap[iy][ix] == 0){
                    allNeighborsDiscoveredMap[y][x] = false;
                    return true;
                }
            }
        }

        allNeighborsDiscoveredMap[y][x] = true;
        return false;
    }

    static void generateMap(int seed){
        map = new GeracaoProcedural(ROWS, COLS, seed).generate();

        while (!new RoomConnectivityValidator(map).isAllRoomsConnected()) {
            System.out.println("Seed " + seed + " has unreachable areas, trying the next one");
            seed++;
            map = new GeracaoProcedural(ROWS, COLS, seed).generate();
        }

        System.out.println("Using seed " + seed);
    }
}