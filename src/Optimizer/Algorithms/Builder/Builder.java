package Optimizer.Algorithms.Builder;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Set;
import java.util.Vector;

import org.reflections.Reflections;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.problem.IntegerProblem;
import org.uma.jmetal.problem.IntegerProblem;

import com.thoughtworks.paranamer.BytecodeReadingParanamer;
import com.thoughtworks.paranamer.Paranamer;

import Optimizer.Parameter.AlgorithmParameters;
public class Builder {

	public Algorithm  build(String AlgorithmName,String AlgorithmDir, IntegerProblem problem,Algorithm Algorithm)throws ClassNotFoundException, IllegalArgumentException, IllegalAccessException, InstantiationException, InvocationTargetException, SecurityException {
		
		
		if(!AlgorithmName.contains(AlgorithmParameters.LLMGeneratedPackage)) {
			
			AlgorithmName=AlgorithmParameters.LLMGeneratedPackage+"."+AlgorithmName;
	}
		File file = new File(AlgorithmDir); // directory containing MyClass.class
        URL url=null;
		try {
			url = file.toURI().toURL();
		} catch (MalformedURLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        URL[] urls = new URL[]{url};

        ClassLoader loader = new URLClassLoader(urls);
        Class<?extends org.uma.jmetal.algorithm.Algorithm> algorithm = (Class<? extends org.uma.jmetal.algorithm.Algorithm>) loader.loadClass(AlgorithmName); // fully qualified class name
      
		return build(algorithm,  problem, Algorithm);
			
		}
	public Algorithm  build(String AlgorithmName, IntegerProblem problem,Algorithm Algorithm)throws ClassNotFoundException, IllegalArgumentException, IllegalAccessException, InstantiationException, InvocationTargetException, SecurityException {
		System.out.println("build2"); 
		Reflections reflections = new Reflections(AlgorithmParameters.LLMGeneratedPackage);

		   Set<Class<? extends Algorithm>> allClasses = reflections.getSubTypesOf(Algorithm.class);
			for (Class<? extends org.uma.jmetal.algorithm.Algorithm> algorithm : allClasses) {
				if(algorithm.getSimpleName().equals(AlgorithmName)) {
				return build(algorithm,  problem, Algorithm);
				}
			}
			return null;
		}
	public Algorithm  build(Class<? extends org.uma.jmetal.algorithm.Algorithm> LLMAlgorithm, IntegerProblem problem,Algorithm Algorithm)throws ClassNotFoundException, IllegalArgumentException, IllegalAccessException, InstantiationException, InvocationTargetException, SecurityException {
		 
		 synchronized (Algorithm.class) {
		// Reflections reflections = new Reflections(AlgorithmParameters.LLMGeneratedPackage);

		   //Set<Class<? extends Algorithm>> allClasses = reflections.getSubTypesOf(Algorithm.class);
			//for (Class<? extends org.uma.jmetal.algorithm.Algorithm> algorithm : allClasses) {
			//	if(algorithm.getSimpleName().equals(AlgorithmName)) {
					//System.out.println(algorithm.getSimpleName());
					Paranamer paranamer = new BytecodeReadingParanamer();
					String[] parameterNames = paranamer.lookupParameterNames(LLMAlgorithm.getConstructors()[0]);

					//Object[] initArgs = new Object[parameterNames.length];
					Vector<Object> initArgs= new Vector<>();
					initArgs.add(problem);

					for (String name : parameterNames) {
					   if(!name.equals("problem")) {
					//	System.out.println("Parameter: " + name);
					 //  System.out.println("val: " + new Builder().GetParameterVal(name,Algorithm));
					    initArgs.add(new Builder().GetParameterVal(name,Algorithm));
					}
					}

					 // System.out.println("initArgs.toArray(): " + initArgs.toArray().length);
					//  System.out.println("initArgs: " + initArgs.toArray().toString());

				//	Object instance = algorithm.getConstructors()[0].newInstance(initArgs.toArray());
					//  Algorithm instance=(Algorithm) algorithm.getConstructors()[0].newInstance(initArgs.toArray());
					return (Algorithm) LLMAlgorithm.getConstructors()[0].newInstance(initArgs.toArray());
					  //algorithm.getConstructors()[0].newInstance(initArgs.toArray());

			//	}
			//}

			//return null;
		 }
	}

	
	Object GetParameterVal(String Parameter,Algorithm Algorithm) throws ClassNotFoundException, IllegalArgumentException, IllegalAccessException {
        Class<?> clazz = Class.forName("Optimizer.Parameter.AlgorithmParameters");
        Field[] fields = clazz.getDeclaredFields();
		for(Field F : fields) {
			if(F.getName().toLowerCase().equals(Parameter.toLowerCase())) {

				if(F.getName().equals("MaxEvaluations")) {
				
					if(AlgorithmParameters.iterative==false)
					return AlgorithmParameters.MaxEvaluations;

					return AlgorithmParameters.getMaxEvaluations(Algorithm);
				}
				else {
					return  F.get(null);
				}

			}


		}
		return -1;
	}
}
