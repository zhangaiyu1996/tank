package cn.com.zhangaiyu.tank;

import cn.com.zhangaiyu.tank.ui.GameFrame;

import javax.swing.*;

/**
 * 坦克大战游戏入口
 */
public class TankGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            GameFrame frame = new GameFrame();
            frame.setVisible(true);
        });
    }
}
