package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import ui.Theme;

public class Player {
    private int x;
    private int y;
    private final int width = 44;
    private final int height = 68;
    private int hp = 100;
    private final int maxHp = 100;
    private int attackTimer = 0;
    private int hurtTimer = 0;
    private int walkCycle = 0;
    private boolean facingRight = true;
    private boolean tank = false;

    public Player(int startX, int groundY) {
        this.x = startX;
        this.y = groundY - height;
    }

    public void reset(int startX, int groundY) {
        this.x = startX;
        this.y = groundY - height;
        this.hp = maxHp;
        this.attackTimer = 0;
        this.hurtTimer = 0;
        this.walkCycle = 0;
        this.facingRight = true;
    }

    public void setTank(boolean tank) {
        this.tank = tank;
    }

    public void move(boolean leftPressed, boolean rightPressed, int screenWidth) {
        int speed = 5;
        boolean moving = false;

        if (leftPressed) {
            x = Math.max(24, x - speed);
            facingRight = false;
            moving = true;
        }
        if (rightPressed) {
            x = Math.min(screenWidth - width - 24, x + speed);
            facingRight = true;
            moving = true;
        }

        if (moving) {
            walkCycle += 12;
        } else {
            walkCycle = 0;
        }

        if (attackTimer > 0) {
            attackTimer--;
        }
        if (hurtTimer > 0) {
            hurtTimer--;
        }
    }

    public Rectangle triggerAttack() {
        if (attackTimer > 0) {
            return null;
        }
        attackTimer = 14;
        int reach = tank ? 90 : 46; // the cannon reaches farther
        return facingRight
                ? new Rectangle(x + width, y + 12, reach, 44)
                : new Rectangle(x - reach, y + 12, reach, 44);
    }

    public boolean takeDamage(int amount, boolean fromRight) {
        if (hurtTimer > 0) {
            return false;
        }
        hp = Math.max(0, hp - amount);
        hurtTimer = 28;
        x += fromRight ? -16 : 16;
        return true;
    }

    private void drawTank(Graphics2D g2) {
        Color body = hurtTimer > 0 ? Color.WHITE : Theme.PLAYER;
        // Cannon, with a flash when firing
        g2.setColor(Theme.PLAYER_DARK);
        g2.fillRect(facingRight ? x + 34 : x - 30, y + 29, 40, 7);
        if (attackTimer > 0) {
            g2.setColor(Theme.IMPACT);
            g2.fillOval(facingRight ? x + 72 : x - 46, y + 23, 18, 18);
        }
        // Soldier riding in the hatch
        g2.setColor(body);
        g2.fillRoundRect(x + 13, y + 6, 18, 22, 8, 8);
        g2.setColor(new Color(217, 160, 120));
        g2.fillOval(x + 13, y - 10, 18, 18);
        g2.setColor(Theme.RED);
        g2.fillRect(x + 13, y - 6, 18, 4);
        g2.setColor(Color.BLACK);
        g2.fillOval(facingRight ? x + 25 : x + 16, y - 2, 3, 3);
        // Turret, hull, tracks and wheels
        g2.setColor(body);
        g2.fillRoundRect(x + 6, y + 22, 32, 22, 12, 12);
        g2.fillRoundRect(x - 8, y + 40, 60, 18, 8, 8);
        g2.setColor(Theme.INK);
        g2.fillRoundRect(x - 12, y + 52, 68, 16, 16, 16);
        g2.setColor(Theme.GOLD);
        for (int i = 0; i < 4; i++) {
            g2.fillOval(x - 6 + i * 16, y + 56, 8, 8);
        }
    }

    public void draw(Graphics2D g2) {
        if (tank) {
            drawTank(g2);
            return;
        }
        Color suitColor = hurtTimer > 0 ? Color.WHITE : Theme.PLAYER;
        Color limbColor = hurtTimer > 0 ? new Color(254, 202, 202) : Theme.PLAYER_DARK;
        Color skinColor = new Color(217, 160, 120);

        int headCenterX = x + width / 2;
        int headTopY = y + 2;
        int torsoTopY = y + 20;
        int hipY = y + 44;
        int footY = y + height;

        int legSwing = (int) (Math.sin(Math.toRadians(walkCycle)) * 10);

        Stroke oldStroke = g2.getStroke();
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Back leg & front leg
        g2.setColor(limbColor);
        g2.drawLine(headCenterX - 4, hipY, headCenterX - 6 - legSwing, footY);
        g2.setColor(suitColor);
        g2.drawLine(headCenterX + 4, hipY, headCenterX + 6 + legSwing, footY);

        // Torso
        g2.setColor(suitColor);
        g2.fillRoundRect(x + 11, torsoTopY, 22, 25, 8, 8);

        // Headband accent
        g2.setColor(Theme.GOLD);
        g2.fillRect(x + 12, torsoTopY + 18, 20, 4);

        // Head
        g2.setColor(skinColor);
        g2.fillOval(x + 13, headTopY, 18, 18);

        // Headband around head
        g2.setColor(Theme.RED);
        g2.fillRect(x + 13, headTopY + 4, 18, 4);

        // Eye
        g2.setColor(Color.BLACK);
        int eyeX = facingRight ? x + 25 : x + 16;
        g2.fillOval(eyeX, headTopY + 8, 3, 3);

        // Strike arm + blade
        int shoulderX = facingRight ? x + 31 : x + 13;
        int shoulderY = torsoTopY + 6;
        if (attackTimer > 0) {
            int reachX = facingRight ? shoulderX + 28 : shoulderX - 28;
            g2.setColor(Theme.GOLD);
            g2.drawLine(shoulderX, shoulderY, reachX, shoulderY - 2);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int tipX = facingRight ? reachX + 18 : reachX - 18;
            g2.drawLine(reachX, shoulderY - 2, tipX, shoulderY - 6);
        } else {
            int handX = facingRight ? shoulderX + 8 - legSwing / 2 : shoulderX - 8 - legSwing / 2;
            g2.setColor(skinColor);
            g2.drawLine(shoulderX, shoulderY, handX, shoulderY + 10);
        }

        g2.setStroke(oldStroke);
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 8, y + 4, width - 16, height - 4);
    }
}
