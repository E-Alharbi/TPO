package Optimizer.Metrics;

import java.util.Arrays;
import java.util.List;

public class Robustness {
    private List<Double> bestSolutionsFromMultipleRuns;// Best fitness value from multiple independent runs

    public static void main(String[] args) {
        List<Double> bestSolutionsFromMultipleRuns = Arrays.asList(100.2, 99.8, 100.5, 101.0, 99.9);

        Robustness metrics = new Robustness(bestSolutionsFromMultipleRuns);

        System.out.println("Standard Deviation: " + metrics.calculateStandardDeviation());
        System.out.println("Mean Absolute Deviation (MAD): " + metrics.calculateMeanAbsoluteDeviation());
    }

    public Robustness(List<Double> bestSolutionsFromMultipleRuns) {
        this.bestSolutionsFromMultipleRuns = bestSolutionsFromMultipleRuns;
    }

    // Compute Standard Deviation
    public double calculateStandardDeviation() {
        double mean = bestSolutionsFromMultipleRuns.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);

        double variance = bestSolutionsFromMultipleRuns.stream()
                .mapToDouble(value -> Math.pow(value - mean, 2))
                .average()
                .orElse(0);

        return Math.sqrt(variance);
    }

    // Compute Mean Absolute Deviation (MAD)
    public double calculateMeanAbsoluteDeviation() {
        double mean = bestSolutionsFromMultipleRuns.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);

        return bestSolutionsFromMultipleRuns.stream()
                .mapToDouble(value -> Math.abs(value - mean))
                .average()
                .orElse(0);
    }
}

