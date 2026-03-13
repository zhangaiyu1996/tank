package cn.com.zhangaiyu.tank.game;

import cn.com.zhangaiyu.tank.entity.EnemyTank;
import cn.com.zhangaiyu.tank.entity.PowerUp;
import cn.com.zhangaiyu.tank.util.Constants;

import javax.swing.*;
import java.awt.*;

/**
 * 游戏渲染面板
 */
public class GamePanel extends JPanel {
    private GameEngine gameEngine;

    public GamePanel() {
        setPreferredSize(new Dimension(Constants.GAME_WIDTH, Constants.GAME_HEIGHT));
        setFocusable(false); // 焦点由 GameFrame 管理
    }

    public void setGameEngine(GameEngine engine) {
        this.gameEngine = engine;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 渲染背景
        renderBackground(g);

        if (gameEngine != null) {
            // 渲染游戏地图
            gameEngine.getMap().render(g);

            // 渲染敌人
            for (EnemyTank enemy : gameEngine.getEnemies()) {
                enemy.render(g);
            }

            // 渲染Boss
            if (gameEngine.getBoss() != null) {
                gameEngine.getBoss().render(g);
            }

            // 渲染玩家
            if (gameEngine.getPlayer1() != null) {
                gameEngine.getPlayer1().render(g);
            }
            if (gameEngine.getPlayer2() != null) {
                gameEngine.getPlayer2().render(g);
            }

            // 渲染道具
            for (PowerUp powerUp : gameEngine.getPowerUps()) {
                powerUp.render(g);
            }

            // 渲染草地 (在坦克之上)
            gameEngine.getMap().renderGrass(g);

            // 渲染暂停界面
            if (gameEngine.isPaused()) {
                renderPauseOverlay(g);
            }

            // 渲染游戏结束界面
            if (gameEngine.isGameOver()) {
                renderGameOverOverlay(g);
            }

            // 渲染胜利界面
            if (gameEngine.isVictory()) {
                renderVictoryOverlay(g);
            }
        }
    }

    private void renderBackground(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    private void renderPauseOverlay(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        String text = "PAUSED";
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g.drawString(text, x, y);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        String hint = "Press P to continue";
        fm = g.getFontMetrics();
        x = (getWidth() - fm.stringWidth(hint)) / 2;
        g.drawString(hint, x, y + 40);
    }

    private void renderGameOverOverlay(Graphics g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 64));
        String text = "GAME OVER";
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2 - 40;
        g.drawString(text, x, y);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 28));
        String scoreText = "Score: " + (gameEngine != null ? gameEngine.getScore() : 0);
        fm = g.getFontMetrics();
        x = (getWidth() - fm.stringWidth(scoreText)) / 2;
        g.drawString(scoreText, x, y + 60);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        String hint = "Press ENTER to restart";
        fm = g.getFontMetrics();
        x = (getWidth() - fm.stringWidth(hint)) / 2;
        g.drawString(hint, x, y + 100);
    }

    private void renderVictoryOverlay(Graphics g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(new Color(255, 215, 0));
        g.setFont(new Font("Arial", Font.BOLD, 64));
        String text = "VICTORY!";
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2 - 40;
        g.drawString(text, x, y);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 28));
        String scoreText = "Score: " + (gameEngine != null ? gameEngine.getScore() : 0);
        fm = g.getFontMetrics();
        x = (getWidth() - fm.stringWidth(scoreText)) / 2;
        g.drawString(scoreText, x, y + 60);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        String hint;
        if (gameEngine != null && gameEngine.getCurrentLevel() < Constants.MAX_LEVELS) {
            hint = "Press ENTER for next level";
        } else {
            hint = "Congratulations! Press ENTER to restart";
        }
        fm = g.getFontMetrics();
        x = (getWidth() - fm.stringWidth(hint)) / 2;
        g.drawString(hint, x, y + 100);
    }
}
