package Optimizer.Example;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.Vector;

import org.uma.jmetal.solution.IntegerSolution;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.solution.IntegerSolution;

import Optimizer.Parameter.AlgorithmParameters;
import Optimizer.Parameter.Parameter;
import Optimizer.Parameter.Type.ItemGroup;
import Optimizer.Problem.Problem;

import Optimizer.Tool.Tool;
import Optimizer.Util.Util;

public class BenchmarkProblem extends Problem {

	 
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	int toolname=-1;
	public BenchmarkProblem(Tool tool) {
		super(tool);
		toolname=Integer.parseInt(tool.GetName().replaceAll("\\D", ""));
	}

	@Override
	public void evaluate(IntegerSolution solution) {
		
		
		double[]x= new double [solution.getVariables().size()-1];
		ItemGroup opt0 = this.tool.GetNeededOptimizeParameters().get(0)
	            .GetSetOfOptionsType().GetByIndex(0);
		int index=0;
		List<Integer> sol=solution.getVariables().subList(1, solution.getVariables().size());
		for (Integer i : sol) {
		    
		    x[index++] = opt0.GetByIndex(i);
		    
		}
		
		double obj=Double.valueOf(CEC14JNI.eval(toolname, x));
		
		solution.setObjective(0, obj);
		//System.out.println("solution "+solution);
		AlgorithmParameters.Population.add(solution);
		//System.out.println(AlgorithmParameters.Population.size());
		
	}


	

	

}
