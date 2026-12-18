package racinggame;

/**
 * Truck (Recognizer Hauler):
 * + Advantage: Heavyweight Rammer (2.1x mass shoves lighter cars aside) & loses only 18% speed on obstacles.
 * - Disadvantage: Heavy weight — slower top-end acceleration and wider drift radius in hairpins.
 */
public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 242.0, 142.0, 112.0, 4.6, 2.10);
    }

    @Override
    public double getEngineCurveMultiplier(double speedRatio) {
        return (speedRatio < 0.45) ? 1.22 : 0.98;
    }

    @Override
    public void onCollision() {
        setCurrentSpeed(getCurrentSpeed() * 0.82);
        addScore(-10);
    }

    @Override
    public String getSpecialEffect() {
        return "Heavyweight Rammer: Shoves lighter cars & retains 82% speed on mines";
    }

    @Override
    public String getAdvantage() {
        return "+ PRO: Heavy Rammer (shoves Bikes/Cars) & loses only 18% on mines";
    }

    @Override
    public String getDisadvantage() {
        return "- CON: Slower acceleration & wide heavy drift in hairpins";
    }
}
