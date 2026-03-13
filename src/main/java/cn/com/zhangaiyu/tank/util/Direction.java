package cn.com.zhangaiyu.tank.util;

/**
 * 方向枚举
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    /**
     * 获取相反方向
     */
    public Direction opposite() {
        switch (this) {
            case UP: return DOWN;
            case DOWN: return UP;
            case LEFT: return RIGHT;
            case RIGHT: return LEFT;
            default: return this;
        }
    }

    /**
     * 根据增量获取方向
     */
    public static Direction fromDelta(int dx, int dy) {
        if (dy < 0) return UP;
        if (dy > 0) return DOWN;
        if (dx < 0) return LEFT;
        if (dx > 0) return RIGHT;
        return UP;
    }
}
