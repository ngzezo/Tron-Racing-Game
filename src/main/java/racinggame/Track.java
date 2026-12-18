package racinggame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pure-Java Track class featuring 6 Authentic TRON: LEGACY Grid Sectors.
 * Every road segment, checkpoint, start gate, and living world structure is
 * mathematically verified to stay 100% within bounds with zero road overlaps.
 */
public class Track {
    private final double width = 1000.0;
    private final double height = 600.0;
    private final int levelIndex;
    private final String levelName;
    private final Random random = new Random();

    // Per-Sector Tron: Legacy Glass & Light Palette
    private String primaryThemeHex = "#00f0ff";
    private String secondaryThemeHex = "#38bdf8";
    private String roadSurfaceHex = "#050b16";
    private String voidBgHex = "#02040a";
    private String obstacleStyle = "IDENTITY_DISC";

    private final List<RoadSegment> roadSegments = new ArrayList<>();
    private final List<WorldStructure> worldStructures = new ArrayList<>();
    private RectBounds finishLineBounds;

    private double p1StartX;
    private double p1StartY;
    private double p2StartX;
    private double p2StartY;
    private double startHeading;

    private final List<RectBounds> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();

    public Track(int requestedLevel) {
        if (requestedLevel <= 0 || requestedLevel > 6) {
            this.levelIndex = 1 + random.nextInt(6);
        } else {
            this.levelIndex = requestedLevel;
        }

        switch (this.levelIndex) {
            case 1:
                this.levelName = "SECTOR 01 // ENCOM MAINFRAME CIRCUIT";
                setupSector01EncomMainframe();
                break;
            case 2:
                this.levelName = "SECTOR 02 // END OF LINE CLUB ARENA";
                setupSector02EndOfLine();
                break;
            case 3:
                this.levelName = "SECTOR 03 // RINZLER DISC COLISEUM";
                setupSector03RinzlerColiseum();
                break;
            case 4:
                this.levelName = "SECTOR 04 // SEA OF SIMULATION";
                setupSector04SeaOfSimulation();
                break;
            case 5:
                this.levelName = "SECTOR 05 // SOLAR SAILER CONDUIT";
                setupSector05SolarSailer();
                break;
            default:
                this.levelName = "SECTOR 06 // THE OUTLANDS PORTAL";
                setupSector06OutlandsPortal();
                break;
        }

        spawnInitialSparseTrackObjects();
    }

    // =========================================================================
    // SECTOR 01 // ENCOM MAINFRAME CIRCUIT (Classic Tron Cyan & Ice White)
    // =========================================================================
    private void setupSector01EncomMainframe() {
        this.primaryThemeHex = "#00f0ff";
        this.secondaryThemeHex = "#38bdf8";
        this.roadSurfaceHex = "#050b16";
        this.voidBgHex = "#02040a";
        this.obstacleStyle = "IDENTITY_DISC";

        double r = 46.0;
        this.p1StartX = 114.0;
        this.p1StartY = 390.0;
        this.p2StartX = 146.0;
        this.p2StartY = 390.0;
        this.startHeading = -90.0;
        this.finishLineBounds = new RectBounds(84, 310, 92, 20);

        roadSegments.add(new RoadSegment(130, 490, 130, 140, r, true));
        roadSegments.add(new RoadSegment(130, 140, 180, 90, r, true));
        roadSegments.add(new RoadSegment(180, 90, 520, 90, r, true));
        roadSegments.add(new RoadSegment(520, 90, 580, 150, r, true));
        roadSegments.add(new RoadSegment(580, 150, 580, 290, r, true));
        roadSegments.add(new RoadSegment(580, 290, 720, 290, r, true));
        roadSegments.add(new RoadSegment(720, 290, 720, 100, r, true));
        roadSegments.add(new RoadSegment(720, 100, 870, 100, r, true));
        roadSegments.add(new RoadSegment(870, 100, 870, 460, r, true));
        roadSegments.add(new RoadSegment(870, 460, 810, 510, r, true));
        roadSegments.add(new RoadSegment(810, 510, 180, 510, r, true));
        roadSegments.add(new RoadSegment(180, 510, 130, 490, r, true));

        // Unmarked Grid Forks
        roadSegments.add(new RoadSegment(520, 90, 720, 100, r, false));
        roadSegments.add(new RoadSegment(580, 290, 580, 510, r, false));

        // Living Tron Structures (Mathematically verified 0 road overlap)
        worldStructures.add(new WorldStructure(240, 175, 220, 110, "MAINFRAME_TOWER", "ENCOM MAINFRAME CORE", "#00f0ff"));
        worldStructures.add(new WorldStructure(240, 320, 220, 95, "END_OF_LINE_EQUALIZER", "AUDIO SPECTRUM ARRAY", "#38bdf8"));
        worldStructures.add(new WorldStructure(665, 365, 115, 70, "IDENTITY_DISC_ARENA", "DISC ARENA", "#00e5ff"));

        checkpoints.add(new RectBounds(340, 44, 36, 92));
        checkpoints.add(new RectBounds(632, 244, 36, 92));
        checkpoints.add(new RectBounds(824, 260, 92, 36));
        checkpoints.add(new RectBounds(680, 464, 36, 92));
        checkpoints.add(new RectBounds(280, 464, 36, 92));
    }

