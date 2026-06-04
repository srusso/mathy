package net.sr89.mathy.comp;

import net.sr89.mathy.obj.MutableSquareMatrix;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Inspired by the note at page 175 in Linear Algebra Done Right (4th edition) by Sheldon Axler
 */
public class CommutativeMatrices {
    public long countCommutativeMatrices(final int matrixSize, final int minValue, final int maxValue) {
        final var matrixCount = Math.powExact((maxValue - minValue + 1), matrixSize * matrixSize);
        final var forPercCalculations = matrixCount * 2000;
        final var combinations = matrixCount * matrixCount;

        final var commutativity = new CommutativityCheck(matrixSize);

        final var commutativePairs = new AtomicLong();
        final var nonCommutativePairs = new AtomicLong();

        new MutableSquareMatrix(matrixSize).generateAll(minValue, maxValue, a -> {
            new MutableSquareMatrix(matrixSize).generateAll(minValue, maxValue, b -> {
                if(commutativity.check(a, b)) {
                    commutativePairs.incrementAndGet();
                } else {
                    nonCommutativePairs.incrementAndGet();
                }

                if ((commutativePairs.get() + nonCommutativePairs.get()) % forPercCalculations == 0) {
                    System.out.println(cutToTwoDecimalDigits((commutativePairs.get() + nonCommutativePairs.get()) * 100.0 / combinations)  + "% done");
                }
            });
        });

        return commutativePairs.get();
    }

    private static String cutToTwoDecimalDigits(double v) {
        return String.format("%.2f", v);
    }

    private static class CommutativityCheck {
        private final MutableSquareMatrix ab;
        private final MutableSquareMatrix ba;

        public CommutativityCheck(int matrixSize) {
            this.ab = new MutableSquareMatrix(matrixSize);
            this.ba = new MutableSquareMatrix(matrixSize);
        }

        public boolean check(MutableSquareMatrix a, MutableSquareMatrix b) {
            a.mult(b, ab);
            b.mult(a, ba);
            return ab.equals(ba);
        }
    }
}
