package sky;

import static sky.Settings.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import static sky.Flock.Bird;

public final class Murmuration extends JPanel {
    private Flock flock=new Flock(SEED);
    private Bird[] order=flock.birds.clone();
    private double angle=INITIAL_YAW, zoom=INITIAL_ZOOM, lag;
    private int drag;
    private boolean paused;
    private long last=System.nanoTime();
    private BufferedImage landscape;
    private final Path2D wings=new Path2D.Double();

    Murmuration() {
        setPreferredSize(new Dimension(WINDOW_WIDTH,WINDOW_HEIGHT));
        MouseAdapter mouse=new MouseAdapter() {
            public void mousePressed(MouseEvent e) { drag=e.getX(); }
            public void mouseDragged(MouseEvent e) {
                angle+=(e.getX()-drag)*DRAG_RATE;
                drag=e.getX();
                repaint();
            }
            public void mouseWheelMoved(MouseWheelEvent e) {
                zoom=Math.max(MIN_ZOOM,Math.min(MAX_ZOOM,zoom*Math.pow(WHEEL_FACTOR,e.getWheelRotation())));
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    private static BufferedImage sunset(int w,int h) {
        BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new LinearGradientPaint(0,0,0,h,new float[]{0,.48f,.81f,1},
            new Color[]{new Color(0x426487),new Color(0xb7b2bb),new Color(0xffb688),new Color(0xffdc99)}));
        g.fillRect(0,0,w,h);
        int x=w*77/100,y=h*78/100,r=h/24;
        g.setPaint(new RadialGradientPaint(x,y,7*r,new float[]{0,1},
            new Color[]{new Color(255,208,120,190),new Color(255,204,130,0)}));
        g.fillRect(0,0,w,h);
        g.setColor(new Color(0xffefbf));
        g.fillOval(x-r,y-r,2*r,2*r);
        Random rng=new Random(17);
        for(int layer=0;layer<3;layer++) {
            g.setColor(new Color(new int[]{0xac7771,0x6e5662,0x302f42}[layer]));
            Path2D ridge=new Path2D.Double();
            ridge.moveTo(0,h);
            for(int i=0;i<=w;i++){
                double t=12.0*i/w+layer*4;
                ridge.lineTo(i,h*(.865+.045*layer+.021*Math.sin(t)+.009*Math.cos(2.8*t))-rng.nextDouble()*(1+layer*2));
            }
            ridge.lineTo(w,h);
            g.fill(ridge);
        }
        g.dispose();
        return img;
    }

    @Override protected void paintComponent(Graphics graphics) {
        int w=getWidth(), h=getHeight();
        if(w<1 || h<1) return;
        if(landscape==null || landscape.getWidth()!=w || landscape.getHeight()!=h)
            landscape=sunset(w,h);
        Graphics2D g=(Graphics2D)graphics.create();
        g.drawImage(landscape,0,0,null);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        double cos=Math.cos(angle), sin=Math.sin(angle), focal=Math.min(w*FOCAL_WIDTH,h*FOCAL_HEIGHT)*zoom;
        for(Bird b:order) {
            b.depth=CAMERA_DISTANCE+b.z*cos-b.x*sin;
            b.scale=focal/Math.max(NEAR_PLANE,b.depth);
            b.screenX=w*.5+(b.x*cos+b.z*sin)*b.scale;
            b.screenY=h*CENTRE_Y-(b.y-MID_ALTITUDE)*b.scale;
            b.heading=b.u*cos+b.w*sin;
        }
        Arrays.sort(order,Comparator.comparingDouble((Bird b)->b.depth).reversed());
        g.setColor(new Color(0x1b1b2b));
        for(Bird b:order) {
            if(b.depth<NEAR_PLANE) continue;
            double x=b.screenX,y=b.screenY,s=b.scale;
            double span=s*(1.55-.029*Math.abs(b.heading));
            double lift=s*(.28+.85*Math.sin(b.phase)), tilt=.036*s*b.v*Math.signum(b.heading);
            wings.reset();
            wings.moveTo(x-span,y-lift+tilt);
            wings.quadTo(x-.5*span,y-.55*s,x,y-.18*s);
            wings.quadTo(x+.5*span,y-.55*s,x+span,y-lift-tilt);
            wings.lineTo(x+.23*span,y+.14*s);
            wings.lineTo(x-.23*span,y+.14*s);
            wings.closePath();
            g.fill(wings);
            g.fill(new Ellipse2D.Double(x-.52*s,y-.26*s,1.04*s,.52*s));
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif",Font.PLAIN,14));
        g.drawString("M U R M U R A T I O N    /    "+order.length+" birds"+(paused?"    /    Paused":""),22,31);
        g.drawString("Drag to orbit     •     Wheel to zoom",22,h-13);
        g.dispose();
    }

    private void tick() {
        long now=System.nanoTime();
        if(!paused) lag+=Math.min(MAX_CATCH_UP,(now-last)*1e-9);
        last=now;
        while(lag>=DT) { flock.step(); lag-=DT; }
        repaint();
    }

    private void showWindow() {
        JFrame frame=new JFrame("Murmuration");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(this);
        JPanel bar=new JPanel(new GridLayout(1,0,8,0));
        String[] names={"Separation","Alignment","Cohesion","Ground","Ceiling","Variation"};
        for(int i=0;i<names.length;i++){
            int index=i;
            JPanel box=new JPanel(new BorderLayout());
            JLabel label=new JLabel(names[i]+"  100%",SwingConstants.CENTER);
            JSlider slider=new JSlider(0,MAX_PERCENT,DEFAULT_PERCENT);
            slider.addChangeListener(e->{
                flock.weight[index]=slider.getValue()/100.0;
                label.setText(names[index]+"  "+slider.getValue()+"%");
            });
            box.add(label,BorderLayout.NORTH);
            box.add(slider);
            bar.add(box);
        }
        JButton pause=new JButton("Pause"),reset=new JButton("Restart");
        pause.addActionListener(e->{ paused=!paused; pause.setText(paused?"Resume":"Pause"); });
        reset.addActionListener(e->{
            Flock fresh=new Flock(SEED);
            System.arraycopy(flock.weight,0,fresh.weight,0,fresh.weight.length);
            flock=fresh;
            order=flock.birds.clone();
            angle=INITIAL_YAW; zoom=INITIAL_ZOOM; lag=0;
        });
        JPanel buttons=new JPanel(new GridLayout(2,1));
        buttons.add(pause); buttons.add(reset); bar.add(buttons);
        frame.add(bar,BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        last=System.nanoTime();
        new Timer(TIMER_MS,e->tick()).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->new Murmuration().showWindow());
    }
}
