package racinggame;

/**
 * Abstract Vehicle class implementing Abstraction, Encapsulation,
 * Smart Dynamic Screen-Relative Steering (un-inverts Left/Right when driving downward!),
 * False-Start penalty & countdown reset support, Vehicle Mass/Ramming physics,
 * and Mario-Kart style rear Dark-Energy Oil Splash traps.
 */
public abstract class Vehicle {
    private static boolean dynamicScreenSteerEnabled = true;

    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;      // Smooth angular turn rate (deg/s)
    private final double driftGrip;     // Tire traction alignment speed
    private final double mass;          // Physical weight for player-vs-player ramming physics

    private double x;
    private double y;
    private double heading;             // Visual nose direction in degrees
    private double velocityAngle;       // Actual tire travel vector in degrees
    private double steerInput;          // Progressive steering wheel angle (-1.0 to +1.0)
    private double latchedSteerPolarity = 1.0; // Latches screen-relative polarity on key press!
    private int lastSteerKeySign = 0;          // -1 = Left, +1 = Right, 0 = None
    private double currentSpeed;
    private boolean brakingActive;

    private int lapCount;
    private int currentCheckpointIndex;
    private int score;                  // Grid Points
    private double currentLapTime;
    private double bestLapTime;

    // Status timers
    private double boostTimer;
    private double oilSlipTimer;
    private double oilWobblePhase;
    private double oilDeployBannerTimer;
    private double controlPenaltyTimer;
    private double jumpStartPenaltyTimer;
    private long lastJumpStartMillis;

    private boolean pendingOilSlickDrop;

