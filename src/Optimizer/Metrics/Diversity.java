package Optimizer.Metrics;

import java.util.Arrays;
import java.util.List;


public class Diversity {
    private List<Double> populationFitness; //All fitness values from all iterations to track the entire search process (recommended)
    										// or fitness values from the final population to evaluate diversity at the end
    public static void main(String[] args) {
    	 List<Double> populationFitness = Arrays.asList(120.0, 118.0, 110.5, 102.7, 100.8);

    	 Diversity metrics = new Diversity(populationFitness);

         System.out.println("Population Diversity: " + metrics.calculatePopulationDiversity());
         System.out.println("Entropy Diversity: " + metrics.calculateEntropyDiversity());
    }
    public Diversity(List<Double> populationFitness) {
        this.populationFitness = populationFitness;
    }

    // Compute Population Diversity (Euclidean distance from mean)
    public double calculatePopulationDiversity() {
        double meanFitness = populationFitness.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);

        double variance = populationFitness.stream()
                .mapToDouble(value -> Math.pow(value - meanFitness, 2))
                .average()
                .orElse(0);

        return Math.sqrt(variance);
    }

    // Compute Entropy-Based Diversity
    public double calculateEntropyDiversity() {
        double sum = populationFitness.stream().mapToDouble(Double::doubleValue).sum();
        double entropy = 0.0;

        for (double value : populationFitness) {
            double probability = value / sum;
            entropy -= probability * Math.log(probability);
        }

        return entropy;
    }
}

