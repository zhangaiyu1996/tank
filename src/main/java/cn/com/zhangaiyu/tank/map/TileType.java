package cn.com.zhangaiyu.tank.map;

/**
 * 地形类型枚举
 */
public enum TileType {
    EMPTY(' ', "空地", false, false),
    BRICK('#', "砖墙", true, true),
    STEEL('@', "钢墙", true, false),
    WATER('~', "水域", false, false),
    GRASS('*', "草地", false, false),
    ICE('^', "冰面", false, false),
    BASE('!', "基地", false, true);

    private final char symbol;
    private final String name;
    private final boolean blocksMovement;
    private final boolean destructible;

    TileType(char symbol, String name, boolean blocksMovement, boolean destructible) {
        this.symbol = symbol;
        this.name = name;
        this.blocksMovement = blocksMovement;
        this.destructible = destructible;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public boolean blocksMovement() {
        return blocksMovement;
    }

    public boolean isDestructible() {
        return destructible;
    }

    public static TileType fromSymbol(char symbol) {
        for (TileType type : values()) {
            if (type.symbol == symbol) {
                return type;
            }
        }
        return EMPTY;
    }
}
