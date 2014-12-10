import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Physics{
    double GRAV_CONST = 1;
    ArrayList<Piston> arr;
    ArrayList <Couple> couples;
    Physics(ArrayList<Piston> arr){
        this.arr = arr;
        this.couples = new ArrayList<Couple> ();
    }
    public void refreshCouples (ArrayList <Piston> others){
        // always clear, otherwise pistons removed with 'c' keep colliding
        couples.clear();
        for (int i = 0; i < others.size(); i ++){
            for (int j = i+1; j < others.size(); j++){
                couples.add(new Couple(others.get(i), others.get(j)));
            }
        }
    }

    public void updateGrav (){
        for (Couple coup : couples) {
            Piston a = coup.a;
            Piston b = coup.b;
            if ((!a.ghost && !b.ghost)) {

                // dont let the force blow up when they overlap, it used to launch things off the screen
                double distance = Math.max(distance(a, b), a.r + b.r);
                double force = GRAV_CONST * a.mass() * b.mass() / (distance * distance);
                // Makes a pair that points toward the other piston
                Pair direction = new Pair(b.position.x - a.position.x, b.position.y - a.position.y);
                // Converts the pair into a unit pair
                direction.convertUnit();
                // Multiplies the unit by the force
                direction.multiplyScalar(force);
                Pair dir2 = new Pair(-direction.x, -direction.y);
                // Converts the force into acceleration
                direction.divideScalar(a.mass());
                dir2.divideScalar(b.mass());

                a.acc.basicAdd(direction);
                b.acc.basicAdd(dir2);
            }
        }
    }

    public void drawGrav(Graphics g){
        for (int i = 0; i < Main.SIZE; i+=10){
            for (int j = 0; j < Main.SIZE; j+=10){
                Pair force = new Pair(0,0);
                for (int q = 0; q < arr.size(); q++) {
                    Pair temp = new Pair(i, j).getDifference(arr.get(q).position);
                    double magnitude = GRAV_CONST * arr.get(q).mass() / Math.pow(temp.r(), 2);
                    force.basicAdd(temp.multiplyScalar(magnitude));
                }
                double var1 = 5*Math.cos(force.theta());
                double var2 = 5*Math.sin(force.theta());
                int color = 255- (int) (force.r());
                if (color < 0) color = 0;
                g.setColor(new Color(color,color,color));
                g.fillRect((int)(i - 5),(int)( j - 5),10,10);
                g.setColor(Color.BLACK);

//                g.drawLine((int)(i - var2),(int)( j + var1),(int)(i + var2),(int)( j - var1));
                g.drawLine((int)(i + var2),(int)( j - var1),(int)(i - var2),(int)( j + var1));
            }
        }
    }

    public double distance(Piston a, Piston b){
        return Math.sqrt(Math.pow(a.position.x - b.position.x, 2) + Math.pow(a.position.y - b.position.y, 2));
    }

    public double angle(Piston a, Piston b){
        return Math.atan((a.position.y - b.position.y)/(a.position.x - b.position.x));
    }

    public Pair getAcceleration(Piston b, double force, double angle){
        Pair v = new Pair();
        v.x += force * Math.cos(angle) / b.mass();
        v.y += force * Math.sin(angle) / b.mass();
        return v;
    }

    public void resolveCollisions(){
        for (int i = 0; i < arr.size(); i++) {
            if (arr.get(i) instanceof Polygon) ((Polygon) arr.get(i)).updateNormals();
        }
        for (Couple coup : couples){
            Piston pista = coup.a;
            Piston pistb = coup.b;
            if (pista.ghost || pistb.ghost) continue;

            // CIRCLE - CIRCLE
            if (pista instanceof Circle && pistb instanceof Circle){
                Circle a = (Circle) pista;
                Circle b = (Circle) pistb;
                Pair contactVect = a.position.getCopy().getDifference(b.position.getCopy());
                double dist = a.r+b.r - contactVect.r();
                if (dist >= 0){
                    collide(contactVect.convertUnit(),dist,a,b);
                }
            }
            // POLYGON - CIRCLE --> CIRCLE - POLYGON
            if (pista instanceof Polygon && pistb instanceof Circle){
                Piston copy = pista;
                pista = pistb;
                pistb = copy;
            }
            // CIRCLE - POLYGON
            if (pista instanceof Circle && pistb instanceof Polygon){
                Circle a = (Circle) pista;
                Polygon b = (Polygon) pistb;

                // copy the list, adding to b's normals directly made them pile up every frame
                ArrayList<Pair> normals = new ArrayList<Pair>(b.getNormals());
                for (int q = 0; q < b.pts.length; q ++){
                    normals.add(a.position.getCopy().getDifference(b.pts[q]).convertUnit());
                }

                // circle projects to [center - r, center + r] on every axis
                double minPen = Double.MAX_VALUE;
                Pair finNormal = null;
                for (Pair normal : normals) {
                    double circPt = a.position.dotProduct(normal);
                    double[] range = project(b.pts, normal);
                    double penDepth = Math.min(range[1] - (circPt - a.r), (circPt + a.r) - range[0]);
                    // found a gap, so they arent touching
                    if (penDepth <= 0){
                        finNormal = null;
                        break;
                    }
                    if (penDepth < minPen) {
                        minPen = penDepth;
                        finNormal = normal;
                    }
                }

                if (finNormal != null) {
                    collide(pointAtB(finNormal, a, b), minPen, a, b);
                }

            }
            // POLYGON - POLYGON
            if (pista instanceof Polygon && pistb instanceof Polygon){
                Polygon a = (Polygon) pista;
                Polygon b = (Polygon) pistb;

                ArrayList<Pair> normals = new ArrayList<Pair>(a.getNormals());
                normals.addAll(b.getNormals());

                // Find the axis of least penetration
                double minPen = Double.MAX_VALUE;
                Pair finNormal = null;
                for (Pair normal : normals) {
                    double[] arange = project(a.pts, normal);
                    double[] brange = project(b.pts, normal);
                    double penDepth = Math.min(arange[1] - brange[0], brange[1] - arange[0]);
                    if (penDepth <= 0){
                        finNormal = null;
                        break;
                    }
                    if (penDepth < minPen) {
                        minPen = penDepth;
                        finNormal = normal;
                    }
                }

                if (finNormal != null) {
                    collide(pointAtB(finNormal, a, b), minPen, a, b);
                }
            }

        }
    }

    // min and max of the points projected onto a unit axis
    // (used to take the length of the projection, which lost the sign and broke SAT for half the axes)
    private double[] project(Pair[] pts, Pair axis){
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (Pair pair : pts) {
            double projection = pair.dotProduct(axis);
            if (projection > max) max = projection;
            if (projection < min) min = projection;
        }
        return new double[]{min, max};
    }

    // collide() wants the normal pointing from a to b
    private Pair pointAtB(Pair normal, Piston a, Piston b){
        Pair n = normal.getCopy();
        if (a.position.getCopy().getDifference(b.position).dotProduct(n) < 0) n.multiplyScalar(-1);
        return n;
    }

    double elasticity = .9;
    public void collide (Pair normal, double depth, Piston a, Piston b){
        double ratioB = a.mass()/(a.mass()+b.mass());
        double ratioA = b.mass()/(a.mass()+b.mass());
        a.position = a.position.subtract(normal.getCopy().multiplyScalar(ratioA*depth));
        b.position = b.position.add(normal.getCopy().multiplyScalar(ratioB*depth));

        Pair relativeVelocity = a.velocity.getCopy().getDifference(b.velocity);
        double cosine = relativeVelocity.dotProduct(normal);
        if(cosine > 0)
            return;

        // Handles spinning
        //find where a and b collided relative to the normal
        Pair plane = normal.getCopy().getNorm();
        double dist = a.position.dotProduct(plane) - b.position.dotProduct(plane);
        double aratio = dist/a.r; // ratio of how much goes to spin and how much goes to position
        double bratio = dist/b.r; // if the ratio is 1, 100% goes to spin, if 0, all goes to velocity
        a.vrot = a.vrot - aratio/50;
        b.vrot = b.vrot + bratio/50;
//        a.vrot = a.vrot + aratio * cosine / (a.mass()/(a.mass()+b.mass())) /100;
//        b.vrot = b.vrot - bratio * cosine / (b.mass()/(a.mass()+b.mass())) /100;


        // Handles movement
        cosine *= -elasticity;
        double j = (-(1+elasticity) * cosine) / (1/a.mass() + 1/b.mass());
        Pair impulse = normal.getCopy().multiplyScalar(j);
        a.velocity = a.velocity.add(impulse.getCopy().divideScalar(a.mass()));
        b.velocity = b.velocity.subtract(impulse.getCopy().divideScalar(b.mass()));
    }
}
