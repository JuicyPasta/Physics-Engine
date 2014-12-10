import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Plays a scripted demo through the real listener and engine and saves every frame as a png.
 * Works headless, which is how the gif in the readme got made:
 *   java -Djava.awt.headless=true -cp out Main --record frames 200
 */
public class Recorder {
    static final int FPS = 15;
    static final int STEPS_PER_FRAME = 60 / FPS; // engine runs at 60 updates a second
    static final int DRAG = 8;                   // frames spent dragging each throw
    static final int FADE = 10;                  // last frames fade back to the first one so the gif loops

    // frame, start x, start y, end x, end y, right button
    static final int[][] THROWS = {
            {  6, 110, 150, 330, 250, 0},
            { 26, 690, 110, 540, 190, 0},
            { 46, 110, 690, 250, 630, 1},
            { 68, 400, 750, 420, 560, 0},
            { 88, 730, 470, 520, 430, 0},
            {104, 330, 120, 380, 330, 0},
    };
    // frame, key
    static final int[][] KEYS = {
            {118, '1'},
            {134, '2'},
            {150, '1'},
    };

    static void record(String dirName, int frames) throws IOException {
        File dir = new File(dirName);
        dir.mkdirs();

        ArrayList<Piston> arr = new SafeArrayList<Piston>();
        Main.buildScene(arr);
        Physics phy = new Physics(arr);
        Engine engine = new Engine(arr, phy);
        MasterListener listener = new MasterListener(engine, arr, phy);
        Component src = new Canvas(); // events need a source, it never gets shown

        BufferedImage first = null;
        String caption = "";
        double[] cursor = {400, 420};
        double[] from = cursor.clone();
        int fromFrame = 0;

        for (int f = 0; f < frames; f++) {
            long when = f * 1000L / FPS;

            // mouse
            for (int[] t : THROWS) {
                int button = t[5] == 1 ? MouseEvent.BUTTON3 : MouseEvent.BUTTON1;
                if (f == t[0]) {
                    listener.mousePressed(new MouseEvent(src, MouseEvent.MOUSE_PRESSED, when, 0, t[1], t[2], 1, false, button));
                    caption = t[5] == 1 ? "right drag = big ball" : "drag to throw";
                }
                if (f > t[0] && f < t[0] + DRAG) {
                    int x = lerp(t[1], t[3], (f - t[0]) / (double) DRAG);
                    int y = lerp(t[2], t[4], (f - t[0]) / (double) DRAG);
                    listener.mouseDragged(new MouseEvent(src, MouseEvent.MOUSE_DRAGGED, when, 0, x, y, 1, false, button));
                }
                if (f == t[0] + DRAG) {
                    listener.mouseReleased(new MouseEvent(src, MouseEvent.MOUSE_RELEASED, when, 0, t[3], t[4], 1, false, button));
                    from = new double[]{t[3], t[4]};
                    fromFrame = f;
                }
            }
            cursor = cursorAt(f, from, fromFrame);

            // keys
            for (int[] k : KEYS) {
                if (f == k[0]) {
                    listener.keyTyped(new KeyEvent(src, KeyEvent.KEY_TYPED, when, 0, KeyEvent.VK_UNDEFINED, (char) k[1]));
                    if (k[1] == '1') caption = engine.fieldOn ? "1 = show gravity field" : "1 = hide it again";
                    if (k[1] == '2') caption = "2 = turn on gravity";
                }
            }

            BufferedImage img = new BufferedImage(Main.SIZE, Main.SIZE, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            GraphicEngine.drawScene(g, arr, phy, engine.fieldOn);
            drawCursor(g, cursor);
            drawCaption(g, caption);

            if (first == null) {
                first = copy(img);
            } else if (f >= frames - FADE) {
                float alpha = (f - (frames - FADE) + 1) / (float) (FADE + 1);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g.drawImage(first, 0, 0, null);
            }
            g.dispose();
            ImageIO.write(img, "png", new File(dir, String.format("frame%04d.png", f)));

            for (int s = 0; s < STEPS_PER_FRAME; s++) {
                engine.update();
            }
        }
        System.out.println("wrote " + frames + " frames to " + dir);
    }

    // glide toward the next throw, or sit still while dragging
    static double[] cursorAt(int f, double[] from, int fromFrame) {
        for (int[] t : THROWS) {
            if (f >= t[0] && f <= t[0] + DRAG) {
                double p = (f - t[0]) / (double) DRAG;
                return new double[]{lerp(t[1], t[3], p), lerp(t[2], t[4], p)};
            }
            if (f < t[0]) {
                double p = Math.min(1, (f - fromFrame) / (double) Math.max(1, t[0] - fromFrame));
                p = p * p * (3 - 2 * p);
                return new double[]{from[0] + (t[1] - from[0]) * p, from[1] + (t[2] - from[1]) * p};
            }
        }
        return from;
    }

    static int lerp(int a, int b, double p) {
        return (int) Math.round(a + (b - a) * p);
    }

    static void drawCursor(Graphics2D g, double[] c) {
        int[] xs = {0, 0, 4, 7, 10, 7, 12};
        int[] ys = {0, 17, 13, 20, 19, 12, 12};
        java.awt.Polygon p = new java.awt.Polygon();
        for (int i = 0; i < xs.length; i++) p.addPoint((int) c[0] + xs[i], (int) c[1] + ys[i]);
        g.setColor(Color.WHITE);
        g.fillPolygon(p);
        g.setColor(Color.BLACK);
        g.drawPolygon(p);
    }

    static void drawCaption(Graphics2D g, String caption) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        g.setColor(Color.WHITE);
        g.fillRect(12, Main.SIZE - 40, g.getFontMetrics().stringWidth(caption) + 16, 28);
        g.setColor(Color.DARK_GRAY);
        g.drawString(caption, 20, Main.SIZE - 20);
    }

    static BufferedImage copy(BufferedImage img) {
        BufferedImage c = new BufferedImage(img.getWidth(), img.getHeight(), img.getType());
        Graphics g = c.getGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return c;
    }
}
