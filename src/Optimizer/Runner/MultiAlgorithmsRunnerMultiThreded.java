package Optimizer.Runner;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.apache.commons.math3.util.Pair;
import org.uma.jmetal.solution.IntegerSolution;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.databind.ObjectMapper;

import Optimizer.Algorithms.OptimizationAlgorithm;
import Optimizer.Algorithms.Builder.GenericAlgorithm;
import Optimizer.Monitoring.MonitoringProgress;
import Optimizer.Parameter.AlgorithmParameters;
import Optimizer.Problem.Problem;
import Optimizer.Util.SafeTerminate;
import Optimizer.Util.Util;
import Optimizer.Util.XML;
import java.util.Comparator;
public class MultiAlgorithmsRunnerMultiThreded implements Runnable {

	Vector<OptimizationAlgorithm> Algorithms;
	Problem problem;
	List<IntegerSolution> NextPopulation = null;
	Vector<IntegerSolution> RestPopulation = new Vector<>();
	String NextPopulationFile = "NextPopulation.xml";
	String BestPopulationFile = "BestPopulation.xml";
	String IterationFile = "iteration";
	
	public MultiAlgorithmsRunnerMultiThreded(Vector<OptimizationAlgorithm> algorithms, Problem problem) {
		super();

		// The problem might be null when setting the algorithm using config.properties
		for (OptimizationAlgorithm algorithm : algorithms) {
			if (algorithm.GetProblem() == null)
				algorithm.SetProblem(problem);
		}
		Algorithms = algorithms;
		this.problem = problem;

	}

	public synchronized OptimizationAlgorithm GetAlgorithm() {
		if (!Algorithms.isEmpty())
			return Algorithms.remove(0);
		return null;

	}

	public synchronized void PutInRestPopulation(OptimizationAlgorithm algorithm)
			throws IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException,
			SecurityException, ParserConfigurationException, SAXException, IOException {
		while(!new File(AlgorithmParameters.ResumeDir + "/" + algorithm.getMonitor().getAlgorithmStatusName()).exists());
		Vector<IntegerSolution> AlgorithmPopulation = new XML().XMLToPopulation(
				new File(AlgorithmParameters.ResumeDir + "/" + algorithm.getMonitor().getAlgorithmStatusName()),
				algorithm.getMonitor().getProblem(), false);
		
		for (IntegerSolution s : AlgorithmPopulation) {
			s.setAttribute("Algorithm", algorithm.getClass().getSimpleName());
		}
		// new XML().PopulationToXML(AlgorithmPopulation,
		// algorithm.getClass().getSimpleName()+"-"+String.valueOf(i)+".xml", 0);
		RestPopulation.addAll(AlgorithmPopulation);
	}

	public synchronized void PutInNextPopulation(List<IntegerSolution> sol) {
		if (NextPopulation == null) {
			sol.subList(1, sol.size()).clear();// Keep only the first sol

			//NextPopulation = sol;
			NextPopulation= new Vector<>(sol);
		} else {
			NextPopulation.add(sol.get(0));
		}

	}