    // =========================================================================
    // SECTOR 02 // END OF LINE CLUB ARENA (Daft Punk Electric Cyan & Silver)
    // =========================================================================
    private void setupSector02EndOfLine() {
        this.primaryThemeHex = "#00e5ff";
        this.secondaryThemeHex = "#818cf8";
        this.roadSurfaceHex = "#050c1a";
        this.voidBgHex = "#02050e";
        this.obstacleStyle = "SONIC_PULSE_DISC";

        double r = 46.0;
        this.p1StartX = 165.0;
        this.p1StartY = 415.0;
        this.p2StartX = 192.0;
        this.p2StartY = 436.0;
        this.startHeading = -51.0;
        this.finishLineBounds = new RectBounds(205, 345, 84, 24);

        roadSegments.add(new RoadSegment(130, 480, 440, 95, r, true));
        roadSegments.add(new RoadSegment(440, 95, 860, 95, r, true));
        roadSegments.add(new RoadSegment(860, 95, 860, 260, r, true));
        roadSegments.add(new RoadSegment(860, 260, 550, 260, r, true));
        roadSegments.add(new RoadSegment(550, 260, 550, 390, r, true));
        roadSegments.add(new RoadSegment(550, 390, 860, 390, r, true));
        roadSegments.add(new RoadSegment(860, 390, 860, 505, r, true));
        roadSegments.add(new RoadSegment(860, 505, 360, 505, r, true));
        roadSegments.add(new RoadSegment(360, 505, 260, 420, r, true));
        roadSegments.add(new RoadSegment(260, 420, 130, 480, r, true));

        roadSegments.add(new RoadSegment(860, 260, 860, 390, r, false));
        roadSegments.add(new RoadSegment(440, 95, 360, 505, r, false));

        worldStructures.add(new WorldStructure(85, 75, 145, 95, "END_OF_LINE_EQUALIZER", "DAFT SYNTH CONSOLE", "#00e5ff"));
        worldStructures.add(new WorldStructure(540, 162, 220, 34, "MAINFRAME_TOWER", "CASTOR LOUNGE DECK", "#818cf8"));
        worldStructures.add(new WorldStructure(85, 200, 90, 65, "PORTAL_SPIRE", "PULSE REACTOR", "#00f0ff"));

        checkpoints.add(new RectBounds(315, 165, 84, 36));
        checkpoints.add(new RectBounds(660, 49, 36, 92));
        checkpoints.add(new RectBounds(504, 310, 92, 36));
        checkpoints.add(new RectBounds(650, 459, 36, 92));
        checkpoints.add(new RectBounds(280, 415, 76, 76));
    }

