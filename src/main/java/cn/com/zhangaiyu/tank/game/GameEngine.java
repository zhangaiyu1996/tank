package cn.com.zhangaiyu.tank.game;

import cn.com.zhangaiyu.tank.entity.*;
import cn.com.zhangaiyu.tank.input.InputHandler;
import cn.com.zhangaiyu.tank.map.GameMap;
import cn.com.zhangaiyu.tank.map.MapLoader;
import cn.com.zhangaiyu.tank.util.Constants;
import cn.com.zhangaiyu.tank.util.Direction;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * 游戏引擎 - 负责游戏逻辑更新
 */
public class GameEngine {
    private GameMap map;
    private PlayerTank player1;
    private PlayerTank player2;
    private List<EnemyTank> enemies;
    private BossTank boss;
    private List<PowerUp> powerUps;

    private int currentLevel;
    private int enemyCount;
    private int enemiesRemaining;
    private int maxEnemiesOnScreen;
    private boolean isTwoPlayer;
    private boolean isPaused;
    private boolean isGameOver;
    private boolean isVictory;
    private int score;

    private InputHandler inputHandler;
    private long lastSpawnTime;
    private static final int SPAWN_INTERVAL = 3000;

    private int player1Lives = 3;
    private int player2Lives = 3;
    private long player1RespawnTime = 0;
    private long player2RespawnTime = 0;
    private static final int RESPAWN_DELAY = 3000;

    private boolean firePressed1 = false;
    private boolean firePressed2 = false;

    public GameEngine(InputHandler inputHandler) {
        this.inputHandler = inputHandler;
        this.enemies = new ArrayList<>();
        this.powerUps = new ArrayList<>();
        this.isPaused = false;
        this.isGameOver = false;
        this.isVictory = false;
        this.score = 0;
        this.currentLevel = 1;
    }

    /**
     * 初始化游戏
     */
    public void initGame(int level, boolean twoPlayer) {
        this.currentLevel = level;
        this.isTwoPlayer = twoPlayer;
        this.isGameOver = false;
        this.isVictory = false;
        this.score = 0;
        this.player1Lives = 3;
        this.player2Lives = 3;

        loadLevel(level);
    }

    /**
     * 加载关卡
     */
    private void loadLevel(int level) {
        enemies.clear();
        powerUps.clear();

        // 加载地图
        if (level == Constants.MAX_LEVELS) {
            map = MapLoader.createBossMap();
            enemyCount = 0;
            enemiesRemaining = 0;
            maxEnemiesOnScreen = 0;
        } else {
            map = MapLoader.createDefaultMap(level);
            enemyCount = 10 + level * 2;
            enemiesRemaining = enemyCount;
            maxEnemiesOnScreen = 3 + level / 2;
        }

        // 初始化玩家
        initPlayers();

        // Boss关卡
        if (level == Constants.MAX_LEVELS) {
            spawnBoss();
        }
    }

    /**
     * 初始化玩家
     */
    private void initPlayers() {
        Point spawn1 = map.getPlayerSpawnPoint(1);
        player1 = new PlayerTank(
                spawn1.x * Constants.TILE_SIZE,
                spawn1.y * Constants.TILE_SIZE, 1, map);

        if (isTwoPlayer) {
            Point spawn2 = map.getPlayerSpawnPoint(2);
            player2 = new PlayerTank(
                    spawn2.x * Constants.TILE_SIZE,
                    spawn2.y * Constants.TILE_SIZE, 2, map);
        } else {
            player2 = null;
        }
    }

    /**
     * 生成Boss
     */
    private void spawnBoss() {
        int bossX = map.getWidth() / 2 * Constants.TILE_SIZE - Constants.TILE_SIZE;
        int bossY = 2 * Constants.TILE_SIZE;
        boss = new BossTank(bossX, bossY, map);
        boss.setTargetPlayers(getAlivePlayers());
        boss.setBasePosition(map.getBaseX(), map.getBaseY());
    }

    /**
     * 更新游戏状态
     */
    public void update() {
        if (isPaused || isGameOver || isVictory) {
            return;
        }

        // 更新玩家
        updatePlayer1();
        if (isTwoPlayer) {
            updatePlayer2();
        }

        // 更新敌人
        updateEnemies();

        // 更新Boss
        if (boss != null) {
            updateBoss();
        }

        // 更新道具
        updatePowerUps();

        // 检查碰撞
        checkCollisions();

        // 生成新敌人
        spawnEnemies();

        // 检查玩家重生
        checkPlayerRespawn();

        // 检查胜利条件
        checkVictoryCondition();
    }

    private void updatePlayer1() {
        if (player1 == null || !player1.isAlive()) return;

        player1.update();

        Direction dir = inputHandler.getPlayer1Direction();
        if (dir != null) {
            player1.tryMove(dir);
        }

        if (inputHandler.isPlayer1Firing() && !firePressed1) {
            player1.fire();
            firePressed1 = true;
        } else if (!inputHandler.isPlayer1Firing()) {
            firePressed1 = false;
        }
    }

