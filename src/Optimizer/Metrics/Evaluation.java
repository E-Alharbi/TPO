package Optimizer.Metrics;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.tuple.Pair;
import org.uma.jmetal.solution.IntegerSolution;

import Optimizer.Benchmark.Benchmark;
import Optimizer.Example.BenchmarkProblem;
import Optimizer.Problem.Problem;
import Optimizer.Tool.Tool;
import Optimizer.Util.Txt;
import Optimizer.Util.Util;
import Optimizer.Util.XML;

public class Evaluation {


	File [] GetProblem(File[] RScripts, String ProblemName) {
		//System.out.println("ProblemName: "+ProblemName);
		for(File problem : RScripts) {
			//System.out.println("problem.getName(): "+problem.getName());
			//System.out.println("problem.getName().replaceAll(): "+problem.getName().replaceAll("\\.r", ""));

			if(problem.getName().replaceAll("\\.r", "").equals(ProblemName) && problem.getName().contains(".r")) {
				//System.out.println("here "+problem.getName());

				File  [] benchmark = {problem};
				return benchmark;
			}
		}
		return null;
	}
}
