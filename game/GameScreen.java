package game;

import levels.LevelOneAdwa;
import levels.LevelTwoMekdela;
import levels.LevelThreeMetema;
import levels.LevelFourGundetGura;
import levels.LevelFiveOgaden;
import levels.LevelsixEmbabo;
import model.Enemy;
import model.HistoryFact;
import model.Player;
import ui.Theme;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameScreen extends JPanel implements ActionListener, KeyListener {
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 960;
    private static final int HEIGHT = 540;
    private static final int LEVEL_COUNT = 6;
    private static final int GROUND_Y = 410;
    private static final int COVER_X = 82;
    private static final int COVER_TOP = 310;
    private static final int COVER_WIDTH = 260;
    private static final int PLAYER_START_X = COVER_X - 52;
    private static final int ENEMY_LANE_MIN_X = 410;
    private static final int ENEMY_LANE_MAX_X = 890;

    private static final Rectangle HINTS_PANEL = new Rectangle(570, 110, 340, 220);
    private static final Rectangle HINT_BUTTON = new Rectangle(796, 28, 64, 64);
    private static final Rectangle FULLSCREEN_BUTTON = new Rectangle(876, 28, 64, 64);

    // Six stage cards in order, left to right (1 -> 6)
    private static final Rectangle STAGE_ONE_BUTTON = new Rectangle(16, 252, 148, 172);
    private static final Rectangle STAGE_TWO_BUTTON = new Rectangle(172, 252, 148, 172);
    private static final Rectangle STAGE_THREE_BUTTON = new Rectangle(328, 252, 148, 172);
    private static final Rectangle STAGE_FOUR_BUTTON = new Rectangle(484, 252, 148, 172);
    private static final Rectangle STAGE_FIVE_BUTTON = new Rectangle(640, 252, 148, 172);
    private static final Rectangle STAGE_SIX_BUTTON = new Rectangle(796, 252, 148, 172);

    private static final Rectangle HOME_BUTTON = new Rectangle(170, 432, 250, 54);
    private static final Rectangle REPLAY_BUTTON = new Rectangle(540, 432, 250, 54);

    private enum State { INTRO, PLAYING, LEVEL_CLEAR, GAME_OVER }
    private State state = State.INTRO;

    private final Player player;
    private List<Enemy> enemies = new ArrayList<>();
    private final List<String> unlockedFacts = new ArrayList<>();
    private final List<CombatEffect> combatEffects = new ArrayList<>();
    private final List<Projectile> playerBullets = new ArrayList<>();
    private final List<Projectile> enemyBullets = new ArrayList<>();

    private boolean hintsVisible;
    private boolean hintHovered;
    private Runnable fullScreenToggle;
    private int currentLevel = 1;
    private int highestUnlockedLevel = 1;

    private HistoryFact activeBannerFact = null;
    private int bannerTicks = 0;
    private int elapsedTicks = 0;

    private final Timer timer = new Timer(16, this);

    public GameScreen() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Theme.SKY_TOP);
        setFocusable(true);
        addKeyListener(this);
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                updateMouseState(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hintHovered = false;
                updateCursor(false);
                repaint();
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);

        player = new Player(PLAYER_START_X, GROUND_Y);
        installGameplayKeyBindings();
        loadLevel(1);
        timer.start();
    }

    private void installGameplayKeyBindings() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_J, 0), "jump");
        getActionMap().put("jump", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (state == State.PLAYING) {
                    player.jump();
                }
            }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "shoot");
        getActionMap().put("shoot", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (state == State.PLAYING) {
                    handleShot();
                }
            }
        });
    }

    public void setFullScreenToggle(Runnable fullScreenToggle) {
        this.fullScreenToggle = fullScreenToggle;
    }

    private void loadLevel(int level) {
        currentLevel = level;
        player.reset(PLAYER_START_X, GROUND_Y);
        elapsedTicks = 0;

        unlockedFacts.clear();
        combatEffects.clear();
        playerBullets.clear();
        enemyBullets.clear();
        activeBannerFact = null;
        bannerTicks = 0;

        int enemyGroundY = COVER_TOP;
        if (level == 1) {
            enemies = LevelOneAdwa.createEnemies(enemyGroundY);
        } else if (level == 2) {
            enemies = LevelTwoMekdela.createEnemies(enemyGroundY);
        } else if (level == 3) {
            enemies = LevelThreeMetema.createEnemies(enemyGroundY);
        } else if (level == 4) {
            enemies = LevelFourGundetGura.createEnemies(enemyGroundY);
        } else if (level == 5) {
            enemies = LevelFiveOgaden.createEnemies(enemyGroundY);
        } else if (level == 6) {
            enemies = LevelsixEmbabo.createEnemies(enemyGroundY);
        }
        addReinforcements(level);
        configureEnemyPatrols();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == State.PLAYING) {
            elapsedTicks++;
            player.update();
            for (Enemy enemy : enemies) {
                if (enemy.update(player.isExposed())) {
                    Rectangle playerBounds = player.getBounds();
                    enemyBullets.add(Projectile.aimed(
                            enemy.getGunX(),
                            enemy.getGunY(),
                            playerBounds.x + playerBounds.width / 2,
                            playerBounds.y + playerBounds.height / 2,
                            20,
                            Theme.RED
                    ));
                }
            }

            updateProjectiles();
            if (state == State.PLAYING) {
                checkLevelComplete();
            }
        }

        combatEffects.removeIf(CombatEffect::advance);
        if (bannerTicks > 0) {
            bannerTicks--;
            if (bannerTicks == 0) {
                activeBannerFact = null;
            }
        }
        repaint();
    }

    private void addReinforcements(int level) {
        int targetCount = level + 2;
        HistoryFact reinforcementFact = new HistoryFact(
                "Battlefield Reinforcements",
                "Additional forces joined the battle as the fighting continued."
        );
        while (enemies.size() < targetCount) {
            enemies.add(new Enemy(
                    "Reinforcement",
                    ENEMY_LANE_MIN_X,
                    COVER_TOP,
                    reinforcementFact
            ));
        }
        if (enemies.size() > targetCount) {
            enemies = new ArrayList<>(enemies.subList(0, targetCount));
        }
    }

    private void configureEnemyPatrols() {
        int laneWidth = ENEMY_LANE_MAX_X - ENEMY_LANE_MIN_X;
        int slotWidth = laneWidth / enemies.size();
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            int minX = ENEMY_LANE_MIN_X + i * slotWidth;
            int maxX = Math.min(
                    ENEMY_LANE_MAX_X,
                    ENEMY_LANE_MIN_X + (i + 1) * slotWidth - enemy.getVisualWidth()
            );
            int startX = (minX + maxX) / 2;
            enemy.setPatrolArea(minX, maxX, startX);
        }
    }

    private void handleShot() {
        if (player.shoot()) {
            playerBullets.add(new Projectile(
                    player.getShotX(),
                    player.getShotY(),
                    20,
                    0,
                    Theme.GOLD
            ));
        }
    }

    private void updateProjectiles() {
        Iterator<Projectile> playerShots = playerBullets.iterator();
        while (playerShots.hasNext()) {
            Projectile bullet = playerShots.next();
            bullet.advance();
            if (bullet.x > WIDTH || bullet.y < 0 || bullet.y > HEIGHT) {
                playerShots.remove();
                continue;
            }
            for (Enemy enemy : enemies) {
                if (enemy.isAlive() && bullet.getBounds().intersects(enemy.getBounds())) {
                    boolean defeated = enemy.takeHit();
                    Rectangle enemyBounds = enemy.getBounds();
                    combatEffects.add(new CombatEffect(
                            enemyBounds.x + enemyBounds.width / 2,
                            enemyBounds.y + 12,
                            "HIT!",
                            Theme.IMPACT
                    ));
                    if (defeated) {
                        activeBannerFact = enemy.getFactOnDefeat();
                        bannerTicks = 260;
                        String factEntry = activeBannerFact.getTitle() + ": " + activeBannerFact.getDetail();
                        if (!unlockedFacts.contains(factEntry)) {
                            unlockedFacts.add(factEntry);
                        }
                    }
                    playerShots.remove();
                    break;
                }
            }
        }

        Iterator<Projectile> enemyShots = enemyBullets.iterator();
        while (enemyShots.hasNext()) {
            Projectile bullet = enemyShots.next();
            bullet.advance();
            if (player.isExposed() && bullet.getBounds().intersects(player.getBounds())) {
                player.die();
                state = State.GAME_OVER;
                enemyShots.remove();
                return;
            }
            if (bullet.x < 0 || bullet.y < 0 || bullet.y > HEIGHT) {
                enemyShots.remove();
            }
        }
    }

    private void checkLevelComplete() {
        boolean anyAlive = enemies.stream().anyMatch(Enemy::isAlive);
        if (!anyAlive && bannerTicks == 0) {
            highestUnlockedLevel = Math.min(LEVEL_COUNT, Math.max(highestUnlockedLevel, currentLevel + 1));
            state = State.LEVEL_CLEAR;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double scale = getCanvasScale();
        int offsetX = (int) ((getWidth() - WIDTH * scale) / 2);
        int offsetY = (int) ((getHeight() - HEIGHT * scale) / 2);
        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        if (state == State.INTRO) {
            drawIntro(g2);
        } else if (state == State.PLAYING) {
            drawArenaAndHud(g2);
        } else if (state == State.LEVEL_CLEAR) {
            drawLevelClear(g2);
        } else if (state == State.GAME_OVER) {
            drawGameOver(g2);
        }
        g2.dispose();
    }

    private void drawIntro(Graphics2D g2) {
        drawScenery(g2);
        g2.setColor(Theme.RED);
        g2.fillRect(0, 0, WIDTH, 10);
        g2.setColor(Theme.GOLD);
        g2.fillRect(0, 10, WIDTH, 5);
        g2.setColor(new Color(56, 137, 83));
        g2.fillRect(0, 15, WIDTH, 5);

        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 58));
        g2.drawString("ETHRONA", 64, 151);
        g2.setColor(Theme.RED);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString("COURAGE SHAPED HISTORY.", 68, 190);
        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.drawString("Complete each stage to unlock the next chapter.", 68, 220);

        drawStageCard(g2, STAGE_ONE_BUTTON, "STAGE 01", "BATTLE OF ADWA",
                "March 1, 1896", 1);
        drawStageCard(g2, STAGE_TWO_BUTTON, "STAGE 02", "BATTLE OF MEKDELA",
                "April 1868", 2);
        drawStageCard(g2, STAGE_THREE_BUTTON, "STAGE 03", "BATTLE OF METEMA",
                "March 1889", 3);
        drawStageCard(g2, STAGE_FOUR_BUTTON, "STAGE 04", "GUNDET & GURA",
                "1875-1876", 4);
        drawStageCard(g2, STAGE_FIVE_BUTTON, "STAGE 05", "THE OGADEN WAR",
                "1977-1978", 5);
        drawStageCard(g2, STAGE_SIX_BUTTON, "STAGE 06", "BATTLE OF EMBABO",
                "1882", 6);

        drawHintButton(g2);
        drawFullscreenButton(g2);
        if (hintsVisible) {
            drawHints(g2);
        }
    }

    /** Draws text, shrinking the font until it fits maxWidth (keeps the stage cards tidy). */
    private void drawFitted(Graphics2D g2, String text, int style, int size, int x, int y, int maxWidth) {
        g2.setFont(new Font("SansSerif", style, size));
        while (size > 8 && g2.getFontMetrics().stringWidth(text) > maxWidth) {
            size--;
            g2.setFont(new Font("SansSerif", style, size));
        }
        g2.drawString(text, x, y);
    }

    private void drawStageCard(Graphics2D g2, Rectangle bounds, String stage,
            String title, String detail, int level) {
        int pad = 14;
        boolean unlocked = level <= highestUnlockedLevel;
        Color textColor = unlocked ? Theme.INK : new Color(111, 117, 121);
        g2.setColor(unlocked ? new Color(255, 250, 235, 242) : new Color(229, 231, 232, 242));
        g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 24, 24);
        g2.setColor(unlocked ? Theme.GOLD : new Color(145, 151, 155));
        g2.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 24, 24);

        g2.setColor(unlocked ? Theme.RED : new Color(111, 117, 121));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString(stage, bounds.x + pad, 294);
        g2.setColor(textColor);
        drawFitted(g2, title, Font.BOLD, 16, bounds.x + pad, 334, bounds.width - pad * 2);
        drawFitted(g2, detail, Font.PLAIN, 15, bounds.x + pad, 366, bounds.width - pad * 2);
        String action = unlocked ? "ENTER  >" : "LOCKED";
        g2.setColor(unlocked ? Theme.RED : new Color(125, 131, 135));
        g2.fillRoundRect(bounds.x + pad, 382, bounds.width - pad * 2, 28, 14, 14);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        int actionW = g2.getFontMetrics().stringWidth(action);
        g2.drawString(action, bounds.x + pad + (bounds.width - pad * 2 - actionW) / 2, 401);
        if (!unlocked) {
            drawLockIcon(g2, bounds.x + bounds.width - 38, bounds.y + 23);
        }
    }

    private void drawLockIcon(Graphics2D g2, int x, int y) {
        Stroke oldStroke = g2.getStroke();
        g2.setColor(new Color(111, 117, 121));
        g2.setStroke(new BasicStroke(2f));
        g2.drawArc(x + 5, y, 14, 16, 0, 180);
        g2.fillRoundRect(x, y + 8, 24, 19, 4, 4);
        g2.setColor(new Color(229, 231, 232));
        g2.fillOval(x + 10, y + 14, 4, 4);
        g2.drawLine(x + 12, y + 18, x + 12, y + 23);
        g2.setStroke(oldStroke);
    }

    private void drawHintButton(Graphics2D g2) {
        boolean highlighted = hintsVisible || hintHovered;
        g2.setColor(highlighted ? Theme.GOLD : new Color(255, 250, 235, 225));
        g2.fillOval(HINT_BUTTON.x, HINT_BUTTON.y, HINT_BUTTON.width, HINT_BUTTON.height);
        g2.setColor(Theme.INK);
        g2.drawOval(HINT_BUTTON.x, HINT_BUTTON.y, HINT_BUTTON.width, HINT_BUTTON.height);

        int centerX = HINT_BUTTON.x + HINT_BUTTON.width / 2;
        g2.setColor(new Color(255, 211, 72));
        g2.fillOval(centerX - 9, HINT_BUTTON.y + 12, 18, 19);
        g2.setColor(Theme.INK);
        g2.drawLine(centerX - 5, HINT_BUTTON.y + 32, centerX + 5, HINT_BUTTON.y + 32);
        g2.drawLine(centerX - 4, HINT_BUTTON.y + 36, centerX + 4, HINT_BUTTON.y + 36);
        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        g2.drawString("HINTS", centerX - 14, HINT_BUTTON.y + 52);
    }

    private void drawFullscreenButton(Graphics2D g2) {
        g2.setColor(new Color(255, 250, 235, 225));
        g2.fillOval(FULLSCREEN_BUTTON.x, FULLSCREEN_BUTTON.y, FULLSCREEN_BUTTON.width, FULLSCREEN_BUTTON.height);
        g2.setColor(Theme.INK);
        g2.drawOval(FULLSCREEN_BUTTON.x, FULLSCREEN_BUTTON.y, FULLSCREEN_BUTTON.width, FULLSCREEN_BUTTON.height);
        int left = FULLSCREEN_BUTTON.x + 21;
        int top = FULLSCREEN_BUTTON.y + 17;
        g2.drawRect(left, top, 22, 18);
        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        g2.drawString("F11", FULLSCREEN_BUTTON.x + 23, FULLSCREEN_BUTTON.y + 51);
    }

    private void drawHints(Graphics2D g2) {
        int x = HINTS_PANEL.x, y = HINTS_PANEL.y, width = HINTS_PANEL.width, height = HINTS_PANEL.height;
        g2.setColor(new Color(255, 250, 235, 248));
        g2.fillRoundRect(x, y, width, height, 18, 18);
        g2.setColor(Theme.GOLD);
        g2.drawRoundRect(x, y, width, height, 18, 18);
        g2.setColor(Theme.RED);
        g2.setFont(new Font("SansSerif", Font.BOLD, 17));
        g2.drawString("FIELD GUIDE", x + 22, y + 34);
        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("Stay behind the stone to remain hidden.", x + 22, y + 72);
        g2.drawString("J: jump above cover", x + 22, y + 101);
        g2.drawString("S: shoot while you are exposed", x + 22, y + 130);
        g2.drawString("Gold aim means an enemy has spotted you.", x + 22, y + 159);
        g2.setFont(new Font("SansSerif", Font.ITALIC, 12));
        g2.drawString("Click the bulb again to close.", x + 22, y + 196);
    }

    private String getStageTitle() {
        switch (currentLevel) {
            case 1: return LevelOneAdwa.STAGE_TITLE;
            case 2: return LevelTwoMekdela.STAGE_TITLE;
            case 3: return LevelThreeMetema.STAGE_TITLE;
            case 4: return LevelFourGundetGura.STAGE_TITLE;
            case 5: return LevelFiveOgaden.STAGE_TITLE;
            default: return LevelsixEmbabo.STAGE_TITLE;
        }
    }

    private String getClearTitle() {
        switch (currentLevel) {
            case 1: return "STAGE 01 CLEAR - ADWA CHRONICLE COMPLETE";
            case 2: return "STAGE 02 CLEAR - MEKDELA CHRONICLE COMPLETE";
            case 3: return "STAGE 03 CLEAR - METEMA CHRONICLE COMPLETE";
            case 4: return "STAGE 04 CLEAR - GUNDET & GURA CHRONICLE COMPLETE";
            case 5: return "STAGE 05 CLEAR - OGADEN CHRONICLE COMPLETE";
            default: return "STAGE 06 CLEAR - EMBABO CHRONICLE COMPLETE";
        }
    }

    private void drawArenaAndHud(Graphics2D g2) {
        drawScenery(g2);
        drawBattlefieldStones(g2);

        // Top HUD bar
        g2.setColor(new Color(255, 250, 235, 232));
        g2.fillRoundRect(12, 10, WIDTH - 24, 50, 16, 16);
        g2.setColor(Theme.RED);
        g2.drawRoundRect(12, 10, WIDTH - 24, 50, 16, 16);

        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.drawString("ETHRONA  |  " + getStageTitle(), 24, 30);

        // Player HP bar
        int barX = 20;
        int barY = 34;
        int barW = 160;
        g2.setColor(new Color(197, 204, 195));
        g2.fillRect(barX, barY, barW, 12);
        g2.setColor(new Color(67, 153, 89));
        int hpFill = (int) ((player.getHp() / (double) player.getMaxHp()) * barW);
        g2.fillRect(barX, barY, hpFill, 12);
        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("HP " + player.getHp() + "/" + player.getMaxHp(), barX + 6, barY + 10);

        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        int seconds = elapsedTicks / 60;
        long remaining = enemies.stream().filter(Enemy::isAlive).count();
        g2.drawString("FOES LEFT: " + remaining + "   |   TIME: " + seconds + "s", 205, 44);
        g2.drawString("J: JUMP   S: SHOOT", 645, 44);

        player.draw(g2);
        for (Enemy enemy : enemies) {
            enemy.draw(g2);
        }
        for (Projectile bullet : playerBullets) {
            bullet.draw(g2);
        }
        for (Projectile bullet : enemyBullets) {
            bullet.draw(g2);
        }
        drawCover(g2);

        if (activeBannerFact != null) {
            int boxX = 70, boxY = 74, boxW = WIDTH - 140, boxH = 120;
            g2.setColor(new Color(37, 51, 65, 238));
            g2.fillRoundRect(boxX, boxY, boxW, boxH, 12, 12);
            g2.setColor(Theme.GOLD);
            g2.drawRoundRect(boxX, boxY, boxW, boxH, 12, 12);

            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            int detailY = drawWrappedText(
                    g2,
                    "HISTORY UNLOCKED - " + activeBannerFact.getTitle(),
                    boxX + 18,
                    boxY + 27,
                    19,
                    boxW - 36
            ) + 3;

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
            drawWrappedText(g2, activeBannerFact.getDetail(), boxX + 18, detailY, 18, boxW - 36);
        }

        for (CombatEffect effect : combatEffects) {
            effect.draw(g2);
        }
        drawFullscreenButton(g2);
    }

    private void drawLevelClear(Graphics2D g2) {
        drawResultBackdrop(g2);
        g2.setColor(Theme.RED);
        g2.setFont(new Font("SansSerif", Font.BOLD, 30));
        drawWrappedText(g2, getClearTitle(), 60, 82, 36, 820);

        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        String progressionMessage = currentLevel < LEVEL_COUNT
                ? "Stage " + (currentLevel + 1) + " unlocked. Return home to continue."
                : "All stages completed.";
        g2.drawString(progressionMessage, 60, 116);
        int y = 135;
        for (String entry : unlockedFacts) {
            y = drawWrappedText(g2, "- " + entry, 60, y, 22, 820) + 10;
        }

        drawResultButtons(g2);
    }

    private void drawGameOver(Graphics2D g2) {
        drawResultBackdrop(g2);
        g2.setColor(Theme.RED);
        g2.setFont(new Font("SansSerif", Font.BOLD, 38));
        drawWrappedText(g2, "FALLEN IN BATTLE", 60, 140, 42, 820);

        g2.setColor(Theme.INK);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        drawWrappedText(g2, "You were spotted and shot. Stay behind cover until it is safe to fire.", 60, 195, 25, 820);

        drawResultButtons(g2);
    }

    private void drawBattlefieldStones(Graphics2D g2) {
        g2.setColor(new Color(103, 91, 76));
        g2.fillRoundRect(ENEMY_LANE_MIN_X - 28, COVER_TOP, WIDTH - ENEMY_LANE_MIN_X + 28, 28, 12, 12);
        g2.setColor(new Color(143, 126, 101));
        g2.fillRect(ENEMY_LANE_MIN_X - 20, COVER_TOP, WIDTH - ENEMY_LANE_MIN_X + 12, 8);
    }

    private void drawCover(Graphics2D g2) {
        g2.setColor(new Color(88, 78, 66));
        g2.fillRoundRect(COVER_X, COVER_TOP, COVER_WIDTH, GROUND_Y - COVER_TOP + 20, 28, 28);
        g2.setColor(new Color(139, 123, 101));
        g2.fillRoundRect(COVER_X - 8, COVER_TOP - 8, COVER_WIDTH + 16, 28, 18, 18);
        g2.setColor(new Color(175, 154, 123));
        g2.fillRoundRect(COVER_X + 10, COVER_TOP - 5, COVER_WIDTH - 35, 7, 7, 7);
    }

    private void drawScenery(Graphics2D g2) {
        g2.setPaint(new GradientPaint(0, 0, Theme.SKY_TOP, 0, GROUND_Y, Theme.SKY_BOTTOM));
        g2.fillRect(0, 0, WIDTH, GROUND_Y);

        g2.setColor(new Color(255, 224, 139));
        g2.fillOval(735, 82, 76, 76);

        g2.setColor(Theme.MOUNTAIN_FAR);
        int[] farX = {0, 150, 300, 490, 690, 850, WIDTH, WIDTH, 0};
        int[] farY = {GROUND_Y, 220, 300, 185, 280, 205, 250, GROUND_Y, GROUND_Y};
        g2.fillPolygon(farX, farY, farX.length);

        g2.setColor(Theme.MOUNTAIN_NEAR);
        int[] nearX = {0, 125, 305, 455, 660, 825, WIDTH, WIDTH, 0};
        int[] nearY = {GROUND_Y, 305, 245, 330, 265, 325, 280, GROUND_Y, GROUND_Y};
        g2.fillPolygon(nearX, nearY, nearX.length);

        g2.setColor(Theme.GROUND);
        g2.fillRect(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);
        g2.setColor(new Color(183, 148, 83));
        g2.fillRect(0, GROUND_Y, WIDTH, 5);
    }

    private void drawResultBackdrop(Graphics2D g2) {
        drawScenery(g2);
        g2.setColor(new Color(255, 250, 235, 235));
        g2.fillRoundRect(32, 28, WIDTH - 64, HEIGHT - 56, 24, 24);
        drawFullscreenButton(g2);
    }

    private void drawResultButtons(Graphics2D g2) {
        drawMenuButton(g2, HOME_BUTTON, "BACK TO HOME", Theme.INK);
        drawMenuButton(g2, REPLAY_BUTTON, "PLAY AGAIN", Theme.RED);
    }

    private void drawMenuButton(Graphics2D g2, Rectangle bounds, String label, Color color) {
        g2.setColor(color);
        g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 18, 18);
        g2.setColor(Theme.GOLD);
        g2.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 18, 18);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        FontMetrics metrics = g2.getFontMetrics();
        int labelX = bounds.x + (bounds.width - metrics.stringWidth(label)) / 2;
        g2.drawString(label, labelX, bounds.y + 34);
    }

    private int drawWrappedText(Graphics2D g2, String text, int x, int baseline, int lineHeight, int maxWidth) {
        FontMetrics metrics = g2.getFontMetrics();
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && metrics.stringWidth(candidate) > maxWidth) {
                g2.drawString(line.toString(), x, baseline);
                baseline += lineHeight;
                line.setLength(0);
                line.append(word);
            } else {
                if (line.length() > 0) {
                    line.append(' ');
                }
                line.append(word);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, baseline);
            baseline += lineHeight;
        }
        return baseline;
    }

    private double getCanvasScale() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return 1.0;
        }
        return Math.min(getWidth() / (double) WIDTH, getHeight() / (double) HEIGHT);
    }

    private Point toCanvasPoint(MouseEvent event) {
        double scale = getCanvasScale();
        int offsetX = (int) ((getWidth() - WIDTH * scale) / 2);
        int offsetY = (int) ((getHeight() - HEIGHT * scale) / 2);
        return new Point(
                (int) ((event.getX() - offsetX) / scale),
                (int) ((event.getY() - offsetY) / scale)
        );
    }

    private void updateMouseState(MouseEvent event) {
        Point point = toCanvasPoint(event);
        hintHovered = state == State.INTRO
                && HINT_BUTTON.contains(point);
        updateCursor(isInteractivePoint(point));
        repaint();
    }

    private boolean isInteractivePoint(Point point) {
        if (FULLSCREEN_BUTTON.contains(point)) {
            return true;
        }
        if (state == State.INTRO) {
            return HINT_BUTTON.contains(point)
                    || isUnlockedStageButton(point);
        }
        return (state == State.LEVEL_CLEAR || state == State.GAME_OVER)
                && (HOME_BUTTON.contains(point) || REPLAY_BUTTON.contains(point));
    }

    private boolean isUnlockedStageButton(Point point) {
        return STAGE_ONE_BUTTON.contains(point)
                || (highestUnlockedLevel >= 2 && STAGE_TWO_BUTTON.contains(point))
                || (highestUnlockedLevel >= 3 && STAGE_THREE_BUTTON.contains(point))
                || (highestUnlockedLevel >= 4 && STAGE_FOUR_BUTTON.contains(point))
                || (highestUnlockedLevel >= 5 && STAGE_FIVE_BUTTON.contains(point))
                || (highestUnlockedLevel >= 6 && STAGE_SIX_BUTTON.contains(point));
    }

    private void updateCursor(boolean interactive) {
        setCursor(Cursor.getPredefinedCursor(interactive ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void handleMouseClick(MouseEvent event) {
        requestFocusInWindow();
        Point point = toCanvasPoint(event);
        if (FULLSCREEN_BUTTON.contains(point)) {
            toggleFullScreen();
        } else if (state == State.INTRO && HINT_BUTTON.contains(point)) {
            hintsVisible = !hintsVisible;
            repaint();
        } else if (state == State.INTRO && STAGE_ONE_BUTTON.contains(point)) {
            startLevel(1);
        } else if (state == State.INTRO && STAGE_TWO_BUTTON.contains(point)) {
            startLevel(2);
        } else if (state == State.INTRO && STAGE_THREE_BUTTON.contains(point)) {
            startLevel(3);
        } else if (state == State.INTRO && STAGE_FOUR_BUTTON.contains(point)) {
            startLevel(4);
        } else if (state == State.INTRO && STAGE_FIVE_BUTTON.contains(point)) {
            startLevel(5);
        } else if (state == State.INTRO && STAGE_SIX_BUTTON.contains(point)) {
            startLevel(6);
        } else if ((state == State.LEVEL_CLEAR || state == State.GAME_OVER) && HOME_BUTTON.contains(point)) {
            returnHome();
        } else if ((state == State.LEVEL_CLEAR || state == State.GAME_OVER) && REPLAY_BUTTON.contains(point)) {
            startLevel(currentLevel);
        }
    }

    private void toggleFullScreen() {
        if (fullScreenToggle != null) {
            fullScreenToggle.run();
        }
    }

    private void startLevel(int level) {
        if (level < 1 || level > highestUnlockedLevel) {
            return;
        }
        loadLevel(level);
        hintsVisible = false;
        hintHovered = false;
        state = State.PLAYING;
        repaint();
    }

    private void returnHome() {
        loadLevel(1);
        hintsVisible = false;
        hintHovered = false;
        state = State.INTRO;
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_F11) {
            toggleFullScreen();
            return;
        }
        if (state == State.INTRO && code == KeyEvent.VK_H) {
            hintsVisible = !hintsVisible;
            repaint();
            return;
        }
        if (state == State.INTRO && (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_1)) {
            startLevel(1);
        } else if (state == State.INTRO && code == KeyEvent.VK_2) {
            startLevel(2);
        } else if (state == State.INTRO && code == KeyEvent.VK_3) {
            startLevel(3);
        } else if (state == State.INTRO && code == KeyEvent.VK_4) {
            startLevel(4);
        } else if (state == State.INTRO && code == KeyEvent.VK_5) {
            startLevel(5);
        } else if (state == State.INTRO && code == KeyEvent.VK_6) {
            startLevel(6);
        } else if (state == State.PLAYING) {
            if (code == KeyEvent.VK_J) player.jump();
            if (code == KeyEvent.VK_S) handleShot();
        } else if ((state == State.LEVEL_CLEAR || state == State.GAME_OVER) && code == KeyEvent.VK_R) {
            startLevel(currentLevel);
        } else if ((state == State.LEVEL_CLEAR || state == State.GAME_OVER) && code == KeyEvent.VK_ESCAPE) {
            returnHome();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    private static final class CombatEffect {
        private final int x;
        private final int y;
        private final String label;
        private final Color color;
        private int ticks = 18;

        private CombatEffect(int x, int y, String label, Color color) {
            this.x = x;
            this.y = y;
            this.label = label;
            this.color = color;
        }

        private boolean advance() {
            ticks--;
            return ticks <= 0;
        }

        private void draw(Graphics2D g2) {
            Composite oldComposite = g2.getComposite();
            float opacity = ticks / 18f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
            g2.setColor(color);
            int spread = (18 - ticks) / 2;
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * i / 4;
                int startX = x + (int) (Math.cos(angle) * (4 + spread));
                int startY = y + (int) (Math.sin(angle) * (4 + spread));
                int endX = x + (int) (Math.cos(angle) * (12 + spread));
                int endY = y + (int) (Math.sin(angle) * (12 + spread));
                g2.drawLine(startX, startY, endX, endY);
            }
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString(label, x - 18, y - 16 - spread);
            g2.setComposite(oldComposite);
        }
    }

    private static final class Projectile {
        private double x;
        private double y;
        private final double velocityX;
        private final double velocityY;
        private final Color color;

        private Projectile(double x, double y, double velocityX, double velocityY, Color color) {
            this.x = x;
            this.y = y;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.color = color;
        }

        private static Projectile aimed(int x, int y, int targetX, int targetY, double speed, Color color) {
            double deltaX = targetX - x;
            double deltaY = targetY - y;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            if (distance == 0) {
                return new Projectile(x, y, -speed, 0, color);
            }
            return new Projectile(
                    x,
                    y,
                    deltaX / distance * speed,
                    deltaY / distance * speed,
                    color
            );
        }

        private void advance() {
            x += velocityX;
            y += velocityY;
        }

        private Rectangle getBounds() {
            return new Rectangle((int) x - 4, (int) y - 4, 8, 8);
        }

        private void draw(Graphics2D g2) {
            g2.setColor(color);
            Stroke oldStroke = g2.getStroke();
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(
                    (int) x,
                    (int) y,
                    (int) (x - velocityX * 0.65),
                    (int) (y - velocityY * 0.65)
            );
            g2.fillOval((int) x - 3, (int) y - 3, 6, 6);
            g2.setStroke(oldStroke);
        }
    }
}