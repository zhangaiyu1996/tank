package cn.com.zhangaiyu.tank.map;

import cn.com.zhangaiyu.tank.util.Constants;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏地图
 */
public class GameMap {
    private Tile[][] tiles;
    private int width;
    private int height;
    private int baseX;
    private int baseY;
    private boolean baseDestroyed = false;

    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.tiles = new Tile[height][width];
        initializeEmptyMap();
    }

    private void initializeEmptyMap() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = new Tile(x, y, TileType.EMPTY);
            }
        }
    }

    /**
     * 设置瓦片类型
     */
    public void setTile(int x, int y, TileType type) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            tiles[y][x] = new Tile(x, y, type);
            if (type == TileType.BASE) {
                baseX = x;
                baseY = y;
            }
        }
    }

    /**
     * 获取瓦片
     */
    public Tile getTile(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return tiles[y][x];
        }
        return null;
    }

    /**
     * 渲染地图
     */
    public void render(Graphics g) {
        // 先渲染底层地形
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Tile tile = tiles[y][x];
                if (tile.getType() != TileType.GRASS) {
                    tile.render(g);
                }
            }
        }
    }

    /**
     * 渲染草地 (需要在坦克之上)
     */
    public void renderGrass(Graphics g) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Tile tile = tiles[y][x];
                if (tile.getType() == TileType.GRASS) {
                    tile.render(g);
                }
            }
        }
    }

    /**
     * 检查移动碰撞
     */
    public boolean checkCollision(Rectangle bounds) {
        int startX = bounds.x / Constants.TILE_SIZE;
        int startY = bounds.y / Constants.TILE_SIZE;
        int endX = (bounds.x + bounds.width - 1) / Constants.TILE_SIZE;
        int endY = (bounds.y + bounds.height - 1) / Constants.TILE_SIZE;

        for (int y = startY; y <= endY; y++) {
            for (int x = startX; x <= endX; x++) {
                Tile tile = getTile(x, y);
                if (tile != null && tile.getType().blocksMovement()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 检查子弹碰撞
     */
    public TileType checkBulletCollision(Rectangle bounds) {
        int startX = bounds.x / Constants.TILE_SIZE;
        int startY = bounds.y / Constants.TILE_SIZE;
        int endX = (bounds.x + bounds.width - 1) / Constants.TILE_SIZE;
        int endY = (bounds.y + bounds.height - 1) / Constants.TILE_SIZE;

        for (int y = startY; y <= endY; y++) {
            for (int x = startX; x <= endX; x++) {
                Tile tile = getTile(x, y);
                if (tile != null) {
                    TileType type = tile.getType();
                    if (type == TileType.BRICK || type == TileType.STEEL || type == TileType.BASE) {
                        return type;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 摧毁指定位置的瓦片
     */
    public void destroyTileAt(int pixelX, int pixelY) {
        int tileX = pixelX / Constants.TILE_SIZE;
        int tileY = pixelY / Constants.TILE_SIZE;
        Tile tile = getTile(tileX, tileY);
        if (tile != null && tile.getType().isDestructible()) {
            tile.destroy();
        }
    }

    /**
     * 强化基地周围的墙
     */
    public void reinforceBase() {
        // 将基地周围的砖墙变成钢墙
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                int x = baseX + dx;
                int y = baseY + dy;
                Tile tile = getTile(x, y);
                if (tile != null && tile.getType() == TileType.BRICK) {
                    setTile(x, y, TileType.STEEL);
                }
            }
        }
    }

    /**
     * 获取基地碰撞区域
     */
    public Rectangle getBaseBounds() {
        return new Rectangle(baseX * Constants.TILE_SIZE, baseY * Constants.TILE_SIZE,
                Constants.TILE_SIZE, Constants.TILE_SIZE);
    }

    /**
     * 摧毁基地
     */
    public void destroyBase() {
        baseDestroyed = true;
        setTile(baseX, baseY, TileType.EMPTY);
    }

    public boolean isBaseDestroyed() {
        return baseDestroyed;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getPixelWidth() {
        return width * Constants.TILE_SIZE;
    }

    public int getPixelHeight() {
        return height * Constants.TILE_SIZE;
    }

    public int getBaseX() {
        return baseX;
    }

    public int getBaseY() {
        return baseY;
    }

    /**
     * 获取所有敌人出生点
     */
    public List<Point> getEnemySpawnPoints() {
        List<Point> spawns = new ArrayList<>();
        // 敌人通常从地图上方出生
        spawns.add(new Point(0, 0));
        spawns.add(new Point(width / 2, 0));
        spawns.add(new Point(width - 2, 0));
        return spawns;
    }

    /**
     * 获取玩家出生点
     */
    public Point getPlayerSpawnPoint(int playerId) {
        // 玩家从地图下方出生
        if (playerId == 1) {
            return new Point(width / 3, height - 2);
        } else {
            return new Point(width * 2 / 3, height - 2);
        }
    }
}
