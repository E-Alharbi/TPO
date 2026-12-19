package Optimizer.Metrics;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLClassLoader;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.math3.complex.Complex;
import org.apache.commons.math3.util.BigReal;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.problem.impl.AbstractIntegerProblem;
import org.uma.jmetal.solution.IntegerSolution;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.solution.impl.DefaultIntegerSolution;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thoughtworks.paranamer.BytecodeReadingParanamer;
import com.thoughtworks.paranamer.Paranamer;

import Optimizer.Benchmark.Benchmark;
import Optimizer.Example.BenchmarkProblem;
import Optimizer.Example.DropWaveProblem;
import Optimizer.Parameter.Parameter;
import Optimizer.Parameter.Type.ItemGroup;
import Optimizer.Parameter.Type.OptionsSet;

import Optimizer.Problem.Problem;
import Optimizer.Tool.Tool;
import Optimizer.Util.Txt;
import Optimizer.Util.XML;

public class CECEvaluation {

	/*
	 * Dir must be in this structure 
	 * cec_2014
	 * 	10
	 * 		Benchmark_R
	 * 		Run_1
	 * 		Run_2
	 * 		Run_3
	 * 	30
	 * 		Benchmark_R
	 * 		Run_1
	 * 		Run_2
	 * 		Run_3
	 * 		
	 */
	public static double mean(Vector<Double> values) {

        if (values == null || values.isEmpty()) {

            throw new IllegalArgumentException("Vector is empty");

        }

        double sum = 0.0;

        for (double v : values) {

            sum += v;

        }

        return sum / values.size();

    }

    public static double median(Vector<Double> values) {

        if (values == null || values.isEmpty()) {

            throw new IllegalArgumentException("Vector is empty");

        }

        Vector<Double> sorted = new Vector<Double>(values);

        Collections.sort(sorted);

        int n = sorted.size();

        if (n % 2 == 1) {

            return sorted.get(n / 2);

        } else {

            return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;

        }

    }

    public static double standardDeviation(Vector<Double> values) {

        if (values == null || values.isEmpty()) {

            throw new IllegalArgumentException("Vector is empty");

        }

        double mean = mean(values);

        double sumSquaredDiff = 0.0;

        for (double v : values) {

            sumSquaredDiff += Math.pow(v - mean, 2);

        }

        // Population standard deviation

        return Math.sqrt(sumSquaredDiff / values.size());

    }
    static DecimalFormat df = new DecimalFormat("0.################");

    public static String formatVector(Vector<Double> values) {

        List<String> formatted = new ArrayList<>();

        for (double v : values) {

            formatted.add(df.format(v));

        }

        return "[" + String.join(", ", formatted) + "]";

    }
}
