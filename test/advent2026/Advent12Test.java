package advent2026;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Advent12Test {
    private final Advent12 underTest = new Advent12();

    @Test
    void testPart1() {
        Long run = underTest.runP1("advent2026/advent12_ex1.in");
        assertEquals(19472200, run);
    }

    @Test
    void runPart1() {
        System.out.println(underTest.runP1("advent2026/advent12.in"));
    }
}