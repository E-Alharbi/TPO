package Optimizer.Example;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Vector;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.xml.sax.SAXException;

import Optimizer.Algorithms.OptimizationAlgorithm;
import Optimizer.Algorithms.Genetic.MultiObjective.ParallelNSGAII;
import Optimizer.Algorithms.Genetic.SingleObjective.GA;
import Optimizer.Algorithms.Genetic.SingleObjective.ParallelGA;
import Optimizer.Algorithms.RandomSearch.MultiObjective.RandomSearch;
import Optimizer.Parameter.AlgorithmParameters;
import Optimizer.Parameter.Parameter;
import Optimizer.Parameter.Type.ItemGroup;
import Optimizer.Parameter.Type.OptionsSet;
import Optimizer.Problem.Problem;
import Optimizer.Runner.MultiAlgorithmsRunnerMultiThreded;
import Optimizer.Tool.Tool;

public class zstdRS {

	public static void main(String[] args) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException, SecurityException, ParserConfigurationException, TransformerException, SAXException, IOException {
		
		Tool zstdtool = new Tool("zstd");
		Vector<Parameter> keywords = new Vector<Parameter>();
		keywords.addElement(
				new Parameter("", "/Path/to/zstd", Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
		
		keywords.addElement(new Parameter("-q",  "", Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
		keywords.addElement(new Parameter("-f",  "", Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
		keywords.addElement(new Parameter("-k",  "", Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
		keywords.addElement(new Parameter("-T1", "", Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
		keywords.add(new Parameter("-o", "out.zst", Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
		ItemGroup levelGroup = new ItemGroup();
		for (int i = 1; i <= 19; ++i) levelGroup.add("-" + i);
		System.out.println(levelGroup);
		OptionsSet levelSet = new OptionsSet();
		levelSet.add(levelGroup);
		keywords.addElement(new Parameter("", "-3", Parameter.ParameterType.Compulsory,
		        Parameter.ValueType.SetOfOptions, levelSet, true, false));

		// long-distance matching: one token "--long=24".."--long=30", OPTIONAL
		ItemGroup longGroup = new ItemGroup();
		for (int i = 24; i <= 30; ++i) longGroup.add("--long=" + i);
		System.out.println(longGroup);
		OptionsSet longSet = new OptionsSet();
		longSet.add(longGroup);
		keywords.addElement(new Parameter("", "--long=27", Parameter.ParameterType.Optional,
		        Parameter.ValueType.SetOfOptions, longSet, true, false));

		// strategy: --zstd=strat=1 .. 9 (OPTIONAL)
		ItemGroup stratGroup = new ItemGroup();
		for (int i = 1; i <= 9; ++i) stratGroup.add("--zstd=strat=" + i);
		OptionsSet stratSet = new OptionsSet();
		stratSet.add(stratGroup);
		keywords.addElement(new Parameter("", "--zstd=strat=5", Parameter.ParameterType.Optional,
		        Parameter.ValueType.SetOfOptions, stratSet, true, false));

		// chain log: --zstd=clog=10 .. 28 (OPTIONAL)
		ItemGroup clogGroup = new ItemGroup();
		for (int i = 10; i <= 28; ++i) clogGroup.add("--zstd=clog=" + i);
		OptionsSet clogSet = new OptionsSet();
		clogSet.add(clogGroup);
		keywords.addElement(new Parameter("", "--zstd=clog=16", Parameter.ParameterType.Optional,
		        Parameter.ValueType.SetOfOptions, clogSet, true, false));

		// hash log: --zstd=hlog=10 .. 27 (OPTIONAL)
		ItemGroup hlogGroup = new ItemGroup();
		for (int i = 10; i <= 27; ++i) hlogGroup.add("--zstd=hlog=" + i);
		OptionsSet hlogSet = new OptionsSet();
		hlogSet.add(hlogGroup);
		keywords.addElement(new Parameter("", "--zstd=hlog=17", Parameter.ParameterType.Optional,
		        Parameter.ValueType.SetOfOptions, hlogSet, true, false));

		// search log: --zstd=slog=1 .. 9 (OPTIONAL)
		ItemGroup slogGroup = new ItemGroup();
		for (int i = 1; i <= 9; ++i) slogGroup.add("--zstd=slog=" + i);
		OptionsSet slogSet = new OptionsSet();
		slogSet.add(slogGroup);
		keywords.addElement(new Parameter("", "--zstd=slog=6", Parameter.ParameterType.Optional,
		        Parameter.ValueType.SetOfOptions, slogSet, true, false));

		// minimum match length: --zstd=mml=3 .. 7 (OPTIONAL)
		ItemGroup mmlGroup = new ItemGroup();
		for (int i = 3; i <= 7; ++i) mmlGroup.add("--zstd=mml=" + i);
		OptionsSet mmlSet = new OptionsSet();
		mmlSet.add(mmlGroup);
		keywords.addElement(new Parameter("", "--zstd=mml=4", Parameter.ParameterType.Optional,
		        Parameter.ValueType.SetOfOptions, mmlSet, true, false));

		// target length: --zstd=tlen in {0,16,32,64,128,256,512,1024,4096} (OPTIONAL)
		int[] tlens = {0, 16, 32, 64, 128, 256, 512, 1024, 4096};
		ItemGroup tlenGroup = new ItemGroup();
		for (int t : tlens) tlenGroup.add("--zstd=tlen=" + t);
		OptionsSet tlenSet = new OptionsSet();
		tlenSet.add(tlenGroup);
		keywords.addElement(new Parameter("", "--zstd=tlen=0", Parameter.ParameterType.Optional,
		        Parameter.ValueType.SetOfOptions, tlenSet, true, false));
		
		keywords.add(new Parameter("", args[0], Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
		
		zstdtool.SetKeywords(keywords);
		
		AlgorithmParameters.MaxEvaluations = 3000;
		AlgorithmParameters.PopulationSize = 100;

		System.out.println(zstdtool.GetUsingParameters());		
		
		Problem pro = new zstdProblem(zstdtool);

		RandomSearch EA1 = new RandomSearch(pro);

		Vector<OptimizationAlgorithm> Algorithms = new Vector<OptimizationAlgorithm>();
		Algorithms.add(EA1);

		MultiAlgorithmsRunnerMultiThreded m = new MultiAlgorithmsRunnerMultiThreded(Algorithms, pro);

		m.Run();
		
	}

}
