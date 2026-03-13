package cn.com.zhangaiyu.tank.map;

import cn.com.zhangaiyu.tank.util.Constants;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 地图加载器
 */
public class MapLoader {

    /**
     * 从文件加载地图
     */
    public static GameMap loadFromFile(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        int height = lines.size();
        int width = 0;
        for (String line : lines) {
            if (line.length() > width) {
                width = line.length();
            }
        }

        GameMap map = new GameMap(
                Math.max(width, Constants.MAP_WIDTH),
                Math.max(height, Constants.MAP_HEIGHT)
        );

        for (int y = 0; y < lines.size(); y++) {
            String line = lines.get(y);
            for (int x = 0; x < line.length(); x++) {
                char symbol = line.charAt(x);
                TileType type = TileType.fromSymbol(symbol);
                map.setTile(x, y, type);
            }
        }

        return map;
    }

    /**
     * 从资源加载地图
     */
    public static GameMap loadFromResource(String resourceName) throws IOException {
        InputStream is = MapLoader.class.getResourceAsStream(resourceName);
        if (is == null) {
            throw new FileNotFoundException("Resource not found: " + resourceName);
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        int height = lines.size();
        int width = 0;
        for (String line : lines) {
            if (line.length() > width) {
                width = line.length();
            }
        }

        GameMap map = new GameMap(
                Math.max(width, Constants.MAP_WIDTH),
                Math.max(height, Constants.MAP_HEIGHT)
        );

        for (int y = 0; y < lines.size(); y++) {
            String line = lines.get(y);
            for (int x = 0; x < line.length(); x++) {
                char symbol = line.charAt(x);
                TileType type = TileType.fromSymbol(symbol);
                map.setTile(x, y, type);
            }
        }

        return map;
    }

    /**
     * 生成默认地图 (关卡1)
     */
    public static GameMap createDefaultMap(int level) {
        GameMap map = new GameMap(Constants.MAP_WIDTH, Constants.MAP_HEIGHT);

        // 根据关卡生成不同的地图布局
        int density = Math.min(30 + level * 5, 50);
        java.util.Random random = new java.util.Random(level * 12345);

        // 生成障碍物
        for (int i = 0; i < density; i++) {
            int x = random.nextInt(Constants.MAP_WIDTH - 4) + 2;
            int y = random.nextInt(Constants.MAP_HEIGHT - 6) + 2;

            TileType type;
            double rand = random.nextDouble();
            if (rand < 0.6) {
                type = TileType.BRICK;
            } else if (rand < 0.8) {
                type = TileType.STEEL;
            } else if (rand < 0.9) {
                type = TileType.WATER;
            } else {
                type = TileType.GRASS;
            }

            // 生成一小块区域
            int size = random.nextInt(3) + 1;
            for (int dy = 0; dy < size && y + dy < Constants.MAP_HEIGHT - 4; dy++) {
                for (int dx = 0; dx < size && x + dx < Constants.MAP_WIDTH - 2; dx++) {
                    map.setTile(x + dx, y + dy, type);
                }
            }
        }

        // 设置基地位置 (底部中间)
        int baseX = Constants.MAP_WIDTH / 2;
        int baseY = Constants.MAP_HEIGHT - 2;
        map.setTile(baseX, baseY, TileType.BASE);

        // 基地周围的砖墙保护
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int x = baseX + dx;
                int y = baseY + dy;
                if (x >= 0 && x < Constants.MAP_WIDTH && y >= 0 && y < Constants.MAP_HEIGHT) {
                    if (map.getTile(x, y).getType() == TileType.EMPTY) {
                        map.setTile(x, y, TileType.BRICK);
                    }
                }
            }
        }

        // 清空玩家出生区域
        clearPlayerSpawnArea(map, Constants.MAP_WIDTH / 3, Constants.MAP_HEIGHT - 2);
        clearPlayerSpawnArea(map, Constants.MAP_WIDTH * 2 / 3, Constants.MAP_HEIGHT - 2);

        return map;
    }

    /**
     * 清空玩家出生区域
     */
    private static void clearPlayerSpawnArea(GameMap map, int centerX, int centerY) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int x = centerX + dx;
                int y = centerY + dy;
                if (x >= 0 && x < Constants.MAP_WIDTH && y >= 0 && y < Constants.MAP_HEIGHT) {
                    map.setTile(x, y, TileType.EMPTY);
                }
            }
        }
    }

    /**
     * 创建Boss关卡地图
     */
    public static GameMap createBossMap() {
        GameMap map = new GameMap(Constants.MAP_WIDTH, Constants.MAP_HEIGHT);
        java.util.Random random = new java.util.Random(99999);

        // Boss关卡更开阔,但有更多钢墙
        for (int i = 0; i < 40; i++) {
            int x = random.nextInt(Constants.MAP_WIDTH - 4) + 2;
            int y = random.nextInt(Constants.MAP_HEIGHT - 8) + 2;

            TileType type = random.nextDouble() < 0.5 ? TileType.STEEL : TileType.BRICK;
            map.setTile(x, y, type);
            if (random.nextDouble() < 0.3) {
                map.setTile(x + 1, y, type);
                map.setTile(x, y + 1, type);
            }
        }

        // 设置基地
        int baseX = Constants.MAP_WIDTH / 2;
        int baseY = Constants.MAP_HEIGHT - 2;
        map.setTile(baseX, baseY, TileType.BASE);

        // 基地周围的钢墙保护
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int x = baseX + dx;
                int y = baseY + dy;
                if (x >= 0 && x < Constants.MAP_WIDTH && y >= 0 && y < Constants.MAP_HEIGHT) {
                    map.setTile(x, y, TileType.STEEL);
                }
            }
        }

        return map;
    }
}
