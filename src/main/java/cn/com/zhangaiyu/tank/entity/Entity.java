package cn.com.zhangaiyu.tank.entity;

import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.*;

/**
 * 游戏实体基类
 */
public abstract class Entity {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected boolean alive = true;
    protected Direction direction = Direction.UP;

    public Entity(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * 更新实体状态
     */
    public abstract void update();

    /**
     * 渲染实体
     */
    public abstract void render(Graphics g);

    /**
     * 获取碰撞矩形
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    /**
     * 检测与另一实体的碰撞
     */
    public boolean collidesWith(Entity other) {
        return getBounds().intersects(other.getBounds());
    }

    /**
     * 检测与矩形的碰撞
     */
    public boolean collidesWith(Rectangle rect) {
        return getBounds().intersects(rect);
    }

    /**
     * 移动实体
     */
    protected void move(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    // Getters and Setters
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}
