import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Fast Inverse Square Root vs Math.sqrt Benchmark
 * Finds the LARGEST input value x each algorithm can compute within 1 second.
 */
public class InvSqrtBenchmark {

    static float fastInvSqrt(float number) {
        float x2 = number * 0.5f;
        float y  = number;
        int i = Float.floatToRawIntBits(y);
        i = 0x5f3759df - (i >> 1);
        y = Float.intBitsToFloat(i);
        y = y * (1.5f - (x2 * y * y));
        return y;
    }

    static double stdInvSqrt(double number) {
        return 1.0 / Math.sqrt(number);
    }

    public static void main(String[] args) throws Exception {

        System.out.println("=================================================");
        System.out.println("  Fast Inverse Square Root vs Math.sqrt Benchmark");
        System.out.println("  Goal: Find the LARGEST value processable in < 1s");
        System.out.println("=================================================");
        System.out.println();

        // --- Warm-up (let JIT compile everything) ---
        System.out.println("[ Warming up JIT... ]");
        float[] warmF = new float[10_000];
        double[] warmD = new double[10_000];
        for (int i = 0; i < warmF.length; i++) {
            warmF[i] = (float)(i + 1);
            warmD[i] = i + 1;
        }
        // Force evaluation so JIT doesn't strip it
        float sinkF = 0;
        double sinkD = 0;
        for(int i=0; i<1000; i++) {
            for(float v : warmF) sinkF += fastInvSqrt(v);
            for(double v : warmD) sinkD += stdInvSqrt(v);
        }
        if (Float.isNaN(sinkF) || Double.isNaN(sinkD)) System.out.print("");
        System.out.println("  Done.");
        System.out.println();

        // We will test processing a fixed batch size of increasingly huge numbers
        final int BATCH_SIZE = 10_000_000;
        System.out.printf("[ Processing batches of %,d elements ]%n", BATCH_SIZE);
        System.out.println("Scaling up values exponentially to find the 1-second ceiling...");
        System.out.println("------------------------------------------------------------------------");

        double currentScale = 1.0;
        double maxFastValue = 0;
        double maxStdValue = 0;

        float[] fArr = new float[BATCH_SIZE];
        double[] dArr = new double[BATCH_SIZE];

        // --- Test Fast Inverse Square Root ---
        System.out.print("Testing FastInvSqrt ceiling... ");
        currentScale = 1.0;
        while (true) {
            // Fill array with the current massive target value
            Arrays.fill(fArr, (float)currentScale);

            long start = System.nanoTime();
            float sink = 0f;
            for (float v : fArr) {
                sink += fastInvSqrt(v);
            }
            long duration = System.nanoTime() - start;

            if (Float.isNaN(sink)) System.out.print(""); // Prevent dead-code elimination

            if (duration >= 1_000_000_000L) {
                break; // Hit the 1 second wall
            }
            maxFastValue = currentScale;
            currentScale *= 2.0; // Exponentially scale the size of the root input

            // Safety break for float boundaries
            if (currentScale >= Float.MAX_VALUE / 2.0) {
                maxFastValue = Float.MAX_VALUE;
                break;
            }
        }
        System.out.printf("Reached limit at input value: %.2e%n", maxFastValue);

        // --- Test Standard Math.sqrt ---
        System.out.print("Testing Math.sqrt ceiling...   ");
        currentScale = 1.0;
        while (true) {
            Arrays.fill(dArr, currentScale);

            long start = System.nanoTime();
            double sink = 0.0;
            for (double v : dArr) {
                sink += stdInvSqrt(v);
            }
            long duration = System.nanoTime() - start;

            if (Double.isNaN(sink)) System.out.print(""); // Prevent dead-code elimination

            if (duration >= 1_000_000_000L) {
                break; // Hit the 1 second wall
            }
            maxStdValue = currentScale;
            currentScale *= 2.0; // Exponentially scale the size of the root input

            // Safety break for double boundaries
            if (currentScale >= Double.MAX_VALUE / 2.0) {
                maxStdValue = Double.MAX_VALUE;
                break;
            }
        }
        System.out.printf("Reached limit at input value: %.2e%n", maxStdValue);
        System.out.println("------------------------------------------------------------------------\n");

        // --- GRAPH VISUALIZER ---
        System.out.println("[ Visualizer: Largest Input Value Calculated in < 1 Second ]");
        System.out.println("(Values scaled logarithmically due to exponential size differences)");
        System.out.println();

        // Using Log10 to make the massive numbers readable on a standard text bar graph
        double logFast = Math.log10(maxFastValue == 0 ? 1 : maxFastValue);
        double logStd = Math.log10(maxStdValue == 0 ? 1 : maxStdValue);
        double maxLog = Math.max(logFast, logStd);
        if (maxLog == 0) maxLog = 1;

        int maxBarLength = 40;
        int fastBarLength = (int) ((logFast / maxLog) * maxBarLength);
        int stdBarLength = (int) ((logStd / maxLog) * maxBarLength);

        // Render Graph
        System.out.print("  Fast InvSqrt: ");
        for (int b = 0; b < Math.max(1, fastBarLength); b++) System.out.print("█");
        System.out.printf(" (Max Input: %.2e)%n", maxFastValue);

        System.out.print("  Math.sqrt:    ");
        for (int b = 0; b < Math.max(1, stdBarLength); b++) System.out.print("░");
        System.out.printf(" (Max Input: %.2e)%n", maxStdValue);
        System.out.println();

        // Save results to CSV
        String csvData = "Metric,Value\n" +
                "MaxFastInput," + maxFastValue + "\n" +
                "MaxStdInput," + maxStdValue + "\n";
        Files.writeString(Path.of("results_max_value.csv"), csvData);
        System.out.println("Raw data metrics saved to results_max_value.csv");
    }
}