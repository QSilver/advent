package advent2026;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Advent5Test {
    private final Advent5 underTest = new Advent5();

    @Test
    void testPart1() {
        Long run = underTest.runP1("advent2026/advent5_ex1.in");
        assertEquals(4268, run);
    }

    @Test
    void runPart1() {
        Long run = underTest.runP1("advent2026/advent5.in");
        System.out.println(run);
    }

    @Test
    void testPart2() {
        Long run = underTest.runP2("advent2026/advent5_ex1.in");
        assertEquals(35332647, run);
    }

    @Test
    void runPart2() {
        Long run = underTest.runP2("advent2026/advent5.in");
        System.out.println(run);
    }
}