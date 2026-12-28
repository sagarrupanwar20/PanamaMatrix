package com.panamamatrix;

public class BlackScholesScalar {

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

        long startTime = System.nanoTime();

        for (int i = 0; i < size; i++) {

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

        System.out.println("Black-Scholes Scalar Pricing");
        System.out.println("Options: " + size);
        System.out.println("First Option Price: " + optionPrices[0]);
        System.out.println("Execution Time: "
                + (endTime - startTime) / 1_000_000.0 + " ms");
    }
}