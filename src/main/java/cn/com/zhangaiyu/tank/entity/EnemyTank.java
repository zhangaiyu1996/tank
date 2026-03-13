package cn.com.zhangaiyu.tank.entity;

import cn.com.zhangaiyu.tank.ai.AIController;
import cn.com.zhangaiyu.tank.map.GameMap;
import cn.com.zhangaiyu.tank.util.Constants;
import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.*;
import java.util.List;

/**
 * 敌人坦克
 */
public class EnemyTank extends Tank {
    public enum TankType {
        BASIC,      // 基础坦克 - 灰色,1血
        FAST,       // 快速坦克 - 白色,1血,速度快
        POWER,      // 强力坦克 - 绿色,1血,子弹快
        ARMOR       // 装甲坦克 - 黄色,3血
    }

    private final TankType type;
    private AIController aiController;
    private long frozenEndTime = 0;
    private boolean isFrozen = false;

    public EnemyTank(int x, int y, TankType type, GameMap map) {
        super(x, y, Constants.TILE_SIZE, Constants.TILE_SIZE, map);
        this.type = type;
        configureByType();
        this.aiController = new AIController(this);
    }

    private void configureByType() {
        switch (type) {
            case BASIC:
                speed = Constants.ENEMY_SPEED;
                health = 1;
                bulletSpeed = Constants.ENEMY_BULLET_SPEED;
                shootCooldown = Constants.ENEMY_SHOOT_COOLDOWN;
                break;
            case FAST:
                speed = Constants.ENEMY_SPEED + 2;
                health = 1;
                bulletSpeed = Constants.ENEMY_BULLET_SPEED;
                shootCooldown = Constants.ENEMY_SHOOT_COOLDOWN;
                break;
            case POWER:
                speed = Constants.ENEMY_SPEED;
                health = 1;
                bulletSpeed = Constants.ENEMY_BULLET_SPEED + 4;
                shootCooldown = Constants.ENEMY_SHOOT_COOLDOWN;
                break;
            case ARMOR:
                speed = Constants.ENEMY_SPEED - 1;
                health = Constants.HEAVY_TANK_HEALTH;
                bulletSpeed = Constants.ENEMY_BULLET_SPEED;
                shootCooldown = Constants.ENEMY_SHOOT_COOLDOWN;
                break;
        }
        maxHealth = health;
    }

    @Override
    public void update() {
        // 更新冰冻状态
        if (isFrozen && System.currentTimeMillis() > frozenEndTime) {
            isFrozen = false;
        }

        if (!isFrozen) {
            // AI控制
            Direction aiDirection = aiController.decideDirection();
            if (aiDirection != null) {
                tryMove(aiDirection);
            }

            // AI射击
            if (aiController.shouldFire()) {
                fire();
            }
        }

        updateBullets();
    }

    @Override
    public void render(Graphics g) {
        Color tankColor = getTankColor();
        drawTankBody(g, tankColor);

        // 冰冻效果
        if (isFrozen) {
            g.setColor(new Color(100, 200, 255, 128));
            g.fillRect(x, y, width, height);
        }

        // 显示血量条 (装甲坦克)
        if (type == TankType.ARMOR && health > 1) {
            int barWidth = width - 8;
            int barHeight = 4;
            int barX = x + 4;
            int barY = y - 6;
            g.setColor(Color.RED);
            g.fillRect(barX, barY, barWidth, barHeight);
            g.setColor(Color.GREEN);
            g.fillRect(barX, barY, (int) ((double) health / maxHealth * barWidth), barHeight);
        }

        renderBullets(g);
    }

    private Color getTankColor() {
        switch (type) {
            case BASIC:
                return Constants.ENEMY_COLOR;
            case FAST:
                return Color.WHITE;
            case POWER:
                return new Color(0, 180, 0);
            case ARMOR:
                return new Color(255, 200, 0);
            default:
                return Constants.ENEMY_COLOR;
        }
    }

    /**
     * 冰冻敌人
     */
    public void freeze(long duration) {
        isFrozen = true;
        frozenEndTime = System.currentTimeMillis() + duration;
    }

    public boolean isFrozen() {
        return isFrozen;
    }

    public TankType getTankType() {
        return type;
    }

    /**
     * 设置目标玩家用于AI追踪
     */
    public void setTargetPlayers(List<PlayerTank> players) {
        if (aiController != null) {
            aiController.setTargetPlayers(players);
        }
    }

    /**
     * 设置基地位置用于AI保护/攻击
     */
    public void setBasePosition(int baseX, int baseY) {
        if (aiController != null) {
            aiController.setBasePosition(baseX, baseY);
        }
    }
}
