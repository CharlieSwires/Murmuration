package sky;

import java.util.Random;

final class Flock {
    static final double DT = 1.0/60, HEIGHT = 110;
    static final class Bird {
        double x,y,z,u,v,w,ax,ay,az,phase;
        double depth,screenX,screenY,scale,heading;
    }
    final Bird[] birds = new Bird[900];
    final double[] weight = {1,1,1,1,1};

    Flock(long seed) {
        Random r = new Random(seed);
        for (int i=0; i<birds.length; i++) {
            Bird b = birds[i] = new Bird();
            double t = r.nextDouble()*2-1;
            b.x = 58*t + 6*r.nextGaussian();
            b.y = 55 + 13*Math.sin(4*t) + 8*r.nextGaussian();
            b.z = 27*Math.cos(3*t) + 12*r.nextGaussian();
            b.u = 15;
            b.v = 6*Math.cos(4*t) + r.nextGaussian();
            b.w = -8*Math.sin(3*t);
            b.phase = r.nextDouble()*6.28;
        }
    }

    // Predict the approach to an altitude limit and bend away progressively.
    private static double avoid(double clearance) {
        return 32*Math.max(0,1-clearance/19);
    }

    private void steer(Bird b) {
        double sx=0,sy=0,sz=0,du=0,dv=0,dw=0,cx=0,cy=0,cz=0;
        int count=0;
        for (Bird n : birds) {
            double x=n.x-b.x, y=n.y-b.y, z=n.z-b.z;
            double d2=x*x+y*y+z*z;
            if (d2>225 || d2==0) continue;
            count++;
            cx+=x; cy+=y; cz+=z;
            du+=n.u-b.u; dv+=n.v-b.v; dw+=n.w-b.w;
            if (d2<25) {
                double repel=9*(5/Math.sqrt(d2)-1);
                sx-=x*repel; sy-=y*repel; sz-=z*repel;
            }
        }
        double a=2.4*weight[1]/Math.max(1,count);
        double c=1.8*weight[2]/Math.max(1,count);
        b.ax=weight[0]*sx+a*du+c*cx;
        b.ay=weight[0]*sy+a*dv+c*cy;
        b.az=weight[0]*sz+a*dw+c*cz;
        double predicted=b.y+0.75*b.v;
        b.ay+=weight[3]*avoid(predicted)-weight[4]*avoid(HEIGHT-predicted);

        // Soft circular perimeter keeps the flock in the viewing area.
        double x=b.x+b.u, z=b.z+b.w, radius=Math.hypot(x,z);
        if (radius>81) {
            double turn=1.45*(radius-81)/radius;
            b.ax-=x*turn; b.az-=z*turn;
        }
    }

    void step() {
        for (Bird b:birds) steer(b);
        for (Bird b:birds) {
            b.u+=DT*b.ax; b.v+=DT*b.ay; b.w+=DT*b.az;
            double speed=Math.sqrt(b.u*b.u+b.v*b.v+b.w*b.w);
            if (speed<0.001) { b.u=14; speed=14; }
            double factor=Math.min(21,Math.max(13,speed+(17-speed)*DT))/speed;
            b.u*=factor; b.v*=factor; b.w*=factor;
            b.x+=DT*b.u; b.y+=DT*b.v; b.z+=DT*b.w;
            b.phase+=DT*(28+0.35*speed);
        }
    }
}
