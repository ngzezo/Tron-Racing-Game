package racinggame;

/**
 * Pure-Java data model representing a living, animated architectural structure
 * placed around or inside the F1 circuit (e.g., Spinning Reactor Turbines,
 * Cheering Neon Grandstands, Sweeping Searchlight Towers, Cyber-Skyscrapers,
 * Rotating Radar Dishes, and the Pharos Cyber-Lighthouse).
 */
public class WorldStructure {
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final String type;
    private final String title;
    private final String accentHex;

    public WorldStructure(double x, double y, double width, double height,
                          String type, String title, String accentHex) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = type;
        this.title = title;
        this.accentHex = accentHex;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getCenterX() { return x + width / 2.0; }
    public double getCenterY() { return y + height / 2.0; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getAccentHex() { return accentHex; }
}
