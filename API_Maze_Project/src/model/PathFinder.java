package model;
import java.awt.Point;
import java.util.*;

public class PathFinder {
    private static final int[][] DIRECTIONS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    public static List<Point> findPath(MazeModel model) {
        int width = model.getWidth();
        int height = model.getHeight();

        if (!model.isWalkable(0, 0) || !model.isWalkable(width - 1, height - 1)) {
            return null;
        }

        Point start = new Point(0, 0);
        Point target = new Point(width - 1, height - 1);

        Queue<Point> queue = new LinkedList<>();
        Set<Point> visited = new HashSet<>();
        Map<Point, Point> parentMap = new HashMap<>();

        queue.add(start);
        visited.add(start);

        boolean found = false;

        while (!queue.isEmpty()) {
            Point current = queue.poll();

            if (current.equals(target)) {
                found = true;
                break;
            }

            for (int[] dir : DIRECTIONS) {
                int nextX = current.x + dir[0];
                int nextY = current.y + dir[1];
                Point nextPoint = new Point(nextX, nextY);

                if (nextX >= 0 && nextX < width && nextY >= 0 && nextY < height) {
                    if (model.isWalkable(nextX, nextY) && !visited.contains(nextPoint)) {
                        queue.add(nextPoint);
                        visited.add(nextPoint);
                        parentMap.put(nextPoint, current); 
                    }
                }
            }
        }

        if (!found) return null;

        List<Point> fullPath = new ArrayList<>();
        Point curr = target;
        while (curr != null) {
            fullPath.add(0, curr);
            curr = parentMap.get(curr);
        }

        return fullPath;
    }
}
