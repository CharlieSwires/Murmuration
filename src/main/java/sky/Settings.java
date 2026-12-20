package sky;

/**
 * Edit these defaults and rebuild. Distances use arbitrary world units (U),
 * time uses seconds. All behavioural values are design choices, not measurements.
 */
public final class Settings {
    private Settings() {}

    // Population, repeatable starting state and integration frequency (Hz).
    public static final int BIRD_COUNT = 900;
    public static final int SEED = 42;
    public static final int STEPS_PER_SECOND = 60;
    public static final double DT = 1.0 / STEPS_PER_SECOND;

    // Perception in U. Keep separation inside the neighbourhood. Squared cutoffs avoid square roots.
    public static final double NEIGHBOUR_RADIUS = 15.0;
    public static final double SEPARATION_RADIUS = 5.0;
    public static final double NEIGHBOUR_SQUARED = NEIGHBOUR_RADIUS * NEIGHBOUR_RADIUS;
    public static final double SEPARATION_SQUARED = SEPARATION_RADIUS * SEPARATION_RADIUS;

    // Separation and cohesion gains in 1/s². Alignment gain in 1/s.
    public static final double SEPARATION_GAIN = 9.0;
    public static final double ALIGNMENT_GAIN = 2.4;
    public static final double COHESION_GAIN = 1.8;

    // Flight envelope in U, prediction in seconds, vertical acceleration in U/s².
    public static final double GROUND = 0.0;
    public static final double CEILING = 110.0;
    public static final double MID_ALTITUDE = (GROUND + CEILING) / 2;
    public static final double AVOIDANCE_BAND = 19.0;
    public static final double VERTICAL_LOOKAHEAD = 0.75;
    public static final double AVOIDANCE_ACCELERATION = 32.0;

    // Horizontal boundary radius (U), prediction (s), restoring gain (1/s²).
    public static final double TURN_RADIUS = 81.0;
    public static final double TURN_LOOKAHEAD = 1.0;
    public static final double TURN_GAIN = 1.45;

    // Speeds in U/s. Keep cruise between minimum and maximum. Recovery rate in 1/s.
    public static final double MIN_SPEED = 13.0;
    public static final double CRUISE_SPEED = 17.0;
    public static final double MAX_SPEED = 21.0;
    public static final double STALL_THRESHOLD = 0.001;
    public static final double RESTART_SPEED = 14.0;
    public static final double SPEED_RECOVERY = 1.0;

    // Initial curved flock. Lengths and Gaussian spreads in U, angles in radians.
    public static final double HALF_WIDTH = 58.0;
    public static final double X_SPREAD = 6.0;
    public static final double Y_AMPLITUDE = 13.0;
    public static final double Y_ARC = 4.0;
    public static final double Y_SPREAD = 8.0;
    public static final double Z_AMPLITUDE = 27.0;
    public static final double Z_ARC = 3.0;
    public static final double Z_SPREAD = 12.0;

    // Starting velocity components and vertical spread in U/s.
    public static final double START_FORWARD = 15.0;
    public static final double START_VERTICAL = 6.0;
    public static final double VERTICAL_SPREAD = 1.0;
    public static final double START_DEPTH = 8.0;

    // Wing phase in radians, base rate in rad/s and speed contribution in rad/U.
    public static final double INITIAL_PHASE_RANGE = 6.28;
    public static final double BASE_FLAP_RATE = 28.0;
    public static final double FLAP_PER_SPEED = 0.35;

    // Camera distance and near plane in U, yaw in radians, drag in rad/pixel.
    public static final double CAMERA_DISTANCE = 260.0;
    public static final double NEAR_PLANE = 1.0;
    public static final double INITIAL_YAW = 0.25;
    public static final double DRAG_RATE = 0.008;
    public static final double INITIAL_ZOOM = 1.0;
    public static final double MIN_ZOOM = 0.6;
    public static final double MAX_ZOOM = 3.0;
    public static final double WHEEL_FACTOR = 0.91;

    // Focal length as fractions of viewport dimensions and vertical centre as fraction of height.
    public static final double FOCAL_WIDTH = 0.93;
    public static final double FOCAL_HEIGHT = 1.47;
    public static final double CENTRE_Y = 0.445;

    // Window pixels, timer milliseconds, maximum catch-up seconds and slider percentages.
    public static final int WINDOW_WIDTH = 1120;
    public static final int WINDOW_HEIGHT = 660;
    public static final int TIMER_MS = 16;
    public static final double MAX_CATCH_UP = 0.08;
    public static final int DEFAULT_PERCENT = 100;
    public static final int MAX_PERCENT = 200;

    // Travelling turns. Durations in seconds, wavelength in U, acceleration in U/s².
    public static final double SHORTEST_TURN = 2.4;
    public static final double LONGEST_TURN = 4.6;
    public static final double TURN_WAVELENGTH = 82.0;
    public static final double WAVE_ACCELERATION = 14.0;
    public static final double REGROUP_RADIUS = 30.0; // U
    public static final double REGROUP_GAIN = 0.85; // 1/s²
    public static final double REGROUP_LOOKAHEAD = 0.8; // seconds
    public static final int VARIATION_INDEX = 5;
}
