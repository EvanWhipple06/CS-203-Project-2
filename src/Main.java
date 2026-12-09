/*
 * Name: Austyn Streeter & Evan Whipple
 * Course: CS203
 * Term: Fall 26
 * Project Activity # 2
 *
 * Contains: Selection Sort, Bubble Sort, Insertion Sort, Heap Sort.
 * Merge sort, Quicksort, Selection search, Binary search
 * Each sort counts key comparisons and element moves (swaps/assignments)
 * so the experimental data can be compared with the theoretical analysis.
 */

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.io.*;

public class Main {
    // tracks basic operation iterations
    static long basicOperation = 0;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Main main = new Main();
        main.printGui();
    }

    void printGui() {
        // initialize variables
        int input = 0;
        Scanner sc = new Scanner(System.in);
        String activeFile = "";
        File file;

        // named while loop, this contains the main GUI code, in a loop so desired behavior for invalid inputs happens (repeats the code)
        mainLoop:
        while (true) {
            System.out.printf("""
                    \nActive file: %s
                    1) Load/create file
                    2) Apply sort
                    3) Apply search
                    4) Quit
                    """, activeFile.isEmpty() ? "[None selected]" : activeFile);

            // validate user input
            try {
                input = sc.nextInt();
            } catch (Exception ex) {
                System.out.println("Non-numeric input detected. Please try again.");

                // clear scanner
                sc.nextLine();
            }

            // switch case that aligns with the menu previously shown
            switch (input) {
                // load/create file
                case 1:
                    activeFile = loadCreateFile(sc, activeFile);
                    break;
                // apply sort
                case 2:
                    // create file object and check that file exists
                    file = new File(activeFile);
                    if (!file.exists()) {
                        System.out.printf("Error: File %s does not exist\n", file.getName());
                        continue;
                    }

                    applySort(sc, activeFile);
                    break;
                // apply search
                case 3:
                    // create file object and check that file exists
                    file = new File(activeFile);
                    if (!file.exists()) {
                        System.out.printf("Error: File %s does not exist\n", file.getName());
                        continue;
                    }

                    // ask if the file is sorted and clear scanner
                    System.out.println("Is the provided file sorted? (yes/no)");
                    sc.nextLine();
                    boolean sorted = false;
                    try {
                        if (sc.nextLine().substring(0, 1).equalsIgnoreCase("y")) {
                            sorted = true;
                        }
                    } catch (Exception ex) {
                    }

                    applySearch(sc, activeFile, sorted);
                    break;
                // quit
                case 4:
                    System.out.println("4");
                    break mainLoop;
                // reprints the gui if invalid input is provided
                default:
                    System.out.println("Invalid value inputted\n");
                    break;
            }

        }
    }

    // GUI for case 1 of printGUI, separated into another function for clean code. Returns activeFile to update in printGUI.
    String loadCreateFile(Scanner sc, String activeFile) {
        int input = 0;
        String tempFile = "";
        File file;

        // used so that if invalid input is given, it just repeats this section of code
        mainLoop:
        while (true) {
            System.out.printf("""
                    \nActive file: %s
                    1) Load Existing File
                    2) Generate New Random Input
                    3) Generate Sorted Input (Ascending)
                    4) Generate Sorted Input (Descending)
                    5) Return to Main Menu
                    """, activeFile.isEmpty() ? "[None selected]" : activeFile);

            // validate user input
            try {
                input = sc.nextInt();
            } catch (Exception ex) {
                System.out.println("Non-numeric input detected. Please try again.");
                sc.nextLine();
            }

            // switch case that aligns with provided GUI
            switch (input) {
                // load existing file
                case 1:
                    // user input for existing file
                    System.out.println("Input the name of file you wish to use (with extension): ");

                    // clear scanner and get temporary variable to contain input
                    sc.nextLine();
                    tempFile = sc.nextLine();

                    // check that file exists. If it doesnt, report the issue. If it does, assign tempFile to activeFile and return it
                    file = new File(tempFile);
                    if (!file.exists()) {
                        System.out.printf("File %s not found\n", activeFile);
                        continue;
                    } else {
                        activeFile = tempFile;

                        // if file is valid, return the file's name so printGUI can use this value
                        return activeFile;
                    }
                case 2:
                    System.out.println("\nCreating text file, please enter name (extension already provided)");

                    // clear scanner and get user input for file to be created
                    sc.nextLine();
                    tempFile = sc.nextLine();

                    try {
                        file = new File(tempFile + ".txt");
                        if (file.createNewFile()) {
                            System.out.printf("File %s was successfully created\n", file.getName());
                            activeFile = tempFile + ".txt";
                        } else {
                            System.out.printf("Creation of file %s failed %s\n", file.getName(), file.exists() ? "file already exists" : "");
                            continue;
                        }
                    } catch (IOException ex) {
                        System.out.println("Error: " + ex);
                        continue;
                    }
                    // if file creation fails then continue to effectively restart interaction

                    System.out.println("\nGenerating n numbers, what is the desired n?");

                    // get user input for n
                    input = sc.nextInt();

                    try {
                        FileWriter myWriter = new FileWriter(file.getName());
                        Random r = new Random();

                        for (int i = 0; i < input; i++) {
                            // write n random numbers between 0 and n-1, comma separated
                            if (i != 0) {
                                myWriter.write(",");
                            }

                            myWriter.write(String.valueOf(r.nextInt(input)));
                        }

                        // close file writer
                        myWriter.close();
                    } catch (IOException e) {
                        System.out.printf("Failed to write to file %s\n", file.getName());
                    }

                    return activeFile;
                case 3:
                    System.out.println("\nCreating text file, please enter name (extension already provided)");

                    // clear scanner and get user input for file to be created
                    sc.nextLine();
                    tempFile = sc.nextLine();

                    try {
                        file = new File(tempFile + ".txt");
                        if (file.createNewFile()) {
                            System.out.printf("File %s was successfully created\n", file.getName());
                            activeFile = tempFile + ".txt";
                        } else {
                            System.out.printf("Creation of file %s failed %s\n", file.getName(), file.exists() ? "file already exists" : "");
                            continue;
                        }
                    } catch (IOException ex) {
                        System.out.println("Error: " + ex);
                        continue;
                    }
                    // if file creation fails then continue to effectively restart interaction

                    System.out.println("\nGenerating n numbers, what is the desired n?");

                    // get user input for n
                    input = sc.nextInt();

                    try {
                        FileWriter myWriter = new FileWriter(file.getName());

                        for (int i = 0; i < input; i++) {
                            // write n numbers between 0 and n-1, comma separated and ascending
                            if (i != 0) {
                                myWriter.write(",");
                            }

                            myWriter.write(String.valueOf(i));
                        }

                        // close file writer
                        myWriter.close();
                    } catch (IOException e) {
                        System.out.printf("Failed to write to file %s\n", file.getName());
                    }

                    return activeFile;
                case 4:
                    System.out.println("\nCreating text file, please enter name (extension already provided)");

                    // clear scanner and get user input for file to be created
                    sc.nextLine();
                    tempFile = sc.nextLine();

                    try {
                        file = new File(tempFile + ".txt");
                        if (file.createNewFile()) {
                            System.out.printf("File %s was successfully created\n", file.getName());
                            activeFile = tempFile + ".txt";
                        } else {
                            System.out.printf("Creation of file %s failed %s\n", file.getName(), file.exists() ? "file already exists" : "");
                            continue;
                        }
                    } catch (IOException ex) {
                        System.out.println("Error: " + ex);
                        continue;
                    }
                    // if file creation fails then continue to effectively restart interaction

                    System.out.println("\nGenerating n numbers, what is the desired n?");

                    // get user input for n
                    input = sc.nextInt();

                    try {
                        FileWriter myWriter = new FileWriter(file.getName());

                        for (int i = input - 1; i >= 0; i--) {
                            // write n numbers between 0 and n-1, comma separated and ascending
                            if (i != input - 1) {
                                myWriter.write(",");
                            }

                            myWriter.write(String.valueOf(i));
                        }

                        // close file writer
                        myWriter.close();
                    } catch (IOException e) {
                        System.out.printf("Failed to write to file %s\n", file.getName());
                    }

                    return activeFile;
                case 5:
                    System.out.println("Returning to main menu");
                    return activeFile;
                default:
                    System.out.println("Invalid value inputted");
                    continue;
            }
        }
    }

    // the gui for the sort menu
    void applySort(Scanner sc, String activeFile) {
        int input = 0;
        basicOperation = 0;

        // initialize variables for the switch case
        int[] arr;
        long startTime, endTime;
        double elapsedTime;

        // used so that if invalid input is given, it just repeats this section of code
        mainLoop:
        while (true) {
            System.out.printf("""
                    \nActive file: %s
                    1) Selection sort
                    2) Bubble sort
                    3) Insertion sort
                    4) Merge sort
                    5) Quick sort
                    6) Heap sort
                    7) Count sort
                    8) Radix sort
                    9) Run all
                    10) Return to Main Menu
                    """, activeFile.isEmpty() ? "[None selected]" : activeFile);

            // validate user input
            try {
                input = sc.nextInt();
            } catch (Exception ex) {
                System.out.println("Non-numeric input detected. Please try again.");
                sc.nextLine();
            }

            // switch case that aligns with provided GUI
            switch (input) {
                case 1:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    selectionSort(arr);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "selection sort", true, 0, 0);

                    break mainLoop;
                case 2:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    bubbleSort(arr);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "bubble sort", true, 0, 0);

                    break mainLoop;
                case 3:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    insertionSort(arr);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "insertion sort", true, 0, 0);

                    break mainLoop;
                case 4:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    arr = mergeSort(arr, 0, arr.length);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "merge sort", true, 0, 0);

                    break mainLoop;
                case 5:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    quickSort(arr, 0, arr.length - 1);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "quick sort", true, 0, 0);

                    break mainLoop;
                case 6:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    heapSort(arr);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "heap sort", true, 0, 0);

                    break mainLoop;
                case 7:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    countSort(arr);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "count sort", true, 0, 0);

                    break mainLoop;
                case 8:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    radixSort(arr);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arr, activeFile, elapsedTime, "radix sort", true, 0, 0);

                    break mainLoop;
                case 9:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    int[] arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    selectionSort(arrCopy);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "selection sort", true, 0, 0);

                    arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    bubbleSort(arrCopy);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "bubble sort", true, 0, 0);

                    arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    insertionSort(arrCopy);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "insertion sort", true, 0, 0);

                    arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    arrCopy = mergeSort(arrCopy, 0, arr.length);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "merge sort", true, 0, 0);

                    arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    quickSort(arrCopy, 0, arr.length - 1);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "quick sort", true, 0, 0);

                    arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    heapSort(arrCopy);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "heap sort", true, 0, 0);

                    arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    countSort(arrCopy);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "count sort", true, 0, 0);

                    arrCopy = Arrays.copyOf(arr, arr.length);

                    basicOperation = 0;

                    // track the time elapsed
                    startTime = System.nanoTime();

                    radixSort(arrCopy);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n", basicOperation, elapsedTime);

                    log(arrCopy, activeFile, elapsedTime, "radix sort", true, 0, 0);

                    break mainLoop;
                case 10:
                    System.out.println("Returning to main menu");
                    break mainLoop;
                default:
                    System.out.println("Invalid value inputted");
                    continue;
            }
        }
    }

    // reads file of comma separated integers from file into an array, which it returns
    int[] readArrayFromFile(String activeFile) throws IOException {
        int[] arr;

        // read file and split into an array (input is expected to be text file of comma separated numbers)
        String content = Files.readString(Path.of(activeFile));
        String[] values = content.split(",");

        // initialize arr to prepare for mapping values to arr
        arr = new int[values.length];

        // map the String integers into int integers
        for (int i = 0; i < values.length; i++) {
            arr[i] = Integer.parseInt(values[i].trim());
        }

        return arr;
    }

    // saves a file of sorted comma separated integers and a file containing how long in ms it took to run the operation and how many basic operations
    void log(int[] arr, String activeFile, double elapsedTime, String sortType, boolean sort, int value, int index) {
        File file;
        File file2;

        if (sort) {
            // write sorted array into file, write time elapsed and basic operation count and save new file, report new file's name too
            try {
                file = new File(activeFile.substring(0, activeFile.length() - 4) + "-" + sortType + ".txt");
                if (file.createNewFile()) {
                    System.out.printf("File %s was successfully created\n", file.getName());
                    activeFile = file.getName();
                } else {
                    System.out.printf("Creation of file %s failed %s%s\n", file.getName(), file.getName(), file.exists() ? " already exists" : "");
                    return;
                }
            } catch (IOException ex) {
                System.out.println("Error: " + ex);
                return;
            }

            try {
                FileWriter myWriter = new FileWriter(file.getName());

                for (int i = 0; i < arr.length; i++) {
                    // write n random numbers between 0 and n-1, comma separated
                    if (i != 0) {
                        myWriter.write(",");
                    }

                    myWriter.write(String.valueOf(arr[i]));
                }

                // close file writer
                myWriter.close();
            } catch (IOException e) {
                System.out.printf("Failed to write to file %s\n", file.getName());
            }
        }

        try {
            file2 = new File(activeFile.substring(0, activeFile.length() - 4) + "-" + sortType + "-log.txt");
            if (file2.createNewFile()) {
                System.out.printf("File %s was successfully created\n", file2.getName());
            } else {
                System.out.printf("Creation of file %s failed %s%s\n", file2.getName(), file2.getName(), file2.exists() ? " already exists" : "");
                return;
            }
        } catch (IOException ex) {
            System.out.println("Error: " + ex);
            return;
        }

        try {
            FileWriter myWriter2 = new FileWriter(file2.getName());
            myWriter2.write("Basic operations: " + basicOperation + "\n" + "Elapsed time: " + elapsedTime + " ms\n");
            if (!sort) {
                myWriter2.write("Value " + value + " was found at index " + index);
            }

            // close file writer
            myWriter2.close();
        } catch (IOException e) {
            System.out.printf("Failed to write to file %s\n", file2.getName());
        }
    }

    // the gui for the search menu
    void applySearch(Scanner sc, String activeFile, boolean sorted) {
        int input = 0;
        basicOperation = 0;

        // initialize variables for the switch case
        int result;
        int[] arr;
        long startTime, endTime;
        double elapsedTime;

        // used so that if invalid input is given, it just repeats this section of code
        mainLoop:
        while (true) {
            System.out.printf("""
                    \nActive file: %s
                    1) Selection search
                    2) Binary search
                    3) Return to Main Menu
                    """, activeFile.isEmpty() ? "[None selected]" : activeFile);

            // validate user input
            try {
                input = sc.nextInt();
            } catch (Exception ex) {
                System.out.println("Non-numeric input detected. Please try again.");
                sc.nextLine();
            }

            // switch case that aligns with provided GUI
            switch (input) {
                case 1:
                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    System.out.println("Enter desired value to search for: ");
                    // get user input for desired value
                    try {
                        input = sc.nextInt();
                    } catch (Exception ex) {
                        System.out.println("Non-numeric input detected. Please try again.");
                        sc.nextLine();
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    result = selectionSearch(arr, input, sorted);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n" +
                            "Value %d was found at index %d\n", basicOperation, elapsedTime, input, result);

                    log(arr, activeFile, elapsedTime, "selection search", false, input, result);

                    break mainLoop;
                case 2:
                    if(!sorted) {
                        System.out.println("The provided array is not sorted, can no apply binary search");
                        break;
                    }

                    try {
                        arr = readArrayFromFile(activeFile);
                    } catch (Exception ex) {
                        // if it fails report the error
                        System.out.println("Error reading file into array");
                        break;
                    }

                    System.out.println("Enter desired value to search for: ");
                    // get user input for desired value
                    try {
                        input = sc.nextInt();
                    } catch (Exception ex) {
                        System.out.println("Non-numeric input detected. Please try again.");
                        sc.nextLine();
                        break;
                    }

                    // track the time elapsed
                    startTime = System.nanoTime();

                    result = binarySearch(arr, input, 0, arr.length);

                    // track basic operations and elapsed time
                    endTime = System.nanoTime();
                    elapsedTime = (endTime - startTime) / 1_000_000.0;
                    System.out.printf("Basic operations: %s\n" +
                            "Elapsed time: %s ms\n" +
                            "Value %d was found at index %d\n", basicOperation, elapsedTime, input, result);

                    log(arr, activeFile, elapsedTime, "binary search", false, input, result);

                    break mainLoop;
                case 3:
                    System.out.println("Returning to main menu");
                    break mainLoop;
                default:
                    System.out.println("Invalid value inputted");
                    continue;
            }
        }
    }


    int[] mergeSort(int[] arr, int left, int right) {
        // if only one element return
        if (right - left <= 1) {
            return new int[]{arr[left]};
        }

        int midpoint = ((right - left) / 2) + left;

        // divide the array into subarrays and recursively call
        int[] leftHalf = mergeSort(arr, left, midpoint);
        int[] rightHalf = mergeSort(arr, midpoint, right);
        int[] whole = new int[leftHalf.length + rightHalf.length];

        // merge the arrays
        int i = 0, j = 0, k = 0;
        while (i < leftHalf.length && j < rightHalf.length) {
            if (leftHalf[i] <= rightHalf[j]) {
                whole[k] = leftHalf[i];
                i++;
            } else {
                whole[k] = rightHalf[j];
                j++;
            }
            k++;
            basicOperation++;
        }

        // copy remaining elements of leftHalf into whole
        while (i < leftHalf.length) {
            whole[k] = leftHalf[i];
            i++;
            k++;
        }

        // copy remaining elements of rightHalf into whole
        while (j < rightHalf.length) {
            whole[k] = rightHalf[j];
            j++;
            k++;
        }

        return whole;
    }

    // standard lomuto partition code
    int lomutoPartition(int[] array, int left, int right) {
        // pivot is the pivot, and flag is the last value <= the pivot
        int pivot = array[left], flag = left;

        // iterate through and check if current value is less than or equal to partition
        for (int i = left + 1; i <= right; i++) {
            if (array[i] <= pivot) {
                ++flag;

                // swap the value with the first value greater than the partition
                int temp = array[i];
                array[i] = array[flag];
                array[flag] = temp;
            }
            // increment basic operation counter
            ++basicOperation;
        }
        // move the partition into place
        int temp = array[left];
        array[left] = array[flag];
        array[flag] = temp;

        // return the index the partition went into
        return flag;
    }

    // standard recursive implementation of a quicksort algorithm
    void quickSort(int[] array, int left, int right) {
        // check that at least 2 elements are present and the right bound is greater than the left bound
        if (left >= right) {
            return;
        }

        // run the lomuto partition
        int partition = lomutoPartition(array, left, right);

        // recursive call to itself
        quickSort(array, left, partition - 1);
        quickSort(array, partition + 1, right);
    }

    // standard implementation of a counting sort algorithm
    // should have 2n basic operations because it goes through the list twice.
    void countSort(int[] arr) {
        // find the max of the array
        int max = 0;

        for (int k : arr) {
            max = Math.max(max, k);
        }

        // this is the list of number 0-n that is used to sort
        int[] sortingArr = new int[max+1];

        // track the amount of times each number occurs in the array
        for(int i: arr) {
            sortingArr[i]++;
            basicOperation++;
        }

        // populate the return array, go from start of sortingArr to end printing each number the amount of times it occurs\
        int i = 0, j = 0;
        while(i < sortingArr.length) {
            if(sortingArr[i] != 0) {
                sortingArr[i]--;
                arr[j] = i;
                j++;
                basicOperation++;
            } else {
                i++;
            }
        }
    }

    void radixSort(int[] arr) {
        @SuppressWarnings("unchecked")
        // Create 'buckets' of digits 0-9
        ArrayList<Integer>[] buckets = new ArrayList[10];

        for (int i = 0; i < 10; i++) {
            buckets[i] = new ArrayList<>();
        }

        // find the max of the array
        int max = 0, maxLength = 0;

        for (int k : arr) {
            max = Math.max(max, k);
        }

        maxLength = (max + "").length();

        for(int i = 0; i < maxLength; i++) {
            int exponent = (int) Math.pow(10, i);

            // clear the buckets for the sort
            for (int j = 0; j < 10; j++) {
                buckets[j].clear();
            }

            for(int j: arr) {
                basicOperation++;
                // find the value at the ones, tens, hundreds etc, and then put the number into that bucket
                buckets[(j/exponent)%10].add(j);
            }

            for(int j = 0, k = 0, l = 0; j < arr.length; j++, l++) {
                basicOperation++;

                // if bucket is empty move to the next bucket
                if(buckets[k].size() - 1 < l) {k++;l = 0;}

                // take the first number from the bucket and add it back to the original array starting at the start, then remove the value from the bucket
                arr[j] = buckets[k].get(l);
            }
        }
    }

    // standard selection search
    int selectionSearch(int[] arr, int value, boolean sorted) {
        // iterate through array and if the value at index i = value return the index, if sorted and arr[i] > value stop early. If not found return -1
        for (int i = 0; i < arr.length; i++) {
            ++basicOperation;
            if (sorted && arr[i] > value) {
                return -1;
            } else if (arr[i] == value) {
                return i;
            }
        }
        return -1;
    }

    // standard binary search
    int binarySearch(int[] arr, int value, int left, int right) {
        ++basicOperation;
        int middleIndex = (right + left) / 2;
        // base case
        if (left >= right) {
            return -1;
        }

        // if value = arr[index] return index, if value > arr[index] check the upper half of the array, otherwise check lower half
        if (arr[middleIndex] == value) {
            return middleIndex;
        } else if (arr[middleIndex] < value) {
            return binarySearch(arr, value, middleIndex + 1, right);
        } else {
            return binarySearch(arr, value, left, middleIndex);
        }
    }

    // ----- Selection Sort: always Theta(n^2) comparisons -----
    public static void selectionSort(int[] a) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                ++basicOperation;
                if (a[j] < a[minIndex]) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {          // at most n-1 swaps total
                int temp = a[i];
                a[i] = a[minIndex];
                a[minIndex] = temp;
            }
        }
    }

    // ----- Bubble Sort (with early-exit flag): best case O(n) on sorted input -----
    public static void bubbleSort(int[] a) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                ++basicOperation;
                if (a[j] > a[j + 1]) {
                    int temp = a[j];
                    a[j] = a[j+1];
                    a[j+1] = temp;
//                    swap(a, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {               // no swaps means already sorted
                break;
            }
        }
    }

    // ----- Insertion Sort: best O(n), average/worst O(n^2) -----
    public static void insertionSort(int[] a) {
        int n = a.length;
        for (int i = 1; i < n; i++) {
            int key = a[i];
            int j = i - 1;
            // Shift larger elements one position to the right
            while (j >= 0) {
                ++basicOperation;
                if (a[j] > key) {
                    a[j + 1] = a[j];
                    j--;
                } else {
                    break;
                }
            }
            a[j + 1] = key;
        }
    }

    // ----- Heap Sort: O(n log n) in all cases -----
    public static void heapSort(int[] a) {
        int n = a.length;

        // Phase 1: build a max heap from the bottom up
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(a, n, i);
        }

        // Phase 2: repeatedly move the max to the end and restore the heap
        for (int end = n - 1; end > 0; end--) {
            int temp = a[0];
            a[0] = a[end];
            a[end] = temp;
//            swap(a, 0, end);
            heapify(a, end, 0);
        }
    }

    // Sifts a[i] down so the subtree rooted at i is a max heap (iterative)
    private static void heapify(int[] a, int heapSize, int i) {
        while (true) {
            int largest = i;
            int left = 2 * i + 1;
            int right = 2 * i + 2;

            if (left < heapSize) {
                ++basicOperation;
                if (a[left] > a[largest]) {
                    largest = left;
                }
            }
            if (right < heapSize) {
                ++basicOperation;
                if (a[right] > a[largest]) {
                    largest = right;
                }
            }
            if (largest == i) {
                return;
            }
            int temp = a[i];
            a[i] = a[largest];
            a[largest] = temp;
//            swap(a, i, largest);
            i = largest;
        }
    }
}