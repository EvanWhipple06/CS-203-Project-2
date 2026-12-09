/*
 * Name: Austyn Streeter & Evan Whipple
 * Course: CS203
 * Term: Fall 26
 * Project Activity # 2
 *
 * Benchmark.java: runs every sort and search from Main on several input
 * sizes/cases and writes all results to one file (results.csv).
 * Compile together with Main.java, then run: java Benchmark
 */

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public class Benchmark {
    // input sizes to test (edit to change which n values are run)
    static final int[] SIZES = {100_000, 250_000, 500_000, 1_000_000, 2_500_000};

    // input orderings used for the sorts
    static final String[] CASES = {"random", "ascending", "descending"};

    // sorts to test, in the order they are run
    static final String[] SORTS = {"selection", "bubble", "insertion", "merge", "quick", "heap"};

    // number of searches averaged together for each search case
    static final int SEARCH_REPEATS = 1000;

    // fixed seed so the random inputs are identical every run
    static final long SEED = 203;

    // folder where the generated input files are saved
    static final String INPUT_DIR = "benchmark-inputs";

    public static void main(String[] args) throws InterruptedException {
        // large stack so quick sort on sorted input (recursion depth n) does not overflow
        Thread worker = new Thread(null, Benchmark::runAll, "benchmark", 256L * 1024 * 1024);
        worker.start();
        worker.join();
    }

    // runs the whole benchmark and writes results.csv
    static void runAll() {
        Main m = new Main();
        new File(INPUT_DIR).mkdirs();
        warmUp(m);

        // true = flush to disk on every printf, so partial results survive a crash
        try (PrintWriter out = new PrintWriter(new FileWriter("results.csv"), true)) {
            out.println("type,algorithm,case,n,operations,time_ms,sorted_ok");

            for (int n : SIZES) {
                for (String caseName : CASES) {
                    int[] data = makeInput(caseName, n);
                    saveInput(data, INPUT_DIR + "/n" + n + "-" + caseName + ".txt");

                    for (String sortName : SORTS) {
                        runSort(m, out, sortName, caseName, data);
                    }
                }
                runSearches(m, out, n);
                System.out.println("Finished n = " + n);
            }
        } catch (IOException e) {
            System.out.println("Benchmark failed: " + e);
        }
    }

    // builds an input array: random values 0..n-1 (same as Main), or 0..n-1 ascending/descending
    static int[] makeInput(String caseName, int n) {
        int[] a = new int[n];
        Random r = new Random(SEED + n);
        for (int i = 0; i < n; i++) {
            if (caseName.equals("random")) {
                a[i] = r.nextInt(n);
            } else if (caseName.equals("ascending")) {
                a[i] = i;
            } else {
                a[i] = n - 1 - i;
            }
        }
        return a;
    }

    // saves an array as comma separated integers (the format Main reads)
    static void saveInput(int[] a, String fileName) throws IOException {
        try (FileWriter w = new FileWriter(fileName)) {
            for (int i = 0; i < a.length; i++) {
                if (i != 0) {
                    w.write(",");
                }
                w.write(String.valueOf(a[i]));
            }
        }
    }

    // calls the named sort; returns the sorted array since merge sort returns a new one
    static int[] sortByName(Main m, String name, int[] a) {
        switch (name) {
            case "selection": Main.selectionSort(a); return a;
            case "bubble":    Main.bubbleSort(a);    return a;
            case "insertion": Main.insertionSort(a); return a;
            case "merge":     return m.mergeSort(a, 0, a.length);
            case "quick":     m.quickSort(a, 0, a.length - 1); return a;
            case "heap":      Main.heapSort(a);      return a;
            default: throw new IllegalArgumentException("Unknown sort: " + name);
        }
    }

    // checks the result is actually sorted, to catch bugs in the sorts
    static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[i - 1] > a[i]) {
                return false;
            }
        }
        return true;
    }

    // times one sort on a copy of the data and writes one CSV row
    static void runSort(Main m, PrintWriter out, String sortName, String caseName, int[] data) {
        // fewer trials at the largest sizes so the O(n^2) sorts finish in reasonable time
        int trials = data.length >= 50000 ? 1 : 3;
        long totalNanos = 0;
        long ops = 0;
        boolean ok = true;

        for (int t = 0; t < trials; t++) {
            int[] copy = Arrays.copyOf(data, data.length);
            Main.basicOperation = 0;

            long start = System.nanoTime();
            copy = sortByName(m, sortName, copy);
            long end = System.nanoTime();

            totalNanos += end - start;
            ops = Main.basicOperation;      // same every trial because the input is the same
            ok = ok && isSorted(copy);
        }

        double avgMs = totalNanos / (double) trials / 1_000_000.0;
        out.printf(Locale.US, "sort,%s,%s,%d,%d,%.4f,%b%n", sortName, caseName, data.length, ops, avgMs, ok);
    }

    // runs each sort a few times first so JIT compilation does not skew the small-n timings
    static void warmUp(Main m) {
        int[] data = makeInput("random", 2000);
        for (int round = 0; round < 3; round++) {
            for (String sortName : SORTS) {
                sortByName(m, sortName, Arrays.copyOf(data, data.length));
            }
        }
    }

    // best / average / worst case for sequential and binary search on a sorted array
    static void runSearches(Main m, PrintWriter out, int n) {
        int[] arr = makeInput("ascending", n);      // sorted 0..n-1
        Random r = new Random(SEED + n);

        int[] randomTargets = new int[SEARCH_REPEATS];
        for (int i = 0; i < SEARCH_REPEATS; i++) {
            randomTargets[i] = r.nextInt(n);
        }

        // sequential: best = first element, worst = value not in the array
        runSearchCase(m, out, "sequential", "best", arr, fill(0));
        runSearchCase(m, out, "sequential", "average", arr, randomTargets);
        runSearchCase(m, out, "sequential", "worst", arr, fill(n));

        // binary: best = middle element (found on the first check), worst = value not in the array
        runSearchCase(m, out, "binary", "best", arr, fill(n / 2));
        runSearchCase(m, out, "binary", "average", arr, randomTargets);
        runSearchCase(m, out, "binary", "worst", arr, fill(n));
    }

    // runs one search many times; reports average operations and average time per search
    static void runSearchCase(Main m, PrintWriter out, String algo, String caseName, int[] arr, int[] targets) {
        long totalOps = 0;
        long start = System.nanoTime();

        for (int target : targets) {
            Main.basicOperation = 0;
            if (algo.equals("sequential")) {
                m.selectionSearch(arr, target, false);   // false = treat the array as unsorted
            } else {
                m.binarySearch(arr, target, 0, arr.length);
            }
            totalOps += Main.basicOperation;
        }

        long end = System.nanoTime();
        double avgOps = totalOps / (double) targets.length;
        double avgMs = (end - start) / (double) targets.length / 1_000_000.0;
        out.printf(Locale.US, "search,%s,%s,%d,%.2f,%.6f,n/a%n", algo, caseName, arr.length, avgOps, avgMs);
    }

    // array of SEARCH_REPEATS copies of one value
    static int[] fill(int value) {
        int[] a = new int[SEARCH_REPEATS];
        Arrays.fill(a, value);
        return a;
    }
}