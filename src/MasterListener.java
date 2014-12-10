import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;

/**
 * Created by Kyle on 11/16/2014.
 */
public class MasterListener implements KeyListener, MouseListener, MouseMotionListener {
    Engine e;
    ArrayList<Piston> arr;
    Physics physics;

    public MasterListener(Engine e, ArrayList<Piston> arr, Physics physics) {
        this.e = e;
        this.arr = arr;
        this.physics = physics;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // everything that touches the pistons holds the engine lock
        synchronized (this.e) {
            // toggle gravity lines
            if (e.getKeyChar() == '1'){
                this.e.fieldOn = !this.e.fieldOn;
            }
            // toggle gravity
            if (e.getKeyChar() == '2'){
                this.e.gravityOn = !this.e.gravityOn;
            }
            if (e.getKeyChar() == 's'){
                for (Piston p : arr){
                    p.velocity.x = 0;
                    p.velocity.y = 0;
                }
            }
            if (e.getKeyChar() == 'l'){
                for (Piston p : arr){
                    p.showLine=!p.showLine;
                }
            }
            if (e.getKeyChar() == 'c'){
                for (int i = arr.size()-1; i >= 0; i --){
                    if (arr.get(i) instanceof Circle && arr.get(i) != ghost)
                        arr.remove(i);
                }
                this.e.refreshCouples();
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {

    }


    Pair mouseStart;
    Circle ghost;
    int state = 0;

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    long time = 0;
    double radius = 15;

    @Override
    public void mousePressed(MouseEvent e) {
        boolean left = e.getButton() == MouseEvent.BUTTON1;
        boolean right = e.getButton() == MouseEvent.BUTTON3;
        // right drag used to never start, only BUTTON1 got through here
        if (state == 0 && (left || right) && time + 100 < e.getWhen()){
            time = e.getWhen();
            synchronized (this.e) {
                mouseStart = new Pair(e.getX(),e.getY());
                ghost = new Circle(mouseStart.getCopy(), new Pair (0,0), 0, 0, 1, left ? radius : radius*3, true, true);
                arr.add(ghost);
            }
            state = 1;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        // point the ghost's velocity line where its gonna go
        if (state == 1){
            synchronized (this.e) {
                ghost.velocity = aim(e);
            }
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }

    private Pair aim(MouseEvent e){
        return mouseStart.getCopy().getDifference(new Pair(e.getX(),e.getY())).divideScalar(50);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (state == 1){
            synchronized (this.e) {
                arr.remove(ghost);
                arr.add(new Circle(mouseStart, aim(e), 0, 0, 1, ghost.r, false, true));
                ghost = null;
                this.e.refreshCouples();
            }
            state = 0;
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
