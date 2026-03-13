package cn.com.zhangaiyu.tank.map;

import cn.com.zhangaiyu.tank.util.Constants;

import java.awt.*;

/**
 * 地形瓦片
 */
public class Tile {
    private final int x;
    private final int y;
    private TileType type;
    private boolean destroyed = false;

    public Tile(int x, int y, TileType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    /**
     * 渲染瓦片
     */
    public void render(Graphics g) {
        if (destroyed || type == TileType.EMPTY) {
            return;
        }

        int pixelX = x * Constants.TILE_SIZE;
        int pixelY = y * Constants.TILE_SIZE;

        switch (type) {
            case BRICK:
                renderBrick(g, pixelX, pixelY);
                break;
            case STEEL:
                renderSteel(g, pixelX, pixelY);
                break;
            case WATER:
                renderWater(g, pixelX, pixelY);
                break;
            case GRASS:
                renderGrass(g, pixelX, pixelY);
                break;
            case ICE:
                renderIce(g, pixelX, pixelY);
                break;
            case BASE:
                renderBase(g, pixelX, pixelY);
                break;
        }
    }

    private void renderBrick(Graphics g) {
        int size = Constants.TILE_SIZE;
        g.setColor(new Color(180, 100, 50));
        g.fillRect(x, y, size, size);

        // 砖块纹理
        g.setColor(new Color(140, 80, 40));
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
                int bx = x + (j % 2 == 0 ? 0 : size / 2) + (i % 2 == 0 ? size / 4 : 0);
                int by = y + j * (size / 4);
                g.drawRect(bx, by, size / 2, size / 4);
            }
        }
    }

    private void renderBrick(Graphics g, int x, int y) {
        int size = Constants.TILE_SIZE;
        g.setColor(new Color(180, 100, 50));
        g.fillRect(x, y, size, size);

        g.setColor(new Color(140, 80, 40));
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 2; col++) {
                int bx = x + col * (size / 2) + (row % 2 == 0 ? 0 : size / 4);
                int by = y + row * (size / 4);
                int bw = size / 4;
                int bh = size / 4;
                g.drawRect(bx, by, bw, bh);
            }
        }
    }

    private void renderSteel(Graphics g, int x, int y) {
        int size = Constants.TILE_SIZE;
        g.setColor(new Color(150, 150, 160));
        g.fillRect(x, y, size, size);

        g.setColor(new Color(100, 100, 110));
        g.drawRect(x, y, size, size);
        g.drawRect(x + 2, y + 2, size - 4, size - 4);

        g.setColor(new Color(200, 200, 210));
        g.drawLine(x, y, x + size, y);
        g.drawLine(x, y, x, y + size);
    }

    private void renderWater(Graphics g, int x, int y) {
        int size = Constants.TILE_SIZE;
        g.setColor(new Color(50, 100, 200));
        g.fillRect(x, y, size, size);

        g.setColor(new Color(100, 150, 255));
        int waveOffset = (int) (System.currentTimeMillis() / 200 % size);
        for (int i = 0; i < 4; i++) {
            int wy = y + (i * size / 4 + waveOffset) % size;
            g.drawArc(x, wy, size / 2, size / 4, 0, 180);
            g.drawArc(x + size / 2, wy, size / 2, size / 4, 0, 180);
        }
    }

    private void renderGrass(Graphics g, int x, int y) {
        int size = Constants.TILE_SIZE;
        g.setColor(new Color(50, 180, 50));
        g.fillRect(x, y, size, size);

        g.setColor(new Color(30, 140, 30));
        for (int i = 0; i < 8; i++) {
            int gx = x + (i % 4) * (size / 4);
            int gy = y + (i / 4) * (size / 2);
            g.drawLine(gx + 4, gy + size / 4, gx + 4, gy);
            g.drawLine(gx + 4, gy + size / 4, gx, gy + size / 8);
            g.drawLine(gx + 4, gy + size / 4, gx + 8, gy + size / 8);
        }
    }

    private void renderIce(Graphics g, int x, int y) {
        int size = Constants.TILE_SIZE;
        g.setColor(new Color(200, 230, 255));
        g.fillRect(x, y, size, size);

        g.setColor(new Color(150, 200, 230));
        g.drawRect(x, y, size, size);

        g.setColor(new Color(255, 255, 255, 150));
        g.drawLine(x + 4, y + 4, x + size / 2, y + size / 2);
        g.drawLine(x + size / 2, y + 4, x + 4, y + size / 2);
    }

    private void renderBase(Graphics g, int x, int y) {
        int size = Constants.TILE_SIZE;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y, size, size);

        g.setColor(new Color(100, 100, 120));
        int[] xPoints = {x + 4, x + size / 2, x + size - 4};
        int[] yPoints = {y + size - 4, y + 4, y + size - 4};
        g.fillPolygon(xPoints, yPoints, 3);

        g.setColor(new Color(255, 200, 0));
        g.fillOval(x + size / 2 - 4, y + size / 2 - 4, 8, 8);
    }

    public TileType getType() {
        return type;
    }

    public void setType(TileType type) {
        this.type = type;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void destroy() {
        if (type.isDestructible()) {
            destroyed = true;
            type = TileType.EMPTY;
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Rectangle getBounds() {
        return new Rectangle(x * Constants.TILE_SIZE, y * Constants.TILE_SIZE,
                Constants.TILE_SIZE, Constants.TILE_SIZE);
    }
}
