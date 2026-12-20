package levels;

import java.util.ArrayList;
import java.util.List;
import model.Enemy;
import model.HistoryFact;

public class LevelThreeMetema {
    public static final String STAGE_TITLE = "STAGE 03 // BATTLE OF METEMA (1889)";

    private LevelThreeMetema() {
    }

    // The enemies appear from left to right in the order the history happened,
    // so defeating them one by one tells the story of Metema from start to finish.
    public static List<Enemy> createEnemies(int groundY) {
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(new Enemy(
                "Mahdist Border Raider",
                420,
                groundY,
                new HistoryFact(
                        "The Mahdist Frontier - 1887",
                        "In January 1887, Negus Tekle Haymanot defeated a Mahdist force between Gedaref and Gallabat on Ethiopia's western border."
                )
        ));

        enemies.add(new Enemy(
                "Gondar Raider",
                560,
                groundY,
                new HistoryFact(
                        "Gondar Plundered - 1888",
                        "A Mahdist army under Abu Anga defeated Tekle Haymanot and plundered Gondar. Emperor Yohannes IV prepared to answer."
                )
        ));

        enemies.add(new Enemy(
                "Mahdist Rifleman",
                680,
                groundY,
                new HistoryFact(
                        "The Great Muster - January 1889",
                        "Yohannes IV gathered about 130,000 infantry and 20,000 cavalry at Dembiya and marched toward the border."
                )
        ));

        enemies.add(new Enemy(
                "Mahdist Vanguard",
                800,
                groundY,
                new HistoryFact(
                        "The Battle of Metema - 9 March 1889",
                        "Ethiopian forces, including Ras Alula and Ras Mengesha, broke into the Mahdist positions at Gallabat and Metemma."
                )
        ));

        enemies.add(new Enemy(
                "Mahdist Commander",
                890,
                groundY,
                new HistoryFact(
                        "The Emperor Falls - 10 March 1889",
                        "Yohannes IV was struck by a bullet and died of his wound. The army withdrew, but the Mahdists were badly weakened. Menelik II was crowned emperor in November 1889."
                )
        ));

        return enemies;
    }
}

