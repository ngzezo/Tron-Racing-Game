package racinggame;

/**
 * Grid Tank (Clu Command Dreadnought):
 * + Advantage: Unstoppable Juggernaut (2.65x mass, ignores 90% of mine slowdown & 50% oil resistance).
 * - Disadvantage: Lowest Top Speed (228 KM/H) & slowest turn rate.
 */
public class GridTank extends Vehicle {

    public GridTank() {
        super("Grid Tank", 228.0, 155.0, 106.0, 6.2, 2.65);
    }

    @Override
    public double getEngineCurveMultiplier(double speedRatio) {
        return 1.10; // Constant relentless nuclear torque
    }

    @Override
    public void onCollision() {
        setCurrentSpeed(getCurrentSpeed() * 0.90);
        addScore(-5);
    }

    @Override
    public void activateOilSlip(double durationSeconds) {
        super.activateOilSlip(durationSeconds * 0.50);
    }

    @Override
    public String getSpecialEffect() {
        return "Juggernaut: 2.65x Ramming Mass, 90% mine armor & 50% oil resistance";
    }

    @Override
    public String getAdvantage() {
        return "+ PRO: Unstoppable Mass, loses only 10% on mines & 50% oil resist";
    }

    @Override
    public String getDisadvantage() {
        return "- CON: Lowest Top Speed (228 KM/H) on long straightaways";
    }
}
