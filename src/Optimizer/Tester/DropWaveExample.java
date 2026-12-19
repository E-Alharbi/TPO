package Optimizer.Tester;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Vector;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.xml.sax.SAXException;

import Optimizer.Algorithms.OptimizationAlgorithm;
import Optimizer.Algorithms.Genetic.MultiObjective.ParallelNSGAII;
import Optimizer.Example.DropWaveProblem;
import Optimizer.Parameter.AlgorithmParameters;
import Optimizer.Parameter.Parameter;
import Optimizer.Parameter.Type.ItemGroup;
import Optimizer.Parameter.Type.OptionsSet;
import Optimizer.Problem.Problem;
import Optimizer.Runner.MultiAlgorithmsRunnerMultiThreded;
import Optimizer.Tool.Tool;
import Optimizer.Util.Util;

public class DropWaveExample {

	public static void main(String[] args) throws IllegalAccessException, IllegalArgumentException,
			InvocationTargetException, ParserConfigurationException, TransformerException, NoSuchMethodException,
			SecurityException, SAXException, IOException, InterruptedException {

		

		Problem pro = new Util().ExmpleProblem();

		ParallelNSGAII EA1 = new ParallelNSGAII(pro);

		Vector<OptimizationAlgorithm> Algorithms = new Vector<>();
		Algorithms.add(EA1);

		MultiAlgorithmsRunnerMultiThreded m = new MultiAlgorithmsRunnerMultiThreded(Algorithms, pro);

		m.Run();

	}

}
