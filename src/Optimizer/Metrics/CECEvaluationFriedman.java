package Optimizer.Metrics;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
import Optimizer.Util.XML;

public class CECEvaluationFriedman {

    static final int CHECKPOINTS_PER_RUN = 14;
    static final int FINAL_CHECKPOINT_INDEX = 13; // checkpoint 14, Java index starts from 0
    static final int EXPECTED_FINAL_VALUES = 51;

   

    // ============================================================
    // Progress bar
    // ============================================================

    public static void printProgress(
            int current,
            int total,
            String cec,
            String dim,
            String alg,
            Instant startTime
    ) {
        double percent = (100.0 * current) / total;

        Duration elapsed = Duration.between(startTime, Instant.now());
        double secondsElapsed = Math.max(1.0, elapsed.toMillis() / 1000.0);

        double tasksPerSecond = current / secondsElapsed;
        double remainingTasks = total - current;
        double etaSeconds = remainingTasks / Math.max(tasksPerSecond, 1e-9);

        int barWidth = 30;
        int filled = (int) Math.round((percent / 100.0) * barWidth);

        StringBuilder bar = new StringBuilder();
        bar.append("[");

        for (int i = 0; i < barWidth; i++) {
            if (i < filled) {
                bar.append("=");
            } else {
                bar.append(" ");
            }
        }

        bar.append("]");

        System.out.print(
                "\r" +
                        bar +
                        String.format(
                                " %6.2f%%  %d/%d  left=%d  ETA=%s  Now: %s D%s %s",
                                percent,
                                current,
                                total,
                                total - current,
                                formatSeconds((long) etaSeconds),
                                cec,
                                dim,
                                shortAlgName(alg)
                        )
        );

        if (current == total) {
            System.out.println();
        }
    }

    public static String formatSeconds(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;

        if (h > 0) {
            return String.format("%dh%02dm%02ds", h, m, s);
        }

        if (m > 0) {
            return String.format("%dm%02ds", m, s);
        }

        return s + "s";
    }

    public static String shortAlgName(String alg) {
        if (alg == null) {
            return "";
        }

        String clean = alg.replace("Population_", "");

        int maxLen = 45;

        if (clean.length() <= maxLen) {
            return clean;
        }

        return clean.substring(0, maxLen - 3) + "...";
    }

    // ============================================================
    // Extract function name from Run attribute
    // Example:
    // AfricanBuffaloOptimizationAlgorithm_f08.r_Run_17
    // returns f08
    // ============================================================

    public static String extractFunctionName(String runText) {

        int idx = runText.indexOf("_f");

        if (idx < 0) {
            return null;
        }

        int start = idx + 1; // points to f
        int end = start + 1;

        while (end < runText.length() && Character.isDigit(runText.charAt(end))) {
            end++;
        }

        if (end <= start + 1) {
            return null;
        }

        return runText.substring(start, end);
    }

    public static Vector<Double> extractCheckpoint14Values(Vector<Double> obj) {

        Vector<Double> checkpoint14Values = new Vector<Double>();

        for (int i = FINAL_CHECKPOINT_INDEX; i < obj.size(); i += CHECKPOINTS_PER_RUN) {
            checkpoint14Values.add(obj.get(i));
        }

        return checkpoint14Values;
    }

    // ============================================================
    // Friedman rank calculation
    // ============================================================

