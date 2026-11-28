package net.sr89.mathy.comp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RiemannHypothesisTest {
    private final RiemannHypothesis hypothesis = new RiemannHypothesis();

    @Test
    void noZerosBelowTheFirst() {
        assertCounts(0, 14);
    }

    @Test
    void firstZeros() {
        // zeros at 14.13, 21.02, 25.01, 30.42, 32.94, 37.59, 40.92, 43.33, 48.01, 49.77
        assertCounts(1, 15);
        assertCounts(10, 50);
    }

    @Test
    void allZerosUpTo400AreOnTheCriticalLine() {
        assertCounts(202, 400);
    }

    @Test
    void heightOfAZero() {
        assertThrows(ArithmeticException.class, () -> hypothesis.countZerosInStrip(14.134725141734693));
    }

    private void assertCounts(int expected, double height) {
        assertEquals(expected, hypothesis.countZerosOnLine(height));
        assertEquals(expected, hypothesis.countZerosInStrip(height));
    }
}
