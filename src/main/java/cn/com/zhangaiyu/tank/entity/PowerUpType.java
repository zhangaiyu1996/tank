package cn.com.zhangaiyu.tank.entity;

/**
 * 道具类型枚举
 */
public enum PowerUpType {
    STAR("Star", "生命升级", "+1 生命值"),
    SHIELD("Shield", "护盾", "抵挡伤害 15秒"),
    BOMB("Bomb", "炸弹", "消灭所有敌人"),
    CLOCK("Clock", "时钟", "冻结敌人 10秒"),
    SHOVEL("Shovel", "铲子", "强化基地城墙"),
    GUN("Gun", "增强火力", "快速射击 10秒"),
    BOAT("Boat", "船", "通过水域");

    private final String id;
    private final String name;
    private final String description;

    PowerUpType(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
