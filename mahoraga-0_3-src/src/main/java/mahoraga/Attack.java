package mahoraga;

public enum Attack {
    //       hit total cooldown damage range halfAngle
    PUNCH    ( 6, 14,  16,  35, 4.0F,  60),
    HEAVY    (14, 28,  60,  80, 4.5F,  55),
    UPPERCUT ( 9, 22,  60,  75, 4.0F,  55),
    DOUBLE   ( 6, 24,  70,  30, 4.0F,  60),
    KICK     ( 8, 18,  40,  50, 4.5F,  50),
    SWEEP    (11, 26,  80,  65, 4.5F, 180),
    CHARGE   ( 8, 30, 100,  90, 3.0F,  90),
    SLAM     (18, 34, 140, 100, 6.0F, 180),
    GRAB     (10, 30, 120,  80, 4.0F,  50),
    THROW    (14, 26, 120,  70, 24F,    8),
    COUNTER  ( 0, 20, 100,  65, 4.0F, 180),
    SLASH_H  ( 9, 20,  50, 100, 5.5F,  90),
    SLASH_V  (11, 24,  60, 110, 6.0F,  30),
    THRUST   ( 7, 18,  40,  85, 7.0F,  20),
    COMBO    ( 6, 40, 100,  55, 5.5F,  75),
    WORLD    (25, 48, 500, 300, 40F,    0),
    HURT     ( 0, 30,   0,   0, 0F,     0),
    // Animation only: the punch after a successful counter.
    COUNTER_HIT(2, 14,  0,   0, 0F,     0);

    public final int hit, total, halfAngle;
    public final float range;
    public int cooldown;
    public float damage;

    Attack(int hit, int total, int cooldown, float damage, float range, int halfAngle) {
        this.hit = hit;
        this.total = total;
        this.cooldown = cooldown;
        this.damage = damage;
        this.range = range;
        this.halfAngle = halfAngle;
    }

    public static Attack byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : null;
    }
}
