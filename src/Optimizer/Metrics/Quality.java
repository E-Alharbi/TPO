package Optimizer.Metrics;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Quality {
    private List<Double> fitnessValues; //Best fitness per Iteration
    private double optimalSolution;

    public static void main(String[] args) {
        List<Double> fitnessValues = Arrays.asList(105.0, 98.5, 102.3, 100.2, 99.7);
        double optimalSolution = 100.0;

        Quality metrics = new Quality(fitnessValues, optimalSolution);

        System.out.println("Absolute Error: " + metrics.calculateAbsoluteError());
        System.out.println("Relative Error: " + metrics.calculateRelativeError());
        System.out.println("Mean Absolute Error: " + metrics.calculateMeanAbsoluteError());
        System.out.println("Standard Deviation: " + metrics.calculateStandardDeviation());
        System.out.println("Success Rate: " + metrics.calculateSuccessRate() * 100 + "%");
    }

    public Quality(List<Double> fitnessValues, double optimalSolution) {
        this.fitnessValues = fitnessValues;
        this.optimalSolution = optimalSolution;
    }

    // Absolute Error (AE)
    public List<Double> calculateAbsoluteError() {
        return fitnessValues.stream()
                .map(value -> Math.abs(value - optimalSolution))
                .collect(Collectors.toList());
    }

    // Relative Error (RE)
    public List<Double> calculateRelativeError() {
        return fitnessValues.stream()
                .map(value -> Math.abs(value - optimalSolution) / Math.abs(optimalSolution))
                .collect(Collectors.toList());
    }

    // Mean Absolute Error (MAE)
    public double calculateMeanAbsoluteError() {
        return calculateAbsoluteError().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);
    }

    // Standard Deviation
    public double calculateStandardDeviation() {
        double mean = fitnessValues.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = fitnessValues.stream()
                .mapToDouble(value -> Math.pow(value - mean, 2))
                .average()
                .orElse(0);
        return Math.sqrt(variance);
    }

    // Success Rate (within 5% threshold of optimal)
    public double calculateSuccessRate() {
        double threshold = 0.05 * optimalSolution;
        long successCount = fitnessValues.stream()
                .filter(value -> Math.abs(value - optimalSolution) <= threshold)
                .count();
        return (double) successCount / fitnessValues.size();
    }
}
