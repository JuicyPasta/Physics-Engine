import java.awt.*;
import java.util.ArrayList;

/**
 * Created by Jackson and Kyle on 11/13/14.
 * Starting with regular polygons with n-sides
 */
public class Polygon extends Piston {

    int sides;
    double sideLength;

    Pair[] pts;
    ArrayList<Pair> normals;

    public Polygon(Pair position, Pair velocity, double rot, double vrot, boolean ghost, boolean showLine, int sides, double sideLength) {
        super(position, velocity, rot, vrot, 1, ghost, showLine);
        this.sides = sides;
        this.sideLength = sideLength;
        r = sideLength/(2*Math.sin(Math.PI/sides));

        pts = new Pair[sides];
        coordsUpdate();
    }

    public void update(){
        // check the corners once, flipping per corner meant two corners out = no bounce
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (Pair pt : pts){
            minX = Math.min(minX, pt.x); maxX = Math.max(maxX, pt.x);
            minY = Math.min(minY, pt.y); maxY = Math.max(maxY, pt.y);
        }
        if ((minX + velocity.x < 0 && velocity.x < 0) || (maxX + velocity.x >= Main.SIZE && velocity.x > 0)){
            velocity.x *= -1;
        }
        if ((minY + velocity.y < 0 && velocity.y < 0) || (maxY + velocity.y >= Main.SIZE && velocity.y > 0)){
            velocity.y *= -1;
        }

        super.update();
        // corners move with the physics now instead of whenever it got drawn
        coordsUpdate();
    }

    private void coordsUpdate() {
        double angle = rot;

        for (int i = 0; i < sides; i++){
            Pair temp = new Pair (position.x + r*Math.cos(angle), position.y + r*Math.sin(angle));
            pts[i] = temp;
            angle += 2*Math.PI/sides;
        }
        rot += vrot;
        rot %= Math.PI*2;
    }

    //relevent formula:  Side = 2 × Radius × sin(π/n)
    //where radius is distance from center to vertex and n is num of sides
    //exterior angle = 2PI/numOfSides


    public void draw(Graphics g){
        g.setColor(Color.BLACK);
        int[] x = new int [pts.length];
        int[] y = new int [pts.length];
        for (int i = 0; i < pts.length; i++){
            x[i] = (int)pts[i].x;
            y[i] = (int)pts[i].y;
        }
        g.drawPolygon(x,y,sides);
        if(showLine){
            Pair end = position.getCopy().basicAdd(velocity.getCopy().multiplyScalar(10));
            g.drawLine((int)(position.x),(int)(position.y),(int)end.x,(int)end.y);
        }
    }

    @Override
    public double mass() {
        // area of a regular polygon = n * s^2 / (4 * tan(pi/n))
        return sides * sideLength * sideLength / (4 * Math.tan(Math.PI / sides)) * density;
    }

    public ArrayList<Pair> getNormals() {
        return normals;
    }

    public void updateNormals(){
        ArrayList <Pair> lines = new ArrayList <Pair> ();
        for (int q = 0; q < pts.length; q ++){
            lines.add(pts[(q+1)%pts.length].getCopy().getDifference(pts[q]).getNorm().convertUnit());
        }
        normals = lines;
    }
}