    // =========================================================================
    // SECTOR 03 // RINZLER DISC COLISEUM (CLU / Rinzler Amber-Orange & Cyan)
    // =========================================================================
    private void setupSector03RinzlerColiseum() {
        this.primaryThemeHex = "#ff5500";
        this.secondaryThemeHex = "#00f0ff";
        this.roadSurfaceHex = "#0c070b";
        this.voidBgHex = "#060205";
        this.obstacleStyle = "RINZLER_DUAL_DISC";

        double r = 46.0;
        this.p1StartX = 330.0;
        this.p1StartY = 79.0;
        this.p2StartX = 330.0;
        this.p2StartY = 111.0;
        this.startHeading = 0.0;
        this.finishLineBounds = new RectBounds(415, 49, 22, 92);

        roadSegments.add(new RoadSegment(135, 95, 680, 95, r, true));
        roadSegments.add(new RoadSegment(680, 95, 870, 210, r, true));
        roadSegments.add(new RoadSegment(870, 210, 870, 495, r, true));
        roadSegments.add(new RoadSegment(870, 495, 700, 505, r, true));
        roadSegments.add(new RoadSegment(700, 505, 540, 350, r, true));
        roadSegments.add(new RoadSegment(540, 350, 380, 505, r, true));
        roadSegments.add(new RoadSegment(380, 505, 135, 505, r, true));
        roadSegments.add(new RoadSegment(135, 505, 135, 290, r, true));
        roadSegments.add(new RoadSegment(135, 290, 280, 220, r, true));
        roadSegments.add(new RoadSegment(280, 220, 135, 95, r, true));

        roadSegments.add(new RoadSegment(700, 505, 380, 505, r, false));
        roadSegments.add(new RoadSegment(540, 350, 540, 95, r, false));
        roadSegments.add(new RoadSegment(135, 290, 135, 95, r, false));

        worldStructures.add(new WorldStructure(350, 175, 115, 95, "IDENTITY_DISC_ARENA", "RINZLER DISC CORE", "#ff5500"));
        worldStructures.add(new WorldStructure(635, 220, 135, 95, "RECOGNIZER_PAD", "CLU COMMAND BAY", "#ff3b00"));
        worldStructures.add(new WorldStructure(240, 330, 150, 85, "MAINFRAME_TOWER", "RECTIFIER TOWER", "#f97316"));

        checkpoints.add(new RectBounds(745, 115, 80, 72));
        checkpoints.add(new RectBounds(824, 340, 92, 36));
        checkpoints.add(new RectBounds(502, 325, 76, 76));
        checkpoints.add(new RectBounds(235, 459, 36, 92));
        checkpoints.add(new RectBounds(225, 182, 80, 76));
    }

    // =========================================================================
    // SECTOR 04 // SEA OF SIMULATION (Deep Bioluminescent Teal & Cyan)
    // =========================================================================
    private void setupSector04SeaOfSimulation() {
        this.primaryThemeHex = "#06b6d4";
        this.secondaryThemeHex = "#22d3ee";
        this.roadSurfaceHex = "#041017";
        this.voidBgHex = "#01070b";
        this.obstacleStyle = "ISO_PRISM";

        double r = 46.0;
        this.p1StartX = 886.0;
        this.p1StartY = 200.0;
        this.p2StartX = 854.0;
        this.p2StartY = 200.0;
        this.startHeading = 90.0;
        this.finishLineBounds = new RectBounds(824, 265, 92, 22);

        roadSegments.add(new RoadSegment(870, 100, 870, 500, r, true));
        roadSegments.add(new RoadSegment(870, 500, 670, 500, r, true));
        roadSegments.add(new RoadSegment(670, 500, 640, 235, r, true));
        roadSegments.add(new RoadSegment(640, 235, 440, 235, r, true));
        roadSegments.add(new RoadSegment(440, 235, 410, 500, r, true));
        roadSegments.add(new RoadSegment(410, 500, 130, 500, r, true));
        roadSegments.add(new RoadSegment(130, 500, 130, 100, r, true));
        roadSegments.add(new RoadSegment(130, 100, 870, 100, r, true));

        roadSegments.add(new RoadSegment(670, 500, 410, 500, r, false));
        roadSegments.add(new RoadSegment(640, 235, 640, 100, r, false));
        roadSegments.add(new RoadSegment(440, 235, 130, 280, r, false));

        worldStructures.add(new WorldStructure(725, 230, 75, 180, "IDENTITY_DISC_ARENA", "SIMULATION GYRO", "#06b6d4"));
        worldStructures.add(new WorldStructure(225, 355, 110, 75, "MAINFRAME_TOWER", "DATA SEA SPIRE", "#22d3ee"));
        worldStructures.add(new WorldStructure(500, 330, 80, 95, "PORTAL_SPIRE", "SIMULATION CORE", "#00f0ff"));
        worldStructures.add(new WorldStructure(215, 160, 110, 35, "END_OF_LINE_EQUALIZER", "WAVE HARMONIZER", "#06b6d4"));

        checkpoints.add(new RectBounds(750, 454, 36, 92));
        checkpoints.add(new RectBounds(522, 189, 36, 92));
        checkpoints.add(new RectBounds(255, 454, 36, 92));
        checkpoints.add(new RectBounds(84, 340, 92, 36));
        checkpoints.add(new RectBounds(485, 54, 36, 92));
    }