    public Vehicle(String name, double maxSpeed, double acceleration,
                   double handling, double driftGrip, double mass) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.driftGrip = driftGrip;
        this.mass = mass;
        this.currentSpeed = 0.0;
        this.steerInput = 0.0;
        this.lapCount = 0;
        this.currentCheckpointIndex = 0;
        this.score = 100;
        this.bestLapTime = 0.0;
        this.pendingOilSlickDrop = false;
    }

    public static void setDynamicScreenSteerEnabled(boolean enabled) {
        dynamicScreenSteerEnabled = enabled;
    }

    public static boolean isDynamicScreenSteerEnabled() {
        return dynamicScreenSteerEnabled;
    }

    // Abstract methods required by OOP specification + distinct vehicle feel
    public abstract void onCollision();
    public abstract String getSpecialEffect();
    public abstract String getAdvantage();
    public abstract String getDisadvantage();
    public abstract double getEngineCurveMultiplier(double speedRatio);

    public void update(double dt, boolean accelPressed, boolean brakePressed,
                       boolean leftPressed, boolean rightPressed, boolean onOuterFringe,
                       double gameSpeedMultiplier) {
        currentLapTime += dt;
        if (boostTimer > 0) boostTimer = Math.max(0, boostTimer - dt);
        if (oilSlipTimer > 0) {
            oilSlipTimer = Math.max(0, oilSlipTimer - dt);
            oilWobblePhase += dt * 16.0;
        }
        if (oilDeployBannerTimer > 0) oilDeployBannerTimer = Math.max(0, oilDeployBannerTimer - dt);
        if (controlPenaltyTimer > 0) controlPenaltyTimer = Math.max(0, controlPenaltyTimer - dt);
        if (jumpStartPenaltyTimer > 0) jumpStartPenaltyTimer = Math.max(0, jumpStartPenaltyTimer - dt);

        this.brakingActive = brakePressed;

        double scaledMaxSpeed = maxSpeed * gameSpeedMultiplier;
        double effectiveMaxSpeed = scaledMaxSpeed * (boostTimer > 0 ? 1.38 : 1.0);
        if (jumpStartPenaltyTimer > 0) {
            effectiveMaxSpeed *= 0.38;
        } else if (onOuterFringe && boostTimer <= 0 && oilSlipTimer <= 0) {
            effectiveMaxSpeed *= 0.88;
        }

        double speedRatio = Math.min(1.0, Math.abs(currentSpeed) / Math.max(1.0, scaledMaxSpeed));
        double engineCurve = getEngineCurveMultiplier(speedRatio);
        double effectiveAccel = acceleration * gameSpeedMultiplier * engineCurve * (boostTimer > 0 ? 1.50 : 1.0);
        if (jumpStartPenaltyTimer > 0) {
            effectiveAccel *= 0.40;
        }
        double reverseMaxSpeed = -scaledMaxSpeed * 0.40;

        // 1. Gradual acceleration & smooth braking
        if (accelPressed) {
            currentSpeed += effectiveAccel * dt;
        } else if (brakePressed) {
            if (currentSpeed > 0) {
                currentSpeed -= (acceleration * 2.3) * dt;
            } else {
                currentSpeed -= (acceleration * 0.85) * dt;
            }
        } else {
            double drag = (oilSlipTimer > 0 ? 28.0 : 110.0) * dt;
            if (Math.abs(currentSpeed) <= drag) {
                currentSpeed = 0;
            } else {
                currentSpeed -= Math.signum(currentSpeed) * drag;
            }
        }

        if (currentSpeed > effectiveMaxSpeed) {
            currentSpeed = Math.max(effectiveMaxSpeed, currentSpeed - (acceleration * 2.6 * dt));
        } else if (currentSpeed < reverseMaxSpeed) {
            currentSpeed = reverseMaxSpeed;
        }

        // =====================================================================
        // 2. SMART DYNAMIC SCREEN-RELATIVE STEERING (NO INVERTED DOWNWARD FEEL!)
        // =====================================================================
        int currentKeySign = 0;
        if (leftPressed && !rightPressed)  currentKeySign = -1;
        if (rightPressed && !leftPressed) currentKeySign = +1;

        if (currentKeySign != 0) {
            if (currentKeySign != lastSteerKeySign) {
                // Player just pressed Left or Right (or switched keys):
                // Check if the car is currently driving downward (sin(heading) > 0.28).
                // When driving downward, the car is inverted relative to the player's screen view,
                // so flipping polarity (-1.0) makes pressing RIGHT steer toward SCREEN-RIGHT
                // and pressing LEFT steer toward SCREEN-LEFT!
                // Latching this polarity while the key is held guarantees a continuous smooth turn!
                if (dynamicScreenSteerEnabled && Math.sin(Math.toRadians(heading)) > 0.28) {
                    latchedSteerPolarity = -1.0;
                } else {
                    latchedSteerPolarity = 1.0;
                }
                lastSteerKeySign = currentKeySign;
            }

            double targetSteer = currentKeySign * latchedSteerPolarity;
            if (Math.signum(targetSteer) != Math.signum(steerInput) && steerInput != 0.0) {
                steerInput += targetSteer * 8.0 * dt;
            } else {
                steerInput += targetSteer * 4.0 * dt;
            }
            steerInput = Math.max(-1.0, Math.min(1.0, steerInput));
        } else {
            lastSteerKeySign = 0;
            double returnRate = 9.5 * dt;
            if (Math.abs(steerInput) <= returnRate) {
                steerInput = 0.0;
            } else {
                steerInput -= Math.signum(steerInput) * returnRate;
            }
        }

        // 3. APPLY SMOOTH TURN RATE & NATURAL DRIFT SLIP-ANGLE
        if (Math.abs(currentSpeed) > 4.0) {
            double turnDirection = (currentSpeed >= 0) ? 1.0 : -1.0;
            double penaltyMult = (controlPenaltyTimer > 0) ? 0.72 : 1.0;

            double curvedSteer = 0.45 * steerInput + 0.55 * (steerInput * Math.abs(steerInput));
            double highSpeedDamping = 1.0 - (0.16 * speedRatio);

            if (oilSlipTimer > 0) {
                double fishtailSwerve = Math.sin(oilWobblePhase) * 155.0 * dt;
                double oilTurnRate = handling * 1.45 * turnDirection;
                heading += (curvedSteer * oilTurnRate * dt) + fishtailSwerve;

                double angleDiff = normalizeAngleDegrees(heading - velocityAngle);
                double maxOilSlipAngle = 62.0;
                if (Math.abs(angleDiff) > maxOilSlipAngle) {
                    velocityAngle = heading - Math.signum(angleDiff) * maxOilSlipAngle;
                    angleDiff = normalizeAngleDegrees(heading - velocityAngle);
                }
                velocityAngle += angleDiff * Math.min(1.0, 1.15 * dt);
            } else {
                double turnRate = handling * penaltyMult * highSpeedDamping * turnDirection;
                heading += curvedSteer * turnRate * dt;

                double angleDiff = normalizeAngleDegrees(heading - velocityAngle);
                double maxSlipAngle = 20.0;
                if (Math.abs(angleDiff) > maxSlipAngle) {
                    velocityAngle = heading - Math.signum(angleDiff) * maxSlipAngle;
                    angleDiff = normalizeAngleDegrees(heading - velocityAngle);
                }
                velocityAngle += angleDiff * Math.min(1.0, driftGrip * dt);
            }
        } else {
            velocityAngle = heading;
        }

        // 4. Move along velocityAngle (using cos and sin)
        double moveRad = Math.toRadians(velocityAngle);
        x += Math.cos(moveRad) * currentSpeed * dt;
        y += Math.sin(moveRad) * currentSpeed * dt;
    }

    public static double normalizeAngleDegrees(double angle) {
        while (angle > 180.0) angle -= 360.0;
        while (angle < -180.0) angle += 360.0;
        return angle;
    }

    public void resetForRace(double startX, double startY, double startHeading) {
        this.x = startX;
        this.y = startY;
        this.heading = startHeading;
        this.velocityAngle = startHeading;
        this.steerInput = 0.0;
        this.latchedSteerPolarity = 1.0;
        this.lastSteerKeySign = 0;
        this.currentSpeed = 0;
        this.brakingActive = false;
        this.lapCount = 0;
        this.currentCheckpointIndex = 0;
        this.score = 100;
        this.currentLapTime = 0.0;
        this.bestLapTime = 0.0;
        this.boostTimer = 0;
        this.oilSlipTimer = 0;
        this.oilDeployBannerTimer = 0;
        this.controlPenaltyTimer = 0;
        this.jumpStartPenaltyTimer = 0;
        this.lastJumpStartMillis = 0L;
        this.pendingOilSlickDrop = false;
    }

    public boolean triggerJumpStartPenalty() {
        long now = System.currentTimeMillis();
        if (now - this.lastJumpStartMillis >= 450) {
            this.lastJumpStartMillis = now;
            this.score -= 50;
            this.jumpStartPenaltyTimer = 2.5;
            this.currentSpeed = 0;
            return true;
        }
        return false;
    }

    public void addScore(int points) {
        this.score += points;
    }

    // Controlled setters & state modifiers (Encapsulation)
    public void setPosition(double newX, double newY) {
        this.x = newX;
        this.y = newY;
    }

    public void setHeadingAndVelocity(double newAngle) {
        this.heading = newAngle;
        this.velocityAngle = newAngle;
    }

    public void guideAlongWall(double wallTangentDegrees, double dt) {
        double diff = normalizeAngleDegrees(wallTangentDegrees - velocityAngle);
        if (Math.abs(diff) > 90.0) {
            wallTangentDegrees += 180.0;
            diff = normalizeAngleDegrees(wallTangentDegrees - velocityAngle);
        }
        double blend = Math.min(1.0, 5.5 * dt);
        velocityAngle += diff * blend;
        heading += normalizeAngleDegrees(wallTangentDegrees - heading) * (blend * 0.85);
    }

    public void setCurrentSpeed(double speed) {
        this.currentSpeed = Math.max(-maxSpeed * 0.45, Math.min(maxSpeed * 1.6, speed));
    }

    public void activateBoost(double durationSeconds) {
        this.boostTimer = Math.max(this.boostTimer, durationSeconds);
        this.currentSpeed = Math.min(maxSpeed * 1.38, Math.max(this.currentSpeed + 70, maxSpeed * 1.12));
        this.score += 40;
    }

    public void activateOilSlip(double durationSeconds) {
        this.oilSlipTimer = Math.max(this.oilSlipTimer, durationSeconds);
        if (Math.abs(this.currentSpeed) < maxSpeed * 0.55) {
            this.currentSpeed = maxSpeed * 0.65;
        }
    }

    public void requestOilSlickDrop() {
        this.pendingOilSlickDrop = true;
        this.oilDeployBannerTimer = 1.8;
        this.score += 50;
    }

    public boolean consumeOilSlickDropRequest() {
        if (this.pendingOilSlickDrop) {
            this.pendingOilSlickDrop = false;
            return true;
        }
        return false;
    }

    public void applyControlPenalty(double durationSeconds) {
        this.controlPenaltyTimer = Math.max(this.controlPenaltyTimer, durationSeconds);
    }

    public void advanceCheckpoint() {
        this.currentCheckpointIndex++;
        this.score += 100;
    }

    public void completeLap() {
        this.lapCount++;
        this.currentCheckpointIndex = 0;
        this.score += 300;
        if (this.currentLapTime > 1.0 && (this.bestLapTime <= 0.0 || this.currentLapTime < this.bestLapTime)) {
            this.bestLapTime = this.currentLapTime;
        }
        this.currentLapTime = 0.0;
    }

    // Getters
    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getDriftGrip() { return driftGrip; }
    public double getMass() { return mass; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeading() { return heading; }
    public double getVelocityAngle() { return velocityAngle; }
    public double getSteerInput() { return steerInput; }
    public double getCurrentSpeed() { return currentSpeed; }
    public boolean isBrakingActive() { return brakingActive; }
    public int getLapCount() { return lapCount; }
    public int getCurrentCheckpointIndex() { return currentCheckpointIndex; }
    public int getScore() { return score; }
    public double getBestLapTime() { return bestLapTime; }
    public boolean isBoosting() { return boostTimer > 0; }
    public boolean isSlidingOnOil() { return oilSlipTimer > 0; }
    public boolean isShowingOilDeployBanner() { return oilDeployBannerTimer > 0; }
    public boolean hasControlPenalty() { return controlPenaltyTimer > 0; }
    public boolean hasJumpStartPenalty() { return jumpStartPenaltyTimer > 0; }
    public boolean isDriftingVisibly() {
        return Math.abs(currentSpeed) > 90.0 && Math.abs(normalizeAngleDegrees(heading - velocityAngle)) > 6.5;
    }
}
