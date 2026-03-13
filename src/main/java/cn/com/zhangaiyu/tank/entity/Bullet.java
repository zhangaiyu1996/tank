package cn.com.zhangaiyu.tank.entity;

import cn.com.zhangaiyu.tank.map.GameMap;
import cn.com.zhangaiyu.tank.map.TileType;
import cn.com.zhangaiyu.tank.util.Constants;
import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.*;

/**
 * 子弹实体
 */
public class Bullet extends Entity {
    private final int speed;
    private final Tank owner;
    private final GameMap map;
    private static final int BULLET_SIZE = 8;

    public Bullet(int x, int y, Direction direction, int speed, Tank owner, GameMap map) {
        super(x, y, BULLET_SIZE, BULLET_SIZE);
        this.direction = direction;
        this.speed = speed;
        this.owner = owner;
        this.map = map;
    }

    @Override
    public void update() {
        if (!alive) return;

        // 移动子弹
        x += direction.getDx() * speed;
        y += direction.getDy() * speed;

        // 检查边界
        if (x < 0 || x > map.getPixelWidth() || y < 0 || y > map.getPixelHeight()) {
            alive = false;
            return;
        }

        // 检查地形碰撞
        TileType hitTile = map.checkBulletCollision(getBounds());
        if (hitTile != null) {
            if (hitTile == TileType.BRICK) {
                // 砖墙被摧毁
                map.destroyTileAt(x + BULLET_SIZE / 2, y + BULLET_SIZE / 2);
            } else if (hitTile == TileType.STEEL) {
                // 钢墙只反弹,不破坏 (但这里简单处理为消失)
            }
            alive = false;
        }
    }

    @Override
    public void render(Graphics g) {
        if (!alive) return;

        g.setColor(Color.YELLOW);
        g.fillOval(x, y, BULLET_SIZE, BULLET_SIZE);

        // 子弹尾迹效果
        g.setColor(Color.ORANGE);
        int trailLength = 6;
        g.fillOval(x - direction.getDx() * trailLength,
                y - direction.getDy() * trailLength,
                BULLET_SIZE, BULLET_SIZE);
    }

    /**
     * 获取子弹所有者
     */
    public Tank getOwner() {
        return owner;
    }

    /**
     * 检查是否击中坦克
     */
    public boolean checkTankHit(Tank tank) {
        if (tank == owner || !tank.isAlive()) {
            return false;
        }

        if (collidesWith(tank)) {
            alive = false;
            tank.takeDamage(1);
            return true;
        }
        return false;
    }

    /**
     * 检查是否击中基地
     */
    public boolean checkBaseHit(Rectangle baseRect) {
        if (getBounds().intersects(baseRect)) {
            alive = false;
            return true;
        }
        return false;
    }
}
