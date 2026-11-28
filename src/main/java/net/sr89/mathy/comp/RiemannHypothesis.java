package net.sr89.mathy.comp;

import org.apache.commons.numbers.complex.Complex;

/**
 * Numerically checks the Riemann hypothesis for the zeros of zeta with imaginary part between 0 and a given height.
 * <p>
 * If there are as many zeros on the critical line as in the whole critical strip, they are all on the line. This is not
 * a rigorous proof, because the rounding and truncation errors are not bounded.
 */
public class RiemannHypothesis {
    private static final double LINE_STEP = 0.01;
    private static final int STRIP_STEPS = 10_000;

    private final ZetaFunction zeta = new ZetaFunction();

    public static void main() {
        final double height = 400;
        final var hypothesis = new RiemannHypothesis();

        System.out.println("Zeros on the critical line: " + hypothesis.countZerosOnLine(height));
        System.out.println("Zeros in the critical strip: " + hypothesis.countZerosInStrip(height));
    }

    /**
     * Counts the sign changes of Hardy's Z function: each one is a zero on the line. Can miss zeros that are very close
     * to each other, but can't find more than there are.
     */
    public int countZerosOnLine(double height) {
        int count = 0;
        double previous = hardyZ(0);

        final int steps = (int) Math.ceil(height / LINE_STEP);
        for (int i = 1; i <= steps; i++) {
            final double current = hardyZ(height * i / steps);
            if (previous * current < 0) {
                count++;
            }
            previous = current;
        }

        return count;
    }

    /**
     * Counts all the zeros in the strip, with multiplicity, using the Riemann-von Mangoldt formula (which comes from the
     * argument principle): N(T) = 1 + theta(T)/pi + S(T)
     */
    public long countZerosInStrip(double height) {
        final double count = zerosInStrip(height);
        final long rounded = Math.round(count);

        if (Math.abs(count - rounded) > 1e-6) {
            throw new ArithmeticException("Expected an integer number of zeros, got " + count);
        }

        return rounded;
    }

    private double zerosInStrip(double height) {
        return 1 + (theta(height) + argZetaOnLine(height)) / Math.PI;
    }

    /**
     * The argument of zeta(1/2 + iT), followed continuously from 2 + iT. It's already known at 2 + iT: the real part of
     * zeta is always positive where the real part of s is 2, so the argument never leaves (-pi/2, pi/2).
     */
    private double argZetaOnLine(double height) {
        var previous = zeta.calculate(Complex.ofCartesian(2, height));
        double arg = previous.arg();

        for (int i = 1; i <= STRIP_STEPS; i++) {
            final var current = zeta.calculate(Complex.ofCartesian(2 - 1.5 * i / STRIP_STEPS, height));
            final double change = current.divide(previous).arg();

            // also rejects NaN, when there's a zero on the path
            if (!(Math.abs(change) < Math.PI / 4)) {
                throw new ArithmeticException("There is a zero at height " + height + ", or too close to it");
            }

            arg += change;
            previous = current;
        }

        return arg;
    }

    /**
     * A real function with the same absolute value as zeta(1/2 + it)
     */
    double hardyZ(double t) {
        return Complex.ofCartesian(0, theta(t)).exp()
                .multiply(zeta.calculate(Complex.ofCartesian(0.5, t)))
                .real();
    }

    /**
     * Riemann-Siegel theta function
     */
    private static double theta(double t) {
        return ZetaFunction.logGamma(Complex.ofCartesian(0.25, t / 2)).imag() - t / 2 * Math.log(Math.PI);
    }
}
