package cn.com.zhangaiyu.tank.util;

/**
 * 游戏常量定义
 */
public class Constants {
    // 游戏窗口设置
    public static final int TILE_SIZE = 32;
    public static final int MAP_WIDTH = 25;
    public static final int MAP_HEIGHT = 19;
    public static final int GAME_WIDTH = MAP_WIDTH * TILE_SIZE;  // 800
    public static final int GAME_HEIGHT = MAP_HEIGHT * TILE_SIZE; // 608

    // 游戏速度
    public static final int FPS = 60;
    public static final long FRAME_TIME = 1000 / FPS;

    // 坦克速度
    public static final int PLAYER_SPEED = 3;
    public static final int ENEMY_SPEED = 2;
    public static final int BOSS_SPEED = 1;

    // 子弹速度
    public static final int BULLET_SPEED = 8;
    public static final int ENEMY_BULLET_SPEED = 6;

    // 坦克属性
    public static final int PLAYER_HEALTH = 1;
    public static final int HEAVY_TANK_HEALTH = 3;
    public static final int BOSS_HEALTH = 10;

    // 子弹冷却时间 (毫秒)
    public static final int SHOOT_COOLDOWN = 500;
    public static final int ENEMY_SHOOT_COOLDOWN = 1500;

    // 道具持续时间 (毫秒)
    public static final int POWERUP_DURATION = 10000;
    public static final int SHIELD_DURATION = 15000;

    // 颜色定义
    public static final java.awt.Color PLAYER1_COLOR = new java.awt.Color(255, 200, 0);
    public static final java.awt.Color PLAYER2_COLOR = new java.awt.Color(0, 200, 255);
    public static final java.awt.Color ENEMY_COLOR = new java.awt.Color(180, 180, 180);
    public static final java.awt.Color BOSS_COLOR = new java.awt.Color(255, 100, 0);

    // 关卡数量
    public static final int MAX_LEVELS = 10;
}
