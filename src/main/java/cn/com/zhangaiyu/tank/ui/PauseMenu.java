package cn.com.zhangaiyu.tank.ui;

import cn.com.zhangaiyu.tank.util.Constants;

import javax.swing.*;
import java.awt.*;

/**
 * 暂停菜单
 */
public class PauseMenu {
    private int selectedIndex = 0;
    private final String[] menuItems = {
            "Resume",
            "Restart",
            "Main Menu"
    };

    public void render(Graphics g, int panelWidth, int panelHeight) {
        // 半透明背景
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, panelWidth, panelHeight);

        int centerX = panelWidth / 2;
        int centerY = panelHeight / 2;

        // 标题
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        String title = "PAUSED";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, centerX - fm.stringWidth(title) / 2, centerY - 80);

        // 菜单项
        g.setFont(new Font("Arial", Font.PLAIN, 24));
        fm = g.getFontMetrics();

        int startY = centerY;
        int itemHeight = 40;

        for (int i = 0; i < menuItems.length; i++) {
            String item = menuItems[i];

            if (i == selectedIndex) {
                g.setColor(new Color(255, 215, 0));
                item = "> " + item + " <";
            } else {
                g.setColor(Color.WHITE);
            }

            int itemX = centerX - fm.stringWidth(item) / 2;
            g.drawString(item, itemX, startY + i * itemHeight);
        }

        // 操作提示
        g.setColor(Color.GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        String hint = "Use UP/DOWN to select, ENTER to confirm";
        g.drawString(hint, centerX - fm.stringWidth(hint) / 2, centerY + 120);
    }

    public void moveUp() {
        selectedIndex = (selectedIndex - 1 + menuItems.length) % menuItems.length;
    }

    public void moveDown() {
        selectedIndex = (selectedIndex + 1) % menuItems.length;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void reset() {
        selectedIndex = 0;
    }
}
