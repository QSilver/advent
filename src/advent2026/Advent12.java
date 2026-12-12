package advent2026;

import lombok.NonNull;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import util.Direction;
import util.Extensions;
import util.Point2D;
import util.Util2D.HasDistance;
import util.Util2D.Node;

import java.util.*;
import java.util.function.Function;
import java.util.function.ToLongBiFunction;

import static com.google.common.collect.Lists.newArrayList;
import static com.google.common.collect.Maps.newHashMap;
import static java.lang.Long.MAX_VALUE;
import static java.util.Comparator.comparingLong;
import static java.util.stream.Collectors.toMap;
import static util.Direction.*;
import static util.InputUtils.get2DPoints;
import static util.InputUtils.readDoubleNewlineBlocks;
import static util.Util2D.getPaths;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent12 {
    // https://adventofcode.com/2026/day/12
    private static final Comparator<Node> SORTING = comparingLong(Node::distance);
    private static final Comparator<RecursiveNode> SORTING_RN = comparingLong(RecursiveNode::distance);

    public Long runP1(String file) {
        List<String> input = readDoubleNewlineBlocks(file).stream()
                .filter(string -> !string.isBlank())
                .toList();
        Map<String, Room> rooms = parseRooms(input);

        Map<String, RoomPaths> levelPaths = rooms.values().stream().collect(toMap(Room::name, Room::tilePaths));
        for (int level = 1; level <= 8; level++) {
            Map<String, RoomPaths> previous = levelPaths;
            levelPaths = rooms.values().stream()
                    .collect(toMap(Room::name, room -> room.paths(previous)));
        }

        return rooms.get("T")
                .paths(levelPaths)
                .left_right();
    }

    private static @NonNull Map<String, Room> parseRooms(List<String> input) {
        Map<String, Room> rooms = newHashMap();
        String roomLabel = null;
        for (String currentLine : input) {
            if (currentLine.contains("Room")) {
                roomLabel = currentLine.split("\"")[1];
                rooms.put(roomLabel, new Room(roomLabel, newArrayList(), newArrayList()));
                continue;
            }

            Room currentRoom = rooms.get(roomLabel);
            List<String> roomLines = currentLine.split("\n").stream().toList();
            if (currentLine.contains("#")) {
                currentRoom.tiles.addAll(roomLines);
            } else {
                currentRoom.recursive.addAll(roomLines);
            }
        }
        return rooms;
    }

    record Room(String name, List<String> recursive, List<String> tiles) {
        RoomPaths tilePaths() {
            Set<Point2D> valid = new HashSet<>(get2DPoints(tiles, '.'));
            return RoomPaths.compute((from, to) -> cellDistance(door(from), door(to), valid));
        }

        RoomPaths paths(Map<String, RoomPaths> children) {
            Map<Point2D, RoomPaths> grid = nestedRooms(children);
            return RoomPaths.compute((from, to) -> crossRoom(from, to, grid));
        }

        private long cellDistance(Point2D startCoords, Point2D endCoords, Set<Point2D> valid) {
            if (!valid.contains(startCoords)) {
                return MAX_VALUE;
            }

            Node start = new Node(startCoords, null, 0, null);
            Function<Node, Boolean> end = node -> node.point().equals(endCoords);
            Function<Node, List<Node>> neighbourFunction = node -> getNeighbours(node, valid);
            List<Node> paths = getPaths(start, end, neighbourFunction, SORTING, false);
            if (paths.isEmpty()) {
                return MAX_VALUE;
            }
            return paths.getFirst().distance();
        }

        private long crossRoom(Direction from, Direction to, Map<Point2D, RoomPaths> nestedRooms) {
            Point2D startCoord = door(from);
            Point2D endCoord = door(to);
            Node startNode = new Node(startCoord, from.opposite(), 0, null);
            RecursiveNode start = new RecursiveNode(startNode, nestedRooms.get(startCoord));

            Function<RecursiveNode, Boolean> end = rn -> rn.coords().equals(endCoord);
            Function<RecursiveNode, List<RecursiveNode>> neighbourFunction = node -> getNeighboursRecursive(node, nestedRooms);

            long best = MAX_VALUE;
            List<RecursiveNode> paths = getPaths(start, end, neighbourFunction, SORTING_RN, true);
            for (RecursiveNode node : paths) {
                long collapsedDistance = node.roomPaths.getCollapsedDistance(node.entry(), to);
                if (collapsedDistance != MAX_VALUE) {
                    best = Math.min(best, node.node.distance() + collapsedDistance);
                }
            }
            return best;
        }

        private Map<Point2D, RoomPaths> nestedRooms(Map<String, RoomPaths> children) {
            Map<Point2D, RoomPaths> result = newHashMap();
            for (int row = 0; row < recursive.size(); row++) {
                String line = recursive.get(row);
                for (int col = 0; col < line.length(); col++) {
                    result.put(new Point2D(row, col), children.get(String.valueOf(line.charAt(col))));
                }
            }
            return result;
        }

        private Point2D door(Direction side) {
            return switch (side) {
                case UP -> new Point2D(0, tiles.size() / 2);
                case DOWN -> new Point2D(tiles.size() - 1, tiles.size() / 2);
                case LEFT -> new Point2D(tiles.size() / 2, 0);
                case RIGHT -> new Point2D(tiles.size() / 2, tiles.size() - 1);
            };
        }
    }

    record RecursiveNode(Node node, RoomPaths roomPaths) implements HasDistance {
        public Point2D coords() {
            return node.point();
        }

        public Direction entry() {
            return node.direction().opposite();
        }

        @Override
        public long distance() {
            return node.distance();
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof RecursiveNode r && node.equals(r.node);
        }

        @Override
        public int hashCode() {
            return node.hashCode();
        }
    }

    record RoomPaths(long left_top, long left_right, long left_bot, long top_right, long top_bot, long right_bot) {
        public long getCollapsedDistance(Direction from, Direction to) {
            if (from == to) return MAX_VALUE;
            boolean hasLeft = (from == LEFT || to == LEFT);
            boolean hasTop = (from == UP || to == UP);
            boolean hasRight = (from == RIGHT || to == RIGHT);
            boolean hasBot = (from == DOWN || to == DOWN); // technically redundant

            if (hasLeft && hasTop) return left_top;
            if (hasLeft && hasRight) return left_right;
            if (hasLeft && hasBot) return left_bot;
            if (hasTop && hasRight) return top_right;
            if (hasTop && hasBot) return top_bot;
            return right_bot; // hasRight && hasBot
        }

        boolean canEnter(Direction from) {
            return Direction.stream().anyMatch(to -> getCollapsedDistance(from, to) != MAX_VALUE);
        }

        static RoomPaths compute(ToLongBiFunction<Direction, Direction> distanceFunction) {
            return new RoomPaths(
                    distanceFunction.applyAsLong(LEFT, UP),
                    distanceFunction.applyAsLong(LEFT, RIGHT),
                    distanceFunction.applyAsLong(LEFT, DOWN),
                    distanceFunction.applyAsLong(UP, RIGHT),
                    distanceFunction.applyAsLong(UP, DOWN),
                    distanceFunction.applyAsLong(RIGHT, DOWN));
        }
    }

    private static @NonNull List<Node> getNeighbours(Node current, Set<Point2D> valid) {
        return current.point()
                .neighbours4().stream()
                .filter(valid::contains)
                .map(point2D -> new Node(point2D, null, current.distance() + 1, current))
                .toList();
    }

    private static @NonNull List<RecursiveNode> getNeighboursRecursive(RecursiveNode current, Map<Point2D, RoomPaths> valid) {
        return Direction.stream()
                .map(direction -> getNeighbourInDirection(current, valid, direction))
                .filter(Objects::nonNull)
                .toList();
    }

    private static @Nullable RecursiveNode getNeighbourInDirection(RecursiveNode current, Map<Point2D, RoomPaths> valid, Direction exit) {
        if (exit == current.entry()) {
            return null;
        }

        long distanceInside = current.roomPaths.getCollapsedDistance(current.entry(), exit);
        if (distanceInside == MAX_VALUE) {
            return null;
        }

        Point2D neighbour = current.coords().neighbour(exit);
        RoomPaths neighbourPaths = valid.get(neighbour);
        if (neighbourPaths == null || !neighbourPaths.canEnter(exit.opposite())) {
            return null;
        }

        long distance = current.node.distance() + distanceInside + 1;
        return new RecursiveNode(new Node(neighbour, exit, distance, current.node), neighbourPaths);
    }
}