    public static void writeFriedmanCSV(
            HashMap<String, HashMap<String, Double>> median14Scores,
            HashMap<String, Integer> algCounts
    ) throws IOException {

        StringBuilder ranksCSV = new StringBuilder();
        StringBuilder avgCSV = new StringBuilder();

        ranksCSV.append("CEC_Benchmark,Dim,Fun,Alg,Median_14_Checkpoint,FriedmanRank\n");
        avgCSV.append("CEC_Benchmark,Dim,Alg,TotalRank,NumberOfFunctions,AverageFriedmanRank,FinalRank\n");

        Vector<String> caseKeys = new Vector<String>(median14Scores.keySet());
        Collections.sort(caseKeys);

        Vector<String> algorithmsSorted = new Vector<String>(algCounts.keySet());
        Collections.sort(algorithmsSorted);

        for (String caseKey : caseKeys) {

            String[] caseParts = caseKey.split(",");
            String cec = caseParts[0];
            String dim = caseParts[1];

            HashMap<String, Double> caseScores = median14Scores.get(caseKey);

            Vector<String> functions = collectFunctions(caseScores);
            Collections.sort(functions, new FunctionNameComparator());

            HashMap<String, Double> totalRanks = new HashMap<String, Double>();
            HashMap<String, Integer> functionCounts = new HashMap<String, Integer>();

            for (String fun : functions) {

                Vector<AlgorithmScore> row = new Vector<AlgorithmScore>();

                for (String alg : algorithmsSorted) {
                    String scoreKey = fun + "###" + alg;

                    if (caseScores.containsKey(scoreKey)) {
                        row.add(new AlgorithmScore(alg, caseScores.get(scoreKey)));
                    }
                }

                if (row.isEmpty()) {
                    continue;
                }

                Collections.sort(row, new Comparator<AlgorithmScore>() {
                    @Override
                    public int compare(AlgorithmScore a, AlgorithmScore b) {
                        return Double.compare(a.score, b.score);
                    }
                });

                int i = 0;

                while (i < row.size()) {
                    int j = i;

                    while (j + 1 < row.size()
                            && Double.compare(row.get(j + 1).score, row.get(i).score) == 0) {
                        j++;
                    }

                    double rank = ((i + 1) + (j + 1)) / 2.0;

                    for (int t = i; t <= j; t++) {
                        AlgorithmScore as = row.get(t);

                        ranksCSV.append(csvEscape(cec)).append(",")
                                .append(csvEscape(dim)).append(",")
                                .append(csvEscape(fun)).append(",")
                                .append(csvEscape(as.algorithm)).append(",")
                                .append(as.score).append(",")
                                .append(rank).append("\n");

                        totalRanks.put(as.algorithm, totalRanks.getOrDefault(as.algorithm, 0.0) + rank);
                        functionCounts.put(as.algorithm, functionCounts.getOrDefault(as.algorithm, 0) + 1);
                    }

                    i = j + 1;
                }
            }

            Vector<AlgorithmAverageRank> averages = new Vector<AlgorithmAverageRank>();

            for (String alg : totalRanks.keySet()) {
                double totalRank = totalRanks.get(alg);
                int nFunctions = functionCounts.get(alg);
                double averageRank = totalRank / nFunctions;

                averages.add(new AlgorithmAverageRank(alg, totalRank, nFunctions, averageRank));
            }

            Collections.sort(averages, new Comparator<AlgorithmAverageRank>() {
                @Override
                public int compare(AlgorithmAverageRank a, AlgorithmAverageRank b) {
                    return Double.compare(a.averageRank, b.averageRank);
                }
            });

            int i = 0;

            while (i < averages.size()) {
                int j = i;

                while (j + 1 < averages.size()
                        && Double.compare(averages.get(j + 1).averageRank, averages.get(i).averageRank) == 0) {
                    j++;
                }

                double finalRank = ((i + 1) + (j + 1)) / 2.0;

                for (int t = i; t <= j; t++) {
                    AlgorithmAverageRank ar = averages.get(t);

                    avgCSV.append(csvEscape(cec)).append(",")
                            .append(csvEscape(dim)).append(",")
                            .append(csvEscape(ar.algorithm)).append(",")
                            .append(ar.totalRank).append(",")
                            .append(ar.numberOfFunctions).append(",")
                            .append(ar.averageRank).append(",")
                            .append(finalRank).append("\n");
                }

                i = j + 1;
            }
        }

        new Txt().WriteTxtFile("Friedman_Ranks_Per_Function.csv", ranksCSV.toString());
        new Txt().WriteTxtFile("Friedman_Average_Ranks.csv", avgCSV.toString());

        System.out.println("Wrote Friedman_Ranks_Per_Function.csv");
        System.out.println("Wrote Friedman_Average_Ranks.csv");
    }

    // ============================================================
    // Dolan-Moré calculation
    // ============================================================

