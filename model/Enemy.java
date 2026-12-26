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
    private int patrolDirection = 1;
    private int patrolMinX;
    private int patrolMaxX;
    private int aimTimer;
    private int fireCooldown;
    private int muzzleFlashTimer;
    private int hitFlashTimer = 0;

    private final HistoryFact factOnDefeat;

    public Enemy(String name, int startX, int groundY, HistoryFact factOnDefeat) {
        this.name = name;
        this.x = startX;
        this.y = groundY - height;
        this.patrolMinX = startX;
        this.patrolMaxX = startX;
        this.factOnDefeat = factOnDefeat;
    }

    public void setPatrolArea(int minX, int maxX, int startX) {
        patrolMinX = minX;
        patrolMaxX = Math.max(minX, maxX);
        x = Math.max(patrolMinX, Math.min(patrolMaxX, startX));
        patrolDirection = 1;
        facingLeft = false;
    }

    public boolean update(boolean playerExposed) {
        if (!alive) {
            return false;
        }

        if (hitFlashTimer > 0) {
            hitFlashTimer--;
        }
        if (muzzleFlashTimer > 0) {
            muzzleFlashTimer--;
        }

        if (x <= patrolMinX) {
            patrolDirection = 1;
        } else if (x >= patrolMaxX) {
            patrolDirection = -1;
        }
        x += patrolDirection;
        facingLeft = patrolDirection < 0;
        walkCycle += 8;

        if (fireCooldown > 0) {
            fireCooldown--;
        }
        if (!playerExposed || !facingLeft) {
            aimTimer = 0;
        } else if (aimTimer > 0) {
            if (--aimTimer == 0) {
                fireCooldown = 75;
                muzzleFlashTimer = 4;
                return true;
            }
        } else if (fireCooldown == 0) {
            aimTimer = 12;
        }
        return false;
    }

    public int getGunX() {
        return facingLeft ? x + 5 : x + width - 5;
    }

    public int getGunY() {
        return y + 30;
    }

    public boolean isAiming() {
        return aimTimer > 0;
    }

    public boolean takeHit() {
        if (!alive) {
            return false;
        }
        hp--;
        hitFlashTimer = 10;
        aimTimer = 0;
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

        g2.setColor(limbColor);
        g2.drawLine(headCenterX - 4, hipY, headCenterX - 6 - legSwing, footY);
        g2.setColor(armorColor);
        g2.drawLine(headCenterX + 4, hipY, headCenterX + 6 + legSwing, footY);

        g2.setColor(armorColor);
        g2.fillRoundRect(x + 11, torsoTopY, 22, 25, 8, 8);

        g2.setColor(skinColor);
        g2.fillOval(x + 13, headTopY, 18, 18);

        g2.setColor(isAiming() ? Theme.GOLD : new Color(71, 85, 105));
        g2.fillRect(x + 12, headTopY + 2, 20, 5);

        g2.setColor(Color.BLACK);
        int eyeX = facingLeft ? x + 16 : x + 25;
        g2.fillOval(eyeX, headTopY + 9, 3, 3);

        int direction = facingLeft ? -1 : 1;
        int shoulderX = facingLeft ? x + 13 : x + 31;
        int shoulderY = torsoTopY + 7;
        if (isAiming()) {
            g2.setColor(Theme.GOLD);
            g2.drawLine(shoulderX, shoulderY, shoulderX + direction * 12, shoulderY - 12);
        } else {
            g2.setColor(skinColor);
            g2.drawLine(shoulderX, shoulderY, shoulderX + direction * 8, shoulderY + 10);
        }

        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(headCenterX, y + 30, headCenterX + direction * 30, y + 30);
        if (muzzleFlashTimer > 0) {
            g2.setColor(Theme.GOLD);
            g2.fillOval(getGunX() - 4, getGunY() - 5, 10, 10);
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

    public int getVisualWidth() {
        return width;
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
