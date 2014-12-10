import java.awt.*;

/**
 * Created by Jackson on 11/13/14.
 */

import java.util.*;
public class Engine implements Runnable{
    ArrayList <Piston> pistons;
    Physics phys;
    boolean gravityOn;
    boolean fieldOn; // draw the gravity field
    public Engine(ArrayList<Piston> pistons, Physics phys){
        this.pistons = pistons;
        // share the physics with main, it used to make its own so nothing collided until you clicked
        this.phys = phys;
        gravityOn = false;
        fieldOn = false;
        refreshCouples();
    }
    public synchronized void refreshCouples (){ //refreshes physics refreshCouples
        phys.refreshCouples(pistons);
    }
    public synchronized void update(){

        phys.resolveCollisions();
        if (gravityOn) {
            phys.updateGrav();
        }

        for (int i = 0; i < pistons.size(); i++){
            pistons.get(i).update();
        }
    }

    @Override
    public void run() {
        while (true){
            try {
                //TODO: better way to do this is to define speed as a pixels/ms and pass in (msSinceLastPass), that way you get max refresh rate
                Thread.sleep(1000/60);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            update();
        }
    }
}
