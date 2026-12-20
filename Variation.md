# Travelling turns

Close the application. Extract this archive into the existing Murmuration-Configured
directory containing pom.xml. Allow replacement of the three Java source files
and murmuration.jar. Back up any local edits first. The existing pom.xml and
README.md stay in place. Run the supplied build with

    java -jar murmuration.jar

For a source build run mvn clean package and then java -jar target/murmuration.jar.
In Eclipse refresh the project and run sky.Murmuration.

## Comparing the motion

Start at 100% Variation. Try 50% for gentler changes or 130% for larger folds.
For the original simulation, set Variation to 0% and press Restart.
Restart preserves sliders and replays the same random sequence. Change SEED in
Settings.java and rebuild for a different sequence.

The original random initial positions eventually lose their influence as neighbours
match velocity. A new wave now moves through the flock every 2.4 to 4.6 seconds.
A smooth envelope fades each turn in and out. Nearby birds receive similar
steering, while birds farther apart turn at different times. The added acceleration
acts perpendicular to each bird's current velocity.

This is a visual simulation. The waves use the flock centre as a moving reference.
A soft pull towards that centre also helps separated groups rejoin. This supplements
the original local rules. It scales with Cohesion and switches off at zero Variation.
Ground and ceiling avoidance remain soft, particularly at extreme slider settings.

## Settings.java

* WAVE_ACCELERATION sets peak turning acceleration at 100% in world units/s².
* TURN_WAVELENGTH sets the distance between matching phases in world units.
  Shorter wavelengths make neighbouring groups disagree more.
* SHORTEST_TURN and LONGEST_TURN bound the random duration in seconds.
  Keep both positive and the upper value strictly larger.
* REGROUP_RADIUS sets where the extra pull begins in world units.
  REGROUP_LOOKAHEAD predicts displacement in seconds. REGROUP_GAIN sets
  acceleration per excess distance. Set the gain to zero to allow groups to split.
