package Optimizer.Example;

/*
 * RQ1 "native" baseline: the zstd tuning problem hand-coded directly against
 * jMetal 5.7, using NO TPO classes. This is the code a user must write when
 * TPO is not available; its line count is also the RQ4 comparison object.
 *
 * Genotype: identical to TPO's encoding of the same tool definition —
 *   variables 0..7  : usage genes (level compulsory: [1,1]; others optional: [0,1])
 *   variables 8..15 : value indices (level[0..18], long[0..6], strat[0..8],
 *                     clog[0..18], hlog[0..17], slog[0..8], mml[0..4], tlen[0..8])
 * Command token order matches the TPO definition:
 *   zstd -q -f -k -T1 -o out.zst <level> [<long>] [<strat>] [<clog>] [<hlog>]
 *        [<slog>] [<mml>] [<tlen>] <input>
 *
 * Search: jMetal RandomSearch, 6000 evaluations (same invocation budget as
 * one TPO run: 30 restarts x 200 evaluations).
 *
 * Usage: zstdNative <input file> <zstd binary>
 */

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.algorithm.multiobjective.randomsearch.RandomSearchBuilder;
import org.uma.jmetal.problem.impl.AbstractIntegerProblem;
import org.uma.jmetal.solution.IntegerSolution;

public class zstdNative {

	// ---------------- the hand-coded problem ----------------
	public static class NativeZstdProblem extends AbstractIntegerProblem {

		private static final long serialVersionUID = 1L;

		private final String zstdBin;
		private final String inputPath;
		private final long inputSizeBytes;

		// value tables, index -> token (order = TPO definition order)
		private final String[][] values = new String[8][];

		public NativeZstdProblem(String zstdBin, String inputPath) {
			this.zstdBin = zstdBin;
			this.inputPath = inputPath;
			this.inputSizeBytes = new File(inputPath).length();

			values[0] = range(1, 19, "-");                 // level
			values[1] = range(24, 30, "--long=");          // long-distance matching
			values[2] = range(1, 9, "--zstd=strat=");      // strategy
			values[3] = range(10, 28, "--zstd=clog=");     // chain log
			values[4] = range(10, 27, "--zstd=hlog=");     // hash log
			values[5] = range(1, 9, "--zstd=slog=");       // search log
			values[6] = range(3, 7, "--zstd=mml=");        // min match length
			values[7] = new String[] { "--zstd=tlen=0", "--zstd=tlen=16", "--zstd=tlen=32",
					"--zstd=tlen=64", "--zstd=tlen=128", "--zstd=tlen=256", "--zstd=tlen=512",
					"--zstd=tlen=1024", "--zstd=tlen=4096" };  // target length

			setNumberOfVariables(16);
			setNumberOfObjectives(1);
			setName("NativeZstd");

			List<Integer> lower = new ArrayList<>(), upper = new ArrayList<>();
			// usage genes: level compulsory, the rest optional
			lower.add(1); upper.add(1);
			for (int i = 1; i < 8; ++i) { lower.add(0); upper.add(1); }
			// value genes
			for (int i = 0; i < 8; ++i) { lower.add(0); upper.add(values[i].length - 1); }
			setLowerLimit(lower);
			setUpperLimit(upper);
		}

		private static String[] range(int lo, int hi, String prefix) {
			String[] r = new String[hi - lo + 1];
			for (int i = lo; i <= hi; ++i) r[i - lo] = prefix + i;
			return r;
		}

		/** Decode a solution into the full command line (token order = TPO's). */
		public List<String> decode(IntegerSolution s) {
			List<String> cmd = new ArrayList<>(Arrays.asList(
					zstdBin, "-q", "-f", "-k", "-T1", "-o", "out.zst"));
			for (int p = 0; p < 8; ++p)
				if (s.getVariableValue(p) == 1)                    // usage gene on
					cmd.add(values[p][s.getVariableValue(8 + p)]); // its value token
			cmd.add(inputPath);
			return cmd;
		}

		@Override
		public void evaluate(IntegerSolution solution) {
			long sizeBytes = -1;
			Path dir = null;
			try {
				dir = Files.createTempDirectory(Paths.get("."), "eval");
				ProcessBuilder pb = new ProcessBuilder(decode(solution));
				pb.directory(dir.toFile());
				pb.redirectOutput(dir.resolve("stdout.txt").toFile());
				pb.redirectError(dir.resolve("stderr.txt").toFile());
				int exit = pb.start().waitFor();
				File out = dir.resolve("out.zst").toFile();
				if (exit == 0 && out.isFile() && out.length() > 0)
					sizeBytes = out.length();
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				if (dir != null) {
					try {
						for (String f : new String[] { "out.zst", "stdout.txt", "stderr.txt" })
							Files.deleteIfExists(dir.resolve(f));
						Files.deleteIfExists(dir);
					} catch (Exception ignored) { }
				}
			}
			// penalty: worse than not compressing at all
			solution.setObjective(0, sizeBytes < 0 ? inputSizeBytes : sizeBytes);
		}
	}

	// ---------------- runner ----------------
	public static void main(String[] args) throws Exception {
		if (args.length < 2) {
			System.err.println("Usage: zstdNative <input file> <zstd binary>");
			System.exit(1);
		}
		NativeZstdProblem problem = new NativeZstdProblem(args[1], args[0]);

		Algorithm<List<IntegerSolution>> rs = new RandomSearchBuilder<IntegerSolution>(problem)
				.setMaxEvaluations(6000)
				.build();

		long t0 = System.nanoTime();
		rs.run();
		double minutes = (System.nanoTime() - t0) / 6e10;

		IntegerSolution best = rs.getResult().stream()
				.min(Comparator.comparingDouble(s -> s.getObjective(0))).get();

		System.out.printf("NATIVE_BEST %d%n", (long) best.getObjective(0));
		System.out.println("NATIVE_CMD " + String.join(" ", problem.decode(best)));
		System.out.printf("NATIVE_MINUTES %.1f%n", minutes);
	}
}
