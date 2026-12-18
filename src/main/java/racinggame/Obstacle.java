package racinggame;

/**
 * Obstacle track object (Derezzed Identity Disc Mine).
 * Compact 16x16 hitbox; appears and disappears dynamically.
 */
public class Obstacle extends TrackObject {

    public Obstacle(double x, double y) {
        super(x, y, 16.0, 16.0, "OBSTACLE", 8.0);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();
    }
}
