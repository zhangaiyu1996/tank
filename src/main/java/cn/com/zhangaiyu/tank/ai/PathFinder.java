package cn.com.zhangaiyu.tank.ai;

import cn.com.zhangaiyu.tank.map.GameMap;
import cn.com.zhangaiyu.tank.util.Constants;
import cn.com.zhangaiyu.tank.util.Direction;

import java.util.*;

/**
 * 简单的A*寻路算法
 */
public class PathFinder {
    private final GameMap map;

    public PathFinder(GameMap map) {
        this.map = map;
    }

    /**
     * 查找从起点到终点的路径
     */
    public List<Direction> findPath(int startX, int startY, int endX, int endY) {
        int startTileX = startX / Constants.TILE_SIZE;
        int startTileY = startY / Constants.TILE_SIZE;
        int endTileX = endX / Constants.TILE_SIZE;
        int endTileY = endY / Constants.TILE_SIZE;

        Node start = new Node(startTileX, startTileY);
        Node end = new Node(endTileX, endTileY);

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        Set<String> closedSet = new HashSet<>();

        start.g = 0;
        start.h = heuristic(start, end);
        start.f = start.g + start.h;
        openSet.add(start);

        Map<String, Node> cameFrom = new HashMap<>();

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.x == end.x && current.y == end.y) {
                return reconstructPath(cameFrom, current);
            }

            closedSet.add(current.x + "," + current.y);

            for (Node neighbor : getNeighbors(current)) {
                if (closedSet.contains(neighbor.x + "," + neighbor.y)) {
                    continue;
                }

                int tentativeG = current.g + 1;
                Node existingNode = null;

                for (Node node : openSet) {
                    if (node.x == neighbor.x && node.y == neighbor.y) {
                        existingNode = node;
                        break;
                    }
                }

                if (existingNode == null) {
                    neighbor.g = tentativeG;
                    neighbor.h = heuristic(neighbor, end);
                    neighbor.f = neighbor.g + neighbor.h;
                    neighbor.parent = current;
                    openSet.add(neighbor);
                    cameFrom.put(neighbor.x + "," + neighbor.y, current);
                } else if (tentativeG < existingNode.g) {
                    openSet.remove(existingNode);
                    existingNode.g = tentativeG;
                    existingNode.f = existingNode.g + existingNode.h;
                    existingNode.parent = current;
                    openSet.add(existingNode);
                    cameFrom.put(existingNode.x + "," + existingNode.y, current);
                }
            }
        }

        return Collections.emptyList(); // 没有找到路径
    }

    private List<Node> getNeighbors(Node node) {
        List<Node> neighbors = new ArrayList<>();
        int[][] directions = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};

        for (int[] dir : directions) {
            int nx = node.x + dir[0];
            int ny = node.y + dir[1];

            if (nx >= 0 && nx < map.getWidth() && ny >= 0 && ny < map.getHeight()) {
                if (map.getTile(nx, ny) != null &&
                        !map.getTile(nx, ny).getType().blocksMovement()) {
                    neighbors.add(new Node(nx, ny));
                }
            }
        }

        return neighbors;
    }

    private int heuristic(Node a, Node b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    private List<Direction> reconstructPath(Map<String, Node> cameFrom, Node current) {
        List<Direction> path = new ArrayList<>();
        Node node = current;

        while (node.parent != null) {
            int dx = node.x - node.parent.x;
            int dy = node.y - node.parent.y;
            path.add(0, Direction.fromDelta(dx, dy));
            node = node.parent;
        }

        return path;
    }

    private static class Node {
        int x, y;
        int g = Integer.MAX_VALUE;
        int h = 0;
        int f = Integer.MAX_VALUE;
        Node parent = null;

        Node(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
