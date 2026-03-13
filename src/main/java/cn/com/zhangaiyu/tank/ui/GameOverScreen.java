package cn.com.zhangaiyu.tank.ui;

import cn.com.zhangaiyu.tank.util.Constants;

import java.awt.*;

/**
 * 游戏结束界面
 */
public class GameOverScreen {
    private int score;
    private int level;

    public void setScore(int score) {
        this.score = score;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void render(Graphics g, int panelWidth, int panelHeight) {
        // 背景
        g.setColor(new Color(0, 0, 0, 220));
        g.fillRect(0, 0, panelWidth, panelHeight);

        int centerX = panelWidth / 2;
        int centerY = panelHeight / 2;

        // GAME OVER 标题
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(Color.RED);
        g2d.setFont(new Font("Arial", Font.BOLD, 72));
        String title = "GAME OVER";
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(title, centerX - fm.stringWidth(title) / 2, centerY - 60);

        // 统计信息框
        int boxWidth = 300;
        int boxHeight = 150;
        int boxX = centerX - boxWidth / 2;
        int boxY = centerY - 20;

        g2d.setColor(new Color(50, 50, 50));
        g2d.fillRect(boxX, boxY, boxWidth, boxHeight);
        g2d.setColor(Color.WHITE);
        g2d.drawRect(boxX, boxY, boxWidth, boxHeight);

        // 统计内容
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));

        String levelText = "Level Reached: " + level;
        g2d.drawString(levelText, boxX + 30, boxY + 40);

        String scoreText = "Final Score: " + score;
        g2d.drawString(scoreText, boxX + 30, boxY + 80);

        // 提示
        g2d.setFont(new Font("Arial", Font.PLAIN, 18));
        String hint = "Press ENTER to restart or ESC for menu";
        fm = g2d.getFontMetrics();
        g2d.drawString(hint, centerX - fm.stringWidth(hint) / 2, boxY + boxHeight + 50);
    }
}
