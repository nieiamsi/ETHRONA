package model;

import java.awt.BasicStroke;
import java.awt.Color;
// import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import ui.Theme;

public class Enemy {
    private final String name;
    private int x;
    private final int y;
    private final int width = 44;
    private final int height = 68;
    private int hp = 3;
    private final int maxHp = 3;
    private boolean alive = true;
    private boolean facingLeft = true;
    private int walkCycle = 0;

    // Attack AI timers
    private int attackCooldown = 45;
    private int windupTimer = 0;
    private int activeStrikeTimer = 0;
    private int hitFlashTimer = 0;

    private boolean rifle = false;

    private final HistoryFact factOnDefeat;

    public Enemy(String name, int startX, int groundY, HistoryFact factOnDefeat) {
        this.name = name;
        this.x = startX;
        this.y = groundY - height;
        this.factOnDefeat = factOnDefeat;
    }

    public void giveRifle() {
        rifle = true;
    }

    public void update(int playerCenterX, int minX, int maxX) {
        if (!alive) {
            return;
        }

        if (hitFlashTimer > 0) {
            hitFlashTimer--;
        }

        int myCenterX = x + width / 2;
        int distance = Math.abs(playerCenterX - myCenterX);
        facingLeft = playerCenterX < myCenterX;

        if (activeStrikeTimer > 0) {
            activeStrikeTimer--;
            return;
        }

        if (windupTimer > 0) {
            windupTimer--;
            if (windupTimer == 0) {
                activeStrikeTimer = 10;
                attackCooldown = 75;
            }
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown--;
        }

        // Engage when within aggro range; strike when close
        if (distance < 340) {
            if (distance <= (rifle ? 200 : 62) && attackCooldown == 0) {
                windupTimer = 22; // Clear telegraph before striking
            } else if (distance > (rifle ? 190 : 54)) {
                int step = facingLeft ? -2 : 2;
                x = Math.max(minX, Math.min(maxX - width, x + step));
                walkCycle += 10;
            } else {
                walkCycle = 0;
            }
        } else {
            walkCycle = 0;
        }
    }

    public Rectangle getActiveAttackBox() {
        if (!alive || activeStrikeTimer <= 0) {
            return null;
        }
        int reach = rifle ? 200 : 42;
        return facingLeft
                ? new Rectangle(x - reach, y + 14, reach, 40)
                : new Rectangle(x + width, y + 14, reach, 40);
    }

    public boolean takeHit(boolean knockedRight) {
        if (!alive) {
            return false;
        }
        hp--;
        hitFlashTimer = 10;
        if (!rifle) { // a rifleman who is aiming still fires
            windupTimer = 0;
            activeStrikeTimer = 0;
        }
        x += knockedRight ? 18 : -18;
        if (hp <= 0) {
            alive = false;
            return true;
        }
        return false;
    }

    public void draw(Graphics2D g2) {
        if (!alive) {
            return;
        }

        Color armorColor = hitFlashTimer > 0 ? Color.WHITE : Theme.ENEMY;
        Color limbColor = hitFlashTimer > 0 ? Color.LIGHT_GRAY : Theme.ENEMY_DARK;
        Color skinColor = new Color(198, 140, 102);

        int headCenterX = x + width / 2;
        int headTopY = y + 2;
        int torsoTopY = y + 20;
        int hipY = y + 44;
        int footY = y + height;
        int legSwing = (int) (Math.sin(Math.toRadians(walkCycle)) * 9);

        Stroke oldStroke = g2.getStroke();
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Legs
        g2.setColor(limbColor);
        g2.drawLine(headCenterX - 4, hipY, headCenterX - 6 - legSwing, footY);
        g2.setColor(armorColor);
        g2.drawLine(headCenterX + 4, hipY, headCenterX + 6 + legSwing, footY);

        // Torso
        g2.setColor(armorColor);
        g2.fillRoundRect(x + 11, torsoTopY, 22, 25, 8, 8);

        // Head
        g2.setColor(skinColor);
        g2.fillOval(x + 13, headTopY, 18, 18);

        // Helmet / band
        g2.setColor(windupTimer > 0 ? Theme.GOLD : new Color(71, 85, 105));
        g2.fillRect(x + 12, headTopY + 2, 20, 5);

        // Eye
        g2.setColor(Color.BLACK);
        int eyeX = facingLeft ? x + 16 : x + 25;
        g2.fillOval(eyeX, headTopY + 9, 3, 3);

        // Weapon arm (winds up in gold, slashes in red/orange)
        int shoulderX = facingLeft ? x + 13 : x + 31;
        int shoulderY = torsoTopY + 7;
        if (activeStrikeTimer > 0) {
            int reachX = facingLeft ? shoulderX - 32 : shoulderX + 32;
            g2.setColor(Theme.IMPACT);
            g2.drawLine(shoulderX, shoulderY, reachX, shoulderY);
        } else if (windupTimer > 0) {
            int pullX = facingLeft ? shoulderX + 12 : shoulderX - 12;
            g2.setColor(Theme.GOLD);
            g2.drawLine(shoulderX, shoulderY, pullX, shoulderY - 12);
        } else {
            int handX = facingLeft ? shoulderX - 8 : shoulderX + 8;
            g2.setColor(skinColor);
            g2.drawLine(shoulderX, shoulderY, handX, shoulderY + 10);
        }

        if (rifle) {
            int dir = facingLeft ? -1 : 1;
            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(headCenterX, y + 30, headCenterX + dir * 30, y + 30);
            if (activeStrikeTimer > 0) { // bullet trail
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(Theme.GOLD);
                g2.drawLine(headCenterX + dir * 34, y + 30, headCenterX + dir * 200, y + 30);
            }
        }

        g2.setStroke(oldStroke);

        // Health bar above enemy
        int barW = 40;
        int barX = x + (width - barW) / 2;
        int barY = y - 12;
        g2.setColor(new Color(30, 41, 59));
        g2.fillRect(barX, barY, barW, 6);
        g2.setColor(Theme.RED);
        int fillW = (int) ((hp / (double) maxHp) * barW);
        g2.fillRect(barX, barY, fillW, 6);
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 8, y + 4, width - 16, height - 4);
    }

    public String getName() {
        return name;
    }

    public boolean isAlive() {
        return alive;
    }

    public HistoryFact getFactOnDefeat() {
        return factOnDefeat;
    }
}
