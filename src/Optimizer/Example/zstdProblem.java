package Optimizer.Example;

import java.io.File;
import java.io.IOException;

import org.uma.jmetal.solution.IntegerSolution;

import Optimizer.Problem.Problem;
import Optimizer.Tool.Tool;

public class zstdProblem extends Problem {

	public zstdProblem(Tool tool) {
		super(tool);
		// TODO Auto-generated constructor stub
	}

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void evaluate(IntegerSolution solution) {
		Tool zstdtool = new Tool(this.tool);

		zstdtool.SetParametersValueBasedOnOptimizationAlgorithm(solution);
		System.out.println(zstdtool.GetUsingParameters());
		
		//zstdtool.SetNoWorkingPath(true);
		zstdtool.CreateWorkingPath();
		boolean failed = false;
		try {
			zstdtool.Run();
		} catch (IOException e) {

			e.printStackTrace();
			failed = true;
		}
		
		File out = new File(zstdtool.GetWorkingPath(), "out.zst");

		long sizeBytes = -1;
		if (!failed) {
			if (zstdtool.GetErrorLog().trim().length() != 0) {
				System.err.println("zstd stderr: " + zstdtool.GetErrorLog().trim());
				failed = true;
			} else if (!out.isFile() || out.length() == 0) {
				failed = true;
			} else {
				sizeBytes = out.length();
			}
		}

		try {
			zstdtool.RemoveWorkingPath();
		} catch (IOException e) {
			e.printStackTrace();
		}
System.out.println("sizeBytes "+sizeBytes);
		solution.setObjective(0, sizeBytes);
	

}
		
	}


