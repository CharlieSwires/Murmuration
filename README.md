# Murmuration

Extract the ZIP. Open a terminal in the folder containing pom.xml.
With Java 17 or later, launch the supplied build using

    java -jar murmuration.jar

To rebuild with JDK 17 and Maven 3.9, run

    mvn clean package
    java -jar target/murmuration.jar

In Eclipse choose File > Import > Maven > Existing Maven Projects, select this
directory and run sky.Murmuration as a Java Application. No external runtime libraries.

## Experiments

Drag horizontally to orbit and scroll to zoom. Pause to examine depth.
Restart restores the starting flock and camera, retaining slider settings and pause state.
Try 0% alignment, then restart at 100% to compare the same initial conditions.
Each slider scales a steering force from zero to double. Weakening altitude
avoidance can let birds leave the normal flight band. The hills are scenery.

## Model

Flock.java updates 900 birds at fixed 1/60 second steps. Each bird reads the
same previous snapshot before any position changes. Units are arbitrary.

- Separation pushes away within 5 units.
- Alignment matches average velocity within 15 units.
- Cohesion steers towards the centre of those same neighbours.
- Ground and ceiling avoidance predict altitude 0.75 seconds ahead and
  turn progressively within 19 units of either limit (0 and 110).

A speed range of 13–21 and a soft circular horizontal perimeter maintain flight
and visibility. Steering is approximate and cannot guarantee collision avoidance.
This is a Boids-style model, not a calibrated biological simulation.

Murmuration.java rotates coordinates around the vertical axis. With camera depth
Z and focal length f, the scale is f/Z. Screen coordinates are centreX + X*f/Z
and centreY - (Y-55)*f/Z. Bird dimensions use the same scale. Java 2D paints
distant silhouettes first. The wing beat is visual only.