    public static void writeDolanMoreCSV(
            HashMap<String, HashMap<String, Double>> median14Scores,
            HashMap<String, Integer> algCounts
    ) throws IOException {

        double EPS = 1e-12;

        StringBuilder ratiosCSV = new StringBuilder();
        StringBuilder profileCSV = new StringBuilder();

        ratiosCSV.append("CEC_Benchmark,Dim,Fun,Alg,Median_14_Checkpoint,BestMedian_14_Checkpoint,DolanMoreRatio\n");
        profileCSV.append("CEC_Benchmark,Dim,Alg,Tau,FunctionsWithinTau,TotalFunctions,PerformanceProfile\n");

        Vector<String> caseKeys = new Vector<String>(median14Scores.keySet());
        Collections.sort(caseKeys);

        Vector<String> algorithmsSorted = new Vector<String>(algCounts.keySet());
        Collections.sort(algorithmsSorted);

        for (String caseKey : caseKeys) {

            String[] caseParts = caseKey.split(",");
            String cec = caseParts[0];
            String dim = caseParts[1];

            HashMap<String, Double> caseScores = median14Scores.get(caseKey);

            Vector<String> functions = collectFunctions(caseScores);
            Collections.sort(functions, new FunctionNameComparator());

            HashMap<String, Vector<Double>> ratiosByAlg = new HashMap<String, Vector<Double>>();

            for (String fun : functions) {

                Vector<AlgorithmScore> row = new Vector<AlgorithmScore>();

                for (String alg : algorithmsSorted) {
                    String scoreKey = fun + "###" + alg;

                    if (caseScores.containsKey(scoreKey)) {
                        row.add(new AlgorithmScore(alg, caseScores.get(scoreKey)));
                    }
                }

                if (row.isEmpty()) {
                    continue;
                }

                double bestScore = Double.POSITIVE_INFINITY;

                for (AlgorithmScore as : row) {
                    if (as.score < bestScore) {
                        bestScore = as.score;
                    }
                }

                double denominator = bestScore;

                if (Math.abs(denominator) < EPS) {
                    denominator = EPS;
                }

                for (AlgorithmScore as : row) {
                    double ratio = as.score / denominator;

                    ratiosCSV.append(csvEscape(cec)).append(",")
                            .append(csvEscape(dim)).append(",")
                            .append(csvEscape(fun)).append(",")
                            .append(csvEscape(as.algorithm)).append(",")
                            .append(as.score).append(",")
                            .append(bestScore).append(",")
                            .append(ratio).append("\n");

                    ratiosByAlg
                            .computeIfAbsent(as.algorithm, x -> new Vector<Double>())
                            .add(ratio);
                }
            }

            double[] taus = {
                    1.0, 1.05, 1.1, 1.2, 1.5,
                    2.0, 3.0, 5.0, 10.0,
                    20.0, 50.0, 100.0
            };

            Vector<String> profileAlgorithms = new Vector<String>(ratiosByAlg.keySet());
            Collections.sort(profileAlgorithms);

            for (String alg : profileAlgorithms) {
                Vector<Double> ratios = ratiosByAlg.get(alg);
                int totalFunctions = ratios.size();

                for (double tau : taus) {

                    int countWithinTau = 0;

                    for (double ratio : ratios) {
                        if (ratio <= tau) {
                            countWithinTau++;
                        }
                    }

                    double profileValue = 0.0;

                    if (totalFunctions > 0) {
                        profileValue = (double) countWithinTau / totalFunctions;
                    }

                    profileCSV.append(csvEscape(cec)).append(",")
                            .append(csvEscape(dim)).append(",")
                            .append(csvEscape(alg)).append(",")
                            .append(tau).append(",")
                            .append(countWithinTau).append(",")
                            .append(totalFunctions).append(",")
                            .append(profileValue).append("\n");
                }
            }
        }

        new Txt().WriteTxtFile("DolanMore_Ratios_Per_Function.csv", ratiosCSV.toString());
        new Txt().WriteTxtFile("DolanMore_Performance_Profile.csv", profileCSV.toString());

        System.out.println("Wrote DolanMore_Ratios_Per_Function.csv");
        System.out.println("Wrote DolanMore_Performance_Profile.csv");
    }

    // ============================================================
    // Utility helpers
    // ============================================================

    public static Vector<String> collectFunctions(HashMap<String, Double> caseScores) {

        Vector<String> functions = new Vector<String>();

        for (String key : caseScores.keySet()) {
            String fun = key.split("###")[0];

            if (!functions.contains(fun)) {
                functions.add(fun);
            }
        }

        return functions;
    }

    public static double min(Vector<Double> values) {

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Vector is empty");
        }

        double m = Double.POSITIVE_INFINITY;

        for (double v : values) {
            if (v < m) {
                m = v;
            }
        }

        return m;
    }

    public static double max(Vector<Double> values) {

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Vector is empty");
        }

        double m = Double.NEGATIVE_INFINITY;

        for (double v : values) {
            if (v > m) {
                m = v;
            }
        }

        return m;
    }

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

        return Math.sqrt(sumSquaredDiff / values.size());
    }

    static DecimalFormat df = new DecimalFormat("0.################");

    public static String formatVector(Vector<Double> values) {

        List<String> formatted = new ArrayList<String>();

        for (double v : values) {
            formatted.add(df.format(v));
        }

        return "[" + String.join(", ", formatted) + "]";
    }

    public static String csvEscape(String value) {

        if (value == null) {
            return "";
        }

        String v = value;

        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            v = v.replace("\"", "\"\"");
            return "\"" + v + "\"";
        }

        return v;
    }
    public static Vector<Double> extractCheckpointValues(Vector<Double> obj, int checkpointIndex) {
        Vector<Double> checkpointValues = new Vector<Double>();

        for (int i = checkpointIndex; i < obj.size(); i += CHECKPOINTS_PER_RUN) {
            checkpointValues.add(obj.get(i));
        }

        return checkpointValues;
    }
    // ============================================================
    // Helper classes
    // ============================================================

    static class AlgorithmScore {
        String algorithm;
        double score;

        AlgorithmScore(String algorithm, double score) {
            this.algorithm = algorithm;
            this.score = score;
        }
    }

    static class AlgorithmAverageRank {
        String algorithm;
        double totalRank;
        int numberOfFunctions;
        double averageRank;

        AlgorithmAverageRank(String algorithm, double totalRank, int numberOfFunctions, double averageRank) {
            this.algorithm = algorithm;
            this.totalRank = totalRank;
            this.numberOfFunctions = numberOfFunctions;
            this.averageRank = averageRank;
        }
    }

    static class FunctionNameComparator implements Comparator<String> {
        @Override
        public int compare(String a, String b) {
            return Integer.compare(functionNumber(a), functionNumber(b));
        }

        private int functionNumber(String f) {
            try {
                return Integer.parseInt(f.replaceAll("\\D+", ""));
            } catch (Exception e) {
                return Integer.MAX_VALUE;
            }
        }
    }

    static class NumericStringComparator implements Comparator<String> {
        @Override
        public int compare(String a, String b) {
            try {
                return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
            } catch (Exception e) {
                return a.compareTo(b);
            }
        }
    }
}