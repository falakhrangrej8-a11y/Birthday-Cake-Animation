import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

/**
 * Save this file as: CakeAnimation.java
 * Run it in NetBeans (no package declaration required).
 */
public class BirthdayCakeAnimation extends JPanel implements ActionListener {

    private final Timer timer;
    private final double[] yPos = {-220, -220, -220};
    private final double[] vel = {0, 0, 0};
    private final int[] targetY = {250, 200, 160};
    private final boolean[] settled = {false, false, false};

    private final Random rand = new Random();
    private int frameCount = 0;

    // Decorations precomputed so they don't change every repaint
    @SuppressWarnings("unchecked")
    private final ArrayList<Point>[] sprinkles = (ArrayList<Point>[]) new ArrayList[3];
    private final Color[][] sprinkleColors = new Color[3][];
    private final int[][] dripHeights = new int[3][];

    private boolean showCandles = false;
    private boolean showText = false;
    private int textDelayCounter = 0;

    public BirthdayCakeAnimation() {
        setBackground(new Color(255, 228, 225)); // light pink bg
        setPreferredSize(new Dimension(600, 500));
        prepareDecorations();
        timer = new Timer(30, this); // ~33 FPS
        timer.start();
    }

    private void prepareDecorations() {
        int[] widths = {200, 160, 120};
        int[] heights = {60, 50, 40};
        Color[] colorPool = {Color.RED, Color.BLUE, Color.YELLOW, Color.GREEN, Color.ORANGE, Color.WHITE};

        for (int i = 0; i < 3; i++) {
            sprinkles[i] = new ArrayList<>();
            for (int s = 0; s < 20; s++) {
                int sx = rand.nextInt(Math.max(1, widths[i]));
                int sy = rand.nextInt(Math.max(1, heights[i]));
                sprinkles[i].add(new Point(sx, sy));
            }
            sprinkleColors[i] = new Color[sprinkles[i].size()];
            for (int s = 0; s < sprinkles[i].size(); s++) {
                sprinkleColors[i][s] = colorPool[rand.nextInt(colorPool.length)];
            }

            int dripCount = Math.max(3, widths[i] / 20);
            dripHeights[i] = new int[dripCount];
            for (int d = 0; d < dripCount; d++) {
                dripHeights[i][d] = 5 + rand.nextInt(16); // random drip height 5..20
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        frameCount++;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int centerX = getWidth() / 2;

        // Plate
        g2.setColor(new Color(255, 240, 200));
        g2.fillOval(centerX - 120, 300, 240, 40);

        // Layers (draw by reading current yPos)
        drawLayerIfVisible(g2, 0, centerX - 100, (int) yPos[0], 200, 60, new Color(255, 182, 193));
        drawLayerIfVisible(g2, 1, centerX - 80, (int) yPos[1], 160, 50, new Color(255, 160, 122));
        drawLayerIfVisible(g2, 2, centerX - 60, (int) yPos[2], 120, 40, new Color(221, 160, 221));

        // Candles (show after top layer settled)
        if (showCandles) {
            int topY = (int) yPos[2];
            for (int i = -2; i <= 2; i++) {
                int candleX = centerX + i * 20 - 5;
                // candle body
                g2.setColor(new Color(255, 240, 160));
                g2.fillRect(candleX, topY - 20, 10, 20);
                // small stripe
                g2.setColor(new Color(200, 50, 50));
                g2.fillRect(candleX, topY - 20 + 4, 10, 3);
                // flame (flicker effect)
                float flick = (float) (0.6 + 0.4 * Math.abs(Math.sin((frameCount + i * 5) / 4.0)));
                int gr = Math.min(255, (int) (150 + 105 * flick));
                Color flame = new Color(255, gr, 0);
                g2.setColor(flame);
                g2.fillOval(candleX, topY - 30, 10, 10);
            }
        }

        // Text with emoji (Unicode escapes used)
        if (showText) {
            String text = "\uD83C\uDF89  Happy Birthday Faiza!  \uD83C\uDF82"; // 🎉 and 🎂
            Font font = new Font("Segoe UI Emoji", Font.BOLD, 32); // tries emoji-supporting font
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            g2.setColor(new Color(160, 40, 200));
            g2.drawString(text, centerX - textWidth / 2, 100);
        }
    }

    private void drawLayerIfVisible(Graphics2D g2, int idx, int x, int y, int w, int h, Color cakeColor) {
        // skip drawing if the layer hasn't started falling (y far above)
        if (y < -200) return;

        // Cake body
        g2.setColor(cakeColor);
        g2.fillRoundRect(x, y, w, h, 20, 20);

        // Chocolate drip and drips
        g2.setColor(new Color(92, 51, 23));
        g2.fillRect(x, y, w, 10);
        int gap = Math.max(10, w / Math.max(1, dripHeights[idx].length));
        for (int d = 0; d < dripHeights[idx].length; d++) {
            int dx = x + d * gap;
            int dh = dripHeights[idx][d];
            g2.fillOval(dx, y + 5, 12, dh);
        }

        // Sprinkles (precomputed positions/colors)
        for (int s = 0; s < sprinkles[idx].size(); s++) {
            Point p = sprinkles[idx].get(s);
            g2.setColor(sprinkleColors[idx][s]);
            g2.fillOval(x + p.x, y + p.y, 4, 4);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Sequential bounce: layer i falls only once previous is settled (or i==0)
        for (int i = 0; i < 3; i++) {
            if (i == 0 || settled[i - 1]) {
                if (!settled[i]) {
                    vel[i] += 2.0; // gravity
                    yPos[i] += vel[i];
                    if (yPos[i] >= targetY[i]) {
                        yPos[i] = targetY[i];
                        vel[i] = -vel[i] * 0.45; // bounce damping
                        if (Math.abs(vel[i]) < 1.0) {
                            vel[i] = 0;
                            settled[i] = true;
                            if (i == 2) { // top layer settled -> show candles & prepare text timer
                                showCandles = true;
                                textDelayCounter = 0;
                            }
                        }
                    }
                }
            }
        }

        // after candles appear, wait a bit then show text
        if (showCandles && !showText) {
            textDelayCounter++;
            if (textDelayCounter > 40) showText = true;
        }

        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Cute Cake Animation");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            BirthdayCakeAnimation panel = new BirthdayCakeAnimation();
            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