	@Override
	public void run() {

		// //System.out.println("\n");
		new Util().CheckRunningThreads();
		OptimizationAlgorithm algorithm = GetAlgorithm();
		if (algorithm != null) {
			// //System.out.println(algorithm.getAlgorithm().getName());

			// AlgorithmParameters.MaxEvaluations=AlgorithmParameters.PopulationSize*2;
			// AlgorithmParameters.setMaxEvaluations(algorithm.getAlgorithm().getDescription(),AlgorithmParameters.getMaxEvaluations(algorithm.getAlgorithm().getDescription()));
			// AlgorithmParameters.setMaxEvaluations(algorithm.getAlgorithm().getDescription(),
			// AlgorithmParameters.PopulationSize * 2);

			// //System.out.println(AlgorithmParameters.ResumeMaxEvaluations);
			// AlgorithmParameters.setMaxEvaluations(algorithm.getAlgorithm().getDescription(),
			// AlgorithmParameters.PopulationSize * 2);
			//System.out.println("NanoRunner 17 "+System.nanoTime());
			if (new File(NextPopulationFile).exists()) {

				try {
					this.problem.setPopulation(
							new XML().XMLToPopulation(new File(NextPopulationFile), algorithm.GetProblem(), false));
				} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
						| NoSuchMethodException | SecurityException | ParserConfigurationException | IOException e1) {

					e1.printStackTrace();
				}

			}
			//System.out.println("NanoRunner 18 "+System.nanoTime());
			if(algorithm instanceof GenericAlgorithm) {
				algorithm.init(algorithm.GetProblem(), algorithm.getAlgorithm().getClass().getSimpleName());
			}
				//	//System.out.println("algorithm class "+algorithm.getAlgorithm().getClass().getSimpleName());
			else {
			algorithm.init(algorithm.GetProblem());// To update max evaluations
			}
			// //System.out.println("AlgorithmParameters.ResumeMaxEvaluations
			// "+AlgorithmParameters.ResumeMaxEvaluations);
			//System.out.println("NanoRunner 19 "+System.nanoTime());
			List<IntegerSolution> sol = null;
			try {
				new Util().CheckRunningThreads();
				sol = algorithm.Run();
				new Util().CheckRunningThreads();
				if (algorithm.getMonitor().evaluations == 0) {// in the case of the Algorithm cannot be monitored we
																// save the population
					algorithm.getMonitor().SaveAlgorithmStatus(sol);

				}

			} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
					| ParserConfigurationException | TransformerException | SecurityException e) {

				e.printStackTrace();
			}
			//System.out.println("NanoRunner 20 "+System.nanoTime());
			if (sol != null) {

				sol.get(0).setAttribute("Algorithm", algorithm.getClass().getSimpleName());
				PutInNextPopulation(sol);
				try {
					PutInRestPopulation(algorithm);
				} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
						| NoSuchMethodException | SecurityException | ParserConfigurationException | SAXException
						| IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				algorithm.SetMonitor(null);// Reset monitor. If not reset that will cause in not saving the new
											// population
			}
			//System.out.println("NanoRunner 21 "+System.nanoTime());
		}

	}

	/*
	public void Run() throws ParserConfigurationException, TransformerException, SAXException, IOException,
	IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException,
	SecurityException {
		AlgorithmParameters.setMaxEvaluations(Algorithms, AlgorithmParameters.MaxEvaluations);

		int ThreadNumber = 0;
MonitoringProgress.Progress();
Vector<Thread> Threads = new Vector<>();
Thread t1 = new Thread(this, "Thread" + String.valueOf(ThreadNumber));

t1.start();

Threads.add(t1)	;
boolean StillRunning = true;
while (StillRunning) {
	StillRunning = false;
	for (Thread thread : Threads) {
		if (thread.isAlive()) {

			StillRunning = true;
		}
	}

}
	
	
	

MonitoringProgress.Stop();


int count_file = 1;

for (IntegerSolution sol : NextPopulation) {
	
	AlgorithmParameters.BestParametersReport = "BestParameters_" + this.problem.tool.GetName() + "_"
			+ count_file;
//System.out.println(sol.getVariables());
	this.problem.tool.Report(sol);
}


}
	
	*/
	
	public void RunNoResume() throws ParserConfigurationException, TransformerException {
		
		
		AlgorithmParameters.setMaxEvaluations(Algorithms, AlgorithmParameters.MaxEvaluations, AlgorithmParameters.MaxEvaluations);
		OptimizationAlgorithm algorithm = GetAlgorithm();
		if(algorithm instanceof GenericAlgorithm) {
			algorithm.init(algorithm.GetProblem(), algorithm.getAlgorithm().getClass().getSimpleName());
		}
		else {
		algorithm.init(algorithm.GetProblem());// To update max evaluations
		}
		List<IntegerSolution> sol = null;
		System.out.println(System.nanoTime());
			try {
				sol = algorithm.Run();
			} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
					| ParserConfigurationException | TransformerException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			System.out.println(System.nanoTime());
			int count_file = 1;
			
			
				AlgorithmParameters.BestParametersReport = "BestParameters_"+algorithm.getAlgorithm().getDescription()+"_"+ this.problem.tool.GetName() + "_"
						+ count_file;
				AlgorithmParameters.BestParametersReportEncoded="";// No Need
				//this.problem.tool.Report(sol.get(0));
				
				//Vector<IntegerSolution> temp = new Vector<>();
				
				
				
				for (int index: AlgorithmParameters.PopulationSaveIndex) {
				//	temp.add(AlgorithmParameters.Population.get(index));
					List<IntegerSolution> TmpPopulation=AlgorithmParameters.Population.subList(0, index+1);
					
					Collections.sort(TmpPopulation, new Comparator<IntegerSolution>() {

					    @Override

					    public int compare(IntegerSolution s1, IntegerSolution s2) {

					        return Double.compare(s1.getObjective(0), s2.getObjective(0));

					    }

					});
					//IntegerSolution soltmp=AlgorithmParameters.Population.get(index);
					IntegerSolution soltmp=TmpPopulation.get(0);
					soltmp.setAttribute("Run", algorithm.getAlgorithm().getDescription()+"_"+this.problem.tool.GetName()+"_Run_"+AlgorithmParameters.RunNo);
					AlgorithmParameters.MultipleRunPopulation.add(soltmp);
				}
				System.out.println(System.nanoTime());
				//new XML().PopulationToXML(temp, "Population_"+algorithm.getAlgorithm().getDescription()+"_"+this.problem.tool.GetName(), 0);
				
				//new XML().PopulationToXML(AlgorithmParameters.Population, "Population_"+algorithm.getAlgorithm().getDescription()+"_"+this.problem.tool.GetName(), 0);

				//new Util().compress(AlgorithmParameters.BestParametersReport, AlgorithmParameters.BestParametersReport+".gz");
				//new Util().compress("Population_"+algorithm.getAlgorithm().getDescription()+"_"+this.problem.tool.GetName(),"Population_"+algorithm.getAlgorithm().getDescription()+"_"+this.problem.tool.GetName()+".gz");
				//new File(AlgorithmParameters.BestParametersReport).delete();
				//new File("Population_"+algorithm.getAlgorithm().getDescription()+"_"+this.problem.tool.GetName()).delete();
	}
	public void Run() throws ParserConfigurationException, TransformerException, SAXException, IOException,
			IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException,
			SecurityException {
		
		
		new Util().CheckRunningThreads();
		
		int iteration = AlgorithmParameters.MaxEvaluations / AlgorithmParameters.PopulationSize;
		
		AlgorithmParameters.MaxEvaluations = AlgorithmParameters.PopulationSize * 2;// multiply two because solution
		
		int ThreadNumber = 0;
		Vector<Thread> Threads = new Vector<>();
		int i = 0;
		Pair<Integer, Integer> resumeIterations = new XML().XMLToiteration(IterationFile);
		if (resumeIterations != null) {
			iteration = resumeIterations.getFirst();
			i = resumeIterations.getSecond();

		}
		if (i + 1 >= iteration) {// that means all iterations are complete
			i = iteration;// to stop the iterations
			//System.out.println("All iterations are complete!");
			System.exit(-1);
		}
		for (; i < iteration; ++i) {
		
			AlgorithmParameters.setResumeDir(i);
			RestPopulation.clear();
			if (NextPopulation != null)
				NextPopulation.clear();
			Vector<OptimizationAlgorithm> AlgorithmsCopy = new Vector<>(Algorithms);
			AlgorithmParameters.setMaxEvaluations(Algorithms, AlgorithmParameters.PopulationSize * 2, i);
			while (Algorithms.size() != 0) {
				if (Thread.activeCount() < Runtime.getRuntime().availableProcessors() * 2) {

					Thread t1 = new Thread(this, "Thread" + String.valueOf(ThreadNumber));

					t1.start();
					
					++ThreadNumber;
					Threads.add(t1);
				}
			}
					
			boolean StillRunning = true;
			while (StillRunning) {
				StillRunning = false;
				for (Thread thread : Threads) {
					if (thread.isAlive()) {
						
						StillRunning = true;
					}
				}

			}
			
			
			
			if (NextPopulation != null) {// null when all iterations have completed

				Algorithms.addAll(AlgorithmsCopy);

				Collections.shuffle(RestPopulation);

				new XML().PopulationToXML(NextPopulation, BestPopulationFile, 0);

				int RemainNextPopulationToFill = AlgorithmParameters.PopulationSize - NextPopulation.size();
				if (RestPopulation.size() >= RemainNextPopulationToFill)// In the case of a single population algorithm,
																		// which only produces one solution when it runs
				
				NextPopulation.addAll(RestPopulation.subList(0, RemainNextPopulationToFill));

				new XML().PopulationToXML(NextPopulation, NextPopulationFile, 0);

				this.problem.clearPopulation();
				AlgorithmParameters.ResumeMaxEvaluations.clear();

			}
			
			new XML().iterationToXML(iteration, i, IterationFile);// iteration-1 to stop when reach the last iteration.
			
		}
		
		MonitoringProgress.Stop();
		
		// Write the best the Parameters
		Vector<IntegerSolution> BestPopulation = new XML().XMLToPopulation(new File(BestPopulationFile), this.problem,
				false);
		
		int count_file = 1;
		for (IntegerSolution sol : BestPopulation) {
			
			AlgorithmParameters.BestParametersReport = "BestParameters_" + this.problem.tool.GetName() + "_"
					+ count_file;

			this.problem.tool.Report(sol);
		}

		//new SafeTerminate().Terminate();;
	}


}