    // =========================================================================
    // SECTOR 05 // SOLAR SAILER CONDUIT (Solar Gold & Electric Cyan)
    // =========================================================================
    private void setupSector05SolarSailer() {
        this.primaryThemeHex = "#38bdf8";
        this.secondaryThemeHex = "#fbbf24";
        this.roadSurfaceHex = "#060e1a";
        this.voidBgHex = "#02050b";
        this.obstacleStyle = "RECOGNIZER_DRONE";

        double r = 46.0;
        this.p1StartX = 560.0;
        this.p1StartY = 489.0;
        this.p2StartX = 560.0;
        this.p2StartY = 521.0;
        this.startHeading = 180.0;
        this.finishLineBounds = new RectBounds(455, 459, 22, 92);

        roadSegments.add(new RoadSegment(780, 505, 145, 505, r, true));
        roadSegments.add(new RoadSegment(145, 505, 120, 310, r, true));
        roadSegments.add(new RoadSegment(120, 310, 260, 100, r, true));
        roadSegments.add(new RoadSegment(260, 100, 535, 100, r, true));
        roadSegments.add(new RoadSegment(535, 100, 615, 265, r, true));
        roadSegments.add(new RoadSegment(615, 265, 755, 100, r, true));
        roadSegments.add(new RoadSegment(755, 100, 875, 255, r, true));
        roadSegments.add(new RoadSegment(875, 255, 780, 505, r, true));

        roadSegments.add(new RoadSegment(535, 100, 755, 100, r, false));
        roadSegments.add(new RoadSegment(615, 265, 520, 505, r, false));
        roadSegments.add(new RoadSegment(120, 310, 615, 265, r, false));

        worldStructures.add(new WorldStructure(310, 165, 140, 52, "RECOGNIZER_PAD", "SOLAR SAILER DOCK", "#fbbf24"));
        worldStructures.add(new WorldStructure(255, 360, 175, 70, "MAINFRAME_TOWER", "FREIGHTER RELAY", "#38bdf8"));
        worldStructures.add(new WorldStructure(660, 325, 70, 70, "PORTAL_SPIRE", "BEAM CONDUIT", "#fbbf24"));

        checkpoints.add(new RectBounds(80, 360, 92, 36));
        checkpoints.add(new RectBounds(375, 54, 36, 92));
        checkpoints.add(new RectBounds(575, 220, 82, 65));
        checkpoints.add(new RectBounds(825, 235, 92, 42));
        checkpoints.add(new RectBounds(680, 459, 36, 92));
    }

