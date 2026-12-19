package Optimizer.Algorithms.Builder;

import java.lang.reflect.InvocationTargetException;

import org.uma.jmetal.problem.IntegerProblem;
import org.uma.jmetal.problem.IntegerProblem;

import Optimizer.Algorithms.OptimizationAlgorithm;
import Optimizer.Parameter.AlgorithmParameters;

public class GenericAlgorithm extends OptimizationAlgorithm {

	public GenericAlgorithm(IntegerProblem Problem,String AlgorithmName) {
		super(Problem);

		init(Problem,AlgorithmName);

	}
	public GenericAlgorithm(IntegerProblem Problem,String AlgorithmName,String AlgorithmDir) {
		super(Problem);

		try {
			algorithm = new Builder().build(AlgorithmName,AlgorithmDir, Problem,algorithm);
		} catch (ClassNotFoundException | IllegalArgumentException | IllegalAccessException | InstantiationException
				| InvocationTargetException | SecurityException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}


	}

	public GenericAlgorithm() {
		super();

	}
	
	@Override
	public void init(IntegerProblem Problem, String AlgorithmName) {


		try {
			if(AlgorithmParameters.LLMGeneratedClassDir.trim().length()==0)
			algorithm = new Builder().build(AlgorithmName, Problem,algorithm);
			else
			algorithm = new Builder().build(AlgorithmName,AlgorithmParameters.LLMGeneratedClassDir, Problem,algorithm);

		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InstantiationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvocationTargetException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SecurityException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (AlgorithmParameters.getMaxEvaluations(algorithm) == Integer.MAX_VALUE)
			init(Problem,AlgorithmName);

	}

}
