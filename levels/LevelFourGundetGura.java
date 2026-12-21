package levels;

import java.util.ArrayList;
import java.util.List;
import model.Enemy;
import model.HistoryFact;

public class LevelFourGundetGura {
    public static final String STAGE_TITLE = "STAGE 04 // GUNDET & GURA (1875-1876)";

    private LevelFourGundetGura() {
    }

    public static List<Enemy> createEnemies(int groundY) {
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(new Enemy(
                "Egyptian Scout",
                450,
                groundY,
                new HistoryFact(
                        "Egyptian Expansion",
                        "Khedive Ismail's Egypt pushed inland from the Red Sea coast, threatening Ethiopia's northern highlands."
                )
        ));

        enemies.add(new Enemy(
                "Arendrup's Soldier",
                670,
                groundY,
                new HistoryFact(
                        "Battle of Gundet - November 1875",
                        "Ras Alula ambushed an Egyptian column in a mountain pass and destroyed it, capturing many modern rifles and cannon."
                )
        ));

        enemies.add(new Enemy(
                "Egyptian Commander",
                850,
                groundY,
                new HistoryFact(
                        "Battle of Gura - March 1876",
                        "Emperor Yohannes IV defeated a much larger Egyptian army and ended Egypt's push into the highlands."
                )
        ));

        return enemies;
    }
}