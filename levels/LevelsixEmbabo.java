
package levels;

import java.util.ArrayList;
import java.util.List;
import model.Enemy;
import model.HistoryFact;

public class LevelSixEmbabo {

    public static final String STAGE_TITLE =
            "STAGE 06 // BATTLE OF EMBABO (1882)";

    private LevelSixEmbabo() {
    }

    // Enemies appear from left to right.
    // Each enemy introduces an important historical fact.
    public static List<Enemy> createEnemies(int groundY) {

        List<Enemy> enemies = new ArrayList<>();

        enemies.add(new Enemy(
                "Gojjam Guard",
                420,
                groundY,
                new HistoryFact(
                        "The Rivalry Between Shewa and Gojjam",
                        "In the late 19th century, Menelik of Shewa and Tekle Haymanot of Gojjam competed for influence over southwestern Ethiopia."
                )
        ));

        enemies.add(new Enemy(
                "Gojjam Warrior",
                560,
                groundY,
                new HistoryFact(
                        "The Two Kingdoms",
                        "Menelik II ruled Shewa, while Tekle Haymanot ruled Gojjam. Their rivalry became a major conflict over southwestern territories."
                )
        ));

        enemies.add(new Enemy(
                "Gojjam Commander",
                680,
                groundY,
                new HistoryFact(
                        "The Battle of Embabo - 6 June 1882",
                        "The forces of Menelik of Shewa and Tekle Haymanot of Gojjam met at Embabo in a major historical battle."
                )
        ));

        enemies.add(new Enemy(
                "Royal Guard",
                800,
                groundY,
                new HistoryFact(
                        "The Shewan Victory",
                        "Menelik's forces defeated the army of Gojjam. Tekle Haymanot was captured during the battle."
                )
        ));

        enemies.add(new Enemy(
                "Final Commander",
                890,
                groundY,
                new HistoryFact(
                        "The Historical Consequences",
                        "The victory strengthened Menelik's influence in southwestern Ethiopia. Emperor Yohannes IV later helped settle the dispute between the two rulers."
                )
        ));

        return enemies;
    }
}
