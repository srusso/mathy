package net.sr89.mathy.comp;

import org.apache.commons.numbers.complex.Complex;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ZetaFunctionTest {
    private final ZetaFunction zeta = new ZetaFunction();

    @Test
    void regionWhereTheOriginalSeriesConverges() {
        assertZeta(2, 0, Math.PI * Math.PI / 6, 0);
        assertZeta(4, 0, Math.pow(Math.PI, 4) / 90, 0);
    }

    @Test
    void analyticContinuationOnTheRealLine() {
        assertZeta(0.5, 0, -1.4603545088095868, 0);
        assertZeta(0, 0, -0.5, 0);
        assertZeta(-1, 0, -1.0 / 12, 0);
        assertZeta(-3, 0, 1.0 / 120, 0);
        assertZeta(-11, 0, 691.0 / 32760, 0);
    }

    @Test
    void trivialZeros() {
        for (int s = -2; s >= -1000; s -= 2) {
            assertZeta(s, 0, 0, 0);
        }
    }

    @Test
    void nonTrivialZeros() {
        assertZeta(0.5, 14.134725141734693, 0, 0);
        assertZeta(0.5, 21.022039638771555, 0, 0);
        assertZeta(0.5, -14.134725141734693, 0, 0);
    }

    @Test
    void functionalEquationAgreesWithHasseAtTheBoundary() {
        final var hasse = zeta.calculate(Complex.ofCartesian(-1, 5));
        assertZeta(Math.nextDown(-1.0), 5, hasse.real(), hasse.imag());
    }

    @Test
    void removableSingularities() {
        // 1 - 2^(1-s) is 0 here, but zeta is well-behaved
        final double imaginary = 2 * Math.PI / Math.log(2);
        final var left = zeta.calculate(Complex.ofCartesian(1 - 0.2, imaginary));
        final var center = zeta.calculate(Complex.ofCartesian(1, imaginary));
        final var right = zeta.calculate(Complex.ofCartesian(1 + 0.2, imaginary));

        assertEquals((left.real() + right.real()) / 2, center.real(), 0.02);
        assertEquals((left.imag() + right.imag()) / 2, center.imag(), 0.02);
    }

    @Test
    void unsupportedInputs() {
        assertThrows(IllegalArgumentException.class, () -> calculate(1, 0));
        assertThrows(IllegalArgumentException.class, () -> calculate(1, -0.0));
        assertThrows(IllegalArgumentException.class, () -> calculate(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> calculate(0.5, 401));
        assertThrows(ArithmeticException.class, () -> calculate(-501, 0));
    }

    private Complex calculate(double real, double imaginary) {
        return zeta.calculate(Complex.ofCartesian(real, imaginary));
    }

    private void assertZeta(double real, double imaginary, double expectedReal, double expectedImaginary) {
        final var actual = calculate(real, imaginary);
        assertEquals(expectedReal, actual.real(), 1e-11);
        assertEquals(expectedImaginary, actual.imag(), 1e-11);
    }
}
