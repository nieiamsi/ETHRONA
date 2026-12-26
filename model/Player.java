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
    private static final int JUMP_DURATION = 52;
    private static final int MAX_JUMP_HEIGHT = 110;
    private int jumpTicks;
    private int shotCooldown;
    private int shotFlashTicks;

    public Player(int startX, int groundY) {
        this.x = startX;
        this.y = groundY - height;
    }

    public void reset(int startX, int groundY) {
        this.x = startX;
        this.y = groundY - height;
        this.hp = maxHp;
        this.jumpTicks = 0;
        this.shotCooldown = 0;
        this.shotFlashTicks = 0;
    }

    public void update() {
        if (jumpTicks > 0) {
            jumpTicks--;
        }
        if (shotCooldown > 0) {
            shotCooldown--;
        }
        if (shotFlashTicks > 0) {
            shotFlashTicks--;
        }
    }

    public boolean jump() {
        if (jumpTicks > 0) {
            return false;
        }
        jumpTicks = JUMP_DURATION;
        return true;
    }

    public boolean isExposed() {
        return getJumpHeight() >= 74;
    }

    public boolean shoot() {
        if (!isExposed() || shotCooldown > 0) {
            return false;
        }
        shotCooldown = 8;
        shotFlashTicks = 3;
        return true;
    }

    public void die() {
        hp = 0;
    }

    public int getShotX() {
        return x + width + 22;
    }

    public int getShotY() {
        return getDrawY() + 30;
    }

    private int getJumpHeight() {
        if (jumpTicks <= 0) {
            return 0;
        }
        double progress = (JUMP_DURATION - jumpTicks) / (double) JUMP_DURATION;
        return (int) (Math.sin(progress * Math.PI) * MAX_JUMP_HEIGHT);
    }

    private int getDrawY() {
        return y - getJumpHeight();
    }

    public void draw(Graphics2D g2) {
        int drawY = getDrawY();
        Color suitColor = Theme.PLAYER;
        Color limbColor = Theme.PLAYER_DARK;
        Color skinColor = new Color(217, 160, 120);

        int headCenterX = x + width / 2;
        int headTopY = drawY + 2;
        int torsoTopY = drawY + 20;
        int hipY = drawY + 44;
        int footY = drawY + height;

        Stroke oldStroke = g2.getStroke();
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2.setColor(limbColor);
        g2.drawLine(headCenterX - 4, hipY, headCenterX - 6, footY);
        g2.setColor(suitColor);
        g2.drawLine(headCenterX + 4, hipY, headCenterX + 6, footY);

        g2.setColor(suitColor);
        g2.fillRoundRect(x + 11, torsoTopY, 22, 25, 8, 8);

        g2.setColor(Theme.GOLD);
        g2.fillRect(x + 12, torsoTopY + 18, 20, 4);

        g2.setColor(skinColor);
        g2.fillOval(x + 13, headTopY, 18, 18);

        g2.setColor(Theme.RED);
        g2.fillRect(x + 13, headTopY + 4, 18, 4);

        g2.setColor(Color.BLACK);
        g2.fillOval(x + 25, headTopY + 8, 3, 3);

        int shoulderX = x + 31;
        int shoulderY = torsoTopY + 7;
        g2.setColor(skinColor);
        g2.drawLine(shoulderX, shoulderY, x + 43, shoulderY + 4);
        g2.setColor(Theme.PLAYER_DARK);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x + 32, drawY + 31, x + 64, drawY + 31);
        if (shotFlashTicks > 0) {
            g2.setColor(Theme.GOLD);
            g2.fillOval(x + 62, drawY + 25, 13, 13);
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

    public Rectangle getBounds() {
        int drawY = getDrawY();
        return new Rectangle(x + 8, drawY + 4, width - 16, height - 4);
    }
}
