package cn.com.zhangaiyu.tank.ai;

import cn.com.zhangaiyu.tank.entity.Tank;
import cn.com.zhangaiyu.tank.entity.PlayerTank;
import cn.com.zhangaiyu.tank.util.Direction;

import java.util.List;
import java.util.Random;

/**
 * AI控制器 - 控制敌人坦克的行为
 */
public class AIController {
    private final Tank tank;
    private List<PlayerTank> targetPlayers;
    private int baseX;
    private int baseY;

    private Direction currentDirection = Direction.UP;
    private long directionChangeTime = 0;
    private long lastFireTime = 0;
    private final Random random = new Random();

    // AI行为参数
    private static final long DIRECTION_CHANGE_INTERVAL = 2000;
    private static final int FIRE_CHANCE = 15; // 百分比
    private static final int DIRECTION_CHANGE_CHANCE = 10;

    public AIController(Tank tank) {
        this.tank = tank;
        this.currentDirection = randomDirection();
    }

    /**
     * 决定移动方向
     */
    public Direction decideDirection() {
        long currentTime = System.currentTimeMillis();

        // 定期改变方向
        if (currentTime - directionChangeTime > DIRECTION_CHANGE_INTERVAL) {
            if (random.nextInt(100) < DIRECTION_CHANGE_CHANCE) {
                currentDirection = randomDirection();
                directionChangeTime = currentTime;
                return currentDirection;
            }
        }

        // 寻找最近的玩家或基地
        if (targetPlayers != null && !targetPlayers.isEmpty()) {
            PlayerTank nearestPlayer = findNearestPlayer();
            if (nearestPlayer != null) {
                Direction toPlayer = getDirectionToTarget(
                        nearestPlayer.getX(), nearestPlayer.getY());
                if (toPlayer != null && random.nextInt(100) < 30) {
                    currentDirection = toPlayer;
                    return currentDirection;
                }
            }
        }

        // 向基地移动
        if (baseX > 0 && baseY > 0) {
            Direction toBase = getDirectionToTarget(
                    baseX * 32, baseY * 32);
            if (toBase != null && random.nextInt(100) < 20) {
                currentDirection = toBase;
                return currentDirection;
            }
        }

        return currentDirection;
    }

    /**
     * 决定是否开火
     */
    public boolean shouldFire() {
        long currentTime = System.currentTimeMillis();

        // 基础随机开火
        if (random.nextInt(100) < FIRE_CHANCE) {
            lastFireTime = currentTime;
            return true;
        }

        // 如果面向玩家则开火
        if (targetPlayers != null) {
            for (PlayerTank player : targetPlayers) {
                if (isFacingTarget(player.getX(), player.getY())) {
                    lastFireTime = currentTime;
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 找到最近的玩家
     */
    private PlayerTank findNearestPlayer() {
        PlayerTank nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (PlayerTank player : targetPlayers) {
            if (!player.isAlive()) continue;

            double distance = getDistance(player.getX(), player.getY());
            if (distance < minDistance) {
                minDistance = distance;
                nearest = player;
            }
        }

        return nearest;
    }

    /**
     * 计算到目标的距离
     */
    private double getDistance(int targetX, int targetY) {
        int dx = tank.getX() - targetX;
        int dy = tank.getY() - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * 获取到目标的方向
     */
    private Direction getDirectionToTarget(int targetX, int targetY) {
        int dx = targetX - tank.getX();
        int dy = targetY - tank.getY();

        // 随机选择水平或垂直方向
        if (random.nextBoolean()) {
            if (Math.abs(dx) > 16) {
                return dx > 0 ? Direction.RIGHT : Direction.LEFT;
            }
            if (Math.abs(dy) > 16) {
                return dy > 0 ? Direction.DOWN : Direction.UP;
            }
        } else {
            if (Math.abs(dy) > 16) {
                return dy > 0 ? Direction.DOWN : Direction.UP;
            }
            if (Math.abs(dx) > 16) {
                return dx > 0 ? Direction.RIGHT : Direction.LEFT;
            }
        }

        return null;
    }

    /**
     * 检查是否正对目标
     */
    private boolean isFacingTarget(int targetX, int targetY) {
        int dx = targetX - tank.getX();
        int dy = targetY - tank.getY();

        switch (tank.getDirection()) {
            case UP:
                return dy < 0 && Math.abs(dx) < 32;
            case DOWN:
                return dy > 0 && Math.abs(dx) < 32;
            case LEFT:
                return dx < 0 && Math.abs(dy) < 32;
            case RIGHT:
                return dx > 0 && Math.abs(dy) < 32;
        }
        return false;
    }

    /**
     * 获取随机方向
     */
    private Direction randomDirection() {
        Direction[] directions = Direction.values();
        return directions[random.nextInt(directions.length)];
    }

    public void setTargetPlayers(List<PlayerTank> players) {
        this.targetPlayers = players;
    }

    public void setBasePosition(int baseX, int baseY) {
        this.baseX = baseX;
        this.baseY = baseY;
    }
}
