package cn.com.zhangaiyu.tank.entity;

import cn.com.zhangaiyu.tank.util.Constants;

import java.awt.*;
import java.util.Random;

/**
 * 道具实体
 */
public class PowerUp extends Entity {
    private final PowerUpType type;
    private long spawnTime;
    private static final int POWERUP_LIFETIME = 15000; // 15秒后消失
    private static final int POWERUP_SIZE = 28;
    private boolean flashing = false;
    private long lastFlashTime = 0;

    public PowerUp(int x, int y, PowerUpType type) {
        super(x, y, POWERUP_SIZE, POWERUP_SIZE);
        this.type = type;
        this.spawnTime = System.currentTimeMillis();
    }

    /**
     * 随机生成道具
     */
    public static PowerUp createRandom(int x, int y) {
        PowerUpType[] types = PowerUpType.values();
        Random random = new Random();
        return new PowerUp(x, y, types[random.nextInt(types.length)]);
    }

    @Override
    public void update() {
        long currentTime = System.currentTimeMillis();

        // 检查是否过期
        if (currentTime - spawnTime > POWERUP_LIFETIME) {
            alive = false;
            return;
        }

        // 最后5秒开始闪烁
        long remainingTime = POWERUP_LIFETIME - (currentTime - spawnTime);
        if (remainingTime < 5000) {
            flashing = true;
            if (currentTime - lastFlashTime > 200) {
                lastFlashTime = currentTime;
            }
        }
    }

    @Override
    public void render(Graphics g) {
        if (!alive) return;

        // 闪烁效果 - 每隔一段时间不渲染
        if (flashing && (System.currentTimeMillis() / 100) % 2 == 0) {
            return;
        }

        // 背景
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(x, y, width, height);

        // 边框
        g.setColor(Color.WHITE);
        g.drawRect(x, y, width, height);

        // 道具图标
        renderIcon(g);
    }

    private void renderIcon(Graphics g) {
        int centerX = x + width / 2;
        int centerY = y + height / 2;

        switch (type) {
            case STAR:
                // 星星 - 红色
                g.setColor(Color.RED);
                drawStar(g, centerX, centerY, 10, 5);
                break;

            case SHIELD:
                // 护盾 - 蓝色
                g.setColor(Color.BLUE);
                g.fillArc(x + 6, y + 4, width - 12, height - 8, 0, 180);
                g.fillRect(x + 6, y + height / 2 - 2, width - 12, height / 2 - 2);
                break;

            case BOMB:
                // 炸弹 - 红色圆形
                g.setColor(Color.RED);
                g.fillOval(x + 6, y + 6, width - 12, height - 12);
                g.setColor(Color.YELLOW);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                g.drawString("B", centerX - 4, centerY + 5);
                break;

            case CLOCK:
                // 时钟 - 绿色
                g.setColor(Color.GREEN);
                g.fillOval(x + 4, y + 4, width - 8, height - 8);
                g.setColor(Color.BLACK);
                g.drawLine(centerX, centerY, centerX, centerY - 8);
                g.drawLine(centerX, centerY, centerX + 6, centerY);
                break;

            case SHOVEL:
                // 铲子 - 黄色
                g.setColor(Color.YELLOW);
                int[] xPoints = {centerX, centerX + 8, centerX + 4, centerX - 4, centerX - 8};
                int[] yPoints = {y + 4, y + 12, y + height - 4, y + height - 4, y + 12};
                g.fillPolygon(xPoints, yPoints, 5);
                break;

            case GUN:
                // 枪 - 白色
                g.setColor(Color.WHITE);
                g.fillRect(x + 8, centerY - 2, width - 16, 4);
                g.fillRect(x + 4, centerY - 4, 6, 8);
                break;

            case BOAT:
                // 船 - 青色
                g.setColor(Color.CYAN);
                int[] bxPoints = {x + 4, x + width - 4, x + width - 8, x + 8};
                int[] byPoints = {centerY, centerY, y + height - 4, y + height - 4};
                g.fillPolygon(bxPoints, byPoints, 4);
                break;
        }
    }

    private void drawStar(Graphics g, int cx, int cy, int outerRadius, int points) {
        int[] xPoints = new int[points * 2];
        int[] yPoints = new int[points * 2];
        int innerRadius = outerRadius / 2;

        for (int i = 0; i < points * 2; i++) {
            double angle = Math.PI / points * i - Math.PI / 2;
            int radius = (i % 2 == 0) ? outerRadius : innerRadius;
            xPoints[i] = (int) (cx + radius * Math.cos(angle));
            yPoints[i] = (int) (cy + radius * Math.sin(angle));
        }

        g.fillPolygon(xPoints, yPoints, points * 2);
    }

    public PowerUpType getType() {
        return type;
    }

    public long getRemainingTime() {
        return Math.max(0, POWERUP_LIFETIME - (System.currentTimeMillis() - spawnTime));
    }
}
