package com.panamamatrix;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

public class BlackScholesVectorized {

    private static final VectorSpecies<Float> SPECIES =
            FloatVector.SPECIES_256;

    public static void main(String[] args) {

        int size = 1_000_000;

        float[] stockPrices = new float[size];
        float[] strikePrices = new float[size];
        float[] optionPrices = new float[size];

        for (int i = 0; i < size; i++) {
            stockPrices[i] = 100.0f + (i % 20);
            strikePrices[i] = 100.0f;
        }

        float riskFreeRate = 0.05f;
        float volatility = 0.20f;
        float timeToMaturity = 1.0f;

        float sigmaRootT =
                volatility * (float) Math.sqrt(timeToMaturity);

        float rateFactor =
                (riskFreeRate + 0.5f * volatility * volatility)
                * timeToMaturity;

        float discountFactor =
                (float) Math.exp(-riskFreeRate * timeToMaturity);

        FloatVector one = FloatVector.broadcast(SPECIES, 1.0f);
        FloatVector half = FloatVector.broadcast(SPECIES, 0.5f);
        FloatVector rate = FloatVector.broadcast(SPECIES, rateFactor);
        FloatVector sigma = FloatVector.broadcast(SPECIES, sigmaRootT);
        FloatVector discount = FloatVector.broadcast(SPECIES, discountFactor);

        long startTime = System.nanoTime();

        int i = 0;

        for (; i < SPECIES.loopBound(size); i += SPECIES.length()) {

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

            callPrice.intoArray(optionPrices, i);
        }

        for (; i < size; i++) {

            float stock = stockPrices[i];
            float strike = strikePrices[i];

            float d1 = ((float) Math.log(stock / strike) + rateFactor)
                    / sigmaRootT;

            float d2 = d1 - sigmaRootT;

            float probability1 =
                    1.0f / (1.0f + (float) Math.exp(-1.702f * d1));

            float probability2 =
                    1.0f / (1.0f + (float) Math.exp(-1.702f * d2));

            optionPrices[i] = stock * probability1
                    - strike * discountFactor * probability2;
        }

        long endTime = System.nanoTime();

        System.out.println("Black-Scholes Vectorized Pricing");
        System.out.println("Options: " + size);
        System.out.println("Vector Species: " + SPECIES);
        System.out.println("First Option Price: " + optionPrices[0]);
        System.out.println("Execution Time: "
                + (endTime - startTime) / 1_000_000.0 + " ms");
    }
}