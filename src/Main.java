import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

/**
 * Created by Kyle on 11/13/2014.
 *
 *
 * Notes section:
 *
 * friction?
 * removing pistons - need to switch array to hashmap/2d array of Pair object (neighbors)
 *
 * java Main                          opens the window
 * java Main --record <dir> <frames>  renders a scripted demo to pngs, no window needed
 */
public class Main {
    public static int SIZE = 800;
    static GraphicEngine ge;
    static Engine e;
    static Physics phy;
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--record")) {
            Recorder.record(args.length > 1 ? args[1] : "frames", args.length > 2 ? Integer.parseInt(args[2]) : 200);
            return;
        }

        ArrayList<Piston> arr = new SafeArrayList<Piston>();
        buildScene(arr);

        phy = new Physics(arr);
        e = new Engine(arr, phy);
        ge = new GraphicEngine(arr, phy, e);

        MasterListener listener = new MasterListener(e, arr, phy);
        ge.canvas.addMouseListener(listener);
        ge.canvas.addMouseMotionListener(listener);

        // the key listener on the frame never got focus, so listen for keys on the whole window instead
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(ev -> {
            if (ev.getID() == KeyEvent.KEY_TYPED) listener.keyTyped(ev);
            return false;
        });

        System.out.println("drag to throw a ball (right drag for a big one)");
        System.out.println("1 gravity field, 2 gravity, s stop everything, l velocity lines, c clear balls");

        Thread t1 = new Thread(ge);
        Thread t2 = new Thread(e);
        t1.start();
        t2.start();

    }

    // starting pistons, the recorder uses the same ones
    static void buildScene(ArrayList<Piston> arr){
        arr.add(new Polygon(new Pair(230,520), new Pair(0,0),Math.PI/4,0,false,false,3,110));
        arr.add(new Polygon(new Pair(560,330), new Pair(0,0),0.3,0,false,false,4,80));
        arr.add(new Polygon(new Pair(590,620), new Pair(0,0),0,0,false,false,5,55));
    }

}
