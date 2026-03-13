package cn.com.zhangaiyu.tank.entity;

import cn.com.zhangaiyu.tank.map.GameMap;
import cn.com.zhangaiyu.tank.util.Constants;
import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.*;

/**
 * 玩家坦克
 */
public class PlayerTank extends Tank {
    private final int playerId;
    private boolean hasShield = false;
    private long shieldEndTime = 0;
    private boolean hasSpeedBoost = false;
    private long speedBoostEndTime = 0;
    private boolean hasRapidFire = false;
    private long rapidFireEndTime = 0;
    private int baseSpeed;
    private int baseBulletSpeed;
    private int baseShootCooldown;
    private boolean isFrozen = false;
    private long frozenEndTime = 0;

    public PlayerTank(int x, int y, int playerId, GameMap map) {
        super(x, y, Constants.TILE_SIZE, Constants.TILE_SIZE, map);
        this.playerId = playerId;
        this.speed = Constants.PLAYER_SPEED;
        this.baseSpeed = speed;
        this.health = Constants.PLAYER_HEALTH;
        this.maxHealth = Constants.PLAYER_HEALTH;
        this.bulletSpeed = Constants.BULLET_SPEED;
        this.baseBulletSpeed = bulletSpeed;
        this.shootCooldown = Constants.SHOOT_COOLDOWN;
        this.baseShootCooldown = shootCooldown;
    }

    @Override
    public void update() {
        // 更新护盾状态
        if (hasShield && System.currentTimeMillis() > shieldEndTime) {
            hasShield = false;
        }

        // 更新加速状态
        if (hasSpeedBoost && System.currentTimeMillis() > speedBoostEndTime) {
            hasSpeedBoost = false;
            speed = baseSpeed;
        }

        // 更新快速射击状态
        if (hasRapidFire && System.currentTimeMillis() > rapidFireEndTime) {
            hasRapidFire = false;
            shootCooldown = baseShootCooldown;
        }

        // 更新冰冻状态
        if (isFrozen && System.currentTimeMillis() > frozenEndTime) {
            isFrozen = false;
        }

        updateBullets();
    }

    @Override
    public void render(Graphics g) {
        Color tankColor = (playerId == 1) ? Constants.PLAYER1_COLOR : Constants.PLAYER2_COLOR;

        // 绘制护盾效果
        if (hasShield) {
            g.setColor(new Color(0, 150, 255, 100));
            g.fillOval(x - 4, y - 4, width + 8, height + 8);
        }

        drawTankBody(g, tankColor);

        // 绘制玩家标识
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        String label = "P" + playerId;
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, x + (width - fm.stringWidth(label)) / 2, y + height / 2 + 4);

        renderBullets(g);
    }

    @Override
    public void takeDamage(int damage) {
        if (hasShield) {
            return; // 护盾抵挡伤害
        }
        super.takeDamage(damage);
    }

    /**
     * 激活护盾
     */
    public void activateShield() {
        hasShield = true;
        shieldEndTime = System.currentTimeMillis() + Constants.SHIELD_DURATION;
    }

    /**
     * 激活速度提升
     */
    public void activateSpeedBoost() {
        hasSpeedBoost = true;
        speed = baseSpeed + 2;
        speedBoostEndTime = System.currentTimeMillis() + Constants.POWERUP_DURATION;
    }

    /**
     * 激活快速射击
     */
    public void activateRapidFire() {
        hasRapidFire = true;
        shootCooldown = baseShootCooldown / 2;
        rapidFireEndTime = System.currentTimeMillis() + Constants.POWERUP_DURATION;
    }

    /**
     * 升级生命
     */
    public void upgradeHealth() {
        maxHealth = Constants.PLAYER_HEALTH + 2;
        health = maxHealth;
    }

    /**
     * 冰冻玩家
     */
    public void freeze(long duration) {
        isFrozen = true;
        frozenEndTime = System.currentTimeMillis() + duration;
    }

    @Override
    public boolean tryMove(Direction newDirection) {
        if (isFrozen) {
            return false;
        }
        return super.tryMove(newDirection);
    }

    public int getPlayerId() {
        return playerId;
    }

    public boolean hasShield() {
        return hasShield;
    }

    public boolean isFrozen() {
        return isFrozen;
    }
}
