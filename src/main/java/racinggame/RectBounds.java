package racinggame;

/**
 * Pure-Java mutable 2D rectangle class used by Track and TrackObject
 * so model classes remain 100% independent of JavaFX nodes.
 */
public class RectBounds {
    private double x;
    private double y;
    private double width;
    private double height;

    public RectBounds(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= (x + width) && py >= y && py <= (y + height);
    }

    public boolean intersects(RectBounds other) {
        return this.x < other.x + other.width &&
               this.x + this.width > other.x &&
               this.y < other.y + other.height &&
               this.y + this.height > other.y;
    }

    public void setPosition(double newX, double newY) {
        this.x = newX;
        this.y = newY;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getCenterX() { return x + width / 2.0; }
    public double getCenterY() { return y + height / 2.0; }
}
