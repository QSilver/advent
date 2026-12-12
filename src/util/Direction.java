package util;

import lombok.experimental.ExtensionMethod;

import java.util.stream.Stream;

@ExtensionMethod(Extensions.class)
public enum Direction {
    UP, RIGHT, DOWN, LEFT;

    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case RIGHT -> LEFT;
            case DOWN -> UP;
            case LEFT -> RIGHT;
        };
    }

    public static Stream<Direction> stream() {
        return Direction.values().stream();
    }

    public Direction clockwise() {
        Direction[] values = Direction.values();
        int next = (this.ordinal() + 1) % values.length;
        return values[next];
    }

    public Direction counterclockwise() {
        Direction[] values = Direction.values();
        int next = (this.ordinal() - 1) % values.length;
        return values[next >= 0 ? next : next + values.length];
    }

    public char toChar() {
        switch (this) {
            case UP -> {
                return '^';
            }
            case RIGHT -> {
                return '>';
            }
            case DOWN -> {
                return 'v';
            }
            case LEFT -> {
                return '<';
            }
        }
        throw new RuntimeException("Impossible Direction");
    }

    public Direction fromChar(char c) {
        switch (c) {
            case '<' -> {
                return LEFT;
            }
            case 'v' -> {
                return DOWN;
            }
            case '>' -> {
                return RIGHT;
            }
            case '^' -> {
                return UP;
            }
            default -> throw new RuntimeException("Unknown Character");
        }
    }
}