    private void updatePlayer2() {
        if (player2 == null || !player2.isAlive()) return;

        player2.update();

        Direction dir = inputHandler.getPlayer2Direction();
        if (dir != null) {
            player2.tryMove(dir);
        }

        if (inputHandler.isPlayer2Firing() && !firePressed2) {
            player2.fire();
            firePressed2 = true;
        } else if (!inputHandler.isPlayer2Firing()) {
            firePressed2 = false;
        }
    }

    private void updateEnemies() {
        Iterator<EnemyTank> iterator = enemies.iterator();
        while (iterator.hasNext()) {
            EnemyTank enemy = iterator.next();
            if (!enemy.isAlive()) {
                iterator.remove();
                score += getScoreForEnemy(enemy);
                continue;
            }
            enemy.update();
        }
    }

    private void updateBoss() {
        if (!boss.isAlive()) {
            score += 1000;
            isVictory = true;
            return;
        }
        boss.update();
    }

    private void updatePowerUps() {
        Iterator<PowerUp> iterator = powerUps.iterator();
        while (iterator.hasNext()) {
            PowerUp powerUp = iterator.next();
            powerUp.update();
            if (!powerUp.isAlive()) {
                iterator.remove();
            }
        }
    }

    private void checkCollisions() {
        List<PlayerTank> alivePlayers = getAlivePlayers();

        // 检查玩家子弹
        for (PlayerTank player : alivePlayers) {
            if (player == null) continue;

            Iterator<Bullet> bulletIterator = player.getBullets().iterator();
            while (bulletIterator.hasNext()) {
                Bullet bullet = bulletIterator.next();
                if (!bullet.isAlive()) continue;

                // 检查击中敌人
                for (EnemyTank enemy : enemies) {
                    if (bullet.checkTankHit(enemy)) {
                        bulletIterator.remove();
                        break;
                    }
                }

                // 检查击中Boss
                if (boss != null && bullet.checkTankHit(boss)) {
                    bulletIterator.remove();
                }
            }
        }

        // 检查敌人子弹
        List<Tank> allEnemies = new ArrayList<>(enemies);
        if (boss != null) allEnemies.add(boss);

        for (Tank enemy : allEnemies) {
            if (!enemy.isAlive()) continue;

            Iterator<Bullet> bulletIterator = enemy.getBullets().iterator();
            while (bulletIterator.hasNext()) {
                Bullet bullet = bulletIterator.next();
                if (!bullet.isAlive()) continue;

                // 检查击中玩家
                for (PlayerTank player : alivePlayers) {
                    if (player != null && bullet.checkTankHit(player)) {
                        bulletIterator.remove();
                        onPlayerDeath(player);
                        break;
                    }
                }

                // 检查击中基地
                if (bullet.checkBaseHit(map.getBaseBounds())) {
                    map.destroyBase();
                    isGameOver = true;
                    break;
                }
            }
        }

        // 检查道具收集
        checkPowerUpCollection(alivePlayers);
    }

    private void checkPowerUpCollection(List<PlayerTank> players) {
        Iterator<PowerUp> iterator = powerUps.iterator();
        while (iterator.hasNext()) {
            PowerUp powerUp = iterator.next();

            for (PlayerTank player : players) {
                if (player != null && player.isAlive() && player.collidesWith(powerUp)) {
                    applyPowerUp(powerUp, player);
                    iterator.remove();
                    break;
                }
            }
        }
    }

    private void applyPowerUp(PowerUp powerUp, PlayerTank player) {
        switch (powerUp.getType()) {
            case STAR:
                player.upgradeHealth();
                break;
            case SHIELD:
                player.activateShield();
                break;
            case BOMB:
                destroyAllEnemies();
                break;
            case CLOCK:
                freezeAllEnemies(10000);
                break;
            case SHOVEL:
                map.reinforceBase();
                break;
            case GUN:
                player.activateRapidFire();
                break;
            case BOAT:
                player.activateSpeedBoost();
                break;
        }
    }

    private void destroyAllEnemies() {
        for (EnemyTank enemy : enemies) {
            enemy.takeDamage(enemy.getHealth());
        }
        if (boss != null) {
            boss.takeDamage(3); // Boss只受3点伤害
        }
    }

    private void freezeAllEnemies(long duration) {
        for (EnemyTank enemy : enemies) {
            enemy.freeze(duration);
        }
        if (boss != null) {
            boss.freeze(duration);
        }
    }

    private void spawnEnemies() {
        if (currentLevel == Constants.MAX_LEVELS) return; // Boss关卡不刷小兵

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastSpawnTime < SPAWN_INTERVAL) return;
        if (enemies.size() >= maxEnemiesOnScreen) return;
        if (enemiesRemaining <= 0) return;

