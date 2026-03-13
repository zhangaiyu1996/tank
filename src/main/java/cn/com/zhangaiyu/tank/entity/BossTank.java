package cn.com.zhangaiyu.tank.entity;

import cn.com.zhangaiyu.tank.ai.AIController;
import cn.com.zhangaiyu.tank.map.GameMap;
import cn.com.zhangaiyu.tank.util.Constants;
import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Boss坦克 - 第10关出现
 */
public class BossTank extends Tank {
    private static final int BOSS_WIDTH = Constants.TILE_SIZE * 2;
    private static final int BOSS_HEIGHT = Constants.TILE_SIZE * 2;

    private AIController aiController;
    private long specialAttackCooldown = 5000;
    private long lastSpecialAttackTime = 0;
    private long frozenEndTime = 0;
    private boolean isFrozen = false;
    private int phase = 1; // Boss阶段

    public BossTank(int x, int y, GameMap map) {
        super(x, y, BOSS_WIDTH, BOSS_HEIGHT, map);
        this.speed = Constants.BOSS_SPEED;
        this.health = Constants.BOSS_HEALTH;
        this.maxHealth = Constants.BOSS_HEALTH;
        this.bulletSpeed = Constants.ENEMY_BULLET_SPEED + 2;
        this.shootCooldown = Constants.ENEMY_SHOOT_COOLDOWN / 2;
        this.aiController = new AIController(this);
    }

    @Override
    public void update() {
        // 更新冰冻状态
        if (isFrozen && System.currentTimeMillis() > frozenEndTime) {
            isFrozen = false;
        }

        // 更新Boss阶段
        if (health <= maxHealth / 3) {
            phase = 3;
            shootCooldown = Constants.ENEMY_SHOOT_COOLDOWN / 4;
        } else if (health <= maxHealth * 2 / 3) {
            phase = 2;
            shootCooldown = Constants.ENEMY_SHOOT_COOLDOWN / 3;
        }

        if (!isFrozen) {
            // AI控制
            Direction aiDirection = aiController.decideDirection();
            if (aiDirection != null) {
                tryMove(aiDirection);
            }

            // 普通射击
            if (aiController.shouldFire()) {
                fire();
            }

            // 特殊攻击 (三方向射击)
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastSpecialAttackTime > specialAttackCooldown) {
                specialAttack();
                lastSpecialAttackTime = currentTime;
            }
        }

        updateBullets();
    }

    /**
     * 特殊攻击 - 三方向射击
     */
    private void specialAttack() {
        Direction[] directions;
        if (direction == Direction.UP || direction == Direction.DOWN) {
            directions = new Direction[]{Direction.UP, Direction.LEFT, Direction.RIGHT};
        } else {
            directions = new Direction[]{Direction.LEFT, Direction.UP, Direction.DOWN};
        }

        for (Direction dir : directions) {
            int bulletX = x + width / 2 - 4 + dir.getDx() * (width / 2);
            int bulletY = y + height / 2 - 4 + dir.getDy() * (height / 2);
            Bullet bullet = new Bullet(bulletX, bulletY, dir, bulletSpeed, this, map);
            bullets.add(bullet);
        }
    }

    @Override
    public void render(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        // Boss主体 - 更大的坦克
        g2d.setColor(Constants.BOSS_COLOR);
        g2d.fillRect(x + 8, y + 8, width - 16, height - 16);

        // 履带
        g2d.setColor(Color.DARK_GRAY);
        if (direction == Direction.UP || direction == Direction.DOWN) {
            g2d.fillRect(x, y + 4, 12, height - 8);
            g2d.fillRect(x + width - 12, y + 4, 12, height - 8);
        } else {
            g2d.fillRect(x + 4, y, width - 8, 12);
            g2d.fillRect(x + 4, y + height - 12, width - 8, 12);
        }

        // 炮塔
        g2d.setColor(Constants.BOSS_COLOR.darker());
        g2d.fillOval(x + width / 4, y + height / 4, width / 2, height / 2);

        // 双炮管
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(6));
        int centerX = x + width / 2;
        int centerY = y + height / 2;
        int barrelLength = width / 2 + 8;
        int offset = 8;

        if (direction == Direction.UP || direction == Direction.DOWN) {
            g2d.drawLine(centerX - offset, centerY, centerX - offset, centerY + direction.getDy() * barrelLength);
            g2d.drawLine(centerX + offset, centerY, centerX + offset, centerY + direction.getDy() * barrelLength);
        } else {
            g2d.drawLine(centerX, centerY - offset, centerX + direction.getDx() * barrelLength, centerY - offset);
            g2d.drawLine(centerX, centerY + offset, centerX + direction.getDx() * barrelLength, centerY + offset);
        }
        g2d.setStroke(new BasicStroke(1));

        // 冰冻效果
        if (isFrozen) {
            g2d.setColor(new Color(100, 200, 255, 128));
            g2d.fillRect(x, y, width, height);
        }

        // Boss血条
        int barWidth = width;
        int barHeight = 8;
        int barX = x;
        int barY = y - 12;
        g2d.setColor(Color.RED);
        g2d.fillRect(barX, barY, barWidth, barHeight);
        g2d.setColor(Color.GREEN);
        g2d.fillRect(barX, barY, (int) ((double) health / maxHealth * barWidth), barHeight);
        g2d.setColor(Color.WHITE);
        g2d.drawRect(barX, barY, barWidth, barHeight);

        // 阶段标识
        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("BOSS Lv." + phase, x, y - 16);

        renderBullets(g);
    }

    /**
     * 冰冻Boss
     */
    public void freeze(long duration) {
        isFrozen = true;
        frozenEndTime = System.currentTimeMillis() + duration;
    }

    public boolean isFrozen() {
        return isFrozen;
    }

    public int getPhase() {
        return phase;
    }

    public void setTargetPlayers(List<PlayerTank> players) {
        if (aiController != null) {
            aiController.setTargetPlayers(players);
        }
    }

    public void setBasePosition(int baseX, int baseY) {
        if (aiController != null) {
            aiController.setBasePosition(baseX, baseY);
        }
    }
}
