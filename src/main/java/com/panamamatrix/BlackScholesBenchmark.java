package com.panamamatrix;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;
import java.util.Arrays;

public class BlackScholesBenchmark {

    private static final VectorSpecies<Float> SPECIES =
            FloatVector.SPECIES_256;

    private static final int SIZE = 1_000_000;
    private static final int WARMUP = 5;
    private static final int RUNS = 10;

    private static final float[] stockPrices = new float[SIZE];
    private static final float[] strikePrices = new float[SIZE];
    private static final float[] scalarPrices = new float[SIZE];
    private static final float[] vectorPrices = new float[SIZE];

    private static final float rateFactor = 0.07f;
    private static final float sigmaRootT = 0.20f;
    private static final float discountFactor =
            (float) Math.exp(-0.05f);

    private static volatile float resultCheck;

    private static void scalarPricing() {

        for (int i = 0; i < SIZE; i++) {

            float stock = stockPrices[i];
            float strike = strikePrices[i];

            float d1 = ((float) Math.log(stock / strike) + rateFactor)
                    / sigmaRootT;

            float d2 = d1 - sigmaRootT;

            float probability1 =
                    1.0f / (1.0f + (float) Math.exp(-1.702f * d1));

            float probability2 =
                    1.0f / (1.0f + (float) Math.exp(-1.702f * d2));

            scalarPrices[i] = stock * probability1
                    - strike * discountFactor * probability2;
        }

        resultCheck = scalarPrices[SIZE - 1];
    }

    private static void vectorPricing() {

        FloatVector one = FloatVector.broadcast(SPECIES, 1.0f);
        FloatVector rate = FloatVector.broadcast(SPECIES, rateFactor);
        FloatVector sigma = FloatVector.broadcast(SPECIES, sigmaRootT);
        FloatVector discount =
                FloatVector.broadcast(SPECIES, discountFactor);

        int i = 0;

        for (; i < SPECIES.loopBound(SIZE); i += SPECIES.length()) {

            FloatVector stock =
                    FloatVector.fromArray(SPECIES, stockPrices, i);

            FloatVector strike =
                    FloatVector.fromArray(SPECIES, strikePrices, i);

            FloatVector logRatio = stock.div(strike)
                    .lanewise(VectorOperators.LOG);

            FloatVector d1 = logRatio.add(rate).div(sigma);
            FloatVector d2 = d1.sub(sigma);

            FloatVector probability1 = one.div(
                    one.add(d1.mul(-1.702f)
                    .lanewise(VectorOperators.EXP))
            );

            FloatVector probability2 = one.div(
                    one.add(d2.mul(-1.702f)
                    .lanewise(VectorOperators.EXP))
            );

            FloatVector callPrice = stock.mul(probability1)
                    .sub(strike.mul(discount).mul(probability2));

            callPrice.intoArray(vectorPrices, i);
        }

        for (; i < SIZE; i++) {

            float stock = stockPrices[i];
            float strike = strikePrices[i];

            float d1 = ((float) Math.log(stock / strike) + rateFactor)
                    / sigmaRootT;

            float d2 = d1 - sigmaRootT;

            float probability1 =
                    1.0f / (1.0f + (float) Math.exp(-1.702f * d1));

            float probability2 =
                    1.0f / (1.0f + (float) Math.exp(-1.702f * d2));

            vectorPrices[i] = stock * probability1
                    - strike * discountFactor * probability2;
        }

        resultCheck = vectorPrices[SIZE - 1];
    }

    private static double measure(boolean vectorized) {

        long start = System.nanoTime();

        if (vectorized) {
            vectorPricing();
        } else {
            scalarPricing();
        }

        return (System.nanoTime() - start) / 1_000_000.0;
    }

    public static void main(String[] args) {

        for (int i = 0; i < SIZE; i++) {
            stockPrices[i] = 100.0f + (i % 20);
            strikePrices[i] = 100.0f;
        }

        for (int i = 0; i < WARMUP; i++) {
            scalarPricing();
            vectorPricing();
        }

        double[] scalarTimes = new double[RUNS];
        double[] vectorTimes = new double[RUNS];

        for (int i = 0; i < RUNS; i++) {
            scalarTimes[i] = measure(false);
            vectorTimes[i] = measure(true);
        }

        double scalarAverage = Arrays.stream(scalarTimes).average().orElse(0);
        double vectorAverage = Arrays.stream(vectorTimes).average().orElse(0);

        System.out.println("Black-Scholes Benchmark");
        System.out.println("Options: " + SIZE);
        System.out.println("Warm-up rounds: " + WARMUP);
        System.out.println("Benchmark runs: " + RUNS);
        System.out.println("Scalar Average: " + scalarAverage + " ms");
        System.out.println("Vector Average: " + vectorAverage + " ms");
        System.out.println("Speedup: " + scalarAverage / vectorAverage + "x");
        System.out.println("Scalar Price: " + scalarPrices[0]);
        System.out.println("Vector Price: " + vectorPrices[0]);
    }
}