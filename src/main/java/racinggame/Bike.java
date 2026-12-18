package racinggame;

/**
 * Bike (Gen-5 Light Cycle):
 * + Advantage: Explosive Low-End Launch (+38% initial acceleration) & razor-sharp leaning turns.
 * - Disadvantage: Featherweight (0.65 mass — easily shoved by heavy vehicles) & loses 65% speed on obstacles.
 */
public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 274.0, 215.0, 148.0, 6.8, 0.65);
    }

    @Override
    public double getEngineCurveMultiplier(double speedRatio) {
        // Explosive electric launch out of corners and off the starting line!
        return (speedRatio < 0.55) ? 1.38 : 0.94;
    }

    @Override
    public void onCollision() {
        setCurrentSpeed(getCurrentSpeed() * 0.35);
        addScore(-30);
    }

    @Override
    public String getSpecialEffect() {
        return "Explosive low-end launch & leaning turns, fragile on impact";
    }

    @Override
    public String getAdvantage() {
        return "+ PRO: Explosive Launch (+38% low-end thrust) & tightest turns";
    }

    @Override
    public String getDisadvantage() {
        return "- CON: Featherweight (shoved by Trucks) & loses 65% speed on mines";
    }
}
