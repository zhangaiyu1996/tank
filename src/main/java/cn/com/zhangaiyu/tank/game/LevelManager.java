package cn.com.zhangaiyu.tank.game;

import cn.com.zhangaiyu.tank.util.Constants;

/**
 * 关卡管理器
 */
public class LevelManager {
    private int currentLevel;
    private int totalLevels;

    public LevelManager() {
        this.currentLevel = 1;
        this.totalLevels = Constants.MAX_LEVELS;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getTotalLevels() {
        return totalLevels;
    }

    public boolean hasNextLevel() {
        return currentLevel < totalLevels;
    }

    public void nextLevel() {
        if (hasNextLevel()) {
            currentLevel++;
        }
    }

    public void reset() {
        currentLevel = 1;
    }

    public boolean isBossLevel() {
        return currentLevel == totalLevels;
    }

    /**
     * 获取关卡名称
     */
    public String getLevelName() {
        if (isBossLevel()) {
            return "BOSS LEVEL";
        }
        return "LEVEL " + currentLevel;
    }

    /**
     * 获取关卡敌人数量
     */
    public int getEnemyCount() {
        return 10 + currentLevel * 2;
    }
}
