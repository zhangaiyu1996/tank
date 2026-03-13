package cn.com.zhangaiyu.tank.input;

import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Set;

/**
 * 键盘输入处理器
 * 支持双人模式输入
 */
public class InputHandler implements KeyListener {
    private final Set<Integer> pressedKeys = new HashSet<>();

    // 玩家1控制键 (WASD + Space)
    private static final int P1_UP = KeyEvent.VK_W;
    private static final int P1_DOWN = KeyEvent.VK_S;
    private static final int P1_LEFT = KeyEvent.VK_A;
    private static final int P1_RIGHT = KeyEvent.VK_D;
    private static final int P1_FIRE = KeyEvent.VK_SPACE;

    // 玩家2控制键 (方向键 + Enter)
    private static final int P2_UP = KeyEvent.VK_UP;
    private static final int P2_DOWN = KeyEvent.VK_DOWN;
    private static final int P2_LEFT = KeyEvent.VK_LEFT;
    private static final int P2_RIGHT = KeyEvent.VK_RIGHT;
    private static final int P2_FIRE = KeyEvent.VK_ENTER;

    // 游戏控制键
    private static final int PAUSE = KeyEvent.VK_P;
    private static final int ESCAPE = KeyEvent.VK_ESCAPE;

    @Override
    public void keyTyped(KeyEvent e) {
        // 不使用
    }

    @Override
    public void keyPressed(KeyEvent e) {
        pressedKeys.add(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        pressedKeys.remove(e.getKeyCode());
    }

    /**
     * 检查按键是否按下
     */
    public boolean isKeyPressed(int keyCode) {
        return pressedKeys.contains(keyCode);
    }

    /**
     * 获取玩家1移动方向
     */
    public Direction getPlayer1Direction() {
        if (isKeyPressed(P1_UP)) return Direction.UP;
        if (isKeyPressed(P1_DOWN)) return Direction.DOWN;
        if (isKeyPressed(P1_LEFT)) return Direction.LEFT;
        if (isKeyPressed(P1_RIGHT)) return Direction.RIGHT;
        return null;
    }

    /**
     * 获取玩家2移动方向
     */
    public Direction getPlayer2Direction() {
        if (isKeyPressed(P2_UP)) return Direction.UP;
        if (isKeyPressed(P2_DOWN)) return Direction.DOWN;
        if (isKeyPressed(P2_LEFT)) return Direction.LEFT;
        if (isKeyPressed(P2_RIGHT)) return Direction.RIGHT;
        return null;
    }

    /**
     * 检查玩家1是否开火
     */
    public boolean isPlayer1Firing() {
        return isKeyPressed(P1_FIRE);
    }

    /**
     * 检查玩家2是否开火
     */
    public boolean isPlayer2Firing() {
        return isKeyPressed(P2_FIRE);
    }

    /**
     * 检查是否暂停
     */
    public boolean isPausePressed() {
        return isKeyPressed(PAUSE);
    }

    /**
     * 检查是否取消/退出
     */
    public boolean isEscapePressed() {
        return isKeyPressed(ESCAPE);
    }

    /**
     * 清除所有按键状态
     */
    public void clear() {
        pressedKeys.clear();
    }
}
