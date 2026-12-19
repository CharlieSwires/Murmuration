package sky;

import static sky.Settings.*;

import java.util.Random;

final class Flock {
    static final class Bird {
        double x,y,z,u,v,w,ax,ay,az,phase;
        double depth,screenX,screenY,scale,heading;
    }
    final Bird[] birds = new Bird[BIRD_COUNT];
    final double[] weight = {1,1,1,1,1};

    Flock(long seed) {
        Random r = new Random(seed);
        for (int i=0; i<birds.length; i++) {
            Bird b = birds[i] = new Bird();
            double t = r.nextDouble()*2-1;
            b.x = HALF_WIDTH*t + X_SPREAD*r.nextGaussian();
            b.y = MID_ALTITUDE + Y_AMPLITUDE*Math.sin(Y_ARC*t) + Y_SPREAD*r.nextGaussian();
            b.z = Z_AMPLITUDE*Math.cos(Z_ARC*t) + Z_SPREAD*r.nextGaussian();
            b.u = START_FORWARD;
            b.v = START_VERTICAL*Math.cos(Y_ARC*t) + VERTICAL_SPREAD*r.nextGaussian();
            b.w = -START_DEPTH*Math.sin(Z_ARC*t);
            b.phase = r.nextDouble()*INITIAL_PHASE_RANGE;
        }
    }

    // Predict the approach to an altitude limit and bend away progressively.
    private static double avoid(double clearance) {
        return AVOIDANCE_ACCELERATION*Math.max(0,1-clearance/AVOIDANCE_BAND);
    }

    private void steer(Bird b) {
        double sx=0,sy=0,sz=0,du=0,dv=0,dw=0,cx=0,cy=0,cz=0;
        int count=0;
        for (Bird n : birds) {
            double x=n.x-b.x, y=n.y-b.y, z=n.z-b.z;
            double d2=x*x+y*y+z*z;
            if (d2>NEIGHBOUR_SQUARED || d2==0) continue;
            count++;
            cx+=x; cy+=y; cz+=z;
            du+=n.u-b.u; dv+=n.v-b.v; dw+=n.w-b.w;
            if (d2<SEPARATION_SQUARED) {
                double repel=SEPARATION_GAIN*(SEPARATION_RADIUS/Math.sqrt(d2)-1);
                sx-=x*repel; sy-=y*repel; sz-=z*repel;
            }
        }
        double a=ALIGNMENT_GAIN*weight[1]/Math.max(1,count);
        double c=COHESION_GAIN*weight[2]/Math.max(1,count);
        b.ax=weight[0]*sx+a*du+c*cx;
        b.ay=weight[0]*sy+a*dv+c*cy;
        b.az=weight[0]*sz+a*dw+c*cz;
        double predicted=b.y+VERTICAL_LOOKAHEAD*b.v;
        b.ay+=weight[3]*avoid(predicted-GROUND)-weight[4]*avoid(CEILING-predicted);

        // Soft circular perimeter keeps the flock in the viewing area.
        double x=b.x+TURN_LOOKAHEAD*b.u, z=b.z+TURN_LOOKAHEAD*b.w, radius=Math.hypot(x,z);
        if (radius>TURN_RADIUS) {
            double turn=TURN_GAIN*(radius-TURN_RADIUS)/radius;
            b.ax-=x*turn; b.az-=z*turn;
        }
    }

    void step() {
        for (Bird b:birds) steer(b);
        for (Bird b:birds) {
            b.u+=DT*b.ax; b.v+=DT*b.ay; b.w+=DT*b.az;
            double speed=Math.sqrt(b.u*b.u+b.v*b.v+b.w*b.w);
            if (speed<STALL_THRESHOLD) { b.u=RESTART_SPEED; speed=RESTART_SPEED; }
            double factor=Math.min(MAX_SPEED,Math.max(MIN_SPEED,
                    speed+(CRUISE_SPEED-speed)*SPEED_RECOVERY*DT))/speed;
            b.u*=factor; b.v*=factor; b.w*=factor;
            b.x+=DT*b.u; b.y+=DT*b.v; b.z+=DT*b.w;
            b.phase+=DT*(28+0.35*speed);
        }
    }
}
