package cn.com.zhangaiyu.tank.ui;

import cn.com.zhangaiyu.tank.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * 主菜单界面
 */
public class MainMenu extends JPanel {
    private final GameFrame gameFrame;
    private int selectedIndex = 0;
    private final String[] menuItems = {
            "1 Player Game",
            "2 Player Game",
            "Instructions",
            "Exit"
    };

    public MainMenu(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setPreferredSize(new Dimension(Constants.GAME_WIDTH, Constants.GAME_HEIGHT));
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 背景
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        // 标题
        renderTitle(g);

        // 菜单项
        renderMenuItems(g);

        // 底部说明
        renderFooter(g);
    }

    private void renderTitle(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 主标题
        g2d.setColor(new Color(255, 215, 0));
        g2d.setFont(new Font("Arial", Font.BOLD, 64));
        String title = "TANK BATTLE";
        FontMetrics fm = g2d.getFontMetrics();
        int titleX = (getWidth() - fm.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, 120);

        // 副标题
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 24));
        String subtitle = "坦克大战";
        fm = g2d.getFontMetrics();
        int subX = (getWidth() - fm.stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, subX, 160);

        // 装饰坦克图标
        renderTankIcon(g2d, getWidth() / 2 - 100, 200);
        renderTankIcon(g2d, getWidth() / 2 + 60, 200);
    }

    private void renderTankIcon(Graphics2D g, int x, int y) {
        g.setColor(Constants.PLAYER1_COLOR);
        g.fillRect(x + 8, y + 8, 32, 32);
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y + 4, 12, 40);
        g.fillRect(x + 36, y + 4, 12, 40);
        g.setColor(Constants.PLAYER1_COLOR.darker());
        g.fillOval(x + 12, y + 12, 24, 24);
    }

    private void renderMenuItems(Graphics g) {
        int startY = 320;
        int itemHeight = 50;

        for (int i = 0; i < menuItems.length; i++) {
            int y = startY + i * itemHeight;

            if (i == selectedIndex) {
                // 选中效果
                g.setColor(new Color(255, 215, 0));
                g.setFont(new Font("Arial", Font.BOLD, 28));

                // 绘制选中指示器
                g.drawString(">", 150, y);
            } else {
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.PLAIN, 28));
            }

            FontMetrics fm = g.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(menuItems[i])) / 2;
            g.drawString(menuItems[i], x, y);
        }
    }

    private void renderFooter(Graphics g) {
        g.setColor(Color.GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        String[] hints = {
                "Player 1: WASD + Space",
                "Player 2: Arrow Keys + Enter",
                "Press ENTER to select"
        };
        FontMetrics fm = g.getFontMetrics();
        int y = getHeight() - 60;
        for (String hint : hints) {
            int x = (getWidth() - fm.stringWidth(hint)) / 2;
            g.drawString(hint, x, y);
            y += 20;
        }
    }

    public void handleKeyPress(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                selectedIndex = (selectedIndex - 1 + menuItems.length) % menuItems.length;
                repaint();
                break;
            case KeyEvent.VK_DOWN:
                selectedIndex = (selectedIndex + 1) % menuItems.length;
                repaint();
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                selectMenuItem();
                break;
        }
    }

    private void selectMenuItem() {
        switch (selectedIndex) {
            case 0:
                gameFrame.startGame(false);
                break;
            case 1:
                gameFrame.startGame(true);
                break;
            case 2:
                showInstructions();
                break;
            case 3:
                System.exit(0);
                break;
        }
    }

    private void showInstructions() {
        String message =
                "=== 游戏说明 ===\n\n" +
                "玩家1控制:\n" +
                "  WASD - 移动\n" +
                "  Space - 开火\n\n" +
                "玩家2控制:\n" +
                "  方向键 - 移动\n" +
                "  Enter - 开火\n\n" +
                "游戏目标:\n" +
                "  消灭所有敌人\n" +
                "  保护基地不被摧毁\n\n" +
                "道具效果:\n" +
                "  星星 - 升级生命\n" +
                "  护盾 - 抵挡伤害\n" +
                "  炸弹 - 消灭敌人\n" +
                "  时钟 - 冻结敌人\n" +
                "  铲子 - 强化基地\n" +
                "  枪 - 快速射击";

        JOptionPane.showMessageDialog(this, message, "游戏说明", JOptionPane.INFORMATION_MESSAGE);
    }
}
