package Optimizer.Metrics;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.tuple.Pair;

public class Convergence {
    private List<Double> bestFitnessPerIteration;// Best fitness value per each Iteration
    private double optimalSolution;
    public static void main(String[] args) {
        List<Double> bestFitnessPerIteration = Arrays.asList(150.0, 120.0, 110.0, 105.0, 101.0, 100.5, 100.1);
        double optimalSolution = 100.0;

        Convergence metrics = new Convergence(bestFitnessPerIteration, optimalSolution);

        System.out.println("Convergence Speed: " + metrics.calculateConvergenceSpeed());
        System.out.println("Mean Absolute Error: " + metrics.calculateMeanAbsoluteError());
        System.out.println("Success Rate: " + metrics.calculateSuccessRate() * 100 + "%");
    }
    public Convergence(List<Double> bestFitnessPerIteration, double optimalSolution) {
        this.bestFitnessPerIteration = bestFitnessPerIteration;
        this.optimalSolution = optimalSolution;
    }

    // Compute Convergence Speed: Number of iterations required to reach within 5% of the optimal solution
    public int calculateConvergenceSpeed() {
        for (int i = 0; i < bestFitnessPerIteration.size(); i++) {
            if (Math.abs( bestFitnessPerIteration.get(i)) <= UpperLower().getLeft()&& Math.abs( bestFitnessPerIteration.get(i)) >=UpperLower().getRight() ) {
                return i + 1; // Return the iteration where the threshold is met
            }
        }
        return bestFitnessPerIteration.size(); // If threshold is never met, return total iterations
    }

    // Compute Mean Absolute Error (MAE)
    public double calculateMeanAbsoluteError() {
        List<Double> absoluteErrors = bestFitnessPerIteration.stream()
                .map(value -> Math.abs(value - optimalSolution))
                .collect(Collectors.toList());

        return absoluteErrors.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);
    }

    // Compute Success Rate: Percentage of iterations where solution is within 5% of the optimal
    public double calculateSuccessRate() {
    	
    
    	
        long successCount = bestFitnessPerIteration.stream()
                .filter(value -> Math.abs(value) <= UpperLower().getLeft() && Math.abs(value)>=UpperLower().getRight())
                .count();
       // System.out.println("successCount "+successCount);
        return (double) successCount / bestFitnessPerIteration.size();
    }
    
    public Pair<Double,Double> UpperLower(){
    	double upper= (Math.abs(optimalSolution)*0.05)+Math.abs(optimalSolution);
    	double lower=Math.abs(optimalSolution)-(Math.abs(optimalSolution)*0.05);

    	if(optimalSolution!=0)
    	return Pair.of(upper, lower);
    	else
    	return Pair.of(0.05, -0.05);
    }
}
