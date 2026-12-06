/*
 * Name: Austyn Streeter, Evan Whipple
 * Course: CS203
 * Term: Fall 26
 * Project Activity #2
 *
 * Benchmark.java:
 * Tests every sorting and searching algorithm using
 * best, average, and worst case scenarios.
 *
 * One random input file is generated per input size.
 * All test cases use the same original numbers.
 *
 * Compile with Main.java, then run:
 * javac Main.java Benchmark_Evan.java
 * java Benchmark_Evan
 *
 * This code has been updated with ChatGPT to include the last two sort functions and to have the correct N sizes for testing
 * This was done by Evan because he could not access the updated benchmark code from austyn
 */

import java.io.*;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

public class Benchmark_Evan {

    // Input sizes
    static final int[] SIZES = {
            1000, 5000, 10000,
            100000, 500000, 1000000,
            2500000, 5000000
    };

    // Sorting algorithms
    static final String[] SORTS = {
            "selection", "bubble", "insertion",
            "merge", "quick", "heap", "count", "radix"
    };

    // Sorting test cases
    static final String[] CASES = {
            "best", "average", "worst"
    };

    // Number of average searches
    static final int SEARCH_REPEATS = 1000;

    // Fixed random seed
    static final long SEED = 203;

    // Input directory
    static final String INPUT_DIR = "benchmark-inputs";


    public static void main(String[] args) throws InterruptedException {

        Thread worker = new Thread(
                null,
                Benchmark_Evan::runAll,
                "benchmark",
                256L * 1024 * 1024
        );

        worker.start();
        worker.join();
    }


    // Runs the entire benchmark, resuming any tests already completed.
    static void runAll() {

        Main m = new Main();

        new File(INPUT_DIR).mkdirs();

        warmUp(m);

        File resultsFile = new File("results.csv");
        Set<String> completed = loadCompletedResults(resultsFile);
        boolean writeHeader = !resultsFile.exists() || resultsFile.length() == 0;

        System.out.println("Previously completed tests: " + completed.size());

        try (PrintWriter out = new PrintWriter(
                new BufferedWriter(new FileWriter(resultsFile, true)))) {

            if (writeHeader) {
                out.println(
                        "type,algorithm,case,n,operations,time_ms,sorted_ok,status"
                );
                out.flush();
            }

            for (int n : SIZES) {

                System.out.println("Starting n = " + n);

                // Reuse the existing input file when resuming.
                String fileName = INPUT_DIR + "/n" + n + "-random.txt";
                File inputFile = new File(fileName);

                if (!inputFile.exists()) {
                    int[] generated = makeInput(n);
                    saveInput(generated, fileName);
                }

                // Load the exact same dataset used by previous runs.
                int[] randomData = loadInput(fileName, n);

                // Create best and worst arrangements.
                int[] ascending = Arrays.copyOf(randomData, n);
                Arrays.sort(ascending);

                int[] descending = makeDescending(ascending);

                // Run every sorting algorithm on all three cases.
                // Completed tests are skipped; previously skipped tests are rerun.
                for (String sortName : SORTS) {
                    for (String caseName : CASES) {

                        int[] data;

                        switch (caseName) {
                            case "best":
                                data = ascending;
                                break;
                            case "average":
                                data = randomData;
                                break;
                            case "worst":
                                data = descending;
                                break;
                            default:
                                throw new IllegalArgumentException(
                                        "Unknown case: " + caseName
                                );
                        }

                        runSort(m, out, sortName, caseName, data, completed);
                    }
                }

                // Run sequential and binary searches.
                runSearches(m, out, randomData, completed);

                out.flush();
                System.out.println("Finished n = " + n);
            }

            System.out.println("Benchmark complete.");

        } catch (IOException e) {
            System.out.println("Benchmark failed: " + e);
        }
    }

    // Creates a unique key for each benchmark combination.
    static String resultKey(String type, String algorithm, String caseName, int n) {
        return type + "|" + algorithm + "|" + caseName + "|" + n;
    }

