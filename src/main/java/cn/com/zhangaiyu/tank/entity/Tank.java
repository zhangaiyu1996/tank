package cn.com.zhangaiyu.tank.entity;

import cn.com.zhangaiyu.tank.map.GameMap;
import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 坦克抽象类
 */
public abstract class Tank extends Entity {
    protected int speed;
    protected int health;
    protected int maxHealth;
    protected int bulletSpeed;
    protected int shootCooldown;
    protected long lastShootTime;
    protected List<Bullet> bullets = new ArrayList<>();
    protected GameMap map;

    public Tank(int x, int y, int width, int height, GameMap map) {
        super(x, y, width, height);
        this.map = map;
    }

    /**
     * 尝试移动坦克
     */
    public boolean tryMove(Direction newDirection) {
        if (newDirection == null) return false;

        direction = newDirection;
        int newX = x + newDirection.getDx() * speed;
        int newY = y + newDirection.getDy() * speed;

        // 检查边界
        if (newX < 0 || newX + width > map.getPixelWidth() ||
            newY < 0 || newY + height > map.getPixelHeight()) {
            return false;
        }

        // 检查地形碰撞
        Rectangle newBounds = new Rectangle(newX, newY, width, height);
        if (map.checkCollision(newBounds)) {
            return false;
        }

        x = newX;
        y = newY;
        return true;
    }

    /**
     * 开火
     */
    public Bullet fire() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShootTime < shootCooldown) {
            return null;
        }

        lastShootTime = currentTime;

        // 计算子弹初始位置 (从炮口发射)
        int bulletX = x + width / 2 - 4 + direction.getDx() * (width / 2);
        int bulletY = y + height / 2 - 4 + direction.getDy() * (height / 2);

        Bullet bullet = new Bullet(bulletX, bulletY, direction, bulletSpeed, this, map);
        bullets.add(bullet);
        return bullet;
    }

    /**
     * 受到伤害
     */
    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            alive = false;
        }
    }

    /**
     * 更新所有子弹
     */
    protected void updateBullets() {
        bullets.removeIf(bullet -> !bullet.isAlive());
        for (Bullet bullet : bullets) {
            bullet.update();
        }
    }

    /**
     * 渲染所有子弹
     */
    protected void renderBullets(Graphics g) {
        for (Bullet bullet : bullets) {
            bullet.render(g);
        }
    }

    /**
     * 绘制坦克身体
     */
    protected void drawTankBody(Graphics g, Color bodyColor) {
        g.setColor(bodyColor);

        // 坦克主体
        g.fillRect(x + 4, y + 4, width - 8, height - 8);

        // 履带
        g.setColor(Color.DARK_GRAY);
        if (direction == Direction.UP || direction == Direction.DOWN) {
            g.fillRect(x, y + 2, 6, height - 4);
            g.fillRect(x + width - 6, y + 2, 6, height - 4);
        } else {
            g.fillRect(x + 2, y, width - 4, 6);
            g.fillRect(x + 2, y + height - 6, width - 4, 6);
        }

        // 炮塔
        g.setColor(bodyColor.darker());
        g.fillOval(x + width / 4, y + height / 4, width / 2, height / 2);

        // 炮管
        g.setColor(Color.DARK_GRAY);
        int centerX = x + width / 2;
        int centerY = y + height / 2;
        int barrelLength = width / 2 + 4;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setStroke(new BasicStroke(4));
        g2d.drawLine(centerX, centerY,
                centerX + direction.getDx() * barrelLength,
                centerY + direction.getDy() * barrelLength);
        g2d.setStroke(new BasicStroke(1));
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public void setBulletSpeed(int bulletSpeed) {
        this.bulletSpeed = bulletSpeed;
    }
}
