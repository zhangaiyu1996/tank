package cn.com.zhangaiyu.tank.game;

import cn.com.zhangaiyu.tank.input.InputHandler;
import cn.com.zhangaiyu.tank.util.Constants;

/**
 * 游戏状态管理器
 */
public class GameManager {
    public enum GameState {
        MENU,
        PLAYING,
        PAUSED,
        GAME_OVER,
        VICTORY,
        LEVEL_COMPLETE
    }

    private GameState state;
    private GameEngine gameEngine;
    private LevelManager levelManager;
    private InputHandler inputHandler;
    private boolean isTwoPlayer;
    private Thread gameThread;
    private volatile boolean running;
    private Runnable onStateChange;

    public GameManager(InputHandler inputHandler) {
        this.inputHandler = inputHandler;
        this.state = GameState.MENU;
        this.levelManager = new LevelManager();
        this.running = false;
    }

    /**
     * 开始新游戏
     */
    public void startGame(boolean twoPlayer) {
        stopGameLoop(); // 确保之前的游戏循环已停止
        this.isTwoPlayer = twoPlayer;
        this.levelManager.reset();
        this.gameEngine = new GameEngine(inputHandler);
        this.gameEngine.initGame(levelManager.getCurrentLevel(), twoPlayer);
        this.state = GameState.PLAYING;
        startGameLoop();
    }

    /**
     * 开始游戏循环
     */
    private void startGameLoop() {
        running = true;
        gameThread = new Thread(this::gameLoop);
        gameThread.start();
    }

    /**
     * 停止游戏循环
     */
    public void stopGameLoop() {
        running = false;
        if (gameThread != null) {
            gameThread.interrupt();
        }
    }

    /**
     * 游戏主循环
     */
    private void gameLoop() {
        long lastTime = System.currentTimeMillis();

        while (running) {
            long currentTime = System.currentTimeMillis();
            long deltaTime = currentTime - lastTime;

            if (deltaTime >= Constants.FRAME_TIME) {
                update();
                lastTime = currentTime;
            } else {
                try {
                    Thread.sleep(Constants.FRAME_TIME - deltaTime);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    /**
     * 更新游戏状态
     */
    private void update() {
        handleInput();

        if (state == GameState.PLAYING) {
            gameEngine.update();

            if (gameEngine.isGameOver()) {
                state = GameState.GAME_OVER;
                notifyStateChange();
            } else if (gameEngine.isVictory()) {
                state = GameState.LEVEL_COMPLETE;
                notifyStateChange();
            }
        }
    }

    /**
     * 处理输入
     */
    private void handleInput() {
        if (inputHandler.isPausePressed()) {
            if (state == GameState.PLAYING) {
                state = GameState.PAUSED;
                gameEngine.setPaused(true);
                notifyStateChange();
            } else if (state == GameState.PAUSED) {
                state = GameState.PLAYING;
                gameEngine.setPaused(false);
                notifyStateChange();
            }
        }

        if (inputHandler.isEscapePressed()) {
            if (state == GameState.PLAYING || state == GameState.PAUSED) {
                stopGameLoop();
                state = GameState.MENU;
                notifyStateChange();
            }
        }
    }

    /**
     * 前往下一关
     */
    public void goToNextLevel() {
        if (levelManager.hasNextLevel()) {
            levelManager.nextLevel();
            gameEngine.initGame(levelManager.getCurrentLevel(), isTwoPlayer);
            state = GameState.PLAYING;
        } else {
            state = GameState.VICTORY;
        }
        notifyStateChange();
    }

    /**
     * 重新开始当前关卡
     */
    public void restartLevel() {
        gameEngine.initGame(levelManager.getCurrentLevel(), isTwoPlayer);
        state = GameState.PLAYING;
        notifyStateChange();
    }

    /**
     * 返回主菜单
     */
    public void returnToMenu() {
        stopGameLoop();
        state = GameState.MENU;
        notifyStateChange();
    }

    private void notifyStateChange() {
        if (onStateChange != null) {
            onStateChange.run();
        }
    }

    // Getters
    public GameState getState() {
        return state;
    }

    public GameEngine getGameEngine() {
        return gameEngine;
    }

    public LevelManager getLevelManager() {
        return levelManager;
    }

    public boolean isTwoPlayer() {
        return isTwoPlayer;
    }

    public void setOnStateChange(Runnable callback) {
        this.onStateChange = callback;
    }
}