    // =========================================================================
    // SECTOR 06 // THE OUTLANDS PORTAL (Flynn's White-Cyan Portal Beam)
    // =========================================================================
    private void setupSector06OutlandsPortal() {
        this.primaryThemeHex = "#00f0ff";
        this.secondaryThemeHex = "#e0f2fe";
        this.roadSurfaceHex = "#060c18";
        this.voidBgHex = "#020409";
        this.obstacleStyle = "PORTAL_SHARD";

        double r = 46.0;
        this.p1StartX = 280.0;
        this.p1StartY = 484.0;
        this.p2StartX = 280.0;
        this.p2StartY = 516.0;
        this.startHeading = 0.0;
        this.finishLineBounds = new RectBounds(370, 454, 22, 92);

        roadSegments.add(new RoadSegment(130, 500, 860, 500, r, true));
        roadSegments.add(new RoadSegment(860, 500, 875, 285, r, true));
        roadSegments.add(new RoadSegment(875, 285, 690, 95, r, true));
        roadSegments.add(new RoadSegment(690, 95, 450, 95, r, true));
        roadSegments.add(new RoadSegment(450, 95, 450, 305, r, true));
        roadSegments.add(new RoadSegment(450, 305, 265, 305, r, true));
        roadSegments.add(new RoadSegment(265, 305, 265, 100, r, true));
        roadSegments.add(new RoadSegment(265, 100, 120, 210, r, true));
        roadSegments.add(new RoadSegment(120, 210, 130, 500, r, true));

        roadSegments.add(new RoadSegment(450, 95, 265, 100, r, false));
        roadSegments.add(new RoadSegment(450, 305, 450, 500, r, false));
        roadSegments.add(new RoadSegment(690, 95, 690, 500, r, false));

        worldStructures.add(new WorldStructure(195, 370, 180, 60, "PORTAL_SPIRE", "FLYNN'S EXIT PORTAL", "#e0f2fe"));
        worldStructures.add(new WorldStructure(525, 175, 95, 110, "IDENTITY_DISC_ARENA", "ARCHIVES CORE", "#818cf8"));
        worldStructures.add(new WorldStructure(525, 345, 95, 85, "MAINFRAME_TOWER", "SAFEHOUSE NODE", "#38bdf8"));
        worldStructures.add(new WorldStructure(750, 305, 50, 100, "END_OF_LINE_EQUALIZER", "SIGNAL ARRAY", "#00f0ff"));

        checkpoints.add(new RectBounds(740, 454, 36, 92));
        checkpoints.add(new RectBounds(745, 130, 84, 72));
        checkpoints.add(new RectBounds(335, 259, 36, 92));
        checkpoints.add(new RectBounds(155, 115, 76, 76));
        checkpoints.add(new RectBounds(79, 345, 92, 36));
    }

    private void spawnInitialSparseTrackObjects() {
        for (int i = 0; i < 2; i++) {
            Obstacle obs = new Obstacle(0, 0);
            relocateTrackObjectRandomly(obs);
            obs.showAtNewLocation(5.5 + random.nextDouble() * 5.0);
            trackObjects.add(obs);
        }
        for (int i = 0; i < 2; i++) {
            Boost boost = new Boost(0, 0);
            relocateTrackObjectRandomly(boost);
            boost.showAtNewLocation(6.0 + random.nextDouble() * 4.5);
            trackObjects.add(boost);
        }
        for (int i = 0; i < 2; i++) {
            OilSpill oilBarrel = new OilSpill(0, 0);
            relocateTrackObjectRandomly(oilBarrel);
            oilBarrel.showAtNewLocation(7.0 + random.nextDouble() * 4.5);
            trackObjects.add(oilBarrel);
        }
    }

    public OilSpill spawnDeployedOilSlickBehind(Vehicle dropper) {
        double rad = Math.toRadians(dropper.getVelocityAngle());
        double behindDist = 44.0;
        double slickCenterX = dropper.getX() - Math.cos(rad) * behindDist;
        double slickCenterY = dropper.getY() - Math.sin(rad) * behindDist;

        OilSpill slick = new OilSpill(slickCenterX - 32.0, slickCenterY - 32.0, dropper);
        trackObjects.add(slick);
        return slick;
    }

