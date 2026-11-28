package net.sr89.mathy.comp;

import org.apache.commons.numbers.complex.Complex;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ZetaFunctionTest {
    private final ZetaFunction zeta = new ZetaFunction();

    @Test
    void sumsTheFirstTenTerms() {
        // 1 + 1/4 + 1/9 + ... + 1/100
        assertComplexEquals(1.5497677311665408, 0, zeta.calculate(Complex.ofCartesian(2, 0)), 1e-12);
    }

    @Test
    void approximatesZetaOnTheRealLine() {
        assertComplexEquals(Math.pow(Math.PI, 4) / 90, 0, zeta.calculate(Complex.ofCartesian(4, 0)), 1e-3);
    }

    @Test
    void complexInput() {
        double real = 0;
        double imaginary = 0;

        // n^-(2+3i) = n^-2 * (cos(3 ln n) - i sin(3 ln n))
        for (int n = 1; n <= 10; n++) {
            real += Math.cos(3 * Math.log(n)) / (n * n);
            imaginary -= Math.sin(3 * Math.log(n)) / (n * n);
        }

        assertComplexEquals(real, imaginary, zeta.calculate(Complex.ofCartesian(2, 3)), 1e-12);
    }

    @Test
    void rejectsInputsForWhichTheSeriesDoesNotConverge() {
        assertThrows(IllegalArgumentException.class, () -> zeta.calculate(Complex.ofCartesian(1, 0)));
        assertThrows(IllegalArgumentException.class, () -> zeta.calculate(Complex.ofCartesian(0.5, 14.134725)));
        assertThrows(IllegalArgumentException.class, () -> zeta.calculate(Complex.ofCartesian(Double.NaN, 0)));
    }

    private static void assertComplexEquals(double real, double imaginary, Complex actual, double delta) {
        assertEquals(real, actual.real(), delta);
        assertEquals(imaginary, actual.imag(), delta);
    }
}
