package advent2026;

import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import util.Direction;
import util.Extensions;
import util.Point2D;
import util.Util2D.Node;
import util.Util2D.PointWithLabel;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.google.common.collect.Lists.newArrayList;
import static java.util.Comparator.comparingLong;
import static util.InputUtils.*;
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
                Function<Node, List<Node>> neighbours = node -> getNeighbours(node, pointWithLabels);
                Comparator<Node> sorting = comparingLong(Node::distance);

                List<Node> paths = getPaths(start, endCondition, neighbours, sorting, false);
                regionSum += (int) paths.getFirst().distance();
            }

            product *= regionSum;
        }

        return product;
    }

    private List<Node> getNeighbours(Node current, Set<PointWithLabel> existing) {
        Set<Point2D> valid = existing.stream().map(PointWithLabel::point2D).collect(Collectors.toSet());
        return Direction.values().stream()
                .map(direction -> new Node(current.point().neighbour(direction), direction, current.distance() + 1, current))
                .filter(node -> valid.contains(node.point()))
                .toList();
    }

    public Long runP2(String file) {
        List<String> list = fileStream(file).toList();


        return -1L;
    }
}
