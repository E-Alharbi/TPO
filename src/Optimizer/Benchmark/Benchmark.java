package Optimizer.Benchmark;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.apache.commons.lang3.tuple.Pair;
import org.uma.jmetal.solution.IntegerSolution;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;
import org.xml.sax.SAXException;

import Optimizer.Algorithms.OptimizationAlgorithm;
import Optimizer.Algorithms.Builder.GenericAlgorithm;
import Optimizer.Example.BenchmarkProblem;
import Optimizer.Monitoring.MonitoringProgress;
import Optimizer.Parameter.AlgorithmParameters;
import Optimizer.Parameter.Parameter;
import Optimizer.Parameter.Type.ItemGroup;
import Optimizer.Parameter.Type.OptionsSet;
import Optimizer.Problem.Problem;

import Optimizer.Runner.MultiAlgorithmsRunnerMultiThreded;
import Optimizer.Tool.Tool;
import Optimizer.Util.Txt;
import Optimizer.Util.Util;
import Optimizer.Util.XML;

public class Benchmark {

	public static void main(String[] args) throws IOException, ParserConfigurationException, TransformerException,
			SAXException, IllegalAccessException, IllegalArgumentException, InvocationTargetException,
			NoSuchMethodException, SecurityException, NoSuchFieldException, InstantiationException {
		
		// Path to R script test functions
		File[] RScripts = new File(args[0]).listFiles();
		String Algorithm=args[1].toString().trim();
		String AlgorithmDir="";
		if(args.length>2) {
		 AlgorithmDir=args[2].toString().trim();
		 AlgorithmParameters.LLMGeneratedClassDir=AlgorithmDir;
		 AlgorithmParameters.LLMGeneratedPackage=Algorithm.substring(0,Algorithm.lastIndexOf('.'));
		}
		System.out.println("RScripts "+args[0].toString());
		System.out.println("Algorithm "+Algorithm);
		System.out.println("AlgorithmDir "+args[2].toString());
		System.out.println("AlgorithmParameters.LLMGeneratedClassDir "+AlgorithmParameters.LLMGeneratedClassDir);
		AlgorithmParameters.MaxEvaluations =Integer.valueOf( args[3].toString());
		System.out.println("AlgorithmParameters.MaxEvaluations "+AlgorithmParameters.MaxEvaluations);

		AlgorithmParameters.JNIPath=args[4].toString();
		System.out.println("AlgorithmParameters.JNIPath"+AlgorithmParameters.JNIPath);
		
		
		Double [] PopulationSaveInterval= {0.01, 0.02, 0.03, 0.05, 0.1, 0.2, 0.3,
				0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0};
		Vector<Integer> PopulationSaveIndex = new Vector<Integer>();
		for (double p : PopulationSaveInterval) {
			PopulationSaveIndex.add((int)((p*AlgorithmParameters.MaxEvaluations)-1));
		}
		System.out.println(PopulationSaveIndex);
		AlgorithmParameters.PopulationSaveIndex=PopulationSaveIndex;
		
		HashMap<String, Pair<Tool,Double>> Benchmark = new Benchmark().GetBenchmark(RScripts);;
		
		System.out.println("Benchmark.keySet() "+Benchmark.keySet().size());
		for (int run=1 ; run <=17; run++) {
			long seed = System.currentTimeMillis();   // time-based seed
			JMetalRandom.getInstance().setSeed(seed);
			System.out.println("Seed = " + seed);
			AlgorithmParameters.RunNo=run;
			System.out.println("Run " + AlgorithmParameters.RunNo);
		for (String tool : Benchmark.keySet()) {
			System.out.println("tool = " + tool);
			
			
			
			
			
			
			AlgorithmParameters.PopulationSize = 100;
			
			Problem pro = new BenchmarkProblem(Benchmark.get(tool).getLeft());

			

			
			Vector<OptimizationAlgorithm> Algorithms = new Vector<>();
			if(AlgorithmDir.trim().length()!=0) {
			Algorithms.add(new GenericAlgorithm(pro,Algorithm,AlgorithmDir));
			}
			else {
				Algorithms.add(new GenericAlgorithm(pro,Algorithm));

			}
			AlgorithmParameters.Population.clear();
			AlgorithmParameters.iterative=false;
			MultiAlgorithmsRunnerMultiThreded m = new MultiAlgorithmsRunnerMultiThreded(Algorithms, pro);
			
			//m.Run();
			m.RunNoResume();
			
			//break;
		}
		//break;
	}
		new XML().PopulationToXML(AlgorithmParameters.MultipleRunPopulation, "Population_"+Algorithm.substring(Algorithm.lastIndexOf('.')+1), 0);
		//new Util().CheckRunningThreads();
	}
	public HashMap<String, Pair<Tool,Double>> GetBenchmark(File[] RScripts) throws IOException{
		HashMap<String, Pair<Tool,Double>> Benchmark = new HashMap<String,  Pair<Tool,Double>>();
		
		for (File script : RScripts) {
			if (script.getName().endsWith(".r")) {

				//System.out.println(script.getName());
				//System.out.println(Benchmark.keySet());
				String RCode = new Txt().readFileAsString(script.getAbsolutePath());

				Tool SE = new Tool(script.getName());
				Vector<Parameter> keywords = new Vector<>();

				// Set to actual path for Rscript in bin folder
				//keywords.addElement(new Parameter("Rscript", "", Parameter.ParameterType.Compulsory,
				//		Parameter.ValueType.File, false));

				keywords.addElement(new Parameter(script.getAbsoluteFile().toString().replace(".r", ""), "", Parameter.ParameterType.Compulsory,
						Parameter.ValueType.File, false));

			//	keywords.addElement(new Parameter(script.getAbsoluteFile().toString(), "", Parameter.ParameterType.Compulsory,
			//		Parameter.ValueType.File, false));

			//	keywords.addElement(new Parameter(args[0] + "/" + script.getName(), "",
			//			Parameter.ParameterType.Compulsory, Parameter.ValueType.File, false));
				Pair<Parameter,Double> Para_Global=new Benchmark().DetermineParameter(RCode);
				keywords.addElement(Para_Global.getLeft());
				SE.SetKeywords(keywords);
				Benchmark.put(script.getName().substring(0,script.getName().lastIndexOf('.')),Pair.of( SE,Para_Global.getRight()));
				
			}
		}
		return Benchmark;
	}
	
