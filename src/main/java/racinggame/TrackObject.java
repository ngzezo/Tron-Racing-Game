package racinggame;

/**
 * Base class for all objects placed on the track (Obstacle, Boost, OilSpill).
 * Demonstrates Polymorphism via applyEffect(Vehicle v).
 * Includes a dynamic Appear & Disappear lifecycle timer so power-ups naturally
 * appear, vanish, and relocate to spread-out random coordinates around the circuit.
 */
public abstract class TrackObject {
    private final RectBounds bounds;
    private final String label;
    private boolean activeVisible;
    private double lifecycleTimer;

    public TrackObject(double x, double y, double width, double height, String label, double initialDuration) {
        this.bounds = new RectBounds(x, y, width, height);
        this.label = label;
        this.activeVisible = true;
        this.lifecycleTimer = initialDuration;
    }

    public abstract void applyEffect(Vehicle v);

    public void relocate(double newX, double newY) {
        this.bounds.setPosition(newX, newY);
    }

    /**
     * Temporarily hides this item so it disappears from the track and respawns
     * at a new random spread-out spot after cooldownSeconds.
     */
    public void hideForRespawn(double cooldownSeconds) {
        this.activeVisible = false;
        this.lifecycleTimer = cooldownSeconds;
    }

    public void showAtNewLocation(double visibleDurationSeconds) {
        this.activeVisible = true;
        this.lifecycleTimer = visibleDurationSeconds;
    }

    /**
     * Advances the appear/disappear timer. Returns true when the timer expires
     * and the Track should toggle its state or relocate it.
     */
    public boolean tickLifecycle(double dt) {
        lifecycleTimer -= dt;
        return lifecycleTimer <= 0;
    }

    public boolean isActiveVisible() { return activeVisible; }
    public RectBounds getBounds() { return bounds; }
    public String getLabel() { return label; }
}
