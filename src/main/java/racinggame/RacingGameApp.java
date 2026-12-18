package racinggame;

import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

/**
 * TRON: LEGACY // THE GRID (Authentic Game UI & 2.5D Architectural Edition).
 * Inspired by TRON: Evolution, TRON RUN/r, and GMUNK's Tron: Legacy SolarOS UI:
 * - Zero default OS dropdowns, progress bars, or checkboxes: uses custom TactileSteppers
 *   (< VALUE >), 16-segment angled LED telemetry bars, and custom TactileTogglePills.
 * - 2.5D Axonometric Monolith World Structures with PCB circuit traces & highway light-pylons.
 * - Strict Canon Team Lore: Team Blue (Sam Flynn / Kevin Flynn / Tron - #00f0ff)
 *   vs. Team Orange (Clu / Rinzler - #ff5500).
 * - Smart Screen-Aligned Steering, False-Start Countdown Reset, and Rear Dark-Energy Traps.
 */
public class RacingGameApp extends Application {

    private static final double VIRTUAL_WIDTH = 1000.0;
    private static final double VIRTUAL_HEIGHT = 690.0;

    private static final String BLUE_TEAM_HEX = "#00f0ff";   // Team Blue (Sam Flynn / Kevin Flynn / Tron)
    private static final String ORANGE_TEAM_HEX = "#ff5500"; // Team Orange (Clu / Rinzler)
    private static final String GRID_BG_HEX = "#020408";     // Deep Obsidian Void

    private Stage primaryStage;
    private Scene masterScene;
    private StackPane virtualScreenRoot;
    private Scale viewportScale;

    // Pilot & Race Configuration
    private String p1CustomName = "Sam Flynn";
    private String p2CustomName = "Clu";
    private TextField p1NameField;
    private TextField p2NameField;
    private TactileStepper p1ProfileStepper;
    private TactileStepper p2ProfileStepper;

    private String p1SelectedType = "Sports Car";
    private String p2SelectedType = "Bike";
    private int targetLaps = 3;
    private int selectedArenaOption = 0; // 0 = Randomize, 1..6 = Specific Sector

    // Configurable Game Settings
    private double musicVolume = 0.65;
    private boolean musicMuted = false;
    private double gameSpeedMultiplier = 1.00;
    private double ribbonLifetimeSeconds = 0.50;
    private boolean screenShakeEnabled = true;
    private String currentMusicTrackTitle = "end_of_line.mp3";

    private final List<MarqueeTicker> activeMarquees = new ArrayList<>();
    private AnimationTimer menuMarqueeLoop;

    // Active Race State
    private Track track;
    private Pane activeTrackPane;
    private Vehicle player1;
    private Vehicle player2;
    private Group p1Node;
    private Group p2Node;

    // Floating Beacons
    private Group p1Beacon;
    private Label p1BeaconLabel;
    private Rectangle p1BeaconPill;
    private Group p2Beacon;
    private Label p2BeaconLabel;
    private Rectangle p2BeaconPill;

    private double p1ShortcutWarnTimer = 0.0;
    private double p2ShortcutWarnTimer = 0.0;
    private double screenShakeTimer = 0.0;
    private double screenShakeIntensity = 0.0;
    private final Random fxRandom = new Random();

    private Canvas fxCanvas;
    private final List<RibbonPoint> lightRibbons = new ArrayList<>();
    private final List<SparkParticle> burstParticles = new ArrayList<>();

    private final List<Rectangle> checkpointNodes = new ArrayList<>();
    private final List<Group> trackObjectNodes = new ArrayList<>();
    private final List<Rectangle> trackObjectHitboxNodes = new ArrayList<>();

    private final Set<KeyCode> activeKeys = new HashSet<>();
    private AnimationTimer gameLoop;
    private Timeline countdownTimeline;
    private boolean inCountdownPhase = false;
    private boolean raceActive = false;
    private boolean racePaused = false;
    private boolean raceFinished = false;
    private double elapsedRaceSeconds = 0.0;
    private double globalPulseTime = 0.0;

    private MediaPlayer mediaPlayer;

    // Race HUD Telemetry Nodes
    private MarqueeTicker p1HudTitleTicker;
    private Label p1LapLabel;
    private Label p1SpeedLabel;
    private Label p1StatusLabel;
    private SegmentedLedBar p1SpeedLedBar;

    private MarqueeTicker p2HudTitleTicker;
    private Label p2LapLabel;
    private Label p2SpeedLabel;
    private Label p2StatusLabel;
    private SegmentedLedBar p2SpeedLedBar;

    private Label timerLabel;
    private MarqueeTicker arenaTitleTicker;

    // Launch Gantry & Overlays
    private VBox gridLaunchOverlay;
    private final Circle[] gridLaunchLights = new Circle[5];
    private Label gridLaunchClockLabel;
    private MarqueeTicker gridLaunchAlertTicker;

    private StackPane pauseOverlay;
    private StackPane winnerOverlay;
    private Label winnerTitleLabel;
    private Label winnerDetailsLabel;

    // =========================================================================
    // CUSTOM GAME UI WIDGET 1: TACTILE STEPPER (< VALUE > — NO OS COMBOBOXES!)
    // =========================================================================
    private static class TactileStepper extends HBox {
        private final List<String> items;
        private int selectedIndex = 0;
        private final Label valueLabel = new Label();
        private Consumer<Integer> onChange;

        TactileStepper(List<String> items, int initialIndex, String accentHex, double totalWidth) {
            super(0);
            this.items = new ArrayList<>(items);
            this.selectedIndex = Math.max(0, Math.min(items.size() - 1, initialIndex));

            setAlignment(Pos.CENTER);
            setPrefWidth(totalWidth);
            setMinWidth(totalWidth);
            setMaxWidth(totalWidth);
            setPrefHeight(26);
            setStyle(
                    "-fx-background-color: #030710; " +
                    "-fx-border-color: #16304d " + accentHex + " #16304d " + accentHex + "; " +
                    "-fx-border-width: 1 2 1 2;"
            );

            Button prevBtn = createArrowBtn("◄", accentHex);
            Button nextBtn = createArrowBtn("►", accentHex);

            valueLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 11.5));
            valueLabel.setTextFill(Color.web("#f1f5f9"));
            valueLabel.setAlignment(Pos.CENTER);
            valueLabel.setMaxWidth(Double.MAX_VALUE);
            valueLabel.setTextOverrun(OverrunStyle.CLIP);
            HBox.setHgrow(valueLabel, Priority.ALWAYS);

            prevBtn.setOnAction(e -> {
                selectedIndex = (selectedIndex - 1 + this.items.size()) % this.items.size();
                updateLabel();
                SoundEffects.playCheckpointChime();
                if (onChange != null) onChange.accept(selectedIndex);
            });

            nextBtn.setOnAction(e -> {
                selectedIndex = (selectedIndex + 1) % this.items.size();
                updateLabel();
                SoundEffects.playCheckpointChime();
                if (onChange != null) onChange.accept(selectedIndex);
            });