        List<Point> spawnPoints = map.getEnemySpawnPoints();
        Random random = new Random();
        Point spawn = spawnPoints.get(random.nextInt(spawnPoints.size()));

        EnemyTank.TankType type = getRandomEnemyType();
        EnemyTank enemy = new EnemyTank(
                spawn.x * Constants.TILE_SIZE,
                spawn.y * Constants.TILE_SIZE, type, map);
        enemy.setTargetPlayers(getAlivePlayers());
        enemy.setBasePosition(map.getBaseX(), map.getBaseY());

        enemies.add(enemy);
        enemiesRemaining--;
        lastSpawnTime = currentTime;
    }

    private EnemyTank.TankType getRandomEnemyType() {
        Random random = new Random();
        int roll = random.nextInt(100);

        // 根据关卡调整敌人类型概率
        int basicChance = Math.max(20, 50 - currentLevel * 3);
        int fastChance = 20;
        int powerChance = Math.min(30, currentLevel * 3);
        int armorChance = Math.min(30, currentLevel * 2);

        if (roll < basicChance) return EnemyTank.TankType.BASIC;
        if (roll < basicChance + fastChance) return EnemyTank.TankType.FAST;
        if (roll < basicChance + fastChance + powerChance) return EnemyTank.TankType.POWER;
        return EnemyTank.TankType.ARMOR;
    }

    private void onPlayerDeath(PlayerTank player) {
        if (player.getPlayerId() == 1) {
            player1Lives--;
            if (player1Lives > 0) {
                player1RespawnTime = System.currentTimeMillis() + RESPAWN_DELAY;
            }
        } else {
            player2Lives--;
            if (player2Lives > 0) {
                player2RespawnTime = System.currentTimeMillis() + RESPAWN_DELAY;
            }
        }

        checkGameOver();
    }

    private void checkPlayerRespawn() {
        long currentTime = System.currentTimeMillis();

        if (player1 == null || (!player1.isAlive() && player1Lives > 0 && currentTime >= player1RespawnTime)) {
            Point spawn = map.getPlayerSpawnPoint(1);
            player1 = new PlayerTank(
                    spawn.x * Constants.TILE_SIZE,
                    spawn.y * Constants.TILE_SIZE, 1, map);
            player1.activateShield();
        }

        if (isTwoPlayer && (player2 == null || (!player2.isAlive() && player2Lives > 0 && currentTime >= player2RespawnTime))) {
            Point spawn = map.getPlayerSpawnPoint(2);
            player2 = new PlayerTank(
                    spawn.x * Constants.TILE_SIZE,
                    spawn.y * Constants.TILE_SIZE, 2, map);
            player2.activateShield();
        }
    }

    private void checkGameOver() {
        boolean player1Dead = player1Lives <= 0 && (player1 == null || !player1.isAlive());
        boolean player2Dead = !isTwoPlayer || (player2Lives <= 0 && (player2 == null || !player2.isAlive()));

        if (player1Dead && player2Dead) {
            isGameOver = true;
        }
    }

    private void checkVictoryCondition() {
        if (currentLevel == Constants.MAX_LEVELS) {
            // Boss关卡 - Boss死亡即胜利
            return;
        }

        if (enemiesRemaining <= 0 && enemies.isEmpty()) {
            isVictory = true;
        }
    }

    private int getScoreForEnemy(EnemyTank enemy) {
        switch (enemy.getTankType()) {
            case BASIC: return 100;
            case FAST: return 200;
            case POWER: return 300;
            case ARMOR: return 400;
            default: return 100;
        }
    }

    private List<PlayerTank> getAlivePlayers() {
        List<PlayerTank> players = new ArrayList<>();
        if (player1 != null && player1.isAlive()) players.add(player1);
        if (player2 != null && player2.isAlive()) players.add(player2);
        return players;
    }

    // Getters
    public GameMap getMap() {
        return map;
    }

    public PlayerTank getPlayer1() {
        return player1;
    }

    public PlayerTank getPlayer2() {
        return player2;
    }

    public List<EnemyTank> getEnemies() {
        return enemies;
    }

    public BossTank getBoss() {
        return boss;
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getScore() {
        return score;
    }

    public int getPlayer1Lives() {
        return player1Lives;
    }

    public int getPlayer2Lives() {
        return player2Lives;
    }

    public int getEnemiesRemaining() {
        return enemiesRemaining;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void setPaused(boolean paused) {
        isPaused = paused;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public boolean isVictory() {
        return isVictory;
    }

    public boolean isTwoPlayer() {
        return isTwoPlayer;
    }

    /**
     * 前往下一关
     */
    public void nextLevel() {
        if (currentLevel < Constants.MAX_LEVELS) {
            currentLevel++;
            loadLevel(currentLevel);
        }
    }

    /**
     * 随机生成道具
     */
    public void spawnRandomPowerUp(int x, int y) {
        if (Math.random() < 0.3) { // 30%概率生成道具
            powerUps.add(PowerUp.createRandom(x, y));
        }
    }
}
