package cn.com.zhangaiyu.tank.ui;

import cn.com.zhangaiyu.tank.game.GameEngine;
import cn.com.zhangaiyu.tank.util.Constants;

import java.awt.*;

/**
 * 抬头显示 (HUD) - 显示游戏信息
 */
public class HUD {
    private final GameEngine gameEngine;
    private final int width;
    private final int height;

    public HUD(GameEngine gameEngine, int width, int height) {
        this.gameEngine = gameEngine;
        this.width = width;
        this.height = height;
    }

    /**
     * 渲染HUD
     */
    public void render(Graphics g) {
        renderTopBar(g);
        renderSideBar(g);
    }

    private void renderTopBar(Graphics g) {
        // 顶部信息栏背景
        g.setColor(new Color(40, 40, 40));
        g.fillRect(0, 0, width, 30);

        // 关卡信息
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Level: " + gameEngine.getCurrentLevel() + "/" + Constants.MAX_LEVELS, 10, 20);

        // 分数
        String scoreText = "Score: " + gameEngine.getScore();
        FontMetrics fm = g.getFontMetrics();
        int scoreX = (width - fm.stringWidth(scoreText)) / 2;
        g.drawString(scoreText, scoreX, 20);

        // 剩余敌人
        String enemyText = "Enemies: " + (gameEngine.getEnemiesRemaining() + gameEngine.getEnemies().size());
        g.drawString(enemyText, width - fm.stringWidth(enemyText) - 10, 20);
    }

    private void renderSideBar(Graphics g) {
        int sideBarX = width - 120;
        int sideBarWidth = 120;

        // 侧边栏背景
        g.setColor(new Color(40, 40, 40));
        g.fillRect(sideBarX, 30, sideBarWidth, height - 30);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));

        int y = 60;
        int lineHeight = 30;

        // 玩家1信息
        g.drawString("Player 1", sideBarX + 10, y);
        y += 20;

        // 玩家1生命图标
        for (int i = 0; i < gameEngine.getPlayer1Lives(); i++) {
            drawMiniTank(g, sideBarX + 10 + i * 25, y, Constants.PLAYER1_COLOR);
        }
        y += lineHeight;

        // 玩家1血量
        if (gameEngine.getPlayer1() != null && gameEngine.getPlayer1().isAlive()) {
            int health = gameEngine.getPlayer1().getHealth();
            int maxHealth = gameEngine.getPlayer1().getMaxHealth();
            drawHealthBar(g, sideBarX + 10, y, 100, 12, health, maxHealth);
        }
        y += lineHeight;

        // 玩家2信息 (双人模式)
        if (gameEngine.isTwoPlayer()) {
            y += 10;
            g.setColor(Color.WHITE);
            g.drawString("Player 2", sideBarX + 10, y);
            y += 20;

            // 玩家2生命图标
            for (int i = 0; i < gameEngine.getPlayer2Lives(); i++) {
                drawMiniTank(g, sideBarX + 10 + i * 25, y, Constants.PLAYER2_COLOR);
            }
            y += lineHeight;

            // 玩家2血量
            if (gameEngine.getPlayer2() != null && gameEngine.getPlayer2().isAlive()) {
                int health = gameEngine.getPlayer2().getHealth();
                int maxHealth = gameEngine.getPlayer2().getMaxHealth();
                drawHealthBar(g, sideBarX + 10, y, 100, 12, health, maxHealth);
            }
        }
    }

    private void drawMiniTank(Graphics g, int x, int y, Color color) {
        g.setColor(color);
        g.fillRect(x + 2, y + 2, 16, 16);
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y + 1, 4, 18);
        g.fillRect(x + 16, y + 1, 4, 18);
    }

    private void drawHealthBar(Graphics g, int x, int y, int width, int height, int current, int max) {
        // 背景
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y, width, height);

        // 血量
        double ratio = (double) current / max;
        g.setColor(ratio > 0.5 ? Color.GREEN : ratio > 0.25 ? Color.YELLOW : Color.RED);
        g.fillRect(x, y, (int) (width * ratio), height);

        // 边框
        g.setColor(Color.WHITE);
        g.drawRect(x, y, width, height);

        // 血量文字
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 10));
        g.drawString(current + "/" + max, x + width / 2 - 10, y + height - 1);
    }
}
