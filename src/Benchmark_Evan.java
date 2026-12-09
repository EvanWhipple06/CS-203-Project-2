/*
 * Name: Evan Whipple
 * Course: CS203
 * Term: Fall 26
 * Project Activity # 2
 *
 * Benchmark_Evan.java
 *
 * Runs all eight sorting algorithms and both searching algorithms from Main.
 * Quick Sort best-case input is specially constructed for its first-pivot
 * Lomuto partition and validated before every run.
 * Input files are saved in benchmark-inputs/ and results are appended to
 * Benchmark_Evan_Results.csv.
 *
 * Compile:
 *   javac Main.java Benchmark_Evan.java
 *
 * Run:
 *   java -Xss16m Benchmark_Evan
 *
 * In an IDE, put -Xss16m in the run configuration's VM options.
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class Benchmark_Evan {

    private static final int[] SIZES = {
            100_000, 250_000, 500_000, 1_000_000, 2_500_000
    };

    private static final String[] SORTS = {
            "selection", "bubble", "insertion", "merge",
            "quick", "heap", "count", "radix"
    };

    private static final String[] SEARCHES = {
            "selection-search", "binary-search"
    };

    private static final long SEED = 203L;
    private static final String INPUT_DIR = "benchmark-inputs";
    private static final String RESULTS_FILE = "Benchmark_Evan_Results.csv";

    private static final String CSV_HEADER =
            "type,algorithm,case,n,actual_operations,predicted_operations," +
            "time_ms,status,correct,failure_reason,attempt";

    private static final int TOTAL_TESTS = 150;

    private static volatile int processedTests = 0;
    private static volatile String currentTest = "Preparing benchmark";
    private static volatile long currentTestStart = 0L;
    private static volatile boolean progressRunning = false;

    private static final Set<String> completedKeys = new HashSet<>();
    private static final Map<String, Integer> attemptNumbers = new HashMap<>();

    public static void main(String[] args) {
        // This is the main benchmark thread. Set -Xss16m in the JVM options.
        runAll();
    }

    private static void runAll() {
        Path inputDirectory = Path.of(INPUT_DIR);
        Path resultsPath = Path.of(RESULTS_FILE);

        try {
            Files.createDirectories(inputDirectory);
            loadPreviousResults(resultsPath);

            try (BufferedWriter csv = openResultsFile(resultsPath)) {
                warmUp();

                startProgressReporter();

                System.out.println("Starting/resuming benchmark.");
                System.out.println("Input files: " + inputDirectory.toAbsolutePath());
                System.out.println("Results: " + resultsPath.toAbsolutePath());
                System.out.println("Planned tests: " + TOTAL_TESTS);
                System.out.println("Quick Sort worst case uses ascending input.");
                System.out.println("Predicted Quick Sort worst-case comparisons are stored separately.");
                System.out.println("WARNING: quadratic algorithms at 2.5m and 5m may take an extremely long time.");

                for (int n : SIZES) {
                    runSize(n, csv);
                }

                progressRunning = false;
                printProgressLine();
                System.out.println();

                System.out.println("Benchmark session finished.");
                System.out.println("Completed tests recorded: " + completedKeys.size());
                System.out.println("Results saved to: " + resultsPath.toAbsolutePath());
            } finally {
                progressRunning = false;
            }

        } catch (IOException ex) {
            System.err.println("Benchmark could not continue: " + safeText(ex.toString()));
        }
    }

    private static BufferedWriter openResultsFile(Path path) throws IOException {
        boolean needsHeader = !Files.exists(path) || Files.size(path) == 0;

        if (!needsHeader) {
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String existingHeader = reader.readLine();
                if (!CSV_HEADER.equals(existingHeader)) {
                    throw new IOException(
                            "The existing results CSV has a different format. " +
                            "Rename it or move it before starting this benchmark."
                    );
                }
            }
        }

        BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );

        if (needsHeader) {
            writer.write(CSV_HEADER);
            writer.newLine();
            writer.flush();
        }

        return writer;
    }

    /*
     * Each test attempt writes an INCOMPLETE row before it begins, then writes
     * a second row with its final status. This is append-only, so an interrupted
     * attempt remains in the CSV when a later attempt is made.
     */
    private static void loadPreviousResults(Path path) throws IOException {
        completedKeys.clear();
        attemptNumbers.clear();

        if (!Files.exists(path) || Files.size(path) == 0) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                // The first four fields never contain commas. Failure text is sanitized.
                String[] fields = line.split(",", -1);
                if (fields.length < 11) {
                    continue; // ignore a truncated final CSV line
                }

                String key = makeKey(fields[0], fields[1], fields[2], fields[3]);

                if ("COMPLETE".equals(fields[7])) {
                    completedKeys.add(key);
                }

                try {
                    int attempt = Integer.parseInt(fields[10]);
                    attemptNumbers.put(key, Math.max(attemptNumbers.getOrDefault(key, 0), attempt));
                } catch (NumberFormatException ignored) {
                    // A malformed/truncated attempt field is ignored.
                }
            }
        }
    }

    private static String makeKey(String type, String algorithm, String caseName, String n) {
        return type + "|" + algorithm + "|" + caseName + "|" + n;
    }

    private static void runSize(int n, BufferedWriter csv) throws IOException {
        System.out.println();
        System.out.println("Preparing input files for n = " + n);

        // Shared ascending input: best case for seven sorts, worst case for this Quick Sort.
        int[] ascending = loadOrCreateInput("ascending", n);

        // Seven non-Quick sorts use ascending for their best case.
        for (String sort : SORTS) {
            if (!"quick".equals(sort)) {
                runSortTest(csv, sort, "best", n, ascending, null);
            }
        }

        // Quick Sort has its own specially constructed balanced-pivot best-case input.
        int[] quickBest = loadOrCreateQuickBest(n);
        runSortTest(csv, "quick", "best", n, quickBest, null);

        // All algorithms use the exact same random file for their average-case test.
        int[] random = loadOrCreateInput("random", n);
        for (String sort : SORTS) {
            runSortTest(csv, sort, "average", n, random, null);
        }
        random = null;

        // Seven non-Quick sorts use descending input for their worst case.
        int[] descending = loadOrCreateInput("descending", n);
        for (String sort : SORTS) {
            if (!"quick".equals(sort)) {
                runSortTest(csv, sort, "worst", n, descending, null);
            }
        }
        descending = null;

        // First-element Lomuto Quick Sort has its worst case on ascending distinct values.
        runSortTest(
                csv,
                "quick",
                "worst",
                n,
                ascending,
                ((long) n * (n - 1L)) / 2L
        );

        // Search tests reuse the same ascending input file.
        runSearchTests(csv, n, ascending);

        System.out.println("Finished scheduling tests for n = " + n);
    }

    private static int[] loadOrCreateInput(String kind, int n) throws IOException {
        Path file = Path.of(INPUT_DIR, "n" + n + "-" + kind + ".txt");

        if (Files.exists(file)) {
            try {
                return readCommaSeparatedInput(file, n);
            } catch (IOException invalidOrIncompleteFile) {
                // A previous run may have been interrupted while creating this input.
                Files.delete(file);
            }
        }

        int[] data = new int[n];
        Random random = new Random(SEED + n);

        for (int i = 0; i < n; i++) {
            switch (kind) {
                case "ascending":
                    data[i] = i;
                    break;
                case "descending":
                    data[i] = n - 1 - i;
                    break;
                case "random":
                    data[i] = random.nextInt(n);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown input kind: " + kind);
            }
        }

        saveInput(data, file);
        return data;
    }

    /*
     * Builds and validates a best-case ordering specifically for Main's
     * first-element Lomuto partition. Lomuto moves the pivot to the position
     * of the LAST value <= the pivot, so the left subtree's intended root must
     * be emitted last before partitioning. The rotated helper does that.
     */
    private static int[] loadOrCreateQuickBest(int n) throws IOException {
        Path file = Path.of(INPUT_DIR, "n" + n + "-quick-best.txt");

        // Compare the entire saved input with the canonical corrected ordering.
        // This prevents an older, same-length but incorrect generator file from
        // silently being reused.
        int[] expected = new int[n];
        int[] next = {0};
        fillMedianFirst(expected, 0, n - 1, next);

        if (Files.exists(file)) {
            try {
                int[] existing = readCommaSeparatedInput(file, n);
                if (Arrays.equals(existing, expected)) {
                    System.out.println("Validated existing Quick Sort best-case input: " + file.getFileName());
                    return existing;
                }
                System.out.println("Existing Quick Sort best-case input was incorrect; regenerating " + file.getFileName());
            } catch (IOException invalidOrIncompleteFile) {
                System.out.println("Existing Quick Sort best-case input was invalid; regenerating " + file.getFileName());
            }
            Files.delete(file);
        }

        saveInput(expected, file);
        System.out.println("Generated validated Quick Sort best-case input: " + file.getFileName());
        return expected;
    }

    private static void fillMedianFirst(int[] data, int low, int high, int[] next) {
        if (low > high) {
            return;
        }

        int middle = low + (high - low) / 2;
        data[next[0]++] = middle;

        // Lomuto swaps the pivot with the final value <= pivot. Put the
        // intended left-subtree root at the end so it becomes that subarray's
        // first element after the partition.
        fillMedianFirstRotated(data, low, middle - 1, next);

        // The right side retains its relative positions after the pivot swap.
        fillMedianFirst(data, middle + 1, high, next);
    }

    private static void fillMedianFirstRotated(int[] data, int low, int high, int[] next) {
        if (low > high) {
            return;
        }

        int middle = low + (high - low) / 2;

        // Emit the left subtree in rotated form, the right subtree normally,
        // then this subtree's root at the end.
        fillMedianFirstRotated(data, low, middle - 1, next);
        fillMedianFirst(data, middle + 1, high, next);
        data[next[0]++] = middle;
    }

    private static void saveInput(int[] data, Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {

            for (int i = 0; i < data.length; i++) {
                if (i > 0) {
                    writer.write(',');
                }
                writer.write(Integer.toString(data[i]));
            }
        }
    }

    /*
     * Reads the comma-separated format used by Main.readArrayFromFile without
     * creating a huge String and String[] for multi-million-element inputs.
     */
    private static int[] readCommaSeparatedInput(Path file, int expectedSize) throws IOException {
        int[] result = new int[expectedSize];
        int count = 0;
        int value = 0;
        boolean hasDigit = false;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            int ch;
            while ((ch = reader.read()) != -1) {
                if (ch >= '0' && ch <= '9') {
                    hasDigit = true;
                    value = value * 10 + (ch - '0');
                } else if (ch == ',' || Character.isWhitespace(ch)) {
                    if (hasDigit) {
                        if (count >= expectedSize) {
                            throw new IOException("Input file contains more than " + expectedSize + " values: " + file);
                        }
                        result[count++] = value;
                        value = 0;
                        hasDigit = false;
                    }
                } else {
                    throw new IOException("Invalid character in input file " + file + ": " + (char) ch);
                }
            }
        }

        if (hasDigit) {
            if (count >= expectedSize) {
                throw new IOException("Input file contains more than " + expectedSize + " values: " + file);
            }
            result[count++] = value;
        }

        if (count != expectedSize) {
            throw new IOException(
                    "Input file has " + count + " values, expected " + expectedSize + ": " + file
            );
        }

        return result;
    }

    private static void runSortTest(
            BufferedWriter csv,
            String sortName,
            String caseName,
            int n,
            int[] source,
            Long predictedOperations
    ) throws IOException {

        String key = makeKey("sort", sortName, caseName, Integer.toString(n));
        String description = "SORT " + sortName + " | " + caseName + " | n=" + n;

        if (completedKeys.contains(key)) {
            markProcessed(description + " (already complete; skipped)");
            return;
        }

        int attempt = attemptNumbers.getOrDefault(key, 0) + 1;
        attemptNumbers.put(key, attempt);

        appendRecord(csv, "sort", sortName, caseName, n,
                0L, predictedOperations, 0.0, "INCOMPLETE", "", "Test started", attempt);

        beginTest(description);

        long operations = 0L;
        long start = System.nanoTime();
        double elapsedMs = 0.0;
        String status = "INCOMPLETE";
        String correct = "";
        String reason = "";

        try {
            int[] working = Arrays.copyOf(source, source.length);
            Main.basicOperation = 0;
            start = System.nanoTime();

            switch (sortName) {
                case "selection":
                    Main.selectionSort(working);
                    break;
                case "bubble":
                    Main.bubbleSort(working);
                    break;
                case "insertion":
                    Main.insertionSort(working);
                    break;
                case "merge":
                    working = new Main().mergeSort(working, 0, working.length);
                    break;
                case "quick":
                    new Main().quickSort(working, 0, working.length - 1);
                    break;
                case "heap":
                    Main.heapSort(working);
                    break;
                case "count":
                    new Main().countSort(working);
                    break;
                case "radix":
                    new Main().radixSort(working);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown sort: " + sortName);
            }

            elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            operations = Main.basicOperation;

            boolean sorted = isSorted(working);
            correct = Boolean.toString(sorted);

            if (sorted) {
                status = "COMPLETE";
            } else {
                reason = "Output failed sortedness validation";
            }

        } catch (StackOverflowError error) {
            elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            operations = Main.basicOperation;
            reason = "StackOverflowError";
        } catch (RuntimeException error) {
            elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            operations = Main.basicOperation;
            reason = error.getClass().getSimpleName() + ": " + safeText(error.getMessage());
        }

        appendRecord(csv, "sort", sortName, caseName, n,
                operations, predictedOperations, elapsedMs, status, correct, reason, attempt);

        if ("COMPLETE".equals(status)) {
            completedKeys.add(key);
        }

        finishTest(description, status, operations, elapsedMs, reason);
    }

    private static void runSearchTests(BufferedWriter csv, int n, int[] ascending) throws IOException {
        Random random = new Random(SEED + n);
        int averageTarget = random.nextInt(n);

        runSearchTest(csv, "selection-search", "best", n, ascending, 0, 0);
        runSearchTest(csv, "selection-search", "average", n, ascending, averageTarget, averageTarget);
        runSearchTest(csv, "selection-search", "worst", n, ascending, n, -1);

        runSearchTest(csv, "binary-search", "best", n, ascending, n / 2, n / 2);
        runSearchTest(csv, "binary-search", "average", n, ascending, averageTarget, averageTarget);
        runSearchTest(csv, "binary-search", "worst", n, ascending, n, -1);
    }

    private static void runSearchTest(
            BufferedWriter csv,
            String algorithm,
            String caseName,
            int n,
            int[] ascending,
            int target,
            int expectedIndex
    ) throws IOException {

        String key = makeKey("search", algorithm, caseName, Integer.toString(n));
        String description = "SEARCH " + algorithm + " | " + caseName + " | n=" + n;

        if (completedKeys.contains(key)) {
            markProcessed(description + " (already complete; skipped)");
            return;
        }

        int attempt = attemptNumbers.getOrDefault(key, 0) + 1;
        attemptNumbers.put(key, attempt);

        appendRecord(csv, "search", algorithm, caseName, n,
                0L, null, 0.0, "INCOMPLETE", "", "Test started", attempt);

        beginTest(description);

        long operations = 0L;
        long start = System.nanoTime();
        double elapsedMs = 0.0;
        String status = "INCOMPLETE";
        String correct = "";
        String reason = "";

        try {
            Main.basicOperation = 0;
            start = System.nanoTime();

            int result;
            Main main = new Main();

            if ("selection-search".equals(algorithm)) {
                result = main.selectionSearch(ascending, target, false);
            } else {
                result = main.binarySearch(ascending, target, 0, ascending.length);
            }

            elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            operations = Main.basicOperation;

            boolean foundExpected = result == expectedIndex;
            correct = Boolean.toString(foundExpected);

            if (foundExpected) {
                status = "COMPLETE";
            } else {
                reason = "Search returned index " + result + "; expected " + expectedIndex;
            }

        } catch (StackOverflowError error) {
            elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            operations = Main.basicOperation;
            reason = "StackOverflowError";
        } catch (RuntimeException error) {
            elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            operations = Main.basicOperation;
            reason = error.getClass().getSimpleName() + ": " + safeText(error.getMessage());
        }

        appendRecord(csv, "search", algorithm, caseName, n,
                operations, null, elapsedMs, status, correct, reason, attempt);

        if ("COMPLETE".equals(status)) {
            completedKeys.add(key);
        }

        finishTest(description, status, operations, elapsedMs, reason);
    }

    private static boolean isSorted(int[] data) {
        for (int i = 1; i < data.length; i++) {
            if (data[i - 1] > data[i]) {
                return false;
            }
        }
        return true;
    }

    private static void appendRecord(
            BufferedWriter csv,
            String type,
            String algorithm,
            String caseName,
            int n,
            long actualOperations,
            Long predictedOperations,
            double timeMs,
            String status,
            String correct,
            String reason,
            int attempt
    ) throws IOException {

        String predicted = predictedOperations == null ? "" : predictedOperations.toString();
        String line = String.join(",",
                type,
                algorithm,
                caseName,
                Integer.toString(n),
                Long.toString(actualOperations),
                predicted,
                String.format(Locale.US, "%.4f", timeMs),
                status,
                correct,
                safeText(reason),
                Integer.toString(attempt)
        );

        csv.write(line);
        csv.newLine();
        csv.flush();
    }

    private static String safeText(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(',', ';')
                .replace('\n', ' ')
                .replace('\r', ' ')
                .replace('"', '\'');
    }

    private static void warmUp() {
        System.out.println("Warming up algorithms...");
        int[] sample = new int[2_000];
        Random random = new Random(SEED);

        for (int i = 0; i < sample.length; i++) {
            sample[i] = random.nextInt(sample.length);
        }

        Main main = new Main();
        for (int round = 0; round < 2; round++) {
            for (String sort : SORTS) {
                int[] copy = Arrays.copyOf(sample, sample.length);
                Main.basicOperation = 0;

                switch (sort) {
                    case "selection": Main.selectionSort(copy); break;
                    case "bubble": Main.bubbleSort(copy); break;
                    case "insertion": Main.insertionSort(copy); break;
                    case "merge": main.mergeSort(copy, 0, copy.length); break;
                    case "quick": main.quickSort(copy, 0, copy.length - 1); break;
                    case "heap": Main.heapSort(copy); break;
                    case "count": main.countSort(copy); break;
                    case "radix": main.radixSort(copy); break;
                    default: throw new IllegalArgumentException(sort);
                }
            }
        }

        Main.basicOperation = 0;
        System.out.println("Warm-up complete.");
    }

    private static void startProgressReporter() {
        progressRunning = true;

        Thread reporter = new Thread(() -> {
            while (progressRunning) {
                printProgressLine();
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, "benchmark-progress");

        reporter.setDaemon(true);
        reporter.start();
    }

    private static synchronized void printProgressLine() {
        long elapsedSeconds = currentTestStart == 0L
                ? 0L
                : (System.nanoTime() - currentTestStart) / 1_000_000_000L;

        double percent = processedTests * 100.0 / TOTAL_TESTS;

        System.out.printf(
                Locale.US,
                "\rProgress: %d/%d (%.1f%%) | %s | current test: %ds",
                processedTests,
                TOTAL_TESTS,
                percent,
                currentTest,
                elapsedSeconds
        );
        System.out.flush();
    }

    private static void beginTest(String description) {
        currentTest = description;
        currentTestStart = System.nanoTime();
    }

    private static void markProcessed(String description) {
        currentTest = description;
        currentTestStart = 0L;
        processedTests++;
    }

    private static void finishTest(
            String description,
            String status,
            long operations,
            double elapsedMs,
            String reason
    ) {
        processedTests++;
        currentTest = description + " -> " + status;
        currentTestStart = 0L;

        synchronized (System.out) {
            System.out.printf(
                    Locale.US,
                    "%n[%d/%d] %s | operations=%d | time=%.4f ms",
                    processedTests,
                    TOTAL_TESTS,
                    description,
                    operations,
                    elapsedMs
            );

            if (!"COMPLETE".equals(status)) {
                System.out.print(" | reason=" + safeText(reason));
            }
            System.out.println();
        }
    }
}
