package racinggame;

/**
 * BONUS TrackObject: OilSpill (Mario-Kart Style Oil Barrel Trap).
 * Works in two polymorphic stages:
 * 1) OIL BARREL PICKUP (deployedSlick == false, 20x20):
 *    Hitting the Oil Barrel does NOTHING negative to the player who hits it!
 *    Instead, it immediately splashes a HUGE Oil Slick Puddle (64x64) behind their car!
 * 2) DEPLOYED OIL SLICK SPLASH (deployedSlick == true, 64x64):
 *    The player who dropped it is 100% IMMUNE to their own oil splash.
 *    When the OPPONENT drives over the splashed oil, it puts the opponent into a
 *    3.5-second severe fishtail & slippery drift where steering is super hard to control!
 */
public class OilSpill extends TrackObject {
    private final boolean deployedSlick;
    private final Vehicle trapOwner; // The player who splashed this oil (100% immune!)

    // Constructor 1: Oil Barrel Pickup on the track
    public OilSpill(double x, double y) {
        super(x, y, 20.0, 20.0, "OIL_BARREL", 9.5);
        this.deployedSlick = false;
        this.trapOwner = null;
    }

    // Constructor 2: HUGE 64x64 Oil Splash deployed behind the player's car to trap the opponent
    public OilSpill(double x, double y, Vehicle dropper) {
        super(x, y, 64.0, 64.0, "OIL_SLICK", 18.0);
        this.deployedSlick = true;
        this.trapOwner = dropper;
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (!deployedSlick) {
            // Hitting the Oil Barrel does ZERO harm to the player — it splashes oil behind them!
            v.requestOilSlickDrop();
        } else {
            // The player who dropped the oil is 100% immune to their own trap!
            if (v == trapOwner) {
                return;
            }
            // Opponent hit the splashed oil -> 3.5 seconds of severe fishtailing & hard steering!
            v.activateOilSlip(3.5);
        }
    }

    public boolean isDeployedSlick() {
        return deployedSlick;
    }

    public boolean canAffect(Vehicle v) {
        // Never affect the player who deployed the oil trap
        return !(deployedSlick && v == trapOwner);
    }
}
