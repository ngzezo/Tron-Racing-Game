package racinggame;

/**
 * Pure-Java RoadSegment representing a straight, vertical, or diagonal section
 * of a Formula 1 circuit with a given half-width (radius).
 */
public class RoadSegment {
    private final double x1;
    private final double y1;
    private final double x2;
    private final double y2;
    private final double halfWidth;
    private final boolean mainRoute;

    public RoadSegment(double x1, double y1, double x2, double y2, double halfWidth, boolean mainRoute) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.halfWidth = halfWidth;
        this.mainRoute = mainRoute;
    }

    public double[] getClosestPoint(double px, double py) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double lenSq = dx * dx + dy * dy;
        if (lenSq < 0.0001) {
            return new double[]{x1, y1};
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / lenSq;
        t = Math.max(0.0, Math.min(1.0, t));
        return new double[]{x1 + t * dx, y1 + t * dy};
    }

    public double distanceToPoint(double px, double py) {
        double[] closest = getClosestPoint(px, py);
        return Math.hypot(px - closest[0], py - closest[1]);
    }

    public double getSegmentAngleDegrees() {
        return Math.toDegrees(Math.atan2(y2 - y1, x2 - x1));
    }

    public double getX1() { return x1; }
    public double getY1() { return y1; }
    public double getX2() { return x2; }
    public double getY2() { return y2; }
    public double getHalfWidth() { return halfWidth; }
    public boolean isMainRoute() { return mainRoute; }
}
