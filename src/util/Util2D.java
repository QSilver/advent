package util;

import lombok.With;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.Function;

import static com.google.common.collect.Lists.newArrayList;
import static com.google.common.collect.Maps.newHashMap;
import static java.lang.Long.MAX_VALUE;
import static java.lang.Math.abs;

public class Util2D {
    public static int[][] initIntMatrix(int rows, int cols, int value) {
        int[][] matrix = new int[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                matrix[row][col] = value;
            }
        }
        return matrix;
    }

    public static Surface calculateSurface(List<Point2D> points) {
        long perimeter = 0L;
        long shoelaceArea = 0L;

        // https://en.m.wikipedia.org/wiki/Shoelace_formula
        for (int i = 0; i < points.size() - 1; i++) {
            Point2D current = points.get(i);
            Point2D next = points.get(i + 1);

            perimeter += current.manhattanDistanceTo(next);
            shoelaceArea += ((current.row() * next.col()) - (next.row() * current.col()));
        }

        Point2D last = points.getLast();
        Point2D first = points.getFirst();

        perimeter += last.manhattanDistanceTo(first);
        shoelaceArea += ((last.row() * first.col()) - (first.row() * last.col()));
        shoelaceArea = abs(shoelaceArea) / 2L;

        // https://en.m.wikipedia.org/wiki/Pick%27s_theorem
        long insidePoints = shoelaceArea + 1 - perimeter / 2;
        long area = insidePoints + perimeter;

        return new Surface(perimeter, area, insidePoints, shoelaceArea, newArrayList(points));
    }

    public record Surface(long perimeter, long area, long insidePoints, long shoelaceArea, List<Point2D> points) {
    }


    public static <N extends HasDistance> List<N> getPaths(N from, Function<N, Boolean> endCondition, Function<N, List<N>> neighbourFunction, Comparator<N> sorting, boolean exhaustive) {
        List<N> paths = newArrayList();

        PriorityQueue<N> toVisit = new PriorityQueue<>(sorting);
        Map<N, Long> seen = newHashMap();

        toVisit.add(from);
        while (!toVisit.isEmpty()) {
            N current = toVisit.remove();

            if (endCondition.apply(current)) {
                paths.add(current);
                if (!exhaustive) {
                    return newArrayList(current);
                }
            }

            List<N> neighbours = neighbourFunction.apply(current)
                    .stream().filter(node -> {
                        if (exhaustive) {
                            return seen.getOrDefault(node, MAX_VALUE) > current.distance();
                        } else {
                            return !seen.containsKey(node);
                        }
                    })
                    .toList();

            toVisit.addAll(neighbours);
            neighbours.forEach(node -> seen.put(node, node.distance()));
        }

        return paths;
    }

    @With
    public record Node(Point2D point, Direction direction, long distance, Node previous) implements HasDistance {
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

            Node node = (Node) o;

            if (point.row() != node.point.row()) return false;
            if (point.col() != node.point.col()) return false;
            return direction == node.direction;
        }

        @Override
        public int hashCode() {
            int result = (int) point.row();
            result = (int) (151 * result + point.col());
            result = 151 * result + (direction == null ? 0 : direction.ordinal());
            return result;
        }
    }

    public interface HasDistance {
        long distance();
    }

    @With
    public record PointWithLabel(Point2D point2D, char label) {
    }

}
