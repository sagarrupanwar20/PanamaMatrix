
package com.panamamatrix;

import java.util.Random;

public class MonteCarloBaseline {

    public static void main(String[] args) {

        int simulations = 1_000_000;
        double stockPrice = 100.0;
        double strikePrice = 100.0;
        double riskFreeRate = 0.05;
        double volatility = 0.20;
        double timeToMaturity = 1.0;

        double[] randomValues = new double[simulations];
        Random random = new Random(42);

        for (int i = 0; i < simulations; i++) {
            randomValues[i] = random.nextGaussian();
        }

        long startTime = System.nanoTime();

        double payoffSum = 0.0;

        for (int i = 0; i < simulations; i++) {

            double z = randomValues[i];

            double finalStockPrice = stockPrice * Math.exp(
                (riskFreeRate - 0.5 * volatility * volatility) * timeToMaturity
                + volatility * Math.sqrt(timeToMaturity) * z
            );

            double payoff = Math.max(finalStockPrice - strikePrice, 0.0);

            payoffSum += payoff;
        }

        double optionPrice = Math.exp(-riskFreeRate * timeToMaturity)
                * payoffSum / simulations;

        long endTime = System.nanoTime();

        double executionTimeMs = (endTime - startTime) / 1_000_000.0;

        System.out.println("Monte Carlo Scalar Baseline");
        System.out.println("Simulations: " + simulations);
        System.out.println("Call Option Price: " + optionPrice);
        System.out.println("Execution Time: " + executionTimeMs + " ms");
    }
}
