package racinggame;

/**
 * Boost pad track object (Light Surge Node).
 * Compact 18x18 hitbox; appears and disappears dynamically.
 */
public class Boost extends TrackObject {

    public Boost(double x, double y) {
        super(x, y, 18.0, 18.0, "BOOST", 7.5);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.activateBoost(2.0);
    }
}
