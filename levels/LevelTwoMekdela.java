package levels;

import java.util.ArrayList;
import java.util.List;
import model.Enemy;
import model.HistoryFact;

public class LevelTwoMekdela {
    public static final String STAGE_TITLE = "STAGE 02 // BATTLE OF MEKDELA (1868)";

    private LevelTwoMekdela() {
    }

    public static List<Enemy> createEnemies(int groundY) {
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(new Enemy(
                "Expeditionary Vanguard",
                450,
                groundY,
                new HistoryFact(
                        "The British Expedition",
                        "In 1868, a British force led by Robert Napier marched into the Ethiopian highlands."
                )
        ));

        enemies.add(new Enemy(
                "British Siege Trooper",
                670,
                groundY,
                new HistoryFact(
                        "Fortress of Mekdela",
                        "Mekdela, also known as Magdala, was Emperor Tewodros II's mountain stronghold."
                )
        ));

        enemies.add(new Enemy(
                "Siege Commander",
                850,
                groundY,
                new HistoryFact(
                        "The Battle of Aroge - April 1868",
                        "British forces defeated Tewodros II's army at Aroge before reaching the fortress."
                )
        ));

        return enemies;
    }
}