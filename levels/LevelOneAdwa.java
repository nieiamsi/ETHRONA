package levels;

import java.util.ArrayList;
import java.util.List;
import model.Enemy;
import model.HistoryFact;

public class LevelOneAdwa {
    public static final String STAGE_TITLE = "STAGE 01 // BATTLE OF ADWA (1896)";

    public LevelOneAdwa() {
    }

    public static List<Enemy> createEnemies(int groundY) {
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(new Enemy(
                "Vanguard Raider",
                450,
                groundY,
                new HistoryFact(
                        "United Forces (1896)",
                        "Leaders and fighters across Ethiopia rallied under Emperor Menelik II and Empress Taytu Betul."
                )
        ));

        enemies.add(new Enemy(
                "Highland Flanker",
                670,
                groundY,
                new HistoryFact(
                        "Mountain & Flanking Tactics",
                        "Ethiopian forces used rugged highlands and coordinated flanking around Adwa to block advancing columns."
                )
        ));

        enemies.add(new Enemy(
                "Italian Vanguard",
                850,
                groundY,
                new HistoryFact(
                        "Victory at Adwa - March 1, 1896",
                        "Ethiopia defeated the invading Italian force, defending sovereignty and inspiring resistance across Africa."
                )
        ));

        return enemies;
    }
}
