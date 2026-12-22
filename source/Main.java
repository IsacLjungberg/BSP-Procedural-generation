import java.awt.*;
import javax.swing.*;

public class Main {

    static final int ROWS = 50;
    static final int COLS = 80;
    static final int TILE = 15;

    static int[][] map = new int[ROWS][COLS];

    public static void main(String[] args) {
        generateMap(67);
        SwingUtilities.invokeLater(Main::openWindow);
    }

    static void openWindow() {
        JPanel panel = new JPanel() {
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
    }

    static void draw(Graphics g) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int x = col * TILE;
                int y = row * TILE;

                // We pick a color for the filled area of the rectangle
                if (map[row][col] == 1) {
                    g.setColor(Color.BLACK);
                } else if (map[row][col] == 2) {
                    g.setColor(Color.ORANGE);
                } else {
                    g.setColor(Color.WHITE);
                }
                // And fill it
                g.fillRect(x, y, TILE, TILE);

                // Then we pick a color for just the outline and fill that
                g.setColor(Color.LIGHT_GRAY);
                g.drawRect(x, y, TILE, TILE);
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