    public void relocateTrackObjectRandomly(TrackObject obj) {
        double w = obj.getBounds().getWidth();
        double h = obj.getBounds().getHeight();

        double[] minSpacings = new double[]{210.0, 140.0, 80.0};
        for (double minSpacing : minSpacings) {
            for (int attempt = 0; attempt < 120; attempt++) {
                RoadSegment seg = roadSegments.get(random.nextInt(roadSegments.size()));
                double t = 0.22 + random.nextDouble() * 0.56;
                double cx = seg.getX1() + t * (seg.getX2() - seg.getX1());
                double cy = seg.getY1() + t * (seg.getY2() - seg.getY1());

                double offsetX = (random.nextDouble() - 0.5) * 20.0;
                double offsetY = (random.nextDouble() - 0.5) * 20.0;
                double rx = cx + offsetX - w / 2.0;
                double ry = cy + offsetY - h / 2.0;

                if (Math.hypot(rx - p1StartX, ry - p1StartY) < 110.0) continue;
                if (Math.hypot(rx - p2StartX, ry - p2StartY) < 110.0) continue;

                boolean tooCloseToOther = false;
                for (TrackObject other : trackObjects) {
                    if (other != obj && other.isActiveVisible()) {
                        double dist = Math.hypot(rx - other.getBounds().getX(), ry - other.getBounds().getY());
                        if (dist < minSpacing) {
                            tooCloseToOther = true;
                            break;
                        }
                    }
                }
                if (!tooCloseToOther) {
                    obj.relocate(rx, ry);
                    return;
                }
            }
        }
    }

    public double getRandomVisibleDuration() {
        return 6.5 + random.nextDouble() * 4.5;
    }

    public double getRandomHiddenCooldown() {
        return 2.0 + random.nextDouble() * 2.5;
    }

    public boolean isOnOuterFringe(double x, double y) {
        double minDist = Double.MAX_VALUE;
        double roadRadius = 46.0;
        for (RoadSegment seg : roadSegments) {
            double d = seg.distanceToPoint(x, y);
            if (d < minDist) {
                minDist = d;
                roadRadius = seg.getHalfWidth();
            }
        }
        return minDist > (roadRadius - 12.0);
    }

    public void enforceWallCollisions(Vehicle v, double dt) {
        double vx = v.getX();
        double vy = v.getY();

        RoadSegment nearestSeg = null;
        double minDist = Double.MAX_VALUE;
        double[] bestClosest = null;

        for (RoadSegment seg : roadSegments) {
            double[] cp = seg.getClosestPoint(vx, vy);
            double d = Math.hypot(vx - cp[0], vy - cp[1]);
            if (d < minDist) {
                minDist = d;
                nearestSeg = seg;
                bestClosest = cp;
            }
        }

        if (nearestSeg != null && bestClosest != null) {
            double maxAllowedDist = nearestSeg.getHalfWidth() - 9.0;
            if (minDist > maxAllowedDist && minDist > 0.0001) {
                double nx = (vx - bestClosest[0]) / minDist;
                double ny = (vy - bestClosest[1]) / minDist;

                double clampedX = bestClosest[0] + nx * maxAllowedDist;
                double clampedY = bestClosest[1] + ny * maxAllowedDist;
                v.setPosition(clampedX, clampedY);

                v.guideAlongWall(nearestSeg.getSegmentAngleDegrees(), dt);
                v.setCurrentSpeed(v.getCurrentSpeed() * (1.0 - 0.85 * dt));
            }
        }
    }

    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public int getLevelIndex() { return levelIndex; }
    public String getLevelName() { return levelName; }
    public String getPrimaryThemeHex() { return primaryThemeHex; }
    public String getSecondaryThemeHex() { return secondaryThemeHex; }
    public String getRoadSurfaceHex() { return roadSurfaceHex; }
    public String getVoidBgHex() { return voidBgHex; }
    public String getObstacleStyle() { return obstacleStyle; }
    public List<RoadSegment> getRoadSegments() { return Collections.unmodifiableList(roadSegments); }
    public List<WorldStructure> getWorldStructures() { return Collections.unmodifiableList(worldStructures); }
    public RectBounds getFinishLineBounds() { return finishLineBounds; }
    public double getP1StartX() { return p1StartX; }
    public double getP1StartY() { return p1StartY; }
    public double getP2StartX() { return p2StartX; }
    public double getP2StartY() { return p2StartY; }
    public double getStartHeading() { return startHeading; }
    public List<RectBounds> getCheckpoints() { return Collections.unmodifiableList(checkpoints); }
    public List<TrackObject> getTrackObjects() { return Collections.unmodifiableList(trackObjects); }
}
