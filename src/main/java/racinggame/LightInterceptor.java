package racinggame;

/**
 * Light Interceptor (Encom Grid Interceptor):
 * + Advantage: Magnetic Grid Downforce (7.8 traction) & recovers from Dark-Energy Oil 40% faster.
 * - Disadvantage: Moderate top speed (284 KM/H) & loses 50% speed on Derezzed Mines.
 */
public class LightInterceptor extends Vehicle {

    public LightInterceptor() {
        super("Light Interceptor", 284.0, 188.0, 142.0, 7.8, 1.05);
    }

    @Override
    public double getEngineCurveMultiplier(double speedRatio) {
        return (speedRatio >= 0.30 && speedRatio <= 0.80) ? 1.24 : 1.0;
    }

    @Override
    public void onCollision() {
        setCurrentSpeed(getCurrentSpeed() * 0.50);
        addScore(-25);
    }

    @Override
    public void activateOilSlip(double durationSeconds) {
        super.activateOilSlip(durationSeconds * 0.60);
    }

    @Override
    public String getSpecialEffect() {
        return "Magnetic Grid Grip & 40% shorter Dark-Energy Spin-Out recovery";
    }

    @Override
    public String getAdvantage() {
        return "+ PRO: Best Grid Traction & 40% shorter Oil Vortex spin-out";
    }

    @Override
    public String getDisadvantage() {
        return "- CON: Loses 50% speed when hitting Derezzed Disc Mines";
    }
}
