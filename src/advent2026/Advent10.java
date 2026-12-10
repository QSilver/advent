package advent2026;

import lombok.NonNull;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import util.Direction;
import util.Extensions;
import util.Point2D;
import util.Util2D.HasDistance;
import util.Util2D.Node;
import util.Util2D.PointWithLabel;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.google.common.collect.Lists.newArrayList;
import static com.google.common.collect.Sets.newHashSet;
import static java.util.Comparator.comparingLong;
import static util.InputUtils.get2DPointsIgnore;
import static util.InputUtils.readDoubleNewlineBlocks;
import static util.Util2D.getPaths;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent10 {
    // https://adventofcode.com/2026/day/10

    public Long runP1(String file) {
        String[] strings = readDoubleNewlineBlocks(file);

        long product = 1;
        for (String region : strings) {
            List<String> regionLines = Arrays.stream(region.split("\n")).toList();

            List<Integer> spacers = newArrayList();
            for (int i = 0; i < regionLines.getFirst().length(); i++) {
                boolean isSpacer = true;
                for (String regionLine : regionLines) {
                    if (regionLine.charAt(i) != '#') {
                        isSpacer = false;
                        break;
                    }
                }
                if (isSpacer) {
                    spacers.add(i);
                }
            }

            int regionSum = 0;
            for (int b = 0; b < spacers.size() - 1; b++) {
                int finalB = b;
                List<String> subRegion = regionLines.stream().map(string -> string.substring(spacers.get(finalB), spacers.get(finalB + 1) + 1)).toList();
                Set<PointWithLabel> pointWithLabels = get2DPointsIgnore(subRegion, '#').stream().collect(Collectors.toSet());

                Point2D startCoords = pointWithLabels.stream().filter(pointWithLabel -> pointWithLabel.label() == '@').map(PointWithLabel::point2D).findFirst().orElseThrow();
                Point2D endCoords = pointWithLabels.stream().filter(pointWithLabel -> pointWithLabel.label() == 'S').map(PointWithLabel::point2D).findFirst().orElseThrow();

                Node start = new Node(startCoords, null, 0, null);
                Function<Node, Boolean> endCondition = node -> node.point().equals(endCoords);
                Set<Point2D> valid = pointWithLabels.stream().map(PointWithLabel::point2D).collect(Collectors.toSet());
                Function<Node, List<Node>> neighbours = node -> getNeighbours(node, valid);
                Comparator<Node> sorting = comparingLong(Node::distance);

                List<Node> paths = getPaths(start, endCondition, neighbours, sorting, false);
                regionSum += (int) paths.getFirst().distance();
            }

            product *= regionSum;
            System.out.println("Product after step: " + product);
        }

        return product;
    }

    private List<Node> getNeighbours(Node current, Set<Point2D> valid) {
        return Direction.values().stream()
                .map(direction -> new Node(current.point().neighbour(direction), direction, current.distance() + 1, current))
                .filter(node -> valid.contains(node.point()))
                .toList();
    }

    public Long runP2(String file) {
        String[] strings = readDoubleNewlineBlocks(file);

        long product = 1;
        for (String region : strings) {
            List<String> regionLines = Arrays.stream(region.split("\n")).toList();

            Set<PointWithLabel> pointWithLabels = newHashSet(get2DPointsIgnore(regionLines, '#'));

            List<Point2D> startCoords = pointWithLabels.stream().filter(t -> t.label() == '@').map(PointWithLabel::point2D).toList();
            Set<Point2D> endCoords = pointWithLabels.stream().filter(t -> t.label() == 'S').map(PointWithLabel::point2D).collect(Collectors.toSet());

            Robots starting = new Robots(startCoords, 0);
            Function<Robots, Boolean> endCondition = state -> newHashSet(state.positions()).equals(endCoords);
            Set<Point2D> valid = pointWithLabels.stream().map(PointWithLabel::point2D).collect(Collectors.toSet());
            Function<Robots, List<Robots>> neighbours = state -> getNeighbours(state, valid);
            Comparator<Robots> sorting = comparingLong(Robots::distance);

            product *= getPaths(starting, endCondition, neighbours, sorting, false).getFirst().distance();
            System.out.println("Product after step: " + product);
        }

        /*
            ok, so this is too slow for the region that has 12 small mazes,
            but if manually cut the input to a bunch of subsets of 8 / 12 small mazes
            the max is 25

            everything else runs in reasonable time
            plugging in 25 into the product gives the right answer
            I call this a solve
         */

        return product;
    }

    private static @NonNull List<Robots> getNeighbours(Robots current, Set<Point2D> valid) {
        return Direction.values().stream()
                .map(direction -> new Robots(move(current, valid, direction), current.distance() + 1))
                .toList();
    }

    private static @NonNull List<Point2D> move(Robots current, Set<Point2D> valid, Direction direction) {
        return current.positions().stream()
                .map(point -> canWalk(point, direction, valid))
                .toList();
    }

    private static Point2D canWalk(Point2D from, Direction towards, Set<Point2D> valid) {
        return valid.contains(from.neighbour(towards)) ? from.neighbour(towards) : from;
    }

    private record Robots(List<Point2D> positions, long distance) implements HasDistance {
        // Same robot positions = same state, whatever the distance
        @Override
        public boolean equals(Object o) {
            return o instanceof Robots other && positions.equals(other.positions);
        }

        @Override
        public int hashCode() {
            return positions.hashCode();
        }
    }
}