    // Reads results.csv and identifies tests that genuinely completed.
    static Set<String> loadCompletedResults(File resultsFile) {
        Set<String> completed = new HashSet<>();

        if (!resultsFile.exists()) {
            return completed;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(resultsFile))) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    if (line.startsWith("type,algorithm,")) {
                        continue;
                    }
                }

                String[] fields = line.split(",", -1);

                if (fields.length < 8 || !"COMPLETED".equals(fields[7])) {
                    continue;
                }

                String type = fields[0];
                String algorithm = fields[1];
                String caseName = fields[2];

                int n;
                try {
                    n = Integer.parseInt(fields[3]);
                } catch (NumberFormatException e) {
                    continue;
                }

                // A sort is complete only if its output passed validation.
                if ("sort".equals(type) && !"true".equalsIgnoreCase(fields[6])) {
                    continue;
                }

                if ("sort".equals(type) || "search".equals(type)) {
                    completed.add(resultKey(type, algorithm, caseName, n));
                }
            }

        } catch (IOException e) {
            System.out.println("Could not read previous results: " + e);
        }

        return completed;
    }


    // Generates random integers between 0 and n-1
    // Repeated values are allowed
    static int[] makeInput(int n) {

        int[] a = new int[n];

        Random r = new Random(SEED + n);

        for (int i = 0; i < n; i++) {
            a[i] = r.nextInt(n);
        }

        return a;
    }


    // Creates descending order from an ascending array
    static int[] makeDescending(int[] ascending) {

        int[] a = new int[ascending.length];

        for (int i = 0; i < ascending.length; i++) {

            a[i] = ascending[ascending.length - 1 - i];
        }

        return a;
    }


    // Saves an array as comma-separated integers
    static void saveInput(int[] a, String fileName)
            throws IOException {

        try (BufferedWriter w = new BufferedWriter(
                new FileWriter(fileName))) {

            for (int i = 0; i < a.length; i++) {

                if (i != 0) {
                    w.write(",");
                }

                w.write(Integer.toString(a[i]));
            }
        }
    }


    // Loads the exact dataset from the input file
    static int[] loadInput(String fileName, int n)
            throws IOException {

        int[] a = new int[n];

        try (BufferedInputStream in =
                     new BufferedInputStream(
                             new FileInputStream(fileName))) {

            int index = 0;
            int value = 0;
            boolean reading = false;

            int c;

            while ((c = in.read()) != -1) {

                if (c >= '0' && c <= '9') {

                    value = value * 10 + (c - '0');
                    reading = true;

                } else if (reading) {

                    if (index >= n) {
                        throw new IOException("Too many input values.");
                    }

                    a[index++] = value;
                    value = 0;
                    reading = false;
                }
            }

            if (reading) {

                if (index >= n) {
                    throw new IOException("Too many input values.");
                }

                a[index++] = value;
            }

            if (index != n) {

                throw new IOException(
                        "Expected " + n + " values, found " + index
                );
            }
        }

        return a;
    }


    // Calls the selected sorting algorithm
    static int[] sortByName(Main m, String name, int[] a) {

        switch (name) {

            case "selection":
                Main.selectionSort(a);
                return a;

            case "bubble":
                Main.bubbleSort(a);
                return a;

            case "insertion":
                Main.insertionSort(a);
                return a;

            case "merge":
                return m.mergeSort(a, 0, a.length);

            case "quick":
                m.quickSort(a, 0, a.length - 1);
                return a;

            case "heap":
                Main.heapSort(a);
                return a;

            case "count":
                m.countSort(a);
                return a;

            case "radix":
                m.radixSort(a);
                return a;

            default:
                throw new IllegalArgumentException(
                        "Unknown sort: " + name
                );
        }
    }


    // Verifies that the resulting array is sorted
    static boolean isSorted(int[] a) {

        for (int i = 1; i < a.length; i++) {

            if (a[i - 1] > a[i]) {
                return false;
            }
        }

        return true;
    }


    // Runs one sorting algorithm and records its results
    static void runSort(
            Main m,
            PrintWriter out,
            String sortName,
            String caseName,
            int[] data,
            Set<String> completed) {

        int n = data.length;
        String key = resultKey("sort", sortName, caseName, n);

        if (completed.contains(key)) {
            System.out.println("  Already completed: sort," + sortName + "," + caseName + "," + n);
            return;
        }

        int trials = n <= 10000 ? 3 : 1;

        long totalNanos = 0;
        long ops = 0;

        boolean ok = true;

        for (int t = 0; t < trials; t++) {

            // Give each trial an identical copy
            int[] copy = Arrays.copyOf(data, data.length);

            Main.basicOperation = 0;

            long start = System.nanoTime();

            copy = sortByName(m, sortName, copy);

            long end = System.nanoTime();

            totalNanos += end - start;

            ops = Main.basicOperation;

            ok = ok && isSorted(copy);
        }

        double avgMs =
                totalNanos / (double) trials / 1000000.0;

        out.printf(
                Locale.US,
                "sort,%s,%s,%d,%d,%.4f,%b,%s%n",
                sortName, caseName, n, ops, avgMs, ok,
                ok ? "COMPLETED" : "FAILED_VALIDATION"
        );
        out.flush();

        if (ok) {
            completed.add(key);
        }
    }


    // Warms up sorting algorithms before benchmarking
    static void warmUp(Main m) {

        int[] data = makeInput(2000);

        for (int round = 0; round < 3; round++) {

            for (String sortName : SORTS) {

                sortByName(
                        m,
                        sortName,
                        Arrays.copyOf(data, data.length)
                );
            }
        }
    }


    // Runs sequential and binary search tests
    static void runSearches(
            Main m,
            PrintWriter out,
            int[] original,
            Set<String> completed) {

        int n = original.length;

        // Sequential search uses the original random array
        int[] arr = original;

        // Binary search uses a sorted copy
        int[] sorted = Arrays.copyOf(original, n);

        Arrays.sort(sorted);

        Random r = new Random(SEED + n);

        int[] randomTargets = new int[SEARCH_REPEATS];

        for (int i = 0; i < SEARCH_REPEATS; i++) {

            randomTargets[i] = r.nextInt(n);
        }

        // Sequential search
        runSearchCase(
                m, out, "sequential", "best",
                arr, new int[]{arr[0]}, completed
        );

        runSearchCase(
                m, out, "sequential", "average",
                arr, randomTargets, completed
        );

        runSearchCase(
                m, out, "sequential", "worst",
                arr, new int[]{n}, completed
        );

        // Binary search
        runSearchCase(
                m, out, "binary", "best",
                sorted, new int[]{sorted[n / 2]}, completed
        );

        runSearchCase(
                m, out, "binary", "average",
                sorted, randomTargets, completed
        );

        runSearchCase(
                m, out, "binary", "worst",
                sorted, new int[]{n}, completed
        );
    }


    // Runs one search case and calculates average operations/time
    static void runSearchCase(
            Main m,
            PrintWriter out,
            String algo,
            String caseName,
            int[] arr,
            int[] targets,
            Set<String> completed) {

        String key = resultKey("search", algo, caseName, arr.length);

        if (completed.contains(key)) {
            System.out.println("  Already completed: search," + algo + "," + caseName + "," + arr.length);
            return;
        }

        long totalOps = 0;

        long start = System.nanoTime();

        for (int target : targets) {

            Main.basicOperation = 0;

            if (algo.equals("sequential")) {

                m.selectionSearch(arr, target, false);

            } else {

                m.binarySearch(arr, target, 0, arr.length);
            }

            totalOps += Main.basicOperation;
        }

        long end = System.nanoTime();

        double avgOps =
                totalOps / (double) targets.length;

        double avgMs =
                (end - start) /
                        (double) targets.length /
                        1000000.0;

        out.printf(
                Locale.US,
                "search,%s,%s,%d,%.2f,%.6f,n/a,COMPLETED%n",
                algo, caseName, arr.length, avgOps, avgMs
        );
        out.flush();
        completed.add(key);
    }
}
