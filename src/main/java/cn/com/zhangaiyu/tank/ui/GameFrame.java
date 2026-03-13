package cn.com.zhangaiyu.tank.ui;

import cn.com.zhangaiyu.tank.game.GameManager;
import cn.com.zhangaiyu.tank.game.GamePanel;
import cn.com.zhangaiyu.tank.input.InputHandler;
import cn.com.zhangaiyu.tank.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * 游戏主窗口
 */
public class GameFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private MainMenu mainMenu;
    private GamePanel gamePanel;
    private GameManager gameManager;
    private InputHandler inputHandler;
    private Timer renderTimer;

    public GameFrame() {
        setTitle("Tank Battle - 坦克大战");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initTimer();  // 先初始化计时器
        initUI();
    }

    private void initUI() {
        inputHandler = new InputHandler();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setFocusable(false);

        // 主菜单
        mainMenu = new MainMenu(this);
        mainPanel.add(mainMenu, "MENU");

        // 游戏面板
        gamePanel = new GamePanel();
        mainPanel.add(gamePanel, "GAME");

        // 游戏管理器
        gameManager = new GameManager(inputHandler);
        gameManager.setOnStateChange(this::onGameStateChange);

        add(mainPanel);
        pack();
        setLocationRelativeTo(null);

        // 设置窗口可获得焦点
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        // 键盘监听 - 监听窗口级别的事件
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                inputHandler.keyReleased(e);
            }
        });

        // 初始化并启动渲染计时器
        renderTimer = new Timer(1000 / Constants.FPS, e -> {
            GameManager.GameState state = gameManager.getState();
            if (state == GameManager.GameState.PLAYING ||
                state == GameManager.GameState.PAUSED ||
                state == GameManager.GameState.GAME_OVER ||
                state == GameManager.GameState.LEVEL_COMPLETE ||
                state == GameManager.GameState.VICTORY) {
                gamePanel.repaint();
            } else if (state == GameManager.GameState.MENU) {
                mainMenu.repaint();
            }
        });
        renderTimer.start();
    }

    private void initTimer() {
        // 已合并到 initUI 中
    }

    private void handleKeyPress(KeyEvent e) {
        GameManager.GameState state = gameManager.getState();

        // 始终将按键事件传递给 InputHandler
        inputHandler.keyPressed(e);

        if (state == GameManager.GameState.MENU) {
            mainMenu.handleKeyPress(e);
        } else if (state == GameManager.GameState.GAME_OVER ||
                   state == GameManager.GameState.LEVEL_COMPLETE ||
                   state == GameManager.GameState.VICTORY) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                if (state == GameManager.GameState.GAME_OVER) {
                    startGame(gameManager.isTwoPlayer());
                } else if (state == GameManager.GameState.LEVEL_COMPLETE) {
                    gameManager.goToNextLevel();
                } else {
                    showMenu();
                }
            } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                showMenu();
            }
        }
    }

    public void startGame(boolean twoPlayer) {
        gameManager.startGame(twoPlayer);
        gamePanel.setGameEngine(gameManager.getGameEngine());
        showGame();
    }

    public void showMenu() {
        gameManager.returnToMenu();
        cardLayout.show(mainPanel, "MENU");
        requestFocusInWindow();
    }

    public void showGame() {
        cardLayout.show(mainPanel, "GAME");
        requestFocusInWindow();
    }

    private void onGameStateChange() {
        SwingUtilities.invokeLater(() -> {
            gamePanel.repaint();
        });
    }
}
