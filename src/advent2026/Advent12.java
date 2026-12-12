package advent2026;

import lombok.AllArgsConstructor;
import lombok.Data;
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
import java.util.stream.Collectors;

import static com.google.common.collect.Lists.newArrayList;
import static com.google.common.collect.Maps.newHashMap;
import static java.lang.Long.MAX_VALUE;
import static java.util.Comparator.comparingLong;
import static util.Direction.*;
import static util.InputUtils.get2DPoints;
import static util.InputUtils.readDoubleNewlineBlocks;
import static util.Util2D.getPaths;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent12 {
    // https://adventofcode.com/2026/day/11

    public Long runP1(String file) {
        List<String> input = readDoubleNewlineBlocks(file).stream()
                .filter(string -> !string.isBlank())
                .toList();

        Map<String, Room> rooms = newHashMap();
        String roomLabel = null;
        for (String currentLine : input) {
            if (currentLine.contains("Room")) {
                roomLabel = currentLine.split("\"")[1];
                rooms.put(roomLabel, new Room(roomLabel, newArrayList(), newArrayList(), null));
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

        Map<String, RoomPaths> levelPaths = newHashMap();
        // process layer 0
        for (Room room : rooms.values()) {
            room.processPaths();
            levelPaths.put(room.getName(), room.getRoomPaths());
        }

        for (int level = 1; level <= 8; level++) {
            Map<String, RoomPaths> next = newHashMap();
            for (Room room : rooms.values()) {
                next.put(room.getName(), room.getDistanceRecursive(levelPaths));
            }
            levelPaths = next;
        }

        return rooms.get("T")
                .getDistanceRecursive(levelPaths)
                .left_right();
    }

    @Data
    @AllArgsConstructor
    static final class Room {
        private String name;
        private List<String> recursive;
        private List<String> tiles;
        private RoomPaths roomPaths;

        public void processPaths() {
            Point2D left = new Point2D(tiles.size() / 2, 0);
            Point2D top = new Point2D(0, tiles.getFirst().length() / 2);
            Point2D right = new Point2D(tiles.size() / 2, tiles.getFirst().length() - 1);
            Point2D bot = new Point2D(tiles.size() - 1, tiles.getFirst().length() / 2);

            Node leftStart = new Node(left, RIGHT, 0, null);
            Node topStart = new Node(top, DOWN, 0, null);
            Node rightStart = new Node(right, LEFT, 0, null);

            Function<Node, Boolean> topEnd = node -> node.point().equals(top);
            Function<Node, Boolean> rightEnd = node -> node.point().equals(right);
            Function<Node, Boolean> botEnd = node -> node.point().equals(bot);

            Set<Point2D> valid = get2DPoints(tiles, '.').stream().collect(Collectors.toSet());
            Function<Node, List<Node>> neighbourFunction = node -> getNeighbours(node, valid);
            Comparator<Node> sorting = comparingLong(Node::distance);

            long left_top = getDistance(leftStart, topEnd, neighbourFunction, sorting);
            long left_right = getDistance(leftStart, rightEnd, neighbourFunction, sorting);
            long left_bot = getDistance(leftStart, botEnd, neighbourFunction, sorting);

            long top_right = getDistance(topStart, rightEnd, neighbourFunction, sorting);
            long top_bot = getDistance(topStart, botEnd, neighbourFunction, sorting);

            long right_bot = getDistance(rightStart, botEnd, neighbourFunction, sorting);

            roomPaths = new RoomPaths(left_top, left_right, left_bot, top_right, top_bot, right_bot);
        }

        private static long getDistance(Node start, Function<Node, Boolean> end, Function<Node, List<Node>> neighbourFunction, Comparator<Node> sorting) {
            List<Node> paths = getPaths(start, end, neighbourFunction, sorting, false);
            if (paths.isEmpty()) {
                return MAX_VALUE;
            }
            return paths.getFirst().distance();
        }

        RoomPaths getDistanceRecursive(Map<String, RoomPaths> initialRoomMap) {
            Point2D left = new Point2D(recursive.size() / 2, 0);
            Point2D top = new Point2D(0, recursive.getFirst().length() / 2);
            Point2D right = new Point2D(recursive.size() / 2, recursive.getFirst().length() - 1);
            Point2D bot = new Point2D(recursive.size() - 1, recursive.getFirst().length() / 2);

            Node leftStart = new Node(left, RIGHT, 0, null);
            Node topStart = new Node(top, DOWN, 0, null);
            Node rightStart = new Node(right, LEFT, 0, null);

            Function<RecursiveNode, Boolean> topEnd = rn -> rn.node.point().equals(top);
            Function<RecursiveNode, Boolean> rightEnd = rn -> rn.node.point().equals(right);
            Function<RecursiveNode, Boolean> botEnd = rn -> rn.node.point().equals(bot);

            Map<Point2D, RoomPaths> nestedRooms = getNestedRooms(initialRoomMap);
            Function<RecursiveNode, List<RecursiveNode>> neighbourFunction = node -> getNeighboursRecursive(node, nestedRooms);
            Comparator<RecursiveNode> sorting = comparingLong(RecursiveNode::distance);

            RecursiveNode fromLeft = new RecursiveNode(leftStart, nestedRooms.get(left));
            RecursiveNode fromTop = new RecursiveNode(topStart, nestedRooms.get(top));
            RecursiveNode fromRight = new RecursiveNode(rightStart, nestedRooms.get(right));
            return new RoomPaths(
                    crossRoom(fromLeft, topEnd, neighbourFunction, sorting),
                    crossRoom(fromLeft, rightEnd, neighbourFunction, sorting),
                    crossRoom(fromLeft, botEnd, neighbourFunction, sorting),
                    crossRoom(fromTop, rightEnd, neighbourFunction, sorting),
                    crossRoom(fromTop, botEnd, neighbourFunction, sorting),
                    crossRoom(fromRight, botEnd, neighbourFunction, sorting)
            );
        }

        private long crossRoom(RecursiveNode start,
                               Function<RecursiveNode, Boolean> end,
                               Function<RecursiveNode, List<RecursiveNode>> neighbourFunction,
                               Comparator<RecursiveNode> sorting) {
            long best = MAX_VALUE;

            List<RecursiveNode> paths = getPaths(start, end, neighbourFunction, sorting, true);
            for (RecursiveNode node : paths) {
                Direction entry = node.node.direction().opposite();
                Direction exitSide = node.node.point().outerEdge(recursive.size() - 1);
                if (entry == exitSide) {
                    continue;
                }

                long collapsedDistance = node.roomPaths.getCollapsedDistance(entry, exitSide);
                if (collapsedDistance != MAX_VALUE) {
                    best = Math.min(best, node.node.distance() + collapsedDistance);
                }
            }
            return best;
        }

        Map<Point2D, RoomPaths> getNestedRooms(Map<String, RoomPaths> currentLevel) {
            Map<Point2D, RoomPaths> result = newHashMap();
            for (int row = 0; row < recursive.size(); row++) {
                String line = recursive.get(row);
                for (int col = 0; col < line.length(); col++) {
                    String roomLabel = String.valueOf(line.charAt(col));
                    RoomPaths roomPaths = currentLevel.get(roomLabel);
                    result.put(new Point2D(row, col), roomPaths);
                }
            }
            return result;
        }

        @Override
        public String toString() {
            return "Room{" + name + ',' + roomPaths + '}';
        }
    }

    record RecursiveNode(Node node, RoomPaths roomPaths) implements HasDistance {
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

            if (hasLeft && hasTop) return left_top;
            if (hasLeft && hasRight) return left_right;
            if (hasLeft) return left_bot;
            if (hasTop && hasRight) return top_right;
            if (hasTop) return top_bot;
            return right_bot;
        }

        boolean canEnter(Direction from) {
            return switch (from) {
                case UP -> left_top < MAX_VALUE || top_bot < MAX_VALUE || top_right < MAX_VALUE;
                case RIGHT -> right_bot < MAX_VALUE || left_right < MAX_VALUE || top_right < MAX_VALUE;
                case DOWN -> left_bot < MAX_VALUE || top_bot < MAX_VALUE || right_bot < MAX_VALUE;
                case LEFT -> left_top < MAX_VALUE || left_right < MAX_VALUE || left_bot < MAX_VALUE;
            };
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
        Direction entry = current.node.direction().opposite();
        if (exit == entry) {
            return null;
        }

        long distanceInside = current.roomPaths.getCollapsedDistance(entry, exit);
        if (distanceInside == MAX_VALUE) {
            return null;
        }

        Point2D neighbour = current.node.point().neighbour(exit);
        RoomPaths neighbourPaths = valid.get(neighbour);
        if (neighbourPaths == null || !neighbourPaths.canEnter(exit.opposite())) {
            return null;
        }

        long distance = current.node.distance() + distanceInside + 1;
        return new RecursiveNode(new Node(neighbour, exit, distance, current.node), neighbourPaths);
    }
}
