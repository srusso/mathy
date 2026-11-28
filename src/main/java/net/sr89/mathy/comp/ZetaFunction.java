package net.sr89.mathy.comp;

import org.apache.commons.numbers.complex.Complex;

import java.math.BigInteger;

/**
 * Approximates the analytic continuation of the Riemann zeta function, which is defined everywhere except at s = 1.
 * <p>
 * Based on the first 1000 terms of Hasse's formula:
 * <pre>
 * eta(s)  = sum (n >= 0) 1/2^(n+1) * sum (k = 0..n) (-1)^k * C(n,k) * (k+1)^(-s)
 * zeta(s) = eta(s) / (1 - 2^(1-s))
 * </pre>
 */
public class ZetaFunction {
    private static final int TERMS = 1000;

    // the number of terms isn't enough to approximate zeta for larger imaginary parts
    private static final double MAX_IMAGINARY_PART = 400;

    // points used to approximate zeta where 1 - 2^(1-s) is too close to 0
    private static final int CIRCLE_POINTS = 16;
    private static final double CIRCLE_RADIUS = 0.25;

    private static final double[] WEIGHTS = weights();

    // Lanczos approximation, g = 7
    private static final double LANCZOS_G = 7;
    private static final double[] LANCZOS = {
            0.99999999999980993, 676.5203681218851, -1259.1392167224028, 771.32342877765313, -176.61502916214059,
            12.507343278686905, -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7
    };

    public Complex calculate(final Complex s) {
        if (!s.isFinite() || (s.real() == 1 && s.imag() == 0)) {
            throw new IllegalArgumentException("Zeta is not defined at s = " + s);
        }
        if (Math.abs(s.imag()) > MAX_IMAGINARY_PART) {
            throw new IllegalArgumentException("The imaginary part of s must be between -" + MAX_IMAGINARY_PART
                    + " and " + MAX_IMAGINARY_PART + ", got s = " + s);
        }

        return s.real() < -1 ? functionalEquation(s) : hasse(s);
    }

    private static Complex hasse(Complex s) {
        // how far s is from the closest zero of 1 - 2^(1-s), i.e. 1 + 2*pi*i*k/ln(2)
        final double gap = 2 * Math.PI / Math.log(2);
        final double k = Math.rint(s.imag() / gap);
        final double distance = Math.hypot(s.real() - 1, s.imag() - k * gap);

        // k = 0 is the pole of zeta, the others are removable singularities
        if (k != 0 && distance < CIRCLE_RADIUS / 2) {
            return averageAround(Complex.ofCartesian(1, k * gap), s);
        }

        return etaQuotient(s);
    }

    /**
     * Cauchy's integral formula: the value of an analytic function inside a circle is determined by the values on it.
     * The integral, approximated by N points, is normalised by the same approximation for the constant function 1.
     */
    private static Complex averageAround(Complex center, Complex s) {
        var sum = Complex.ZERO;
        var norm = Complex.ZERO;

        for (int j = 0; j < CIRCLE_POINTS; j++) {
            final var offset = Complex.ofPolar(CIRCLE_RADIUS, 2 * Math.PI * j / CIRCLE_POINTS);
            final var point = center.add(offset);
            final var weight = offset.divide(point.subtract(s));

            sum = sum.add(etaQuotient(point).multiply(weight));
            norm = norm.add(weight);
        }

        return sum.divide(norm);
    }

    private static Complex etaQuotient(Complex s) {
        return eta(s).divide(Complex.ONE.subtract(power(2, Complex.ONE.subtract(s))));
    }

    private static Complex eta(Complex s) {
        final var exponent = s.negate();
        var sum = Complex.ZERO;

        for (int k = TERMS - 1; k >= 0; k--) {
            final var term = power(k + 1, exponent).multiply(WEIGHTS[k]);
            sum = k % 2 == 0 ? sum.add(term) : sum.subtract(term);
        }

        return sum;
    }

    /**
     * Swapping the two sums in Hasse's formula, (-1)^k * (k+1)^(-s) is multiplied by sum (n = k..TERMS-1) C(n,k) / 2^(n+1),
     * which is the same as sum (j = k+1..TERMS) C(TERMS,j) / 2^TERMS.
     * All weights are between 0 and 1, while calculating the inner sums directly would add and subtract numbers as big
     * as C(999,499), leaving nothing but rounding errors.
     */
    private static double[] weights() {
        final var weights = new double[TERMS];
        var binomial = BigInteger.ONE;
        var tail = BigInteger.ZERO;

        for (int j = TERMS; j >= 1; j--) {
            tail = tail.add(binomial);
            weights[j - 1] = Math.scalb(tail.doubleValue(), -TERMS);
            binomial = binomial.multiply(BigInteger.valueOf(j)).divide(BigInteger.valueOf(TERMS - j + 1));
        }

        return weights;
    }

    /**
     * zeta(s) = 2^s * pi^(s-1) * sin(pi*s/2) * gamma(1-s) * zeta(1-s)
     * <p>
     * Used when the real part is negative, because the terms of Hasse's formula become too big.
     */
    private static Complex functionalEquation(Complex s) {
        final var sin = sinHalfPi(s);
        if (sin.real() == 0 && sin.imag() == 0) {
            return Complex.ZERO;
        }

        final var reflected = Complex.ONE.subtract(s);

        // 2^s * pi^(s-1) * gamma(1-s), using logarithms because the single factors can overflow
        final var logFactor = s.multiply(Math.log(2))
                .subtract(reflected.multiply(Math.log(Math.PI)))
                .add(logGamma(reflected));

        final var result = logFactor.exp().multiply(sin).multiply(hasse(reflected));
        if (!result.isFinite()) {
            throw new ArithmeticException("Zeta is too big to be represented at s = " + s);
        }

        return result;
    }

    /**
     * sin(pi*s/2), removing multiples of pi first so that it's exactly 0 when s is an even integer
     */
    private static Complex sinHalfPi(Complex s) {
        final double q = Math.rint(s.real() / 2);
        final var sin = Complex.ofCartesian(s.real() - 2 * q, s.imag()).multiply(Math.PI / 2).sin();
        return q % 2 == 0 ? sin : sin.negate();
    }

    private static Complex logGamma(Complex z) {
        final var x = z.subtract(1);
        var series = Complex.ofCartesian(LANCZOS[0], 0);

        for (int i = 1; i < LANCZOS.length; i++) {
            series = series.add(Complex.ofCartesian(LANCZOS[i], 0).divide(x.add(i)));
        }

        final var t = x.add(LANCZOS_G + 0.5);
        return x.add(0.5).multiply(t.log())
                .subtract(t)
                .add(series.log())
                .add(0.5 * Math.log(2 * Math.PI));
    }

    private static Complex power(int base, Complex exponent) {
        final double log = Math.log(base);
        return Complex.ofCartesian(exponent.real() * log, exponent.imag() * log).exp();
    }
}
