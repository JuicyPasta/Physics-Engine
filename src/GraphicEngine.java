import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;

/**
 * Created by Kyle on 11/13/2014.
 */
public class GraphicEngine extends JFrame implements Runnable {

    // draw on a canvas instead of the frame itself, the frame put (0,0) under the title bar
    Canvas canvas;
    ArrayList<Piston> arr;
    Physics physics;
    Engine engine;
    public GraphicEngine(ArrayList<Piston> pistons, Physics physics, Engine engine){
        this.physics = physics;
        this.arr = pistons;
        this.engine = engine;
        setTitle("GraphicV12 - drag to throw, 1 field, 2 gravity, s stop, l lines, c clear");
        canvas = new Canvas();
        canvas.setPreferredSize(new Dimension(Main.SIZE, Main.SIZE));
        canvas.setBackground(Color.WHITE);
        canvas.setIgnoreRepaint(true);
        canvas.setFocusable(true);
        add(canvas);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setVisible(true);
        canvas.createBufferStrategy(2);
        canvas.requestFocus();
    }

    public void paintUpdate(){
        BufferStrategy bs = canvas.getBufferStrategy();
        Graphics g = bs.getDrawGraphics();
        // same lock as the physics so pistons dont get added/removed mid draw
        synchronized (engine) {
            drawScene(g, arr, physics, engine.fieldOn);
        }
        g.dispose();
        bs.show();
        Toolkit.getDefaultToolkit().sync();
    }

    // do all drawing here, static so the recorder can draw without a window
    public static void drawScene(Graphics g, ArrayList<Piston> arr, Physics physics, boolean fieldOn){
        g.setColor(Color.WHITE);
        g.fillRect(0,0,Main.SIZE,Main.SIZE);
        g.setColor(Color.BLACK);
        if (fieldOn) {
            physics.drawGrav(g);
        }
        // smooth edges on the shapes, the field looks better without it
        if (g instanceof Graphics2D) {
            ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        }
        for (int i = 0; i < arr.size(); i++){
            arr.get(i).draw(g);
        }
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(1000 / 60); // 1000/fps
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            paintUpdate();
        }
    }
}
