import java.awt.*;
import java.util.Random;
import java.util.Vector;

import javax.swing.*;

public class Main {

    static final int ROWS = 20;
    static final int COLS = 20;
    static final int TILE = 40;

    static int[][] map = new int[ROWS][COLS];

    static JPanel panel;

    //simulation logic
    static int[] robotPos = {2,2};
    static int nSteps = 500;

    static int[][] discoveryMap = new int[ROWS][COLS];

    static Vector<double[]> yellowDots = new Vector<double[]>();
    static Vector<double[]> redDots = new Vector<double[]>();
    static Vector<double[]> blueDots = new Vector<double[]>();

    static boolean debug = false;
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
                    } else if (map[row][col] == 2) {
                        g.setColor(Color.ORANGE);
                    } else {
                        g.setColor(Color.WHITE);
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

    static void logicUpdate(){
        updateRobotMove();

        updateRobotVision();
    }

    static int[] previousMove = {0, 0};
    static void updateRobotMove(){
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

    static void updateRobotVision(){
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
                    if(map[hitPos[1]][hitPos[0]] != 0){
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