            updateLabel();
            getChildren().addAll(prevBtn, valueLabel, nextBtn);
        }

        private Button createArrowBtn(String arrow, String accentHex) {
            Button b = new Button(arrow);
            b.setFocusTraversable(false);
            b.setPrefSize(28, 24);
            b.setMinSize(28, 24);
            b.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
            String idle = "-fx-background-color: #061020; -fx-text-fill: " + accentHex + "; -fx-padding: 0; -fx-cursor: hand; -fx-background-radius: 0;";
            String hover = "-fx-background-color: " + accentHex + "; -fx-text-fill: #020408; -fx-padding: 0; -fx-cursor: hand; -fx-background-radius: 0;";
            b.setStyle(idle);
            b.setOnMouseEntered(e -> b.setStyle(hover));
            b.setOnMouseExited(e -> b.setStyle(idle));
            return b;
        }

        private void updateLabel() {
            if (!items.isEmpty()) {
                valueLabel.setText(items.get(selectedIndex).toUpperCase());
            }
        }

        void setOnIndexChanged(Consumer<Integer> callback) {
            this.onChange = callback;
        }

        int getSelectedIndex() {
            return selectedIndex;
        }

        String getSelectedValue() {
            return items.get(selectedIndex);
        }
    }

    // =========================================================================
    // CUSTOM GAME UI WIDGET 2: SEGMENTED LED BAR (NO OS PROGRESSBARS!)
    // =========================================================================
    private static class SegmentedLedBar extends Canvas {
        private final int segments;
        private final Color activeColor;
        private final Color peakColor;
        private double progress = 0.0;

        SegmentedLedBar(double width, double height, int segments, Color activeColor, Color peakColor) {
            super(width, height);
            this.segments = segments;
            this.activeColor = activeColor;
            this.peakColor = peakColor;
            render();
        }

        void setProgress(double value) {
            double clamped = Math.max(0.0, Math.min(1.0, value));
            if (Math.abs(clamped - this.progress) > 0.005) {
                this.progress = clamped;
                render();
            }
        }

        private void render() {
            GraphicsContext gc = getGraphicsContext2D();
            double w = getWidth();
            double h = getHeight();
            gc.clearRect(0, 0, w, h);

            double gap = 2.5;
            double segW = (w - gap * (segments - 1)) / segments;
            int litCount = (int) Math.round(progress * segments);

            for (int i = 0; i < segments; i++) {
                double sx = i * (segW + gap);
                // Slight angled parallelogram cut for authentic Wipeout/Tron telemetry feel
                double[] xPts = {sx + 2.0, sx + segW, sx + segW - 2.0, sx};
                double[] yPts = {0, 0, h, h};

                if (i < litCount) {
                    boolean isPeak = (i >= segments - 3);
                    gc.setFill(isPeak ? peakColor : activeColor);
                    gc.fillPolygon(xPts, yPts, 4);
                } else {
                    gc.setFill(Color.web("#0b1526"));
                    gc.fillPolygon(xPts, yPts, 4);
                    gc.setStroke(Color.web("#162944"));
                    gc.setLineWidth(0.7);
                    gc.strokePolygon(xPts, yPts, 4);
                }
            }
        }
    }

    // =========================================================================
    // CONTINUOUS LED MARQUEE TICKER (ZERO TEXT TRUNCATION)
    // =========================================================================
    private static class MarqueeTicker extends Pane {
        private final Text textNodeA = new Text();
        private final Text textNodeB = new Text();
        private final double viewportWidth;
        private final double viewportHeight;
        private final boolean forceAlwaysScroll;
        private String rawString = "";
        private double singleTextWidth = 0.0;
        private double scrollOffset = 0.0;
        private boolean scrollingActive = false;
        private final double gap = 48.0;

        MarqueeTicker(String initialText, Font font, Color color,
                      double width, double height, boolean forceAlwaysScroll) {
            this.viewportWidth = width;
            this.viewportHeight = height;
            this.forceAlwaysScroll = forceAlwaysScroll;

            setPrefSize(width, height);
            setMinSize(width, height);
            setMaxSize(width, height);
            setClip(new Rectangle(0, 0, width, height));

            textNodeA.setFont(font);
            textNodeB.setFont(font);
            textNodeA.setFill(color);
            textNodeB.setFill(color);

            getChildren().addAll(textNodeA, textNodeB);
            setText(initialText);
        }

        void setText(String newText) {
            if (newText == null) newText = "";
            if (newText.equals(rawString) && singleTextWidth > 0) return;
            this.rawString = newText;

            textNodeA.setText(newText);
            singleTextWidth = textNodeA.getLayoutBounds().getWidth();
            double yPos = (viewportHeight + textNodeA.getLayoutBounds().getHeight() * 0.72) / 2.0;
            textNodeA.setY(yPos);
            textNodeB.setY(yPos);

            if (forceAlwaysScroll || singleTextWidth > viewportWidth - 6.0) {
                scrollingActive = true;
                String loopStr = newText + "     //     ";
                textNodeA.setText(loopStr);
                textNodeB.setText(loopStr);
                singleTextWidth = textNodeA.getLayoutBounds().getWidth();
                scrollOffset = 0.0;
                textNodeA.setX(0);
                textNodeB.setX(singleTextWidth + gap);
                textNodeB.setVisible(true);
            } else {
                scrollingActive = false;
                scrollOffset = 0.0;
                textNodeA.setX(2.0);
                textNodeB.setVisible(false);
            }
        }

        void setTextFill(Color c) {
            textNodeA.setFill(c);
            textNodeB.setFill(c);
        }

        void tickScroll(double dt) {
            if (!scrollingActive) return;
            double speed = 50.0;
            scrollOffset -= speed * dt;
            double cycle = singleTextWidth + gap;
            if (scrollOffset <= -cycle) {
                scrollOffset += cycle;
            }
            textNodeA.setX(scrollOffset);
            textNodeB.setX(scrollOffset + cycle);
        }
    }

    private MarqueeTicker registerMarquee(String text, Font font, Color color,
                                          double width, double height, boolean forceAlwaysScroll) {
        MarqueeTicker ticker = new MarqueeTicker(text, font, color, width, height, forceAlwaysScroll);
        activeMarquees.add(ticker);
        return ticker;
    }

    private void startMenuMarqueeLoop() {
        if (menuMarqueeLoop != null) menuMarqueeLoop.stop();
        menuMarqueeLoop = new AnimationTimer() {
            private long last = 0;
            @Override
            public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = Math.min(0.05, (now - last) / 1_000_000_000.0);
                last = now;
                for (MarqueeTicker m : activeMarquees) {
                    m.tickScroll(dt);
                }
            }
        };
        menuMarqueeLoop.start();
    }

    private static class RibbonPoint {
        final double x1, y1, x2, y2;
        final Color color;
        final boolean driftMark;
        final double widthMultiplier;
        double life;
        final double maxLife;

        RibbonPoint(double x1, double y1, double x2, double y2, Color color,
                    double maxLife, boolean driftMark, double widthMultiplier) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.color = color;
            this.life = maxLife;
            this.maxLife = maxLife;
            this.driftMark = driftMark;
            this.widthMultiplier = widthMultiplier;
        }
    }

    private static class SparkParticle {
        double x, y, vx, vy, life, maxLife;
        final Color color;

        SparkParticle(double x, double y, double vx, double vy, Color color, double maxLife) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
            this.life = maxLife;
            this.maxLife = maxLife;
        }
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("TRON: LEGACY // THE GRID");
        this.primaryStage.setFullScreenExitHint("Press F11 or ESC to exit Fullscreen");
        this.primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        initMasterAutoScalingScene();
        initCustomUserMusic(null);
        showArcadeTitleMenu();
        this.primaryStage.show();
    }

    private void initMasterAutoScalingScene() {
        virtualScreenRoot = new StackPane();
        virtualScreenRoot.setPrefSize(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        virtualScreenRoot.setMinSize(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        virtualScreenRoot.setMaxSize(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        viewportScale = new Scale(1.0, 1.0, 0, 0);
        virtualScreenRoot.getTransforms().add(viewportScale);

        Group scaledGroup = new Group(virtualScreenRoot);
        StackPane outerLetterboxRoot = new StackPane(scaledGroup);
        outerLetterboxRoot.setStyle("-fx-background-color: " + GRID_BG_HEX + ";");

        masterScene = new Scene(outerLetterboxRoot, VIRTUAL_WIDTH, VIRTUAL_HEIGHT, Color.web(GRID_BG_HEX));

        ChangeListener<Number> resizeListener = (obs, oldVal, newVal) -> updateViewportScale();
        masterScene.widthProperty().addListener(resizeListener);
        masterScene.heightProperty().addListener(resizeListener);

        masterScene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) {
                toggleFullscreenMode();
                e.consume();
                return;
            }
            if (e.getCode() == KeyCode.ESCAPE && (inCountdownPhase || raceActive) && !raceFinished) {
                togglePauseMenu();
                e.consume();
                return;
            }

            activeKeys.add(e.getCode());

            if (inCountdownPhase && !raceActive && !racePaused) {
                checkJumpStartDuringCountdown(e.getCode());
            }

            if (inCountdownPhase || raceActive) {
                if (e.getCode() == KeyCode.UP || e.getCode() == KeyCode.DOWN ||
                    e.getCode() == KeyCode.LEFT || e.getCode() == KeyCode.RIGHT ||
                    e.getCode() == KeyCode.SPACE) {
                    e.consume();
                }
            }
        });

        masterScene.addEventFilter(KeyEvent.KEY_RELEASED, e -> activeKeys.remove(e.getCode()));

        primaryStage.setScene(masterScene);
    }

    private void updateViewportScale() {
        if (masterScene == null) return;
        double w = masterScene.getWidth();
        double h = masterScene.getHeight();
        if (w <= 10 || h <= 10) return;

        double scale = Math.min(w / VIRTUAL_WIDTH, h / VIRTUAL_HEIGHT);
        viewportScale.setX(scale);
        viewportScale.setY(scale);
    }

    private void toggleFullscreenMode() {
        primaryStage.setFullScreen(!primaryStage.isFullScreen());
        Platform.runLater(this::updateViewportScale);
    }

    private void setVirtualScreenContent(Pane content) {
        content.setPrefSize(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        content.setMinSize(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        content.setMaxSize(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        virtualScreenRoot.getChildren().setAll(content);
        Platform.runLater(this::updateViewportScale);
    }

    private void initCustomUserMusic(File customSelectedFile) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
                mediaPlayer = null;
            }

            URL mediaUrl = null;
            if (customSelectedFile != null && customSelectedFile.exists()) {
                mediaUrl = customSelectedFile.toURI().toURL();
                currentMusicTrackTitle = customSelectedFile.getName();
            } else {
                File rootMp3 = new File("end_of_line.mp3");
                File parentMp3 = new File("../end_of_line.mp3");
                File audioFolderMp3 = new File("src/main/resources/audio/end_of_line.mp3");

                if (rootMp3.exists()) {
                    mediaUrl = rootMp3.toURI().toURL();
                    currentMusicTrackTitle = "end_of_line.mp3";
                } else if (parentMp3.exists()) {
                    mediaUrl = parentMp3.toURI().toURL();
                    currentMusicTrackTitle = "end_of_line.mp3";
                } else if (audioFolderMp3.exists()) {
                    mediaUrl = audioFolderMp3.toURI().toURL();
                    currentMusicTrackTitle = "end_of_line.mp3";
                } else {
                    mediaUrl = getClass().getResource("/audio/end_of_line.mp3");
                }
            }

            if (mediaUrl != null) {
                Media media = new Media(mediaUrl.toExternalForm());
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayer.setVolume(musicVolume);
                mediaPlayer.setMute(musicMuted);
                mediaPlayer.play();
            } else {
                currentMusicTrackTitle = "No MP3 found (Use Console -> Load MP3)";
            }
        } catch (Exception ex) {
            System.out.println("Audio Notice: " + ex.getMessage());
        }
    }

    // =========================================================================
    // SCREEN 0: MAIN MENU (AUTHENTIC TRON: EVOLUTION / SOLAR-OS DESIGN)
    // =========================================================================
    private void showArcadeTitleMenu() {
        stopActiveLoops();
        activeMarquees.clear();

        StackPane menuStack = new StackPane();
        menuStack.setStyle("-fx-background-color: " + GRID_BG_HEX + ";");

        Canvas bgCanvas = new Canvas(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        drawAuthenticHorizonGrid(bgCanvas.getGraphicsContext2D(), VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        VBox content = new VBox(18);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(28, 36, 24, 36));

        // Top SolarOS Technical Telemetry Header
        HBox sysBar = new HBox(14);
        sysBar.setAlignment(Pos.CENTER);
        sysBar.setMaxWidth(840);
        Label sysLeft = new Label("ENCOM OS // SOLARIS BUILD 89.4");
        sysLeft.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
        sysLeft.setTextFill(Color.web("#38bdf8", 0.75));
        Region sysSpacer = new Region();
        HBox.setHgrow(sysSpacer, Priority.ALWAYS);
        Label sysRight = new Label("FLYNN'S ARCADE // SECTOR ACCESS: ONLINE");
        sysRight.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
        sysRight.setTextFill(Color.web("#38bdf8", 0.75));
        sysBar.getChildren().addAll(sysLeft, sysSpacer, sysRight);

        // Clean Iconic TRON: LEGACY Title Block
        VBox titleBlock = new VBox(4);
        titleBlock.setAlignment(Pos.CENTER);

        Label mainTitle = new Label("T R O N :   L E G A C Y");
        mainTitle.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 48));
        mainTitle.setTextFill(Color.web("#f0f9ff"));
        mainTitle.setEffect(createCachedGlow(Color.web(BLUE_TEAM_HEX), 24));

        HBox subRow = new HBox(14);
        subRow.setAlignment(Pos.CENTER);
        Line leftRule = new Line(0, 0, 110, 0);
        leftRule.setStroke(Color.web(BLUE_TEAM_HEX, 0.65));
        leftRule.setStrokeWidth(1.5);
        Label subTitle = new Label("T H E   G R I D");
        subTitle.setFont(Font.font("Consolas", FontWeight.BOLD, 18));
        subTitle.setTextFill(Color.web(BLUE_TEAM_HEX));
        Line rightRule = new Line(0, 0, 110, 0);
        rightRule.setStroke(Color.web(BLUE_TEAM_HEX, 0.65));
        rightRule.setStrokeWidth(1.5);
        subRow.getChildren().addAll(leftRule, subTitle, rightRule);

        titleBlock.getChildren().addAll(mainTitle, subRow);

        // 5-Vehicle Light-Bay Showcase Display (Architectural Smoked-Glass Plinths)
        HBox vehicleParade = new HBox(18);
        vehicleParade.setAlignment(Pos.CENTER);
        vehicleParade.setPadding(new Insets(14, 20, 14, 20));
        vehicleParade.setMaxWidth(840);
        vehicleParade.setStyle(
                "-fx-background-color: rgba(3, 7, 15, 0.90); " +
                "-fx-border-color: #152c47 #00f0ff #152c47 #00f0ff; " +
                "-fx-border-width: 1 2 1 2;"
        );

        String[] types = {"Bike", "Sports Car", "Light Interceptor", "Truck", "Grid Tank"};
        String[] codes = {"01 // CYCLE", "02 // RUNNER", "03 // VECTOR", "04 // HAULER", "05 // TANK"};
        String[] colors = {BLUE_TEAM_HEX, ORANGE_TEAM_HEX, BLUE_TEAM_HEX, ORANGE_TEAM_HEX, BLUE_TEAM_HEX};
        for (int i = 0; i < types.length; i++) {
            VBox pod = new VBox(6);
            pod.setAlignment(Pos.CENTER);
            pod.setPadding(new Insets(8, 10, 8, 10));
            pod.setPrefWidth(148);
            pod.setStyle("-fx-background-color: #02050c; -fx-border-color: #0f2238; -fx-border-width: 1;");

            Label codeLbl = new Label(codes[i]);
            codeLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 9));
            codeLbl.setTextFill(Color.web(colors[i], 0.85));

            Group model = createDetailedTronVehicle(types[i], Color.web(colors[i]));
            model.setScaleX(1.65);
            model.setScaleY(1.65);
            StackPane holder = new StackPane(model);
            holder.setPrefSize(90, 44);

            Label nameLbl = new Label(getTronVehicleEncyclopedia(types[i])[0]);
            nameLbl.setMinWidth(Region.USE_PREF_SIZE);
            nameLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
            nameLbl.setTextFill(Color.web("#e2e8f0"));

            pod.getChildren().addAll(codeLbl, holder, nameLbl);
            vehicleParade.getChildren().add(pod);
        }

        // Tactile Console Menu Buttons
        VBox buttonsBox = new VBox(10);
        buttonsBox.setAlignment(Pos.CENTER);

        Button playBtn = createArcadeMenuButton("ENTER THE GRID  >>", BLUE_TEAM_HEX, "#041c2c", 400);
        playBtn.setOnAction(e -> {
            SoundEffects.playCheckpointChime();
            showVehicleSelectionScene();
        });

        Button settingsBtn = createArcadeMenuButton("SYSTEM CONSOLE & AUDIO", "#38bdf8", "#040d1a", 400);
        settingsBtn.setOnAction(e -> {
            SoundEffects.playCheckpointChime();
            showSettingsScreen(this::showArcadeTitleMenu);
        });

        Button fullscreenBtn = createArcadeMenuButton(
                primaryStage.isFullScreen() ? "DISPLAY MODE: FULLSCREEN [F11]" : "DISPLAY MODE: WINDOWED [F11]",
                "#38bdf8", "#040d1a", 400);
        fullscreenBtn.setOnAction(e -> {
            toggleFullscreenMode();
            fullscreenBtn.setText(primaryStage.isFullScreen()
                    ? "DISPLAY MODE: FULLSCREEN [F11]" : "DISPLAY MODE: WINDOWED [F11]");
        });

        Button exitBtn = createArcadeMenuButton("EXIT TO DESKTOP", "#64748b", "#03060c", 400);
        exitBtn.setOnAction(e -> Platform.exit());

        buttonsBox.getChildren().addAll(playBtn, settingsBtn, fullscreenBtn, exitBtn);

        // Clean Bottom Telemetry Strip
        HBox tickerFrame = new HBox();
        tickerFrame.setAlignment(Pos.CENTER);
        tickerFrame.setPadding(new Insets(5, 14, 5, 14));
        tickerFrame.setMaxWidth(840);
        tickerFrame.setStyle("-fx-background-color: #02050b; -fx-border-color: #122842; -fx-border-width: 1 0 1 0;");
        MarqueeTicker bottomTicker = registerMarquee(
                "TEAM BLUE [SAM FLYNN • KEVIN FLYNN • TRON] VS TEAM ORANGE [CLU • RINZLER]   //   DYNAMIC SCREEN-RELATIVE STEERING ACTIVE   //   6 SECTORS: ENCOM MAINFRAME • END OF LINE CLUB • RINZLER COLISEUM • SEA OF SIMULATION • SOLAR SAILER • OUTLANDS PORTAL",
                Font.font("Consolas", FontWeight.BOLD, 11),
                Color.web("#38bdf8"), 810, 16, true
        );
        tickerFrame.getChildren().add(bottomTicker);

        content.getChildren().addAll(sysBar, titleBlock, vehicleParade, buttonsBox, tickerFrame);
        menuStack.getChildren().addAll(bgCanvas, content);

        setVirtualScreenContent(menuStack);
        startMenuMarqueeLoop();
    }

    private Button createArcadeMenuButton(String text, String borderHex, String bgHex, double width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setTextOverrun(OverrunStyle.CLIP);
        btn.setFont(Font.font("Consolas", FontWeight.BOLD, 13.5));
        String baseStyle =
                "-fx-background-color: " + bgHex + "; -fx-text-fill: #e2e8f0; " +
                "-fx-border-color: #16324f " + borderHex + " #16324f " + borderHex + "; " +
                "-fx-border-width: 1 3 1 3; " +
                "-fx-padding: 10 24 10 24; -fx-background-radius: 0; -fx-border-radius: 0; -fx-cursor: hand;";
        String hoverStyle =
                "-fx-background-color: #082d47; -fx-text-fill: #ffffff; " +
                "-fx-border-color: " + borderHex + "; " +
                "-fx-border-width: 1 4 1 4; " +
                "-fx-padding: 10 24 10 24; -fx-background-radius: 0; -fx-border-radius: 0; -fx-cursor: hand;";
        btn.setStyle(baseStyle);
        DropShadow baseGlow = createCachedGlow(Color.web(borderHex), 8);
        DropShadow hoverGlow = createCachedGlow(Color.web(borderHex), 16);
        btn.setEffect(baseGlow);
        btn.setOnMouseEntered(e -> {
            btn.setStyle(hoverStyle);
            btn.setEffect(hoverGlow);
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(baseStyle);
            btn.setEffect(baseGlow);
        });
        return btn;
    }

    private Button createCompactButton(String text, String style) {
        Button btn = new Button(text);
        btn.setFocusTraversable(false);
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setTextOverrun(OverrunStyle.CLIP);
        btn.setFont(Font.font("Consolas", FontWeight.BOLD, 10.5));
        btn.setStyle(style + " -fx-background-radius: 0; -fx-border-radius: 0;");
        return btn;
    }

    // =========================================================================
    // SYSTEM CONSOLE & SETTINGS SCREEN (ZERO OS COMBOBOXES OR CHECKBOXES)
    // =========================================================================
    private void showSettingsScreen(Runnable onBackCallback) {
        activeMarquees.clear();

        StackPane settingsStack = new StackPane();
        settingsStack.setStyle("-fx-background-color: " + GRID_BG_HEX + ";");

        Canvas bgCanvas = new Canvas(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        drawAuthenticHorizonGrid(bgCanvas.getGraphicsContext2D(), VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        VBox panel = new VBox(14);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(22, 34, 22, 34));
        panel.setMaxWidth(760);
        panel.setMaxHeight(620);
        panel.setStyle(
                "-fx-background-color: rgba(3, 8, 18, 0.96); " +
                "-fx-border-color: #16324f #00f0ff #16324f #00f0ff; " +
                "-fx-border-width: 1.5 3 1.5 3;"
        );

        Label title = new Label("00 // E N C O M   S Y S T E M   C O N S O L E");
        title.setFont(Font.font("Consolas", FontWeight.BOLD, 22));
        title.setTextFill(Color.web(BLUE_TEAM_HEX));

        VBox audioBox = new VBox(10);
        audioBox.setPadding(new Insets(14));
        audioBox.setStyle("-fx-background-color: #02050c; -fx-border-color: #142a42; -fx-border-width: 1;");

        MarqueeTicker trackTicker = registerMarquee(
                "SOUNDTRACK STREAM: " + currentMusicTrackTitle,
                Font.font("Consolas", FontWeight.BOLD, 12),
                Color.web("#38bdf8"), 660, 18, false
        );

        HBox trackBtns = new HBox(12);
        trackBtns.setAlignment(Pos.CENTER_LEFT);

        Button reloadDefaultMp3Btn = createCompactButton("RELOAD end_of_line.mp3",
                "-fx-background-color: #042436; -fx-text-fill: #00f0ff; -fx-border-color: #00f0ff; -fx-padding: 6 12 6 12; -fx-cursor: hand;");
        reloadDefaultMp3Btn.setOnAction(e -> {
            initCustomUserMusic(null);
            trackTicker.setText("SOUNDTRACK STREAM: " + currentMusicTrackTitle);
        });

        Button browseMp3Btn = createCompactButton("LOAD CUSTOM MP3 / WAV...",
                "-fx-background-color: #241005; -fx-text-fill: #ff5500; -fx-border-color: #ff5500; -fx-padding: 6 12 6 12; -fx-cursor: hand;");
        browseMp3Btn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Custom Soundtrack (MP3 or WAV)");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Audio Files (*.mp3, *.wav)", "*.mp3", "*.wav")
            );
            File chosen = chooser.showOpenDialog(primaryStage);
            if (chosen != null) {
                initCustomUserMusic(chosen);
                trackTicker.setText("SOUNDTRACK STREAM: " + currentMusicTrackTitle);
            }
        });

        Button muteMusicBtn = createCompactButton(musicMuted ? "AUDIO: MUTED" : "AUDIO: ONLINE",
                "-fx-background-color: #0b1526; -fx-text-fill: #e2e8f0; -fx-border-color: #334155; -fx-padding: 6 12 6 12; -fx-cursor: hand;");
        muteMusicBtn.setOnAction(e -> {
            musicMuted = !musicMuted;
            if (mediaPlayer != null) mediaPlayer.setMute(musicMuted);
            muteMusicBtn.setText(musicMuted ? "AUDIO: MUTED" : "AUDIO: ONLINE");
        });

        trackBtns.getChildren().addAll(reloadDefaultMp3Btn, browseMp3Btn, muteMusicBtn);

        HBox musicVolRow = new HBox(12);
        musicVolRow.setAlignment(Pos.CENTER_LEFT);
        Label mVolLbl = new Label(String.format("MUSIC GAIN:   %3.0f%%", musicVolume * 100));
        mVolLbl.setMinWidth(175);
        mVolLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        mVolLbl.setTextFill(Color.web("#e2e8f0"));

        Slider musicSlider = new Slider(0.0, 1.0, musicVolume);
        musicSlider.setPrefWidth(320);
        musicSlider.valueProperty().addListener((obs, oldV, newV) -> {
            musicVolume = newV.doubleValue();
            mVolLbl.setText(String.format("MUSIC GAIN:   %3.0f%%", musicVolume * 100));
            if (mediaPlayer != null) mediaPlayer.setVolume(musicVolume);
        });
        musicVolRow.getChildren().addAll(mVolLbl, musicSlider);

        HBox sfxVolRow = new HBox(12);
        sfxVolRow.setAlignment(Pos.CENTER_LEFT);
        Label sVolLbl = new Label(String.format("SYNTH SFX:    %3.0f%%", SoundEffects.getSfxVolume() * 100));
        sVolLbl.setMinWidth(175);
        sVolLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        sVolLbl.setTextFill(Color.web("#e2e8f0"));

        Slider sfxSlider = new Slider(0.0, 1.0, SoundEffects.getSfxVolume());
        sfxSlider.setPrefWidth(220);
        sfxSlider.valueProperty().addListener((obs, oldV, newV) -> {
            SoundEffects.setSfxVolume(newV.doubleValue());
            sVolLbl.setText(String.format("SYNTH SFX:    %3.0f%%", SoundEffects.getSfxVolume() * 100));
        });

        Button testSfxBtn = createCompactButton("TEST PULSE",
                "-fx-background-color: #042436; -fx-text-fill: #00f0ff; -fx-border-color: #00f0ff; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
        testSfxBtn.setOnAction(e -> SoundEffects.playBoostSurge());

        sfxVolRow.getChildren().addAll(sVolLbl, sfxSlider, testSfxBtn);
        audioBox.getChildren().addAll(trackTicker, trackBtns, musicVolRow, sfxVolRow);

        // Game Physics & Visual Steppers (Custom TactileSteppers instead of OS ComboBoxes)
        VBox gameSettingsBox = new VBox(10);
        gameSettingsBox.setPadding(new Insets(14));
        gameSettingsBox.setStyle("-fx-background-color: #02050c; -fx-border-color: #142a42; -fx-border-width: 1;");

        HBox steerModeRow = new HBox(14);
        steerModeRow.setAlignment(Pos.CENTER_LEFT);
        Label steerModeTitle = new Label("STEERING VECTOR:");
        steerModeTitle.setMinWidth(190);
        steerModeTitle.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        steerModeTitle.setTextFill(Color.web("#e2e8f0"));

        TactileStepper steerStepper = new TactileStepper(
                List.of("SMART SCREEN-ALIGNED", "CLASSIC ROTATIONAL"),
                Vehicle.isDynamicScreenSteerEnabled() ? 0 : 1,
                BLUE_TEAM_HEX, 380
        );
        steerStepper.setOnIndexChanged(idx -> Vehicle.setDynamicScreenSteerEnabled(idx == 0));
        steerModeRow.getChildren().addAll(steerModeTitle, steerStepper);

        HBox speedRow = new HBox(14);
        speedRow.setAlignment(Pos.CENTER_LEFT);
        Label speedTitle = new Label("GRID CLOCK RATE:");
        speedTitle.setMinWidth(190);
        speedTitle.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        speedTitle.setTextFill(Color.web("#e2e8f0"));

        int currentSpeedIdx = gameSpeedMultiplier < 0.92 ? 0 : (gameSpeedMultiplier > 1.08 ? 2 : 1);
        TactileStepper speedStepper = new TactileStepper(
                List.of("85% STANDARD", "100% ENCOM SPEC", "118% OVERCLOCK"),
                currentSpeedIdx, BLUE_TEAM_HEX, 380
        );
        speedStepper.setOnIndexChanged(idx -> gameSpeedMultiplier = (idx == 0) ? 0.85 : (idx == 2 ? 1.18 : 1.00));
        speedRow.getChildren().addAll(speedTitle, speedStepper);

        HBox trailRow = new HBox(14);
        trailRow.setAlignment(Pos.CENTER_LEFT);
        Label trailTitle = new Label("LIGHT-RIBBON DECAY:");
        trailTitle.setMinWidth(190);
        trailTitle.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        trailTitle.setTextFill(Color.web("#e2e8f0"));

        int currentTrailIdx = ribbonLifetimeSeconds < 0.40 ? 0 : (ribbonLifetimeSeconds > 0.65 ? 2 : 1);
        TactileStepper trailStepper = new TactileStepper(
                List.of("0.30S SHORT PULSE", "0.50S STANDARD WALL", "0.85S EXTENDED WALL"),
                currentTrailIdx, BLUE_TEAM_HEX, 380
        );
        trailStepper.setOnIndexChanged(idx -> ribbonLifetimeSeconds = (idx == 0) ? 0.30 : (idx == 2 ? 0.85 : 0.50));
        trailRow.getChildren().addAll(trailTitle, trailStepper);

        HBox togglesRow = new HBox(16);
        togglesRow.setAlignment(Pos.CENTER_LEFT);

        Button shakeToggleBtn = createCompactButton(
                screenShakeEnabled ? "IMPACT SHAKE: [ON]" : "IMPACT SHAKE: [OFF]",
                "-fx-background-color: #041e2e; -fx-text-fill: #00f0ff; -fx-border-color: #00f0ff; -fx-padding: 6 14 6 14; -fx-cursor: hand;"
        );
        shakeToggleBtn.setOnAction(e -> {
            screenShakeEnabled = !screenShakeEnabled;
            shakeToggleBtn.setText(screenShakeEnabled ? "IMPACT SHAKE: [ON]" : "IMPACT SHAKE: [OFF]");
        });

        Button fullToggleBtn = createCompactButton(
                primaryStage.isFullScreen() ? "FULLSCREEN (F11): [ON]" : "FULLSCREEN (F11): [OFF]",
                "-fx-background-color: #041e2e; -fx-text-fill: #38bdf8; -fx-border-color: #38bdf8; -fx-padding: 6 14 6 14; -fx-cursor: hand;"
        );
        fullToggleBtn.setOnAction(e -> {
            toggleFullscreenMode();
            fullToggleBtn.setText(primaryStage.isFullScreen() ? "FULLSCREEN (F11): [ON]" : "FULLSCREEN (F11): [OFF]");
        });

        togglesRow.getChildren().addAll(shakeToggleBtn, fullToggleBtn);
        gameSettingsBox.getChildren().addAll(steerModeRow, speedRow, trailRow, togglesRow);

        Button backBtn = createArcadeMenuButton("<< SAVE & RETURN", BLUE_TEAM_HEX, "#041c2c", 280);
        backBtn.setOnAction(e -> {
            SoundEffects.playCheckpointChime();
            onBackCallback.run();
        });

        panel.getChildren().addAll(title, audioBox, gameSettingsBox, backBtn);
        settingsStack.getChildren().addAll(bgCanvas, panel);
        setVirtualScreenContent(settingsStack);
        startMenuMarqueeLoop();
    }

    // =========================================================================
    // SCENE 1: LIGHT VEHICLE BAY (HUMAN-CRAFTED CONSOLE GARAGE UI)
    // =========================================================================
    private void showVehicleSelectionScene() {
        stopActiveLoops();
        activeMarquees.clear();

        StackPane backgroundStack = new StackPane();
        backgroundStack.setStyle("-fx-background-color: " + GRID_BG_HEX + ";");

        Canvas bgCanvas = new Canvas(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        drawAuthenticHorizonGrid(bgCanvas.getGraphicsContext2D(), VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

        VBox root = new VBox(10);
        root.setPadding(new Insets(12, 22, 12, 22));
        root.setAlignment(Pos.CENTER);

        HBox topNav = new HBox(12);
        topNav.setAlignment(Pos.CENTER_LEFT);

        Button mainMenuBtn = createCompactButton("<< MAIN MENU",
                "-fx-background-color: #060d1a; -fx-text-fill: #94a3b8; -fx-border-color: #1e3a5f; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
        mainMenuBtn.setOnAction(e -> showArcadeTitleMenu());

        Region topSpacer1 = new Region();
        Region topSpacer2 = new Region();
        HBox.setHgrow(topSpacer1, Priority.ALWAYS);
        HBox.setHgrow(topSpacer2, Priority.ALWAYS);

        Label title = new Label("L I G H T   V E H I C L E   B A Y");
        title.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#f0f9ff"));
        title.setEffect(createCachedGlow(Color.web(BLUE_TEAM_HEX), 14));

        Button openSettingsBtn = createCompactButton("SYSTEM CONSOLE",
                "-fx-background-color: #061326; -fx-text-fill: #38bdf8; -fx-border-color: #38bdf8; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
        openSettingsBtn.setOnAction(e -> {
            saveValidatedPlayerNames();
            showSettingsScreen(this::showVehicleSelectionScene);
        });

        Button fsBtn = createCompactButton("FULLSCREEN [F11]",
                "-fx-background-color: #042436; -fx-text-fill: #00f0ff; -fx-border-color: #00f0ff; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
        fsBtn.setOnAction(e -> toggleFullscreenMode());

        topNav.getChildren().addAll(mainMenuBtn, topSpacer1, title, topSpacer2, openSettingsBtn, fsBtn);

        // Two-Column Pilot Configuration Bay (Team Blue vs Team Orange)
        HBox playersBox = new HBox(22);
        playersBox.setAlignment(Pos.CENTER);
        VBox p1Card = createPlayerSelectionCard(1, p1SelectedType, BLUE_TEAM_HEX,
                "CONTROLS: [W] THRUST   [S] BRAKE   [A / D] STEER");
        VBox p2Card = createPlayerSelectionCard(2, p2SelectedType, ORANGE_TEAM_HEX,
                "CONTROLS: [UP] THRUST  [DOWN] BRAKE [LEFT / RIGHT] STEER");
        playersBox.getChildren().addAll(p1Card, p2Card);

        HBox indexLegendBar = buildVisualLegendBar();

        // Bottom Sector & Cycle Stepper Bar + ENTER THE GRID Button
        HBox configBar = new HBox(14);
        configBar.setAlignment(Pos.CENTER);
        configBar.setPadding(new Insets(8, 16, 8, 16));
        configBar.setMaxWidth(946);
        configBar.setStyle(
                "-fx-background-color: rgba(3, 7, 15, 0.94); " +
                "-fx-border-color: #16324f; -fx-border-width: 1;"
        );

        Label arenaLbl = new Label("SECTOR:");
        arenaLbl.setMinWidth(Region.USE_PREF_SIZE);
        arenaLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        arenaLbl.setTextFill(Color.web("#94a3b8"));

        List<String> sectorNames = List.of(
                "RANDOM SECTOR (ALL 6)",
                "01 // ENCOM MAINFRAME",
                "02 // END OF LINE CLUB",
                "03 // RINZLER COLISEUM",
                "04 // SEA OF SIMULATION",
                "05 // SOLAR SAILER",
                "06 // OUTLANDS PORTAL"
        );
        TactileStepper arenaStepper = new TactileStepper(sectorNames, selectedArenaOption, BLUE_TEAM_HEX, 275);
        arenaStepper.setOnIndexChanged(idx -> selectedArenaOption = idx);

        Label lapsPrompt = new Label("CYCLES:");
        lapsPrompt.setMinWidth(Region.USE_PREF_SIZE);
        lapsPrompt.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        lapsPrompt.setTextFill(Color.web("#94a3b8"));

        List<Integer> lapChoices = List.of(1, 3, 5);
        int initialLapIdx = Math.max(0, lapChoices.indexOf(targetLaps));
        TactileStepper lapStepper = new TactileStepper(
                List.of("1 CYCLE", "3 CYCLES", "5 CYCLES"),
                initialLapIdx, BLUE_TEAM_HEX, 135
        );
        lapStepper.setOnIndexChanged(idx -> targetLaps = lapChoices.get(idx));

        Region barSpacer = new Region();
        HBox.setHgrow(barSpacer, Priority.ALWAYS);

        Button startRaceBtn = createArcadeMenuButton("ENTER THE GRID  >>", BLUE_TEAM_HEX, "#04263b", 270);
        startRaceBtn.setOnAction(e -> {
            saveValidatedPlayerNames();
            SoundEffects.playCheckpointChime();
            showRaceTrackScene();
        });

        configBar.getChildren().addAll(arenaLbl, arenaStepper, lapsPrompt, lapStepper, barSpacer, startRaceBtn);

        root.getChildren().addAll(topNav, playersBox, indexLegendBar, configBar);
        backgroundStack.getChildren().addAll(bgCanvas, root);

        setVirtualScreenContent(backgroundStack);
        startMenuMarqueeLoop();
    }

    private void saveValidatedPlayerNames() {
        if (p1ProfileStepper != null) {
            String sel1 = p1ProfileStepper.getSelectedValue();
            if ("CUSTOM ID...".equalsIgnoreCase(sel1) && p1NameField != null) {
                String raw1 = p1NameField.getText() != null ? p1NameField.getText().trim() : "";
                p1CustomName = raw1.isEmpty() ? "Sam Flynn" : (raw1.length() > 14 ? raw1.substring(0, 14) : raw1);
            } else {
                p1CustomName = formatTitleCaseName(sel1);
            }
        }
        if (p2ProfileStepper != null) {
            String sel2 = p2ProfileStepper.getSelectedValue();
            if ("CUSTOM ID...".equalsIgnoreCase(sel2) && p2NameField != null) {
                String raw2 = p2NameField.getText() != null ? p2NameField.getText().trim() : "";
                p2CustomName = raw2.isEmpty() ? "Clu" : (raw2.length() > 14 ? raw2.substring(0, 14) : raw2);
            } else {
                p2CustomName = formatTitleCaseName(sel2);
            }
        }
    }

    private String formatTitleCaseName(String upper) {
        if ("SAM FLYNN".equalsIgnoreCase(upper)) return "Sam Flynn";
        if ("KEVIN FLYNN".equalsIgnoreCase(upper)) return "Kevin Flynn";
        if ("TRON".equalsIgnoreCase(upper)) return "Tron";
        if ("CLU".equalsIgnoreCase(upper)) return "Clu";
        if ("RINZLER".equalsIgnoreCase(upper)) return "Rinzler";
        return upper;
    }

    private HBox buildVisualLegendBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(5, 14, 5, 14));
        bar.setMaxWidth(946);
        bar.setStyle(
                "-fx-background-color: rgba(3, 7, 15, 0.90); -fx-border-color: #142a42; -fx-border-width: 1;"
        );

        MarqueeTicker legendTicker = registerMarquee(
                "GRID RULES: PASS [CP 1..5] IN SEQUENCE (+100 PTS)   //   [>>> SURGE PAD] +38% SPEED   //   [DARK-ENERGY CELL] ZERO SELF-HARM, DROPS BIT-ROT VORTEX BEHIND YOU TO SPIN OUT OPPONENT   //   [IDENTITY DISC MINE] -25 PTS   //   HOLD STILL UNTIL 'GO!' OR FACE -50 PTS & 3-2-1 RESET",
                Font.font("Consolas", FontWeight.BOLD, 11),
                Color.web("#38bdf8"), 916, 15, true
        );

        bar.getChildren().add(legendTicker);
        return bar;
    }

    private VBox createPlayerSelectionCard(int playerNum, String initialType, String neonHex, String controlsText) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setPrefWidth(462);
        card.setStyle(
                "-fx-background-color: rgba(3, 8, 17, 0.95); " +
                "-fx-border-color: #16304d " + neonHex + " #16304d " + neonHex + "; " +
                "-fx-border-width: 1 3 1 3;"
        );

        // Top Header with Faction Tag
        HBox headerRow = new HBox(8);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label header = new Label(playerNum == 1 ? "01 // TEAM BLUE [ENCOM / FLYNN]" : "02 // TEAM ORANGE [CLU REGIME]");
        header.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
        header.setTextFill(Color.web(neonHex));
        Region hSpacer = new Region();
        HBox.setHgrow(hSpacer, Priority.ALWAYS);
        Label colorCode = new Label(neonHex.toUpperCase());
        colorCode.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
        colorCode.setTextFill(Color.web("#64748b"));
        headerRow.getChildren().addAll(header, hSpacer, colorCode);

        // Pilot Profile Tactile Stepper + Optional Custom ID Field
        HBox profileRow = new HBox(8);
        profileRow.setAlignment(Pos.CENTER_LEFT);
        Label profileLbl = new Label("PILOT ID:");
        profileLbl.setMinWidth(72);
        profileLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 11.5));
        profileLbl.setTextFill(Color.web("#94a3b8"));

        List<String> profileOptions = (playerNum == 1)
                ? List.of("Sam Flynn", "Kevin Flynn", "Tron", "Custom ID...")
                : List.of("Clu", "Rinzler", "Custom ID...");

        String currentName = (playerNum == 1) ? p1CustomName : p2CustomName;
        int initialProfileIdx = profileOptions.indexOf(currentName);
        boolean isCustomPreset = (initialProfileIdx < 0);
        if (isCustomPreset) initialProfileIdx = profileOptions.size() - 1;

        TactileStepper profileStepper = new TactileStepper(
                profileOptions, initialProfileIdx, neonHex, isCustomPreset ? 185 : 350
        );

        TextField nameInput = new TextField(currentName);
        nameInput.setPromptText("Enter Custom ID...");
        nameInput.setFont(Font.font("Consolas", FontWeight.BOLD, 11.5));
        nameInput.setStyle(
                "-fx-background-color: #020408; -fx-text-fill: " + neonHex + "; " +
                "-fx-prompt-text-fill: #475569; -fx-border-color: " + neonHex + "; " +
                "-fx-border-width: 1; -fx-background-radius: 0; -fx-border-radius: 0; -fx-padding: 3 8 3 8;"
        );
        HBox.setHgrow(nameInput, Priority.ALWAYS);
        nameInput.setVisible(isCustomPreset);
        nameInput.setManaged(isCustomPreset);

        profileStepper.setOnIndexChanged(idx -> {
            String sel = profileOptions.get(idx);
            if ("Custom ID...".equals(sel)) {
                profileStepper.setPrefWidth(185);
                profileStepper.setMinWidth(185);
                profileStepper.setMaxWidth(185);
                nameInput.setVisible(true);
                nameInput.setManaged(true);
                nameInput.requestFocus();
            } else {
                profileStepper.setPrefWidth(350);
                profileStepper.setMinWidth(350);
                profileStepper.setMaxWidth(350);
                nameInput.setVisible(false);
                nameInput.setManaged(false);
                if (playerNum == 1) p1CustomName = sel;
                else p2CustomName = sel;
            }
        });

        if (playerNum == 1) {
            p1NameField = nameInput;
            p1ProfileStepper = profileStepper;
            nameInput.textProperty().addListener((obs, oldV, newV) -> {
                String trimmed = newV != null ? newV.trim() : "";
                p1CustomName = trimmed.isEmpty() ? "Sam Flynn" : (trimmed.length() > 14 ? trimmed.substring(0, 14) : trimmed);
            });
        } else {
            p2NameField = nameInput;
            p2ProfileStepper = profileStepper;
            nameInput.textProperty().addListener((obs, oldV, newV) -> {
                String trimmed = newV != null ? newV.trim() : "";
                p2CustomName = trimmed.isEmpty() ? "Clu" : (trimmed.length() > 14 ? trimmed.substring(0, 14) : trimmed);
            });
        }

        profileRow.getChildren().addAll(profileLbl, profileStepper, nameInput);

        // Vehicle Class Tactile Stepper (< LIGHT RUNNER GT >)
        HBox chassisRow = new HBox(8);
        chassisRow.setAlignment(Pos.CENTER_LEFT);
        Label chassisLbl = new Label("CHASSIS:");
        chassisLbl.setMinWidth(72);
        chassisLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 11.5));
        chassisLbl.setTextFill(Color.web("#94a3b8"));

        List<String> vehicleInternalTypes = List.of("Sports Car", "Bike", "Light Interceptor", "Truck", "Grid Tank");
        List<String> vehicleDisplayNames = List.of(
                "LIGHT RUNNER GT",
                "GEN-5 LIGHT CYCLE",
                "ENCOM INTERCEPTOR",
                "RECOGNIZER HAULER",
                "CLU DREADNOUGHT"
        );
        int initVehIdx = Math.max(0, vehicleInternalTypes.indexOf(initialType));
        TactileStepper vehicleStepper = new TactileStepper(vehicleDisplayNames, initVehIdx, neonHex, 350);
        chassisRow.getChildren().addAll(chassisLbl, vehicleStepper);

        // Holographic Blueprint Pod + Technical Spec Readout
        HBox showroomRow = new HBox(12);
        showroomRow.setAlignment(Pos.CENTER_LEFT);
        showroomRow.setPadding(new Insets(8));
        showroomRow.setPrefHeight(78);
        showroomRow.setStyle("-fx-background-color: #010308; -fx-border-color: #12263f; -fx-border-width: 1;");

        StackPane previewPod = new StackPane();
        previewPod.setPrefSize(130, 62);
        previewPod.setStyle("-fx-background-color: #020712; -fx-border-color: #16304d; -fx-border-width: 1;");

        VBox anatomyBox = new VBox(3);
        anatomyBox.setAlignment(Pos.CENTER_LEFT);
        Label classTitleLbl = new Label();
        classTitleLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 12.5));
        classTitleLbl.setTextFill(Color.web(neonHex));

        MarqueeTicker anatomyLine1 = registerMarquee("", Font.font("Consolas", FontWeight.NORMAL, 10.5),
                Color.web("#cbd5e1"), 275, 14, false);
        MarqueeTicker anatomyLine2 = registerMarquee("", Font.font("Consolas", FontWeight.NORMAL, 10.5),
                Color.web("#cbd5e1"), 275, 14, false);
        MarqueeTicker anatomyLine3 = registerMarquee("", Font.font("Consolas", FontWeight.BOLD, 10.5),
                Color.web("#38bdf8"), 275, 14, false);

        anatomyBox.getChildren().addAll(classTitleLbl, anatomyLine1, anatomyLine2, anatomyLine3);
        showroomRow.getChildren().addAll(previewPod, anatomyBox);

        // 3 Segmented LED Telemetry Bars (Replacing default JavaFX ProgressBars!)
        Color teamColor = Color.web(neonHex);
        Color peakWhite = Color.web("#f8fafc");

        Label speedValLbl = new Label();
        speedValLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 10.5));
        speedValLbl.setTextFill(Color.web("#cbd5e1"));
        SegmentedLedBar speedLedBar = new SegmentedLedBar(426, 9, 20, teamColor, peakWhite);

        Label accelValLbl = new Label();
        accelValLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 10.5));
        accelValLbl.setTextFill(Color.web("#cbd5e1"));
        SegmentedLedBar accelLedBar = new SegmentedLedBar(426, 9, 20, teamColor, peakWhite);

        Label handlingValLbl = new Label();
        handlingValLbl.setFont(Font.font("Consolas", FontWeight.BOLD, 10.5));
        handlingValLbl.setTextFill(Color.web("#cbd5e1"));
        SegmentedLedBar handlingLedBar = new SegmentedLedBar(426, 9, 20, teamColor, peakWhite);

        MarqueeTicker advantageTicker = registerMarquee("",
                Font.font("Consolas", FontWeight.BOLD, 10.5),
                Color.web("#4ade80"), 426, 15, false);

        MarqueeTicker disadvantageTicker = registerMarquee("",
                Font.font("Consolas", FontWeight.BOLD, 10.5),
                Color.web("#f87171"), 426, 15, false);

        Label controlsFooter = new Label(controlsText);
        controlsFooter.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
        controlsFooter.setTextFill(Color.web("#64748b"));

        Runnable updateStatsUI = () -> {
            String chosen = vehicleInternalTypes.get(vehicleStepper.getSelectedIndex());
            if (playerNum == 1) p1SelectedType = chosen;
            else p2SelectedType = chosen;

            Vehicle sample = createVehicleByName(chosen);
            String[] specDetails = getTronVehicleEncyclopedia(chosen);

            previewPod.getChildren().clear();
            Group previewModel = createDetailedTronVehicle(chosen, teamColor);
            previewModel.setScaleX(1.85);
            previewModel.setScaleY(1.85);
            previewPod.getChildren().add(previewModel);

            classTitleLbl.setText(specDetails[0]);
            anatomyLine1.setText("FRAME: " + specDetails[1]);
            anatomyLine2.setText("DRIVE: " + specDetails[2]);
            anatomyLine3.setText(String.format("MASS: %.2fx  |  TRACTION GRIP: %.1f", sample.getMass(), sample.getDriftGrip()));

            speedValLbl.setText(String.format("TOP VELOCITY      // %3.0f KM/H", sample.getMaxSpeed()));
            speedLedBar.setProgress(sample.getMaxSpeed() / 320.0);

            accelValLbl.setText(String.format("THRUST OUTPUT     // %3.0f KW", sample.getAcceleration()));
            accelLedBar.setProgress(sample.getAcceleration() / 230.0);

            handlingValLbl.setText(String.format("CORNERING VECTOR  // %3.0f DEG/S", sample.getHandling()));
            handlingLedBar.setProgress(sample.getHandling() / 165.0);

            advantageTicker.setText(sample.getAdvantage());
            disadvantageTicker.setText(sample.getDisadvantage());
        };

        vehicleStepper.setOnIndexChanged(idx -> updateStatsUI.run());
        updateStatsUI.run();

        card.getChildren().addAll(
                headerRow, profileRow, chassisRow, showroomRow,
                speedValLbl, speedLedBar,
                accelValLbl, accelLedBar,
                handlingValLbl, handlingLedBar,
                advantageTicker, disadvantageTicker, controlsFooter
        );
        return card;
    }

    private String[] getTronVehicleEncyclopedia(String type) {
        switch (type) {
            case "Bike":
                return new String[]{
                        "GEN-5 LIGHT CYCLE",
                        "Hubless Light-Wheels & Identity Disc",
                        "Low-End Electric Launch Emitter"
                };
            case "Sports Car":
                return new String[]{
                        "LIGHT RUNNER GT",
                        "4 Hubless Rings & Dual Diffuser",
                        "High-RPM Twin-Turbo Surge Core"
                };
            case "Light Interceptor":
                return new String[]{
                        "ENCOM INTERCEPTOR",
                        "Forward-Swept Delta Wing & Halo",
                        "Plasma Afterburner Jet Cone"
                };
            case "Truck":
                return new String[]{
                        "RECOGNIZER HAULER",
                        "Armored Claws & Twin Pontoons",
                        "Heavyweight Ramming Reactor"
                };
            case "Grid Tank":
                return new String[]{
                        "CLU DREADNOUGHT",
                        "4 Segmented Treads & Rail Turret",
                        "Juggernaut Shield & Nuclear Core"
                };
            default:
                return new String[]{"LIGHT VEHICLE", "Standard Grid Frame", "Ion Core"};
        }
    }

    private Vehicle createVehicleByName(String type) {
        switch (type) {
            case "Truck": return new Truck();
            case "Bike": return new Bike();
            case "Light Interceptor": return new LightInterceptor();
            case "Grid Tank": return new GridTank();
            default: return new SportsCar();
        }
    }

    // =========================================================================
    // SCENE 2: THE GRID ARENA, LAUNCH MATRIX & 60FPS LIVING WORLD LOOP
    // =========================================================================
    private void showRaceTrackScene() {
        stopActiveLoops();
        activeKeys.clear();
        lightRibbons.clear();
        burstParticles.clear();
        activeMarquees.clear();
        p1ShortcutWarnTimer = 0.0;
        p2ShortcutWarnTimer = 0.0;
        screenShakeTimer = 0.0;
        racePaused = false;

        track = new Track(selectedArenaOption);
        player1 = createVehicleByName(p1SelectedType);
        player2 = createVehicleByName(p2SelectedType);
        player1.resetForRace(track.getP1StartX(), track.getP1StartY(), track.getStartHeading());
        player2.resetForRace(track.getP2StartX(), track.getP2StartY(), track.getStartHeading());

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + track.getVoidBgHex() + ";");
        root.setTop(buildHudBar());

        activeTrackPane = buildTrackPane();
        gridLaunchOverlay = buildGridLaunchMatrix();
        pauseOverlay = buildPauseOverlay();
        pauseOverlay.setVisible(false);
        winnerOverlay = buildWinnerOverlay();
        winnerOverlay.setVisible(false);

        StackPane centerStack = new StackPane(activeTrackPane, gridLaunchOverlay, pauseOverlay, winnerOverlay);
        root.setCenter(centerStack);

        setVirtualScreenContent(root);
        activeTrackPane.requestFocus();

        startCountdownAndRace();
    }

    private VBox buildGridLaunchMatrix() {
        VBox gantry = new VBox(10);
        gantry.setAlignment(Pos.CENTER);
        gantry.setPadding(new Insets(18, 30, 18, 30));
        gantry.setMaxWidth(620);
        gantry.setMaxHeight(215);
        gantry.setStyle(
                "-fx-background-color: rgba(3, 7, 15, 0.95); " +
                "-fx-border-color: #16324f " + track.getPrimaryThemeHex() + " #16324f " + track.getPrimaryThemeHex() + "; " +
                "-fx-border-width: 1.5 3 1.5 3;"
        );
        gantry.setEffect(createCachedGlow(Color.web(track.getPrimaryThemeHex()), 20));

        Label header = new Label("ENCOM GRID INITIALIZATION MATRIX // LAUNCH SEQUENCE");
        header.setFont(Font.font("Consolas", FontWeight.BOLD, 12.5));
        header.setTextFill(Color.web("#94a3b8"));

        HBox podsRow = new HBox(16);
        podsRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < 5; i++) {
            StackPane podHousing = new StackPane();
            podHousing.setPadding(new Insets(8, 12, 8, 12));
            podHousing.setStyle(
                    "-fx-background-color: #02050a; -fx-border-color: #1e3a5f; -fx-border-width: 1;"
            );
            Circle light = new Circle(16, Color.web("#0b1322"));
            light.setStroke(Color.web("#263c59"));
            light.setStrokeWidth(1.8);
            gridLaunchLights[i] = light;
            podHousing.getChildren().add(light);
            podsRow.getChildren().add(podHousing);
        }

        gridLaunchClockLabel = new Label("GRID LOCK  //  03");
        gridLaunchClockLabel.setMinWidth(Region.USE_PREF_SIZE);
        gridLaunchClockLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 25));
        gridLaunchClockLabel.setTextFill(Color.web("#f8fafc"));

        gridLaunchAlertTicker = registerMarquee(
                "HOLD POSITION UNTIL 'GO!' — EARLY LAUNCH DEDUCTS 50 PTS, STALLS CORE & RESTARTS 3-2-1 COUNTDOWN",
                Font.font("Consolas", FontWeight.BOLD, 11),
                Color.web("#fbbf24"), 555, 16, false
        );

        gantry.getChildren().addAll(header, podsRow, gridLaunchClockLabel, gridLaunchAlertTicker);
        return gantry;
    }

    private void setGridLaunchNodesCount(int litCount, boolean cyanGo, boolean redFault) {
        for (int i = 0; i < 5; i++) {
            if (redFault) {
                gridLaunchLights[i].setFill(Color.web("#ef4444"));
                gridLaunchLights[i].setEffect(createCachedGlow(Color.web("#ef4444"), 16));
            } else if (cyanGo) {
                gridLaunchLights[i].setFill(Color.web("#00f0ff"));
                gridLaunchLights[i].setEffect(createCachedGlow(Color.web("#00f0ff"), 16));
            } else if (i < litCount) {
                gridLaunchLights[i].setFill(Color.web("#ff5500"));
                gridLaunchLights[i].setEffect(createCachedGlow(Color.web("#ff5500"), 16));
            } else {
                gridLaunchLights[i].setFill(Color.web("#0b1322"));
                gridLaunchLights[i].setEffect(null);
            }
        }
    }

    private void checkJumpStartDuringCountdown(KeyCode code) {
        boolean isP1Key = (code == KeyCode.W || code == KeyCode.A || code == KeyCode.D || code == KeyCode.S);
        boolean isP2Key = (code == KeyCode.UP || code == KeyCode.LEFT || code == KeyCode.RIGHT || code == KeyCode.DOWN);

        if (isP1Key && player1 != null) {
            if (player1.triggerJumpStartPenalty()) {
                handleFalseStartRestart(p1CustomName);
            }
        } else if (isP2Key && player2 != null) {
            if (player2.triggerJumpStartPenalty()) {
                handleFalseStartRestart(p2CustomName);
            }
        }
    }

    private void handleFalseStartRestart(String offendingPlayerName) {
        SoundEffects.playJumpStartPenaltyAlarm();
        triggerScreenShake(0.40, 8.0);

        player1.setPosition(track.getP1StartX(), track.getP1StartY());
        player2.setPosition(track.getP2StartX(), track.getP2StartY());
        syncVehicleNode(player1, p1Node, p1Beacon);
        syncVehicleNode(player2, p2Node, p2Beacon);

        setGridLaunchNodesCount(5, false, true);
        gridLaunchClockLabel.setText("FAULT // RESETTING -> 03");
        gridLaunchClockLabel.setTextFill(Color.web("#ef4444"));

        gridLaunchAlertTicker.setTextFill(Color.web("#ef4444"));
        gridLaunchAlertTicker.setText(
                "EARLY LAUNCH BY " + offendingPlayerName.toUpperCase() + " (-50 PTS & CORE STALL) // COUNTDOWN RESET TO 3-2-1"
        );

        if (countdownTimeline != null) {
            countdownTimeline.playFromStart();
        }
    }

    // =========================================================================
    // RACE TELEMETRY HUD WITH SEGMENTED LED TACHOMETERS (ZERO OS WIDGETS)
    // =========================================================================
    private HBox buildHudBar() {
        HBox hud = new HBox(12);
        hud.setPadding(new Insets(8, 16, 8, 16));
        hud.setPrefHeight(90);
        hud.setAlignment(Pos.CENTER);
        hud.setStyle(
                "-fx-background-color: #02050b; " +
                "-fx-border-color: #16304d; -fx-border-width: 0 0 1.5 0;"
        );

        // Player 1 HUD Pod (Team Blue - #00f0ff)
        VBox p1Box = new VBox(4);
        p1Box.setPadding(new Insets(6, 12, 6, 12));
        p1Box.setPrefWidth(340);
        p1Box.setStyle(
                "-fx-background-color: #030813; " +
                "-fx-border-color: #122842 #122842 #122842 " + BLUE_TEAM_HEX + "; " +
                "-fx-border-width: 1 1 1 3;"
        );

        p1HudTitleTicker = registerMarquee(
                "01 // " + p1CustomName.toUpperCase() + "  [" + getTronVehicleEncyclopedia(player1.getName())[0] + "]",
                Font.font("Consolas", FontWeight.BOLD, 11.5),
                Color.web(BLUE_TEAM_HEX), 312, 15, false
        );

        p1LapLabel = new Label("CYCLE: 1/" + targetLaps + "  |  GATE: 0/5  |  PTS: 100");
        p1LapLabel.setMinWidth(Region.USE_PREF_SIZE);
        p1LapLabel.setTextFill(Color.web("#cbd5e1"));
        p1LapLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 11));

        HBox p1SpeedRow = new HBox(8);
        p1SpeedRow.setAlignment(Pos.CENTER_LEFT);
        p1SpeedLedBar = new SegmentedLedBar(130, 10, 16, Color.web(BLUE_TEAM_HEX), Color.WHITE);
        p1SpeedLabel = new Label("000 KM/H");
        p1SpeedLabel.setMinWidth(Region.USE_PREF_SIZE);
        p1SpeedLabel.setTextFill(Color.web("#f8fafc"));
        p1SpeedLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        p1StatusLabel = new Label("");
        p1StatusLabel.setMinWidth(Region.USE_PREF_SIZE);
        p1StatusLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 10.5));
        p1SpeedRow.getChildren().addAll(p1SpeedLedBar, p1SpeedLabel, p1StatusLabel);
        p1Box.getChildren().addAll(p1HudTitleTicker, p1LapLabel, p1SpeedRow);

        // Center Telemetry Chronometer & Tactile Pill Controls
        VBox centerBox = new VBox(3);
        centerBox.setAlignment(Pos.CENTER);
        arenaTitleTicker = registerMarquee(
                track.getLevelName(),
                Font.font("Consolas", FontWeight.BOLD, 11),
                Color.web(track.getPrimaryThemeHex()), 280, 14, false
        );

        timerLabel = new Label("00:00.0");
        timerLabel.setMinWidth(Region.USE_PREF_SIZE);
        timerLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 21));
        timerLabel.setTextFill(Color.web("#f0f9ff"));

        HBox centerControls = new HBox(6);
        centerControls.setAlignment(Pos.CENTER);

        final boolean[] cpVisibleState = {false};
        Button cpToggleBtn = createCompactButton("GATES: OFF",
                "-fx-background-color: #06101e; -fx-text-fill: #94a3b8; -fx-border-color: #1e3a5f; -fx-padding: 2 7 2 7; -fx-cursor: hand;");
        cpToggleBtn.setOnAction(e -> {
            cpVisibleState[0] = !cpVisibleState[0];
            cpToggleBtn.setText(cpVisibleState[0] ? "GATES: ON" : "GATES: OFF");
            for (Rectangle cp : checkpointNodes) {
                cp.setVisible(cpVisibleState[0]);
            }
        });

        Button newTrackBtn = createCompactButton("NEXT SECTOR",
                "-fx-background-color: #042030; -fx-text-fill: #00f0ff; -fx-border-color: #00f0ff; -fx-padding: 2 7 2 7; -fx-cursor: hand;");
        newTrackBtn.setOnAction(e -> {
            selectedArenaOption = (track.getLevelIndex() % 6) + 1;
            showRaceTrackScene();
        });

        Button pauseBtn = createCompactButton("PAUSE",
                "-fx-background-color: #1c1408; -fx-text-fill: #fbbf24; -fx-border-color: #fbbf24; -fx-padding: 2 7 2 7; -fx-cursor: hand;");
        pauseBtn.setOnAction(e -> togglePauseMenu());

        Button fullBtn = createCompactButton("F11",
                "-fx-background-color: #06101e; -fx-text-fill: #38bdf8; -fx-border-color: #1e3a5f; -fx-padding: 2 7 2 7; -fx-cursor: hand;");
        fullBtn.setOnAction(e -> toggleFullscreenMode());

        centerControls.getChildren().addAll(cpToggleBtn, newTrackBtn, pauseBtn, fullBtn);
        centerBox.getChildren().addAll(arenaTitleTicker, timerLabel, centerControls);

        // Player 2 HUD Pod (Team Orange - #ff5500)
        VBox p2Box = new VBox(4);
        p2Box.setPadding(new Insets(6, 12, 6, 12));
        p2Box.setPrefWidth(340);
        p2Box.setAlignment(Pos.CENTER_RIGHT);
        p2Box.setStyle(
                "-fx-background-color: #0c0604; " +
                "-fx-border-color: #361910 " + ORANGE_TEAM_HEX + " #361910 #361910; " +
                "-fx-border-width: 1 3 1 1;"
        );

        p2HudTitleTicker = registerMarquee(
                "02 // " + p2CustomName.toUpperCase() + "  [" + getTronVehicleEncyclopedia(player2.getName())[0] + "]",
                Font.font("Consolas", FontWeight.BOLD, 11.5),
                Color.web(ORANGE_TEAM_HEX), 312, 15, false
        );

        p2LapLabel = new Label("CYCLE: 1/" + targetLaps + "  |  GATE: 0/5  |  PTS: 100");
        p2LapLabel.setMinWidth(Region.USE_PREF_SIZE);
        p2LapLabel.setTextFill(Color.web("#cbd5e1"));
        p2LapLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 11));

        HBox p2SpeedRow = new HBox(8);
        p2SpeedRow.setAlignment(Pos.CENTER_RIGHT);
        p2StatusLabel = new Label("");
        p2StatusLabel.setMinWidth(Region.USE_PREF_SIZE);
        p2StatusLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 10.5));
        p2SpeedLabel = new Label("000 KM/H");
        p2SpeedLabel.setMinWidth(Region.USE_PREF_SIZE);
        p2SpeedLabel.setTextFill(Color.web("#f8fafc"));
        p2SpeedLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        p2SpeedLedBar = new SegmentedLedBar(130, 10, 16, Color.web(ORANGE_TEAM_HEX), Color.WHITE);
        p2SpeedRow.getChildren().addAll(p2StatusLabel, p2SpeedLabel, p2SpeedLedBar);
        p2Box.getChildren().addAll(p2HudTitleTicker, p2LapLabel, p2SpeedRow);

        Region spacer1 = new Region();
        Region spacer2 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        hud.getChildren().addAll(p1Box, spacer1, centerBox, spacer2, p2Box);
        return hud;
    }

    private StackPane buildPauseOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(2, 4, 10, 0.88);");

        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(26));
        box.setMaxWidth(440);
        box.setMaxHeight(350);
        box.setStyle(
                "-fx-background-color: #030814; " +
                "-fx-border-color: #16324f #00f0ff #16324f #00f0ff; " +
                "-fx-border-width: 1.5 3 1.5 3;"
        );
        box.setEffect(createCachedGlow(Color.web(BLUE_TEAM_HEX), 18));

        Label title = new Label("GRID SIMULATION PAUSED");
        title.setFont(Font.font("Consolas", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#00f0ff"));

        Button resumeBtn = createArcadeMenuButton("RESUME GRID RACE [ESC]", "#00f0ff", "#041c2c", 320);
        resumeBtn.setOnAction(e -> togglePauseMenu());

        Button restartBtn = createArcadeMenuButton("REINITIALIZE SECTOR", "#38bdf8", "#041220", 320);
        restartBtn.setOnAction(e -> showRaceTrackScene());

        Button settingsBtn = createArcadeMenuButton("SYSTEM CONSOLE & AUDIO", "#fbbf24", "#1c1005", 320);
        settingsBtn.setOnAction(e -> showSettingsScreen(this::showVehicleSelectionScene));

        Button garageBtn = createArcadeMenuButton("RETURN TO VEHICLE BAY", "#ff5500", "#220c05", 320);
        garageBtn.setOnAction(e -> showVehicleSelectionScene());

        box.getChildren().addAll(title, resumeBtn, restartBtn, settingsBtn, garageBtn);
        overlay.getChildren().add(box);
        return overlay;
    }

    private void togglePauseMenu() {
        if (raceFinished) return;
        racePaused = !racePaused;
        pauseOverlay.setVisible(racePaused);
        if (countdownTimeline != null) {
            if (racePaused) countdownTimeline.pause();
            else if (inCountdownPhase) countdownTimeline.play();
        }
    }

    // =========================================================================
    // AUTHENTIC TRON: EVOLUTION HIGHWAY & 2.5D MONOLITH WORLD RENDERER
    // =========================================================================
    private Pane buildTrackPane() {
        Pane pane = new Pane();
        pane.setPrefSize(track.getWidth(), track.getHeight());
        checkpointNodes.clear();
        trackObjectNodes.clear();
        trackObjectHitboxNodes.clear();

        Canvas staticTrackArt = new Canvas(track.getWidth(), track.getHeight());
        renderStaticTronCircuit(staticTrackArt.getGraphicsContext2D());

        fxCanvas = new Canvas(track.getWidth(), track.getHeight());
        fxCanvas.setMouseTransparent(true);

        pane.getChildren().addAll(staticTrackArt, fxCanvas);

        for (RectBounds cp : track.getCheckpoints()) {
            Rectangle cpRect = new Rectangle(cp.getX(), cp.getY(), cp.getWidth(), cp.getHeight());
            cpRect.setFill(Color.web("#00f0ff", 0.24));
            cpRect.setStroke(Color.WHITE);
            cpRect.setStrokeWidth(1.5);
            cpRect.getStrokeDashArray().addAll(6.0, 6.0);
            cpRect.setVisible(false);
            checkpointNodes.add(cpRect);
            pane.getChildren().add(cpRect);
        }

        for (TrackObject obj : track.getTrackObjects()) {
            addTrackObjectNodeToPane(obj, pane);
        }

        // Team 1 = Blue Team (#00f0ff), Team 2 = Orange Team (#ff5500)
        p1Node = createDetailedTronVehicle(player1.getName(), Color.web(BLUE_TEAM_HEX));
        p2Node = createDetailedTronVehicle(player2.getName(), Color.web(ORANGE_TEAM_HEX));

        p1Beacon = createPlayerBeacon(p1CustomName, Color.web(BLUE_TEAM_HEX), true);
        p2Beacon = createPlayerBeacon(p2CustomName, Color.web(ORANGE_TEAM_HEX), false);

        syncVehicleNode(player1, p1Node, p1Beacon);
        syncVehicleNode(player2, p2Node, p2Beacon);

        pane.getChildren().addAll(p1Node, p2Node, p1Beacon, p2Beacon);
        return pane;
    }

    private void addTrackObjectNodeToPane(TrackObject obj, Pane pane) {
        RectBounds b = obj.getBounds();
        Rectangle hitboxNode = new Rectangle(b.getX(), b.getY(), b.getWidth(), b.getHeight());
        hitboxNode.setFill(Color.TRANSPARENT);
        trackObjectHitboxNodes.add(hitboxNode);

        Group visualNode = createTronTrackObjectVisual(obj);
        syncTrackObjectVisual(obj, visualNode, hitboxNode);
        trackObjectNodes.add(visualNode);

        if (p1Node != null && pane.getChildren().contains(p1Node)) {
            int idx = pane.getChildren().indexOf(p1Node);
            pane.getChildren().add(idx, hitboxNode);
            pane.getChildren().add(idx + 1, visualNode);
        } else {
            pane.getChildren().addAll(hitboxNode, visualNode);
        }
    }

    /**
     * Renders an authentic TRON: Evolution / TRON RUN/r Light-Ribbon Highway:
     * - Multi-resolution PCB/Grid floor with solder via nodes
     * - Smoked obsidian-glass highway deck with transverse expansion ribs & speed chevrons
     * - Spaced glowing edge containment pylons along the highway walls
     * - 2.5D extruded isometric monolith structures with PCB floor traces
     */
    private void renderStaticTronCircuit(GraphicsContext gc) {
        double w = track.getWidth();
        double h = track.getHeight();
        Color primaryTheme = Color.web(track.getPrimaryThemeHex());
        Color secondaryTheme = Color.web(track.getSecondaryThemeHex());

        // 1. Deep Obsidian Void & Multi-Resolution Coordinate Grid
        gc.setFill(Color.web(track.getVoidBgHex()));
        gc.fillRect(0, 0, w, h);

        gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.025));
        gc.setLineWidth(0.8);
        for (double x = 0; x <= w; x += 16) gc.strokeLine(x, 0, x, h);
        for (double y = 0; y <= h; y += 16) gc.strokeLine(0, y, w, y);

        gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.08));
        gc.setLineWidth(1.0);
        for (double x = 0; x <= w; x += 64) gc.strokeLine(x, 0, x, h);
        for (double y = 0; y <= h; y += 64) gc.strokeLine(0, y, w, y);

        gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.22));
        gc.setLineWidth(1.1);
        for (double x = 64; x < w; x += 64) {
            for (double y = 64; y < h; y += 64) {
                gc.strokeLine(x - 3, y, x + 3, y);
                gc.strokeLine(x, y - 3, x, y + 3);
            }
        }

        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);

        // 2. PASS 1: Soft Outer Neon Bloom Halo
        for (RoadSegment seg : track.getRoadSegments()) {
            double diameter = seg.getHalfWidth() * 2.0;
            gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.14));
            gc.setLineWidth(diameter + 16.0);
            gc.strokeLine(seg.getX1(), seg.getY1(), seg.getX2(), seg.getY2());
        }

        // 3. PASS 2: Primary Neon Containment Wall Tube
        for (RoadSegment seg : track.getRoadSegments()) {
            double diameter = seg.getHalfWidth() * 2.0;
            gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.88));
            gc.setLineWidth(diameter + 5.5);
            gc.strokeLine(seg.getX1(), seg.getY1(), seg.getX2(), seg.getY2());
        }

        // 4. PASS 3: Crisp Inner White-Cyan Light Filament Rim
        for (RoadSegment seg : track.getRoadSegments()) {
            double diameter = seg.getHalfWidth() * 2.0;
            gc.setStroke(Color.web("#e0f2fe", 0.94));
            gc.setLineWidth(diameter + 1.8);
            gc.strokeLine(seg.getX1(), seg.getY1(), seg.getX2(), seg.getY2());
        }

        // 5. PASS 4: Seamless Obsidian-Glass Light-Highway Deck
        for (RoadSegment seg : track.getRoadSegments()) {
            double diameter = seg.getHalfWidth() * 2.0;
            gc.setStroke(Color.web(track.getRoadSurfaceHex()));
            gc.setLineWidth(diameter - 1.5);
            gc.strokeLine(seg.getX1(), seg.getY1(), seg.getX2(), seg.getY2());
        }

        // 6. PASS 5: TRON: Evolution Transverse Glass Expansion Ribs, Speed Chevrons & Edge Pylons
        for (RoadSegment seg : track.getRoadSegments()) {
            double dx = seg.getX2() - seg.getX1();
            double dy = seg.getY2() - seg.getY1();
            double len = Math.hypot(dx, dy);
            if (len < 10.0) continue;
            double ux = dx / len;
            double uy = dy / len;
            double px = -uy;
            double py = ux;
            double hw = seg.getHalfWidth() - 4.0;

            // Transverse expansion ribs every 36px
            gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.09));
            gc.setLineWidth(1.0);
            for (double d = 24.0; d < len - 20.0; d += 36.0) {
                double cx = seg.getX1() + ux * d;
                double cy = seg.getY1() + uy * d;
                gc.strokeLine(cx - px * hw, cy - py * hw, cx + px * hw, cy + py * hw);
            }

            // Directional speed chevrons on main route segments
            if (seg.isMainRoute()) {
                gc.setStroke(Color.color(secondaryTheme.getRed(), secondaryTheme.getGreen(), secondaryTheme.getBlue(), 0.22));
                gc.setLineWidth(1.5);
                for (double d = 55.0; d < len - 45.0; d += 95.0) {
                    double tipX = seg.getX1() + ux * (d + 9.0);
                    double tipY = seg.getY1() + uy * (d + 9.0);
                    double tailX = seg.getX1() + ux * (d - 5.0);
                    double tailY = seg.getY1() + uy * (d - 5.0);
                    gc.strokeLine(tailX - px * 12.0, tailY - py * 12.0, tipX, tipY);
                    gc.strokeLine(tailX + px * 12.0, tailY + py * 12.0, tipX, tipY);
                }
            }

            // Glowing edge barrier pylons every 48px along the outer walls
            double wallDist = seg.getHalfWidth() + 2.2;
            gc.setFill(Color.web("#e0f2fe", 0.85));
            for (double d = 20.0; d < len - 16.0; d += 48.0) {
                double cx = seg.getX1() + ux * d;
                double cy = seg.getY1() + uy * d;
                gc.fillRect(cx - px * wallDist - 1.5, cy - py * wallDist - 1.5, 3.0, 3.0);
                gc.fillRect(cx + px * wallDist - 1.5, cy + py * wallDist - 1.5, 3.0, 3.0);
            }
        }

        // Dual Inner Lane Conduits + Center Laser Guide Filament
        for (RoadSegment seg : track.getRoadSegments()) {
            double diameter = seg.getHalfWidth() * 2.0;
            gc.setStroke(Color.color(secondaryTheme.getRed(), secondaryTheme.getGreen(), secondaryTheme.getBlue(), 0.13));
            gc.setLineWidth(diameter * 0.48);
            gc.strokeLine(seg.getX1(), seg.getY1(), seg.getX2(), seg.getY2());

            gc.setStroke(Color.web(track.getRoadSurfaceHex()));
            gc.setLineWidth(diameter * 0.43);
            gc.strokeLine(seg.getX1(), seg.getY1(), seg.getX2(), seg.getY2());
        }

        gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.24));
        gc.setLineWidth(1.2);
        for (RoadSegment seg : track.getRoadSegments()) {
            gc.strokeLine(seg.getX1(), seg.getY1(), seg.getX2(), seg.getY2());
        }

        // 7. PASS 6: 2.5D Isometric Monolith Foundations & PCB Circuit Traces
        for (WorldStructure ws : track.getWorldStructures()) {
            drawStaticStructureBase(gc, ws);
        }

        // 8. PASS 7: Laser Timing Gates ([01] .. [05])
        List<RectBounds> cps = track.getCheckpoints();
        for (int i = 0; i < cps.size(); i++) {
            RectBounds cp = cps.get(i);
            String gateLabel = String.format("0%d", i + 1);

            gc.setStroke(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.50));
            gc.setLineWidth(1.4);
            gc.setLineDashes(5, 5);
            if (cp.getHeight() >= cp.getWidth()) {
                gc.strokeLine(cp.getCenterX(), cp.getY(), cp.getCenterX(), cp.getY() + cp.getHeight());
            } else {
                gc.strokeLine(cp.getX(), cp.getCenterY(), cp.getX() + cp.getWidth(), cp.getCenterY());
            }
            gc.setLineDashes(null);

            double badgeX = cp.getCenterX() - 12;
            double badgeY = cp.getCenterY() - 7;
            gc.setFill(Color.web("#02060f", 0.90));
            gc.fillRect(badgeX, badgeY, 24, 14);
            gc.setStroke(primaryTheme);
            gc.setLineWidth(1.0);
            gc.strokeRect(badgeX, badgeY, 24, 14);

            gc.setFill(Color.web("#e0f2fe"));
            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 9.5));
            gc.fillText(gateLabel, badgeX + 6, badgeY + 10.5);
        }

        // 9. PASS 8: Holographic Start / Finish Gantry Gate
        RectBounds fin = track.getFinishLineBounds();
        gc.setFill(Color.color(primaryTheme.getRed(), primaryTheme.getGreen(), primaryTheme.getBlue(), 0.28));
        gc.fillRect(fin.getX() - 3, fin.getY() - 3, fin.getWidth() + 6, fin.getHeight() + 6);

        boolean horizontalGate = fin.getWidth() > fin.getHeight();
        int cells = 12;
        if (horizontalGate) {
            double cellW = fin.getWidth() / cells;
            for (int i = 0; i < cells; i++) {
                gc.setFill((i % 2 == 0) ? Color.web("#e0f2fe") : primaryTheme);
                gc.fillRect(fin.getX() + i * cellW,
                        fin.getY() + ((i % 2 == 0) ? 0 : fin.getHeight() / 2.0),
                        cellW, fin.getHeight() / 2.0);
            }
        } else {
            double cellH = fin.getHeight() / cells;
            for (int i = 0; i < cells; i++) {
                gc.setFill((i % 2 == 0) ? Color.web("#e0f2fe") : primaryTheme);
                gc.fillRect(fin.getX() + ((i % 2 == 0) ? 0 : fin.getWidth() / 2.0),
                        fin.getY() + i * cellH,
                        fin.getWidth() / 2.0, cellH);
            }
        }
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.6);
        gc.strokeRect(fin.getX(), fin.getY(), fin.getWidth(), fin.getHeight());
    }

    /**
     * Renders each WorldStructure as a 2.5D Isometric/Axonometric Obsidian Monolith
     * with PCB circuit traces, chamfered corners, and a rooftop deck.
     */
    private void drawStaticStructureBase(GraphicsContext gc, WorldStructure ws) {
        Color accent = Color.web(ws.getAccentHex());
        double x = ws.getX();
        double y = ws.getY();
        double w = ws.getWidth();
        double h = ws.getHeight();

        // 1. PCB Circuit Traces radiating into the Grid floor
        gc.setStroke(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.22));
        gc.setLineWidth(1.2);
        for (int i = 1; i <= 3; i++) {
            double tx = x + (w * i) / 4.0;
            gc.strokeLine(tx, y, tx, y - 10);
            gc.strokeOval(tx - 2, y - 13, 4, 4);
            gc.strokeLine(tx, y + h, tx, y + h + 10);
            gc.strokeOval(tx - 2, y + h + 10, 4, 4);
        }

        // 2. Drop Shadow Plinth
        gc.setFill(Color.web("#000000", 0.65));
        gc.fillRect(x + 5, y + 6, w, h);

        // 3. Chamfered 45-degree Obsidian Base Polygon
        double c = 8.0;
        double[] bx = {x + c, x + w - c, x + w, x + w, x + w - c, x + c, x, x};
        double[] by = {y, y, y + c, y + h - c, y + h, y + h, y + h - c, y + c};
        gc.setFill(Color.web("#030710", 0.96));
        gc.fillPolygon(bx, by, 8);
        gc.setStroke(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.80));
        gc.setLineWidth(1.6);
        gc.strokePolygon(bx, by, 8);

        // 4. Elevated 2.5D Rooftop Deck Bevel
        if (w > 40 && h > 32) {
            gc.setFill(Color.web("#050c1a", 0.92));
            gc.fillRect(x + 6, y + 18, w - 12, h - 24);
            gc.setStroke(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.30));
            gc.setLineWidth(1.0);
            gc.strokeRect(x + 6, y + 18, w - 12, h - 24);
        }

        // 5. Technical Header Strip & Callout Label
        gc.setFill(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.16));
        gc.fillRect(x + c, y + 2, w - 2 * c, 13);
        gc.setFill(Color.web("#e2e8f0", 0.90));
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 9.0));
        gc.fillText(ws.getTitle(), x + 10, y + 12);
    }

    /**
     * Renders the authentic 3D Vanishing-Point Horizon Grid for Menus & Garage.
     */
    private void drawAuthenticHorizonGrid(GraphicsContext gc, double w, double h) {
        double horizonY = 185.0;

        LinearGradient skyGrad = new LinearGradient(0, 0, 0, h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#010307")),
                new Stop(horizonY / h, Color.web("#05172e")),
                new Stop((horizonY + 26.0) / h, Color.web("#020712")),
                new Stop(1.0, Color.web("#010206")));
        gc.setFill(skyGrad);
        gc.fillRect(0, 0, w, h);

        // Upper SolarOS Micro-Grid & Fiducial Crosshairs (+)
        gc.setStroke(Color.web("#38bdf8", 0.04));
        gc.setLineWidth(1.0);
        for (double x = 40; x < w; x += 40) gc.strokeLine(x, 0, x, horizonY);
        for (double y = 30; y < horizonY; y += 30) gc.strokeLine(0, y, w, y);

        gc.setStroke(Color.web("#00f0ff", 0.20));
        for (double x = 80; x < w; x += 160) {
            for (double y = 60; y < horizonY - 15; y += 60) {
                gc.strokeLine(x - 3, y, x + 3, y);
                gc.strokeLine(x, y - 3, x, y + 3);
            }
        }

        // Distant City Skyline Monolith Silhouettes on the Horizon
        gc.setFill(Color.web("#020814", 0.95));
        gc.setStroke(Color.web("#00f0ff", 0.22));
        gc.setLineWidth(1.0);
        double[][] towers = {
                {70, 38, 42}, {115, 22, 24}, {190, 52, 30}, {280, 34, 48},
                {690, 44, 50}, {745, 28, 28}, {820, 56, 36}, {890, 32, 44}
        };
        for (double[] t : towers) {
            gc.fillRect(t[0], horizonY - t[2], t[1], t[2]);
            gc.strokeRect(t[0], horizonY - t[2], t[1], t[2]);
        }

        // True 3D Perspective Floor Grid
        double vx = w / 2.0;
        gc.setStroke(Color.web("#00f0ff", 0.14));
        gc.setLineWidth(1.1);
        for (int i = -18; i <= 18; i++) {
            double bottomX = vx + i * 68.0;
            double topX = vx + i * 9.0;
            gc.strokeLine(topX, horizonY, bottomX, h);
        }

        double depthStep = 6.0;
        double yCursor = horizonY + 4.0;
        while (yCursor < h) {
            double norm = (yCursor - horizonY) / (h - horizonY);
            gc.setStroke(Color.web("#00f0ff", 0.05 + 0.14 * norm));
            gc.setLineWidth(0.8 + 0.7 * norm);
            gc.strokeLine(0, yCursor, w, yCursor);
            yCursor += depthStep;
            depthStep *= 1.18;
        }

        // Glowing Horizon Laser Line
        gc.setStroke(Color.web("#00f0ff", 0.24));
        gc.setLineWidth(4.5);
        gc.strokeLine(0, horizonY, w, horizonY);
        gc.setStroke(Color.web("#e0f2fe", 0.65));
        gc.setLineWidth(1.2);
        gc.strokeLine(0, horizonY, w, horizonY);

        // Outer Frame & Precision Ruler Ticks
        gc.setStroke(Color.web("#16304d", 0.85));
        gc.setLineWidth(1.0);
        gc.strokeRect(8, 8, w - 16, h - 16);
        for (double x = 24; x < w - 24; x += 16) {
            double tickH = (x % 64 == 0) ? 5.0 : 2.5;
            gc.strokeLine(x, 8, x, 8 + tickH);
            gc.strokeLine(x, h - 8, x, h - 8 - tickH);
        }

        gc.setStroke(Color.web("#00f0ff", 0.75));
        gc.setLineWidth(2.0);
        gc.strokeLine(8, 8, 30, 8);
        gc.strokeLine(8, 8, 8, 30);
        gc.strokeLine(w - 30, 8, w - 8, 8);
        gc.strokeLine(w - 8, 8, w - 8, 30);
        gc.strokeLine(8, h - 8, 30, h - 8);
        gc.strokeLine(8, h - 30, 8, h - 8);
        gc.strokeLine(w - 30, h - 8, w - 8, h - 8);
        gc.strokeLine(w - 8, h - 30, w - 8, h - 8);
    }

    // =========================================================================
    // AUTHENTIC TRON SYMBOLS FOR POWER-UPS & SECTOR OBSTACLES
    // =========================================================================
    private Group createTronTrackObjectVisual(TrackObject obj) {
        Group g = new Group();
        g.setMouseTransparent(true);

        if ("OBSTACLE".equals(obj.getLabel())) {
            String style = track != null ? track.getObstacleStyle() : "IDENTITY_DISC";
            Color discColor = "RINZLER_DUAL_DISC".equals(style) ? Color.web(ORANGE_TEAM_HEX)
                    : ("SONIC_PULSE_DISC".equals(style) ? Color.web("#a855f7")
                    : ("ISO_PRISM".equals(style) ? Color.web("#facc15")
                    : ("RECOGNIZER_DRONE".equals(style) ? Color.web("#fb923c") : Color.web("#ff2a00"))));

            Circle outerBlade = new Circle(0, 0, 11.0, Color.web("#04070f"));
            outerBlade.setStroke(discColor);
            outerBlade.setStrokeWidth(2.4);

            Arc cTrack1 = new Arc(0, 0, 7.5, 7.5, 20, 140);
            cTrack1.setType(ArcType.OPEN);
            cTrack1.setFill(Color.TRANSPARENT);
            cTrack1.setStroke(Color.WHITE);
            cTrack1.setStrokeWidth(1.8);

            Arc cTrack2 = new Arc(0, 0, 7.5, 7.5, 200, 140);
            cTrack2.setType(ArcType.OPEN);
            cTrack2.setFill(Color.TRANSPARENT);
            cTrack2.setStroke(Color.WHITE);
            cTrack2.setStrokeWidth(1.8);

            Polygon innerStar = new Polygon(
                    0.0, -4.8,  1.5, -1.5,  4.8, 0.0,  1.5, 1.5,
                    0.0,  4.8, -1.5,  1.5, -4.8, 0.0, -1.5, -1.5
            );
            innerStar.setFill(discColor);

            Circle centerHollow = new Circle(0, 0, 2.2, Color.web("#020408"));
            g.getChildren().addAll(outerBlade, cTrack1, cTrack2, innerStar, centerHollow);

        } else if ("BOOST".equals(obj.getLabel())) {
            Rectangle glassBase = new Rectangle(-10.5, -10.5, 21, 21);
            glassBase.setFill(Color.web("#021d2e", 0.92));
            glassBase.setStroke(Color.web(BLUE_TEAM_HEX));
            glassBase.setStrokeWidth(1.6);

            Line railTop = new Line(-8.5, -8.5, 8.5, -8.5);
            Line railBot = new Line(-8.5,  8.5, 8.5,  8.5);
            railTop.setStroke(Color.WHITE);
            railBot.setStroke(Color.WHITE);
            railTop.setStrokeWidth(1.5);
            railBot.setStrokeWidth(1.5);

            Polygon chev1 = new Polygon(-7.0, -5.0, -2.0, 0.0, -7.0, 5.0, -4.5, 0.0);
            chev1.setFill(Color.web("#38bdf8"));
            Polygon chev2 = new Polygon(-2.0, -5.0,  3.0, 0.0, -2.0, 5.0,  0.5, 0.0);
            chev2.setFill(Color.web(BLUE_TEAM_HEX));
            Polygon chev3 = new Polygon( 3.0, -5.0,  8.0, 0.0,  3.0, 5.0,  5.5, 0.0);
            chev3.setFill(Color.WHITE);

            g.getChildren().addAll(glassBase, railTop, railBot, chev1, chev2, chev3);

        } else if ("OIL_BARREL".equals(obj.getLabel())) {
            Polygon hexCell = new Polygon(
                    0.0, -11.0,  9.5, -5.5,  9.5, 5.5,
                    0.0,  11.0, -9.5,  5.5, -9.5, -5.5
            );
            hexCell.setFill(Color.web("#150626", 0.95));
            hexCell.setStroke(Color.web("#c084fc"));
            hexCell.setStrokeWidth(2.0);

            Circle innerRing = new Circle(0, 0, 6.2, Color.TRANSPARENT);
            innerRing.setStroke(Color.web("#e879f9"));
            innerRing.setStrokeWidth(1.4);
            innerRing.getStrokeDashArray().addAll(4.0, 3.0);

            Polygon coreDrop = new Polygon(0.0, -4.2, 3.8, 1.5, 0.0, 4.5, -3.8, 1.5);
            coreDrop.setFill(Color.web("#00ffcc"));
            coreDrop.setStroke(Color.WHITE);
            coreDrop.setStrokeWidth(0.8);

            g.getChildren().addAll(hexCell, innerRing, coreDrop);

        } else {
            Circle outerVortex = new Circle(0, 0, 28.0);
            outerVortex.setFill(Color.web("#05010a", 0.93));
            outerVortex.setStroke(Color.web("#a855f7"));
            outerVortex.setStrokeWidth(2.2);

            Circle midRing = new Circle(0, 0, 19.0);
            midRing.setFill(Color.web("#3b0764", 0.45));
            midRing.setStroke(Color.web("#e879f9", 0.85));
            midRing.setStrokeWidth(1.5);
            midRing.getStrokeDashArray().addAll(8.0, 5.0);

            Circle innerRing = new Circle(0, 0, 10.0);
            innerRing.setFill(Color.web("#06b6d4", 0.30));
            innerRing.setStroke(Color.WHITE);
            innerRing.setStrokeWidth(1.2);
            innerRing.getStrokeDashArray().addAll(4.0, 4.0);

            g.getChildren().addAll(outerVortex, midRing, innerRing);
        }

        g.setCache(true);
        g.setCacheHint(CacheHint.SPEED);
        return g;
    }

    private void syncTrackObjectVisual(TrackObject obj, Group visualNode, Rectangle hitboxNode) {
        RectBounds b = obj.getBounds();
        hitboxNode.setX(b.getX());
        hitboxNode.setY(b.getY());
        visualNode.setTranslateX(b.getCenterX());
        visualNode.setTranslateY(b.getCenterY());
        visualNode.setVisible(obj.isActiveVisible());
    }

    // =========================================================================
    // MULTI-LAYERED GAME VEHICLE SPRITES (WITH UNDERGLOW & SPECULAR CANOPIES)
    // =========================================================================
    private Group createDetailedTronVehicle(String vehicleName, Color neonColor) {
        Group g = new Group();
        g.setEffect(createCachedGlow(neonColor, 12));

        // Soft dark chassis shadow plate underneath every vehicle
        Polygon underShadow = new Polygon(-18, -8, 16, -8, 20, 0, 16, 8, -18, 8);
        underShadow.setFill(Color.web("#000000", 0.55));

        if ("Bike".equals(vehicleName)) {
            Circle rearOuterTire = new Circle(-12.0, 0, 5.0, Color.web("#020408"));
            rearOuterTire.setStroke(neonColor);
            rearOuterTire.setStrokeWidth(2.6);
            Circle rearHub = new Circle(-12.0, 0, 2.5, Color.TRANSPARENT);
            rearHub.setStroke(Color.WHITE);
            rearHub.setStrokeWidth(0.9);

            Circle frontOuterTire = new Circle(12.0, 0, 5.0, Color.web("#020408"));
            frontOuterTire.setStroke(neonColor);
            frontOuterTire.setStrokeWidth(2.6);
            Circle frontHub = new Circle(12.0, 0, 2.5, Color.TRANSPARENT);
            frontHub.setStroke(Color.WHITE);
            frontHub.setStrokeWidth(0.9);

            Polygon cowling = new Polygon(
                    -14.0, -3.0,
                     -2.5, -5.8,
                      9.0, -4.2,
                     17.5,  0.0,
                      9.0,  4.2,
                     -2.5,  5.8,
                    -14.0,  3.0
            );
            cowling.setFill(Color.web("#060c18"));
            cowling.setStroke(neonColor);
            cowling.setStrokeWidth(1.6);

            Polygon riderCanopy = new Polygon(-5.5, -2.8, 6.0, -2.0, 10.5, 0.0, 6.0, 2.0, -5.5, 2.8);
            riderCanopy.setFill(Color.web("#112238"));
            riderCanopy.setStroke(Color.WHITE);
            riderCanopy.setStrokeWidth(0.9);

            Circle identityDisc = new Circle(-4.5, 0, 2.4, Color.web("#020408"));
            identityDisc.setStroke(Color.WHITE);
            identityDisc.setStrokeWidth(1.3);

            Line lightSpine = new Line(-13.0, 0, 14.0, 0);
            lightSpine.setStroke(Color.WHITE);
            lightSpine.setStrokeWidth(1.5);

            g.getChildren().addAll(
                    rearOuterTire, rearHub, frontOuterTire, frontHub,
                    cowling, riderCanopy, lightSpine, identityDisc
            );

        } else if ("Light Interceptor".equals(vehicleName)) {
            Polygon frontWing = new Polygon(
                    13.0, -11.5,  17.5, -9.5,  17.5, 9.5,  13.0, 11.5,
                    14.5,   3.0,  19.5,  0.0,  14.5, -3.0
            );
            frontWing.setFill(Color.web("#050b16"));
            frontWing.setStroke(neonColor);
            frontWing.setStrokeWidth(1.5);

            Rectangle rearWing = new Rectangle(-17.5, -10.5, 4.5, 21.0);
            rearWing.setFill(Color.web("#050b16"));
            rearWing.setStroke(neonColor);
            rearWing.setStrokeWidth(1.5);

            Polygon fuselage = new Polygon(
                    -14.0, -7.5,
                      2.0, -9.5,
                     13.0, -3.2,
                     20.0,  0.0,
                     13.0,  3.2,
                      2.0,  9.5,
                    -14.0,  7.5
            );
            fuselage.setFill(Color.web("#070e1c"));
            fuselage.setStroke(neonColor);
            fuselage.setStrokeWidth(1.8);

            Circle driverHelmet = new Circle(-1.5, 0, 2.8, Color.web("#020408"));
            driverHelmet.setStroke(Color.WHITE);
            driverHelmet.setStrokeWidth(1.3);

            Line haloTop = new Line(-5.0, -3.5, 5.5, 0.0);
            Line haloBot = new Line(-5.0,  3.5, 5.5, 0.0);
            haloTop.setStroke(Color.WHITE);
            haloBot.setStroke(Color.WHITE);
            haloTop.setStrokeWidth(1.4);
            haloBot.setStrokeWidth(1.4);

            g.getChildren().addAll(underShadow, rearWing, frontWing, fuselage, driverHelmet, haloTop, haloBot);

        } else if ("Truck".equals(vehicleName)) {
            Rectangle leftPontoon = new Rectangle(-18, -12, 34, 5.5);
            leftPontoon.setFill(Color.web("#040811"));
            leftPontoon.setStroke(neonColor);
            leftPontoon.setStrokeWidth(1.7);

            Rectangle rightPontoon = new Rectangle(-18, 6.5, 34, 5.5);
            rightPontoon.setFill(Color.web("#040811"));
            rightPontoon.setStroke(neonColor);
            rightPontoon.setStrokeWidth(1.7);

            Polygon hull = new Polygon(
                    -16.0, -8.0,
                     12.0, -8.0,
                     19.0, -4.5,
                     11.0, -2.5,
                     11.0,  2.5,
                     19.0,  4.5,
                     12.0,  8.0,
                    -16.0,  8.0
            );
            hull.setFill(Color.web("#091120"));
            hull.setStroke(neonColor);
            hull.setStrokeWidth(1.9);

            Circle reactor = new Circle(-2, 0, 4.5, Color.web("#020408"));
            reactor.setStroke(Color.WHITE);
            reactor.setStrokeWidth(1.8);

            Polygon frontDirectionArrow = new Polygon(7.0, -2.8, 15.0, 0.0, 7.0, 2.8);
            frontDirectionArrow.setFill(Color.WHITE);

            g.getChildren().addAll(underShadow, leftPontoon, rightPontoon, hull, reactor, frontDirectionArrow);

        } else if ("Grid Tank".equals(vehicleName)) {
            Rectangle treadL = new Rectangle(-19, -13, 36, 6);
            treadL.setFill(Color.web("#040811"));
            treadL.setStroke(neonColor);
            treadL.setStrokeWidth(1.8);

            Rectangle treadR = new Rectangle(-19, 7, 36, 6);
            treadR.setFill(Color.web("#040811"));
            treadR.setStroke(neonColor);
            treadR.setStrokeWidth(1.8);

            Polygon armorDeck = new Polygon(
                    -15.0, -8.5,
                     10.0, -8.5,
                     16.0, -4.0,
                     16.0,  4.0,
                     10.0,  8.5,
                    -15.0,  8.5
            );
            armorDeck.setFill(Color.web("#0a1324"));
            armorDeck.setStroke(neonColor);
            armorDeck.setStrokeWidth(2.0);

            Circle turret = new Circle(-2, 0, 6.0, Color.web("#050914"));
            turret.setStroke(Color.WHITE);
            turret.setStrokeWidth(1.6);

            Rectangle mainCannon = new Rectangle(2, -2.0, 17, 4.0);
            mainCannon.setFill(Color.WHITE);

            g.getChildren().addAll(underShadow, treadL, treadR, armorDeck, turret, mainCannon);

        } else {
            Rectangle flWheel = createWheelPod(6, -10.2, neonColor);
            Rectangle frWheel = createWheelPod(6, 6.2, neonColor);
            Rectangle rlWheel = createWheelPod(-14, -10.2, neonColor);
            Rectangle rrWheel = createWheelPod(-14, 6.2, neonColor);

            Polygon body = new Polygon(
                    -17.0, -7.5,
                     -4.0, -9.0,
                     11.0, -6.5,
                     19.0,  0.0,
                     11.0,  6.5,
                     -4.0,  9.0,
                    -17.0,  7.5
            );
            body.setFill(Color.web("#070d1b"));
            body.setStroke(neonColor);
            body.setStrokeWidth(1.9);

            Polygon canopy = new Polygon(-8.0, -5.0, 4.0, -4.2, 9.0, 0.0, 4.0, 4.2, -8.0, 5.0);
            canopy.setFill(Color.web("#0f1e36"));
            canopy.setStroke(Color.WHITE);
            canopy.setStrokeWidth(1.1);

            Line seamL = new Line(-14.0, -4.5, 11.0, -3.5);
            Line seamR = new Line(-14.0,  4.5, 11.0,  3.5);
            seamL.setStroke(neonColor);
            seamR.setStroke(neonColor);
            seamL.setStrokeWidth(1.1);
            seamR.setStrokeWidth(1.1);

            Polygon frontNose = new Polygon(11.0, -2.5, 18.2, 0.0, 11.0, 2.5);
            frontNose.setFill(Color.WHITE);

            g.getChildren().addAll(underShadow, flWheel, frWheel, rlWheel, rrWheel, body, seamL, seamR, canopy, frontNose);
        }

        g.setCache(true);
        g.setCacheHint(CacheHint.ROTATE);
        return g;
    }

    private Rectangle createWheelPod(double x, double y, Color neonColor) {
        Rectangle pod = new Rectangle(x, y, 8.5, 4.0);
        pod.setFill(Color.web("#020408"));
        pod.setStroke(neonColor);
        pod.setStrokeWidth(1.5);
        return pod;
    }

    private Group createPlayerBeacon(String playerNameText, Color neonColor, boolean isPlayer1) {
        Group g = new Group();
        g.setMouseTransparent(true);

        String tag = playerNameText.toUpperCase();
        double pillWidth = Math.max(42, tag.length() * 6.8 + 24);

        Rectangle pill = new Rectangle(-pillWidth / 2.0, -34, pillWidth, 15);
        pill.setFill(Color.web("#02050b", 0.90));
        pill.setStroke(neonColor);
        pill.setStrokeWidth(1.4);

        Label lbl = new Label(tag);
        lbl.setMinWidth(Region.USE_PREF_SIZE);
        lbl.setTextOverrun(OverrunStyle.CLIP);
        lbl.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
        lbl.setTextFill(Color.WHITE);
        lbl.setLayoutX(-pillWidth / 2.0 + 6);
        lbl.setLayoutY(-34);

        if (isPlayer1) {
            p1BeaconPill = pill;
            p1BeaconLabel = lbl;
        } else {
            p2BeaconPill = pill;
            p2BeaconLabel = lbl;
        }

        g.getChildren().addAll(pill, lbl);
        return g;
    }

    private DropShadow createCachedGlow(Color color, double radius) {
        DropShadow glow = new DropShadow();
        glow.setColor(color);
        glow.setRadius(radius);
        glow.setSpread(0.32);
        return glow;
    }

    private StackPane buildWinnerOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(2, 4, 10, 0.90);");

        VBox box = new VBox(16);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setMaxWidth(540);
        box.setMaxHeight(340);
        box.setStyle(
                "-fx-background-color: #030814; " +
                "-fx-border-color: #16324f #00f0ff #16324f #00f0ff; " +
                "-fx-border-width: 1.5 3 1.5 3;"
        );
        box.setEffect(createCachedGlow(Color.web(BLUE_TEAM_HEX), 20));

        winnerTitleLabel = new Label("USER 01 // GRID CHAMPION");
        winnerTitleLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 24));
        winnerTitleLabel.setTextFill(Color.web(BLUE_TEAM_HEX));

        winnerDetailsLabel = new Label();
        winnerDetailsLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 13.5));
        winnerDetailsLabel.setTextFill(Color.web("#e2e8f0"));

        HBox buttons = new HBox(18);
        buttons.setAlignment(Pos.CENTER);

        Button restartBtn = createCompactButton("REINITIALIZE SECTOR [RESTART]",
                "-fx-background-color: #042436; -fx-text-fill: #00f0ff; -fx-border-color: #00f0ff; " +
                "-fx-font-size: 12.5px; -fx-padding: 10 20 10 20; -fx-cursor: hand;");
        restartBtn.setOnAction(e -> showRaceTrackScene());

        Button menuBtn = createCompactButton("LIGHT VEHICLE BAY",
                "-fx-background-color: #240e05; -fx-text-fill: #ff5500; -fx-border-color: #ff5500; " +
                "-fx-font-size: 12.5px; -fx-padding: 10 20 10 20; -fx-cursor: hand;");
        menuBtn.setOnAction(e -> showVehicleSelectionScene());

        buttons.getChildren().addAll(restartBtn, menuBtn);
        box.getChildren().addAll(winnerTitleLabel, winnerDetailsLabel, buttons);
        overlay.getChildren().add(box);
        return overlay;
    }

    // =========================================================================
    // GRID LAUNCH COUNTDOWN & 60FPS GAME LOOP
    // =========================================================================
    private void startCountdownAndRace() {
        if (menuMarqueeLoop != null) menuMarqueeLoop.stop();
        inCountdownPhase = true;
        raceActive = false;
        raceFinished = false;
        elapsedRaceSeconds = 0.0;
        gridLaunchOverlay.setVisible(true);
        setGridLaunchNodesCount(1, false, false);
        gridLaunchClockLabel.setText("GRID LOCK  //  03");
        gridLaunchClockLabel.setTextFill(Color.web("#f8fafc"));

        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(0.0), e -> {
                    setGridLaunchNodesCount(1, false, false);
                    gridLaunchClockLabel.setText("GRID LOCK  //  03");
                    gridLaunchClockLabel.setTextFill(Color.web("#f8fafc"));
                    SoundEffects.playCountdownRedLightBeep();
                }),
                new KeyFrame(Duration.seconds(0.6), e -> setGridLaunchNodesCount(2, false, false)),
                new KeyFrame(Duration.seconds(1.0), e -> {
                    setGridLaunchNodesCount(3, false, false);
                    gridLaunchClockLabel.setText("GRID LOCK  //  02");
                    SoundEffects.playCountdownRedLightBeep();
                }),
                new KeyFrame(Duration.seconds(1.6), e -> setGridLaunchNodesCount(4, false, false)),
                new KeyFrame(Duration.seconds(2.0), e -> {
                    setGridLaunchNodesCount(5, false, false);
                    gridLaunchClockLabel.setText("ALL 5 NODES CHARGED  //  01");
                    SoundEffects.playCountdownRedLightBeep();
                }),
                new KeyFrame(Duration.seconds(3.0), e -> {
                    setGridLaunchNodesCount(5, true, false);
                    gridLaunchClockLabel.setText("LIMITERS OFF — GO!");
                    gridLaunchClockLabel.setTextFill(Color.web("#00f0ff"));
                    SoundEffects.playLightsOutGoTone();
                    inCountdownPhase = false;
                    raceActive = true;
                }),
                new KeyFrame(Duration.seconds(3.75), e -> gridLaunchOverlay.setVisible(false))
        );
        countdownTimeline.play();

        gameLoop = new AnimationTimer() {
            private long lastNano = 0;

            @Override
            public void handle(long now) {
                if (lastNano == 0) {
                    lastNano = now;
                    return;
                }
                double dt = Math.min(0.04, (now - lastNano) / 1_000_000_000.0);
                lastNano = now;

                for (MarqueeTicker m : activeMarquees) {
                    m.tickScroll(dt);
                }

                if (racePaused) {
                    return;
                }

                globalPulseTime += dt;
                if (p1ShortcutWarnTimer > 0) p1ShortcutWarnTimer = Math.max(0, p1ShortcutWarnTimer - dt);
                if (p2ShortcutWarnTimer > 0) p2ShortcutWarnTimer = Math.max(0, p2ShortcutWarnTimer - dt);

                updateScreenShake(dt);

                if (raceActive && !raceFinished) {
                    elapsedRaceSeconds += dt;
                    updateRaceStep(dt);
                }
                renderDynamicFxCanvas(dt);
                updateHudDisplay();
            }
        };
        gameLoop.start();
    }

    private void triggerScreenShake(double durationSeconds, double intensityPixels) {
        if (!screenShakeEnabled) return;
        this.screenShakeTimer = Math.max(this.screenShakeTimer, durationSeconds);
        this.screenShakeIntensity = Math.max(this.screenShakeIntensity, intensityPixels);
    }

    private void updateScreenShake(double dt) {
        if (activeTrackPane == null) return;
        if (screenShakeTimer > 0) {
            screenShakeTimer = Math.max(0, screenShakeTimer - dt);
            double ox = (fxRandom.nextDouble() - 0.5) * 2.0 * screenShakeIntensity;
            double oy = (fxRandom.nextDouble() - 0.5) * 2.0 * screenShakeIntensity;
            activeTrackPane.setTranslateX(ox);
            activeTrackPane.setTranslateY(oy);
        } else {
            activeTrackPane.setTranslateX(0);
            activeTrackPane.setTranslateY(0);
            screenShakeIntensity = 0;
        }
    }

    private void updateRaceStep(double dt) {
        double p1OldX = player1.getX();
        double p1OldY = player1.getY();
        double p2OldX = player2.getX();
        double p2OldY = player2.getY();

        boolean p1Accel = activeKeys.contains(KeyCode.W);
        boolean p1Brake = activeKeys.contains(KeyCode.S);
        boolean p1Left  = activeKeys.contains(KeyCode.A);
        boolean p1Right = activeKeys.contains(KeyCode.D);

        boolean p2Accel = activeKeys.contains(KeyCode.UP);
        boolean p2Brake = activeKeys.contains(KeyCode.DOWN);
        boolean p2Left  = activeKeys.contains(KeyCode.LEFT);
        boolean p2Right = activeKeys.contains(KeyCode.RIGHT);

        boolean p1Fringe = track.isOnOuterFringe(player1.getX(), player1.getY());
        boolean p2Fringe = track.isOnOuterFringe(player2.getX(), player2.getY());

        player1.update(dt, p1Accel, p1Brake, p1Left, p1Right, p1Fringe, gameSpeedMultiplier);
        player2.update(dt, p2Accel, p2Brake, p2Left, p2Right, p2Fringe, gameSpeedMultiplier);

        track.enforceWallCollisions(player1, dt);
        track.enforceWallCollisions(player2, dt);

        resolveMassBasedPlayerRamming();

        syncVehicleNode(player1, p1Node, p1Beacon);
        syncVehicleNode(player2, p2Node, p2Beacon);
        updateLiveLeaderCrown();

        appendLightRibbonAndDriftMarks(player1, p1OldX, p1OldY, Color.web(BLUE_TEAM_HEX));
        appendLightRibbonAndDriftMarks(player2, p2OldX, p2OldY, Color.web(ORANGE_TEAM_HEX));

        updateTrackObjectLifecycles(dt);

        checkTrackObjectCollisions(player1, p1Node);
        checkTrackObjectCollisions(player2, p2Node);

        checkCheckpointsAndLap(player1, p1Node, p1CustomName, true);
        checkCheckpointsAndLap(player2, p2Node, p2CustomName, false);
    }

    private void resolveMassBasedPlayerRamming() {
        double dx = player2.getX() - player1.getX();
        double dy = player2.getY() - player1.getY();
        double dist = Math.hypot(dx, dy);
        double minDist = 25.0;
        if (dist > 0.001 && dist < minDist) {
            double overlap = (minDist - dist);
            double nx = dx / dist;
            double ny = dy / dist;

            double m1 = player1.getMass();
            double m2 = player2.getMass();
            double totalMass = m1 + m2;

            double p1PushRatio = m2 / totalMass;
            double p2PushRatio = m1 / totalMass;

            player1.setPosition(player1.getX() - nx * overlap * p1PushRatio * 1.35,
                                player1.getY() - ny * overlap * p1PushRatio * 1.35);
            player2.setPosition(player2.getX() + nx * overlap * p2PushRatio * 1.35,
                                player2.getY() + ny * overlap * p2PushRatio * 1.35);

            spawnTeleportBurst((player1.getX() + player2.getX()) / 2.0,
                               (player1.getY() + player2.getY()) / 2.0, Color.web("#fbbf24"));
            triggerScreenShake(0.12, 3.0);
        }
    }

    private void updateLiveLeaderCrown() {
        double p1Progress = computeRaceProgressScore(player1);
        double p2Progress = computeRaceProgressScore(player2);

        String p1Tag = p1CustomName.toUpperCase() + (p1Progress >= p2Progress ? " [1ST]" : "");
        String p2Tag = p2CustomName.toUpperCase() + (p2Progress > p1Progress ? " [1ST]" : "");

        updateBeaconTag(p1BeaconLabel, p1BeaconPill, p1Tag,
                p1Progress >= p2Progress ? Color.web("#facc15") : Color.web(BLUE_TEAM_HEX));
        updateBeaconTag(p2BeaconLabel, p2BeaconPill, p2Tag,
                p2Progress > p1Progress ? Color.web("#facc15") : Color.web(ORANGE_TEAM_HEX));
    }

    private void updateBeaconTag(Label lbl, Rectangle pill, String text, Color borderColor) {
        if (lbl == null || pill == null) return;
        lbl.setText(text);
        double w = Math.max(42, text.length() * 6.6 + 14);
        pill.setWidth(w);
        pill.setX(-w / 2.0);
        pill.setStroke(borderColor);
        lbl.setLayoutX(-w / 2.0 + 6);
    }

    private double computeRaceProgressScore(Vehicle v) {
        double base = v.getLapCount() * 10000.0 + v.getCurrentCheckpointIndex() * 1500.0;
        RectBounds nextTarget = (v.getCurrentCheckpointIndex() < track.getCheckpoints().size())
                ? track.getCheckpoints().get(v.getCurrentCheckpointIndex())
                : track.getFinishLineBounds();
        double distToNext = Math.hypot(v.getX() - nextTarget.getCenterX(), v.getY() - nextTarget.getCenterY());
        return base - distToNext;
    }

    private void updateTrackObjectLifecycles(double dt) {
        List<TrackObject> objects = track.getTrackObjects();
        for (int i = 0; i < objects.size(); i++) {
            TrackObject obj = objects.get(i);
            Group visualNode = trackObjectNodes.get(i);
            Rectangle hitboxNode = trackObjectHitboxNodes.get(i);

            if (obj.tickLifecycle(dt)) {
                if (obj instanceof OilSpill && ((OilSpill) obj).isDeployedSlick()) {
                    obj.hideForRespawn(9999.0);
                    visualNode.setVisible(false);
                } else if (obj.isActiveVisible()) {
                    obj.hideForRespawn(track.getRandomHiddenCooldown());
                    visualNode.setVisible(false);
                } else {
                    track.relocateTrackObjectRandomly(obj);
                    obj.showAtNewLocation(track.getRandomVisibleDuration());
                    syncTrackObjectVisual(obj, visualNode, hitboxNode);
                    spawnTeleportBurst(obj.getBounds().getCenterX(), obj.getBounds().getCenterY(), Color.web("#38bdf8"));
                }
            }
        }
    }

    private void syncVehicleNode(Vehicle v, Group vehicleNode, Group beaconNode) {
        vehicleNode.setTranslateX(v.getX());
        vehicleNode.setTranslateY(v.getY());
        vehicleNode.setRotate(v.getHeading());

        if ("Bike".equals(v.getName())) {
            double leanScale = 1.0 - Math.abs(v.getSteerInput()) * 0.16;
            vehicleNode.setScaleY(leanScale);
        } else {
            vehicleNode.setScaleY(1.0);
        }

        beaconNode.setTranslateX(v.getX());
        beaconNode.setTranslateY(v.getY());
    }

    private void appendLightRibbonAndDriftMarks(Vehicle v, double oldX, double oldY, Color baseColor) {
        if (Math.abs(v.getCurrentSpeed()) < 25.0) return;

        double rad = Math.toRadians(v.getHeading());
        double offset = 13.0;
        double x1 = oldX - Math.cos(rad) * offset;
        double y1 = oldY - Math.sin(rad) * offset;
        double x2 = v.getX() - Math.cos(rad) * offset;
        double y2 = v.getY() - Math.sin(rad) * offset;

        double widthMult = "Bike".equals(v.getName()) ? 0.80
                : (("Truck".equals(v.getName()) || "Grid Tank".equals(v.getName())) ? 1.35 : 1.0);

        Color c = v.isSlidingOnOil() ? Color.web("#c084fc")
                : (v.isBoosting() ? Color.web("#a5f3fc") : baseColor);
        lightRibbons.add(new RibbonPoint(x1, y1, x2, y2, c, ribbonLifetimeSeconds, false, widthMult));

        if (v.isDriftingVisibly() || v.isSlidingOnOil()) {
            double perpRad = rad + Math.PI / 2.0;
            double tireSpread = 6.5;
            double lx1 = x1 + Math.cos(perpRad) * tireSpread;
            double ly1 = y1 + Math.sin(perpRad) * tireSpread;
            double lx2 = x2 + Math.cos(perpRad) * tireSpread;
            double ly2 = y2 + Math.sin(perpRad) * tireSpread;

            double rx1 = x1 - Math.cos(perpRad) * tireSpread;
            double ry1 = y1 - Math.sin(perpRad) * tireSpread;
            double rx2 = x2 - Math.cos(perpRad) * tireSpread;
            double ry2 = y2 - Math.sin(perpRad) * tireSpread;

            Color driftColor = v.isSlidingOnOil() ? Color.web("#e879f9") : Color.web("#f8fafc");
            lightRibbons.add(new RibbonPoint(lx1, ly1, lx2, ly2, driftColor, 0.60, true, 1.0));
            lightRibbons.add(new RibbonPoint(rx1, ry1, rx2, ry2, driftColor, 0.60, true, 1.0));
        }
    }

    private void spawnTeleportBurst(double cx, double cy, Color color) {
        for (int i = 0; i < 14; i++) {
            double angle = (Math.PI * 2.0 * i) / 14.0;
            double speed = 55.0 + (i % 3) * 32.0;
            burstParticles.add(new SparkParticle(
                    cx, cy,
                    Math.cos(angle) * speed,
                    Math.sin(angle) * speed,
                    color, 0.36
            ));
        }
    }

    private void renderDynamicFxCanvas(double dt) {
        GraphicsContext gc = fxCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, fxCanvas.getWidth(), fxCanvas.getHeight());

        renderLivingTronStructures(gc);

        gc.setLineCap(StrokeLineCap.ROUND);
        for (int i = lightRibbons.size() - 1; i >= 0; i--) {
            RibbonPoint rp = lightRibbons.get(i);
            rp.life -= dt;
            if (rp.life <= 0) {
                lightRibbons.remove(i);
            } else {
                double alpha = rp.life / rp.maxLife;
                if (rp.driftMark) {
                    gc.setStroke(Color.color(rp.color.getRed(), rp.color.getGreen(), rp.color.getBlue(), alpha * 0.45));
                    gc.setLineWidth(2.0);
                    gc.strokeLine(rp.x1, rp.y1, rp.x2, rp.y2);
                } else {
                    gc.setStroke(Color.color(rp.color.getRed(), rp.color.getGreen(), rp.color.getBlue(), alpha * 0.36));
                    gc.setLineWidth(6.5 * rp.widthMultiplier * alpha);
                    gc.strokeLine(rp.x1, rp.y1, rp.x2, rp.y2);

                    gc.setStroke(Color.color(1.0, 1.0, 1.0, alpha * 0.82));
                    gc.setLineWidth(2.0 * rp.widthMultiplier * alpha);
                    gc.strokeLine(rp.x1, rp.y1, rp.x2, rp.y2);
                }
            }
        }

        drawLiveVehicleEffects(gc, player1, Color.web(BLUE_TEAM_HEX));
        drawLiveVehicleEffects(gc, player2, Color.web(ORANGE_TEAM_HEX));

        for (int i = burstParticles.size() - 1; i >= 0; i--) {
            SparkParticle sp = burstParticles.get(i);
            sp.life -= dt;
            if (sp.life <= 0) {
                burstParticles.remove(i);
            } else {
                sp.x += sp.vx * dt;
                sp.y += sp.vy * dt;
                double alpha = sp.life / sp.maxLife;
                gc.setFill(Color.color(sp.color.getRed(), sp.color.getGreen(), sp.color.getBlue(), alpha));
                gc.fillOval(sp.x - 2.5, sp.y - 2.5, 5.0, 5.0);
            }
        }

        List<TrackObject> objs = track.getTrackObjects();
        double pulseScale = 1.0 + 0.08 * Math.sin(globalPulseTime * 6.0);
        for (int i = 0; i < trackObjectNodes.size(); i++) {
            Group visual = trackObjectNodes.get(i);
            if (visual.isVisible() && i < objs.size()) {
                TrackObject tobj = objs.get(i);
                if ("OBSTACLE".equals(tobj.getLabel())) {
                    visual.setRotate((globalPulseTime * 95.0) % 360.0);
                    visual.setScaleX(pulseScale);
                    visual.setScaleY(pulseScale);
                } else if ("BOOST".equals(tobj.getLabel()) || "OIL_BARREL".equals(tobj.getLabel())) {
                    visual.setScaleX(pulseScale);
                    visual.setScaleY(pulseScale);
                }
            }
        }
    }

    /**
     * Renders 60FPS animations inside the 2.5D Isometric Monolith structures:
     * - IDENTITY_DISC_ARENA: Octagonal combat court with counter-rotating C-rings
     * - END_OF_LINE_EQUALIZER: Center-mirrored Daft Punk spectrum analyzer
     * - PORTAL_SPIRE: Stepped pyramid emitter with expanding light rings
     * - RECOGNIZER_PAD: Hovering multi-polygon Recognizer arch with floor scanner sweep
     * - MAINFRAME_TOWER: Scrolling server rack matrix & rotating holo-diamond
     */
    private void renderLivingTronStructures(GraphicsContext gc) {
        if (track == null) return;
        Color primary = Color.web(track.getPrimaryThemeHex());

        // Traveling data packets along the 64px Grid floor lines
        gc.setFill(Color.color(primary.getRed(), primary.getGreen(), primary.getBlue(), 0.35));
        for (int i = 0; i < 6; i++) {
            double gx = ((globalPulseTime * (80 + i * 18) + i * 160) % 1000.0);
            double gy = 64.0 * (i + 1);
            gc.fillRect(gx - 4.0, gy - 1.5, 8.0, 3.0);
        }

        for (WorldStructure ws : track.getWorldStructures()) {
            double x = ws.getX() + 8;
            double y = ws.getY() + 18;
            double w = ws.getWidth() - 16;
            double h = ws.getHeight() - 24;
            double cx = x + w / 2.0;
            double cy = y + h / 2.0;
            double r = Math.min(w, h) * 0.42;
            Color accent = Color.web(ws.getAccentHex());

            if ("IDENTITY_DISC_ARENA".equals(ws.getType())) {
                gc.setStroke(accent);
                gc.setLineWidth(2.0);
                double a1 = (globalPulseTime * 85.0) % 360.0;
                double a2 = (-globalPulseTime * 110.0) % 360.0;
                gc.strokeArc(cx - r, cy - r, r * 2, r * 2, a1, 125, ArcType.OPEN);
                gc.strokeArc(cx - r, cy - r, r * 2, r * 2, a1 + 180, 125, ArcType.OPEN);

                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1.4);
                gc.strokeArc(cx - r * 0.65, cy - r * 0.65, r * 1.3, r * 1.3, a2, 130, ArcType.OPEN);
                gc.strokeArc(cx - r * 0.65, cy - r * 0.65, r * 1.3, r * 1.3, a2 + 180, 130, ArcType.OPEN);

                gc.setFill(accent);
                gc.fillOval(cx - 3.5, cy - 3.5, 7.0, 7.0);

            } else if ("END_OF_LINE_EQUALIZER".equals(ws.getType())) {
                int bars = Math.max(8, (int) (w / 9));
                double barW = w / bars;
                for (int b = 0; b < bars; b++) {
                    double wave = 0.20 + 0.72 * Math.abs(Math.sin(globalPulseTime * 6.2 + b * 0.55));
                    double bh = Math.max(3.0, (h - 6.0) * wave);
                    double bx = x + b * barW;
                    double by = cy - bh / 2.0;
                    gc.setFill((b % 4 == 0) ? Color.WHITE : accent);
                    gc.fillRect(bx + 1.0, by, Math.max(2.5, barW - 2.5), bh);
                }

            } else if ("PORTAL_SPIRE".equals(ws.getType())) {
                for (int ring = 0; ring < 3; ring++) {
                    double prog = ((globalPulseTime * 0.70 + ring * 0.33) % 1.0);
                    double rad = r * (0.20 + 0.80 * prog);
                    double alpha = 1.0 - prog;
                    gc.setStroke(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), alpha * 0.85));
                    gc.setLineWidth(1.8);
                    gc.strokeOval(cx - rad, cy - rad, rad * 2, rad * 2);
                }
                gc.setFill(Color.WHITE);
                gc.fillRect(cx - 3.5, cy - 3.5, 7.0, 7.0);

            } else if ("RECOGNIZER_PAD".equals(ws.getType())) {
                double hoverOffset = Math.sin(globalPulseTime * 3.5) * 3.0;
                double hoverY = cy + hoverOffset;
                double rw = Math.min(w * 0.62, 64.0);
                double rh = Math.min(h * 0.68, 30.0);

                // Scanner ground beam
                gc.setFill(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.16));
                gc.fillOval(cx - rw * 0.45, cy + 4, rw * 0.90, 10);

                // Recognizer U-Gate Arch
                gc.setStroke(accent);
                gc.setLineWidth(2.2);
                gc.strokeLine(cx - rw / 2, hoverY - rh / 2, cx + rw / 2, hoverY - rh / 2);
                gc.strokeLine(cx - rw / 2, hoverY - rh / 2, cx - rw / 2 - 5, hoverY + rh / 2);
                gc.strokeLine(cx + rw / 2, hoverY - rh / 2, cx + rw / 2 + 5, hoverY + rh / 2);
                gc.setFill(Color.WHITE);
                gc.fillRect(cx - 5, hoverY - rh / 2 - 3, 10, 5);

            } else if ("MAINFRAME_TOWER".equals(ws.getType())) {
                int cols = Math.max(4, (int) (w / 18));
                for (int c = 0; c < cols; c++) {
                    double colX = x + 6 + c * 18;
                    double dotY = y + 3 + ((globalPulseTime * 32 + c * 15) % Math.max(6.0, h - 8.0));
                    gc.setFill(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.72));
                    gc.fillRect(colX, dotY, 8, 2.5);
                }
                // Rotating isometric holo-diamond
                double spin = globalPulseTime * 2.5;
                double dx = Math.cos(spin) * 11.0;
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1.4);
                gc.strokePolygon(
                        new double[]{cx, cx + dx, cx, cx - dx},
                        new double[]{cy - 10, cy, cy + 10, cy},
                        4
                );
            }
        }
    }

    private void drawLiveVehicleEffects(GraphicsContext gc, Vehicle v, Color teamColor) {
        if (v == null) return;
        double vx = v.getX();
        double vy = v.getY();
        double rad = Math.toRadians(v.getHeading());

        if (v.isBoosting()) {
            double pulseR = 23.0 + 3.0 * Math.sin(globalPulseTime * 18.0);
            gc.setStroke(Color.web("#00ffcc", 0.75));
            gc.setLineWidth(2.2);
            gc.strokeOval(vx - pulseR, vy - pulseR, pulseR * 2, pulseR * 2);
        }

        if ("Light Interceptor".equals(v.getName()) || v.isBoosting()) {
            double speedRatio = Math.min(1.3, Math.abs(v.getCurrentSpeed()) / v.getMaxSpeed());
            if (speedRatio > 0.25) {
                double flameLen = (v.isBoosting() ? 28.0 : 16.0) * speedRatio
                        * (0.85 + 0.30 * Math.sin(globalPulseTime * 35.0));
                double tailX = vx - Math.cos(rad) * 16.0;
                double tailY = vy - Math.sin(rad) * 16.0;
                double tipX = tailX - Math.cos(rad) * flameLen;
                double tipY = tailY - Math.sin(rad) * flameLen;

                gc.setStroke(v.isBoosting() ? Color.web("#00ffcc", 0.85) : teamColor);
                gc.setLineWidth(5.0);
                gc.strokeLine(tailX, tailY, tipX, tipY);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2.0);
                gc.strokeLine(tailX, tailY, tipX, tipY);
            }
        }

        if (v.isBrakingActive()) {
            double perp = rad + Math.PI / 2.0;
            double bx = vx - Math.cos(rad) * 15.5;
            double by = vy - Math.sin(rad) * 15.5;
            gc.setStroke(Color.web("#ff1100"));
            gc.setLineWidth(3.5);
            gc.strokeLine(bx - Math.cos(perp) * 6.5, by - Math.sin(perp) * 6.5,
                          bx + Math.cos(perp) * 6.5, by + Math.sin(perp) * 6.5);
        }

        if (v.isSlidingOnOil()) {
            gc.setStroke(Color.web("#e879f9", 0.70));
            gc.setLineWidth(2.0);
            gc.strokeOval(vx - 22, vy - 22, 44, 44);
        }
    }

    private void checkTrackObjectCollisions(Vehicle vehicle, Group vehicleNode) {
        double vx = vehicle.getX();
        double vy = vehicle.getY();

        List<TrackObject> objects = track.getTrackObjects();
        for (int i = 0; i < objects.size(); i++) {
            TrackObject obj = objects.get(i);
            if (!obj.isActiveVisible()) {
                continue;
            }

            Rectangle itemHitbox = trackObjectHitboxNodes.get(i);
            if (vehicleNode.getBoundsInParent().intersects(itemHitbox.getBoundsInParent())) {
                double hitThreshold = (obj instanceof OilSpill && ((OilSpill) obj).isDeployedSlick()) ? 38.0 : 20.0;

                double dx = Math.abs(vx - obj.getBounds().getCenterX());
                double dy = Math.abs(vy - obj.getBounds().getCenterY());

                if (dx <= hitThreshold && dy <= hitThreshold) {
                    if (obj instanceof OilSpill && ((OilSpill) obj).isDeployedSlick()) {
                        OilSpill slick = (OilSpill) obj;
                        if (!slick.canAffect(vehicle)) {
                            continue;
                        }
                    }

                    obj.applyEffect(vehicle);

                    if ("BOOST".equals(obj.getLabel())) {
                        SoundEffects.playBoostSurge();
                    } else if ("OBSTACLE".equals(obj.getLabel())) {
                        SoundEffects.playObstacleImpact();
                        triggerScreenShake(0.28, 6.5);
                    } else {
                        SoundEffects.playOilBarrelSplash();
                    }

                    if (vehicle.consumeOilSlickDropRequest()) {
                        OilSpill deployedSlick = track.spawnDeployedOilSlickBehind(vehicle);
                        addTrackObjectNodeToPane(deployedSlick, activeTrackPane);
                        spawnTeleportBurst(
                                deployedSlick.getBounds().getCenterX(),
                                deployedSlick.getBounds().getCenterY(),
                                Color.web("#c084fc")
                        );
                    }

                    Color burstColor = "BOOST".equals(obj.getLabel()) ? Color.web("#00ffcc")
                            : ("OBSTACLE".equals(obj.getLabel()) ? Color.web("#ff5500") : Color.web("#c084fc"));
                    spawnTeleportBurst(obj.getBounds().getCenterX(), obj.getBounds().getCenterY(), burstColor);

                    if (obj instanceof OilSpill && ((OilSpill) obj).isDeployedSlick()) {
                        obj.hideForRespawn(9999.0);
                        trackObjectNodes.get(i).setVisible(false);
                    } else {
                        obj.hideForRespawn(track.getRandomHiddenCooldown());
                        trackObjectNodes.get(i).setVisible(false);
                    }
                }
            }
        }
    }

    private void checkCheckpointsAndLap(Vehicle vehicle, Group vehicleNode, String customPlayerName, boolean isPlayer1) {
        int nextIdx = vehicle.getCurrentCheckpointIndex();
        if (nextIdx < checkpointNodes.size()) {
            Rectangle nextCpNode = checkpointNodes.get(nextIdx);
            if (vehicleNode.getBoundsInParent().intersects(nextCpNode.getBoundsInParent())) {
                vehicle.advanceCheckpoint();
                SoundEffects.playCheckpointChime();
                spawnTeleportBurst(vehicle.getX(), vehicle.getY(), Color.web("#38bdf8"));
            }
        }

        RectBounds fin = track.getFinishLineBounds();
        if (vehicleNode.getBoundsInParent().intersects(fin.getX(), fin.getY(), fin.getWidth(), fin.getHeight())) {
            if (vehicle.getCurrentCheckpointIndex() >= checkpointNodes.size()) {
                vehicle.completeLap();
                SoundEffects.playLapCompleteFanfare();
                spawnTeleportBurst(vehicle.getX(), vehicle.getY(), Color.web("#00ffcc"));
                if (vehicle.getLapCount() >= targetLaps && !raceFinished) {
                    triggerWinnerPopup(customPlayerName, vehicle, isPlayer1);
                }
            } else if (vehicle.getCurrentCheckpointIndex() > 0) {
                if (isPlayer1 && p1ShortcutWarnTimer <= 0) {
                    p1ShortcutWarnTimer = 2.2;
                    SoundEffects.playJumpStartPenaltyAlarm();
                    spawnTeleportBurst(vehicle.getX(), vehicle.getY(), Color.web("#ef4444"));
                } else if (!isPlayer1 && p2ShortcutWarnTimer <= 0) {
                    p2ShortcutWarnTimer = 2.2;
                    SoundEffects.playJumpStartPenaltyAlarm();
                    spawnTeleportBurst(vehicle.getX(), vehicle.getY(), Color.web("#ef4444"));
                }
            }
        }
    }

    private void triggerWinnerPopup(String winnerCustomName, Vehicle winnerVehicle, boolean isPlayer1) {
        raceFinished = true;
        raceActive = false;
        winnerTitleLabel.setText(winnerCustomName.toUpperCase() + " CONQUERS THE GRID!");
        winnerTitleLabel.setTextFill(Color.web(isPlayer1 ? BLUE_TEAM_HEX : ORANGE_TEAM_HEX));

        String bestLapStr = (winnerVehicle.getBestLapTime() > 0)
                ? formatRaceTime(winnerVehicle.getBestLapTime())
                : formatRaceTime(elapsedRaceSeconds / targetLaps);

        winnerDetailsLabel.setText(String.format(
                "CHAMPION USER: %s  |  GRID SCORE: %d PTS\nSECTOR: %s\nLIGHT CHASSIS: %s (%s)\nTOTAL GRID TIME: %s  |  BEST CYCLE: %s",
                winnerCustomName, winnerVehicle.getScore(),
                track.getLevelName(),
                getTronVehicleEncyclopedia(winnerVehicle.getName())[0], winnerVehicle.getName(),
                formatRaceTime(elapsedRaceSeconds), bestLapStr
        ));
        winnerOverlay.setVisible(true);
    }

    private void updateHudDisplay() {
        int p1DisplayLap = Math.min(targetLaps, player1.getLapCount() + 1);
        p1LapLabel.setText(String.format("CYCLE: %d/%d  |  GATE: %d/%d  |  PTS: %d",
                p1DisplayLap, targetLaps, player1.getCurrentCheckpointIndex(),
                checkpointNodes.size(), player1.getScore()));
        double p1AbsSpeed = Math.abs(player1.getCurrentSpeed());
        p1SpeedLabel.setText(String.format("%03.0f KM/H", p1AbsSpeed));
        p1SpeedLedBar.setProgress(Math.min(1.0, p1AbsSpeed / (player1.getMaxSpeed() * 1.38)));
        updateStatusBadge(player1, p1StatusLabel, p1ShortcutWarnTimer);

        int p2DisplayLap = Math.min(targetLaps, player2.getLapCount() + 1);
        p2LapLabel.setText(String.format("CYCLE: %d/%d  |  GATE: %d/%d  |  PTS: %d",
                p2DisplayLap, targetLaps, player2.getCurrentCheckpointIndex(),
                checkpointNodes.size(), player2.getScore()));
        double p2AbsSpeed = Math.abs(player2.getCurrentSpeed());
        p2SpeedLabel.setText(String.format("%03.0f KM/H", p2AbsSpeed));
        p2SpeedLedBar.setProgress(Math.min(1.0, p2AbsSpeed / (player2.getMaxSpeed() * 1.38)));
        updateStatusBadge(player2, p2StatusLabel, p2ShortcutWarnTimer);

        timerLabel.setText(formatRaceTime(elapsedRaceSeconds));
    }

    private void updateStatusBadge(Vehicle v, Label badge, double shortcutWarnTimer) {
        if (v.hasJumpStartPenalty()) {
            badge.setText("[FAULT -50]");
            badge.setTextFill(Color.web("#ef4444"));
        } else if (shortcutWarnTimer > 0) {
            badge.setText("[MISSED GATE]");
            badge.setTextFill(Color.web("#ef4444"));
        } else if (v.isSlidingOnOil()) {
            badge.setText("[SPIN-OUT]");
            badge.setTextFill(Color.web("#e879f9"));
        } else if (v.isShowingOilDeployBanner()) {
            badge.setText("[TRAP SET]");
            badge.setTextFill(Color.web("#4ade80"));
        } else if (v.isBoosting()) {
            badge.setText("[SURGE]");
            badge.setTextFill(Color.web("#00ffcc"));
        } else if (v.hasControlPenalty()) {
            badge.setText("[IMPACT]");
            badge.setTextFill(Color.web("#fb923c"));
        } else if (v.isDriftingVisibly()) {
            badge.setText("[DRIFT]");
            badge.setTextFill(Color.web("#38bdf8"));
        } else {
            badge.setText("");
        }
    }

    private String formatRaceTime(double totalSeconds) {
        int minutes = (int) (totalSeconds / 60);
        double seconds = totalSeconds % 60;
        return String.format("%02d:%04.1f", minutes, seconds);
    }

    private void stopActiveLoops() {
        inCountdownPhase = false;
        raceActive = false;
        if (gameLoop != null) gameLoop.stop();
        if (countdownTimeline != null) countdownTimeline.stop();
        if (menuMarqueeLoop != null) menuMarqueeLoop.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
