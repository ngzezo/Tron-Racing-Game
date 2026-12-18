package racinggame;

/**
 * Sports Car (Light Runner GT):
 * + Advantage: Highest Top Speed (302 KM/H) & Twin-Turbo High-RPM surge above 55% speed.
 * - Disadvantage: Sensitive aero — hitting an obstacle reduces steering response for 1.2s.
 */
public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 302.0, 190.0, 132.0, 5.4, 1.15);
    }

    @Override
    public double getEngineCurveMultiplier(double speedRatio) {
        // High-RPM Twin-Turbo surge: pulls 32% harder once above 55% speed!
        return (speedRatio > 0.55) ? 1.32 : 0.96;
    }

    @Override
    public void onCollision() {
        setCurrentSpeed(getCurrentSpeed() * 0.55);
        applyControlPenalty(1.2);
        addScore(-25);
    }

    @Override
    public String getSpecialEffect() {
        return "Twin-Turbo High-RPM Surge above 170 KM/H; loses grip briefly on hit";
    }

    @Override
    public String getAdvantage() {
        return "+ PRO: Highest Top Speed (302 KM/H) & High-RPM Turbo Surge";
    }

    @Override
    public String getDisadvantage() {
        return "- CON: Loses 45% speed & steering grip (1.2s) on obstacles";
    }
}
