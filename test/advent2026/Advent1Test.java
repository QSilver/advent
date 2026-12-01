package advent2026;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Advent1Test {
    private final Advent1 underTest = new Advent1();

    @Test
    void testPart1() {
        Long run = underTest.runP1("advent2026/advent1_ex1.in");
        assertEquals(186276, run);
    }

    @Test
    void runPart1() {
        Long run = underTest.runP1("advent2026/advent1.in");
        System.out.println(run);
    }

    @Test
    void testPart2() {
        Long run = underTest.runP2("advent2026/advent1_ex1.in");
        assertEquals(193050, run);
    }

    @Test
    void runPart2() {
        Long run = underTest.runP2("advent2026/advent1.in");
        System.out.println(run);
    }
}