	Pair<Parameter,Double> DetermineParameter(String txt) {

		String[] lines = txt.split("\n");
		boolean inputs = false;
		//double Min=0;
		//double Max=0;
		Vector<Double> Min= new Vector<>();
		Vector<Double> Max= new Vector<>();
		double Global_Minimum=0;
		for (String line : lines) {
			//System.out.println("line "+line);
			if(line.contains("Min:")) {
				//Min=Double.parseDouble( line.split("Min:")[1].trim());
				Min.add(Double.parseDouble( line.split("Min:")[1].trim()));
			}
			if(line.contains("Max:")) {
			//	Max=Double.parseDouble( line.split("Max:")[1].trim());
				Max.add(Double.parseDouble( line.split("Max:")[1].trim()));
			}
			if(line.contains("Global Minimum:")) {
				Global_Minimum=Double.parseDouble( line.split("Global Minimum:")[1].trim());
				}
			if (inputs) {

				if (line.contains("xx")) {
					long count = 0;
					if (line.contains("...")) {

						count = 2;
					} else {
						count = line.chars().filter(ch -> ch == ',').count() + 1;

					}

					OptionsSet os = new OptionsSet();
					//System.out.println("count "+count);
					for (int c = 0; c < count; ++c) {
						

						
						int range_index=c;
						if(Min.size()==1&&count>1) {// more than one parameter with same range
							range_index=0;
						}
					ItemGroup x1 = new ItemGroup(Min.get(range_index).toString(),Max.get(range_index).toString(),"0.0000001");
					//x1=new Util().DecimalRange(new BigDecimal(Min.get(range_index)), new BigDecimal(Max.get(range_index)), new BigDecimal("0.0000000000000001"));
					//System.out.println("x1 "+x1.size());
					if (c + 1 < count) {
					//	x1.AddComma();
						x1.setComma(true);
					}
					//System.out.println("x1 "+x1);	
					/*
						for (double x = Min.get(range_index); x <= Max.get(range_index); x = x + 0.01) {
							String val = new BigDecimal(x).setScale(2, RoundingMode.CEILING).toString();
							if (c + 1 < count)
								val += ",";
							x1.add(val);
							
						
						}
						*/
						os.add(x1);
					
					}
					return Pair.of( new Parameter("", "1", Parameter.ParameterType.Compulsory, Parameter.ValueType.SetOfOptions,
							os, true, true),Global_Minimum);

					// break;
				}
			}
			if (line.contains("INPUT:") || line.contains("INPUTS:"))
				inputs = true;
		}
	//	System.out.println("Min "+Min);
	//	System.out.println("Max "+Max);
		OptionsSet os = new OptionsSet();

		ItemGroup x1 = new ItemGroup(Min.get(0).toString(),Max.get(0).toString(),"0.0000001");
		//for(int m=0 ; m < Min.size();++m) {
		/*
			for (double x = Min.get(m); x <= Max.get(m); x = x + 0.01) {
			String val = new BigDecimal(x).setScale(2, RoundingMode.CEILING).toString();
			System.out.println("val "+val);
			x1.add(val);
		}
		*/
		System.out.println("Min.get(0) "+Min.get(0));
		System.out.println("Max.get(0) "+Max.get(0));
		System.out.println("x1 "+x1.size());
		//x1=new Util().DecimalRange(new BigDecimal(Min.get(0)), new BigDecimal(Max.get(0)), new BigDecimal("0.0001"));
		//System.out.println("x1 "+x1.size());
		//System.out.println("x1 "+x1);
		os.add(x1);
	//}
		return Pair.of(new Parameter("", "1", Parameter.ParameterType.Compulsory, Parameter.ValueType.SetOfOptions, os, true,
				true),Global_Minimum);

	}
}
