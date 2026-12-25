package levels;

import java.util.ArrayList;
import java.util.List;
import model.Enemy;
import model.HistoryFact;

public class LevelFiveOgaden {
    public static final String STAGE_TITLE = "STAGE 05 // OGADEN WAR (1977-1978)";

    private LevelFiveOgaden() {
    }

    public static List<Enemy> createEnemies(int groundY) {
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(new Enemy(
                "Somali Guard",
                450,
                groundY,
                new HistoryFact(
                        "The Invasion - 1977",
                        "Somalia invaded the Ogaden to unite Somali-inhabited lands, capturing large areas including Jijiga."
                )
        ));

        enemies.add(new Enemy(
                "Somali Gunner",
                670,
                groundY,
                new HistoryFact(
                        "Alliances Switch",
                        "The Soviet Union left Somalia to back Ethiopia, and Cuba sent thousands of troops to help."
                )
        ));

        enemies.add(new Enemy(
                "Somali Commander",
                850,
                groundY,
                new HistoryFact(
                        "Victory - March 1978",
                        "Ethiopian and Cuban forces retook Jijiga. Somalia withdrew and Ethiopia kept the Ogaden."
                )
        ));

        enemies.forEach(Enemy::giveRifle);
        return enemies;
    }
}
