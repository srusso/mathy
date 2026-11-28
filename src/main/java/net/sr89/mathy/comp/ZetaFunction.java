package net.sr89.mathy.comp;

import org.apache.commons.numbers.complex.Complex;

/**
 * Approximates the Riemann zeta function by summing the first terms of its series: 1/1^s + 1/2^s + 1/3^s + ...
 * <p>
 * The series only converges when the real part of s is greater than 1, and it converges slowly when it's close to 1.
 */
public class ZetaFunction {
    private static final int TERMS = 10;

    public Complex calculate(final Complex s) {
        // negated so that NaN is rejected too
        if (!(s.real() > 1)) {
            throw new IllegalArgumentException("The series doesn't converge unless the real part of s is greater than 1, got s = " + s);
        }

        final var exponent = s.negate();
        var sum = Complex.ZERO;

        for (int n = 1; n <= TERMS; n++) {
            sum = sum.add(Complex.ofCartesian(n, 0).pow(exponent));
        }

        return sum;
    }
}
