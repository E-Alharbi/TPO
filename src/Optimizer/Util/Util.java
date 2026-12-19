package Optimizer.Util;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Set;
import java.util.Vector;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.reflections.Reflections;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.solution.IntegerSolution;
import org.uma.jmetal.solution.IntegerSolution;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;
import org.xml.sax.SAXException;

import Optimizer.Algorithms.OptimizationAlgorithm;
import Optimizer.Algorithms.Builder.GenericAlgorithm;
import Optimizer.Example.DropWaveProblem;
import Optimizer.Parameter.AlgorithmParameters;
import Optimizer.Parameter.Parameter;
import Optimizer.Parameter.Type.ItemGroup;
import Optimizer.Parameter.Type.OptionsSet;
import Optimizer.Problem.Problem;
import Optimizer.Tool.Tool;
import java.math.MathContext;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;
public class Util {
    private static final MathContext MC = new MathContext(34, RoundingMode.HALF_UP); // ~double precision

	
	public static int compressBigDecimal(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cannot log non-positive value.");
        }

        double log10 = Math.log10(value.doubleValue());
        return (int) Math.round(log10 * 1_000_000);  // scale to 6 digits
    }

    /**
     * Restore an approximate BigDecimal from a compressed int using inverse log10.
     */
    public static BigDecimal restoreBigDecimal(int compressed) {
        double exponent = compressed / 1_000_000.0;
        double restoredDouble = Math.pow(10, exponent);
        return new BigDecimal(restoredDouble, MC);
    }
	public Vector<OptimizationAlgorithm> GetLLMGenerated(Problem problem){
		Vector<OptimizationAlgorithm> Algorithms = new Vector<>();


		for(String algorithm : GetLLMGeneratedNames()) {
			Algorithms.add(new GenericAlgorithm(problem,algorithm));
		}
		
			return Algorithms;
	}
	public Vector<String> GetLLMGeneratedNames(){
		 Vector<String> Algorithms = new Vector<String>();
			Reflections reflections = new Reflections(AlgorithmParameters.LLMGeneratedPackage);

			   Set<Class<? extends Algorithm>> allClasses = reflections.getSubTypesOf(Algorithm.class);
				for (Class<? extends Algorithm> algorithm : allClasses) {
					
					Algorithms.add(algorithm.getSimpleName());

				}
				return Algorithms;
	}
	public HashMap<String, Vector<IntegerSolution>> ResumeAlgorithmRun(Problem problem)
			throws ParserConfigurationException, SAXException, IOException, IllegalAccessException,
			IllegalArgumentException, InvocationTargetException, NoSuchMethodException, SecurityException {

		new Folder().RemoveEmptyFiles(AlgorithmParameters.ResumeDir);// Empty files cause an error
		new Folder().RemoveEmptySubFolder(AlgorithmParameters.ResumeDir);// Remove empty folders, which means the
																			// iteration is not completed.
		HashMap<String, Vector<IntegerSolution>> ResumePopulation = new HashMap<>();
		if (!new File(AlgorithmParameters.ResumeDir).exists())
			return ResumePopulation;
		// Check latest incomplete iteration
		for (File iteration : new File(AlgorithmParameters.ResumeDir).listFiles()) {
			if (iteration.getName().startsWith(AlgorithmParameters.BaseIterationFolder)) {
				AlgorithmParameters.ResumeDir = iteration.getAbsolutePath();
				if (iteration.isDirectory())
					for (File Algorithm : iteration.listFiles()) {

						new XML().XMLToPopulation(Algorithm, problem, true);

					}

				if (!AlgorithmParameters.CheckAllAlgorithmCompleted()) {
					System.out.println("We will resume from this iteration: " + iteration.getAbsolutePath());
					break;

				}
				AlgorithmParameters.ResumeMaxEvaluations.clear();
			}
		}
		for (File file : new File(AlgorithmParameters.ResumeDir).listFiles()) {
			ResumePopulation.put(file.getName(), new XML().XMLToPopulation(file, problem, true));
		}
		return ResumePopulation;

	}
	
	public Problem ExmpleProblem() {
		Tool SE = new Tool("DropWaveExample");
		Vector<Parameter> keywords = new Vector<>();
		keywords.addElement(
				new Parameter("java", "-jar", Parameter.ParameterType.Optional, Parameter.ValueType.File, false));
		keywords.addElement(new Parameter("DROPWAVEFUNCTION.jar", "", Parameter.ParameterType.Compulsory,
				Parameter.ValueType.File, false));

		OptionsSet os = new OptionsSet();

		ItemGroup x1 = new ItemGroup();

		for (double x = -5.12; x < 5.13; x = x + 0.01) {

			x1.add(new BigDecimal(x).setScale(2, RoundingMode.CEILING).toString());
		}
		os.add(x1);
		keywords.addElement(new Parameter("", "1", Parameter.ParameterType.Compulsory, Parameter.ValueType.SetOfOptions,
				os, true, true));
		keywords.addElement(new Parameter("", "1", Parameter.ParameterType.Compulsory, Parameter.ValueType.SetOfOptions,
				os, true, true));

		SE.SetKeywords(keywords);

		

		return new DropWaveProblem(SE);
	}
	public ItemGroup DecimalRange(BigDecimal start,BigDecimal end,BigDecimal step) {
	
		/*
	 BigDecimal start = new BigDecimal("0.00");
    BigDecimal end = new BigDecimal("1.00");
    BigDecimal step = new BigDecimal("0.01");
    */
		ItemGroup x1 = new ItemGroup();
    for (BigDecimal value = start; value.compareTo(end) <= 0; value = value.add(step)) {
     //   System.out.println(value.setScale(2, RoundingMode.HALF_UP).toPlainString());
   //     x1.add(value.setScale(2, RoundingMode.HALF_UP).toPlainString());
    	// System.out.println(value.setScale(2, RoundingMode.HALF_UP).toPlainString());
    	// System.out.println(value.toPlainString());
    	 x1.add(value.toPlainString());
    }
    return x1;
	}
	public HashMap<String,String> AlgorithmIDs(File AlgorithmFolders, boolean SaveCSV) throws IOException{
		
		HashMap<String,String> AlgorithmIDs = new HashMap<String,String>();
		Vector<String> IDs = new Vector<String>();
		String CSV="ID,Algorithm\n";
		for(File file : AlgorithmFolders.listFiles()) {	
			int NumChar=1;
			String ID=new Util().MakeAlgorithmID(file.getName(),NumChar);
			//System.out.println(ID);
			while(IDs.contains(ID)) {
				System.out.println(file.getName());
			 NumChar++;
//			 ID=new Util().MakeAlgorithmID(file.getName().split(" ")[0].trim(),NumChar);
			 ID=file.getName().split(" ")[0].substring(0,NumChar).toUpperCase();

			 String IDRemining=new Util().MakeAlgorithmID(file.getName().replaceAll( file.getName().split(" ")[0],"").replaceAll("^\\s+", ""),1);
			ID=ID+IDRemining;
			}
			IDs.add(ID);
			AlgorithmIDs.put(file.getName(), ID);
			CSV+=ID+","+file.getName()+"\n";
			
	}
		if(SaveCSV)
		new Txt().WriteTxtFile("IDs.csv", CSV);
		return AlgorithmIDs;
	}
	public String MakeAlgorithmID(String FullName, int SubStringLen) {
		System.out.println(FullName);
		FullName=FullName.replaceAll("([A-Z])", " $1");;
		
	 StringBuilder uppercaseOnly = new StringBuilder();
if(FullName.contains(" "))
     for (String ch : FullName.split(" ")) {
       
             uppercaseOnly.append(ch.substring(0,SubStringLen));
         
     }
else
    uppercaseOnly.append(FullName.substring(0,SubStringLen));	
     return uppercaseOnly.toString().toUpperCase();
}
	
	public void CheckRunningThreads() {
		Set<Thread> threadSet = Thread.getAllStackTraces().keySet();

        // Loop through the threads
        for (Thread t : threadSet) {
            if (t.isAlive()) {
                System.out.println("Thread: " + t.getName() + " | State: " + t.getState());
            }
        }
	}
	
	static Vector<IntegerSolution> solutions= new Vector<IntegerSolution>();
	public void SaveSolution(IntegerSolution sol) {
		solutions.add(sol);
		if(solutions.size()==AlgorithmParameters.PopulationSize) {
			Folder folder= new Folder();
			folder.CreateFolder("Solutions");
			
			folder.CreateFolderInOrderNumber("iteration_", "Solutions");
			try {
				new XML().PopulationToXML(solutions, folder.GetRecentCreatedFolder().getAbsolutePath() + "/" + "sol",0);
			} catch (ParserConfigurationException | TransformerException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			solutions.clear();
		}
	}
	public void compress(String inputFile,String outputFile) {
		

	        try (
	            FileInputStream fis = new FileInputStream(inputFile);
	            FileOutputStream fos = new FileOutputStream(outputFile);
	            GZIPOutputStream gzipOS = new GZIPOutputStream(fos)
	        ) {
	            byte[] buffer = new byte[8192];
	            int len;
	            while ((len = fis.read(buffer)) != -1) {
	                gzipOS.write(buffer, 0, len);
	            }
	            System.out.println("Compressed: " + outputFile);
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	}
}
