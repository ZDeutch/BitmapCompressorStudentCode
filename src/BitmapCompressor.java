/******************************************************************************
 *  Compilation:  javac BitmapCompressor.java
 *  Execution:    java BitmapCompressor - < input.bin   (compress)
 *  Execution:    java BitmapCompressor + < input.bin   (expand)
 *  Dependencies: BinaryIn.java BinaryOut.java
 *  Data files:   q32x48.bin
 *                q64x96.bin
 *                mystery.bin
 *
 *  Compress or expand binary input from standard input.
 *
 *  % java DumpBinary 0 < mystery.bin
 *  8000 bits
 *
 *  % java BitmapCompressor - < mystery.bin | java DumpBinary 0
 *  1240 bits
 ******************************************************************************/

import jdk.incubator.vector.VectorOperators;

import java.util.ArrayList;

/**
 * The {@code BitmapCompressor} class provides static methods for compressing
 * and expanding a binary bitmap input.
 *
 * @author Robert Sedgewick
 * @author Kevin Wayne
 * @author Zach Blick
 * @author Zander Deutch
 */
public class BitmapCompressor {

    /**
     * Reads a sequence of bits from standard input, compresses them,
     * and writes the results to standard output.
     */
    public static void compress() {
        // Read all bits from input into an Arraylist
        ArrayList<Boolean> bits = new ArrayList<>();

        while (!BinaryStdIn.isEmpty()) {
            boolean bit = BinaryStdIn.readBoolean();
            bits.add(bit);
        }

        // Handle case with empty file
        if (bits.size() == 0) {
            BinaryStdOut.close();
            return;
        }

        // Write the starting bit value in the sequence
        boolean currentBit = bits.get(0);
        BinaryStdOut.write(currentBit);

        // Count consecutive runs of the same bit
        int run = 0;
        for (int i = 0; i < bits.size(); i++) {
            if (bits.get(i) == currentBit) {
                // If the same bit, increment the run length
                run++;
            } else {
                // If a different bit is encountered
                // Write out the run length and switch the new bit value
                BinaryStdOut.write(run, 8);
                currentBit = bits.get(i);

                // Restart run to 1
                run = 1;
            }
        }

        // Write the final run length
        BinaryStdOut.write(run, 8);
        BinaryStdOut.close();
    }

    /**
     * Reads a sequence of bits from standard input, decodes it,
     * and writes the results to standard output.
     */

    public static void expand() {
        // Read the starting bit value
        boolean currentBit = BinaryStdIn.readBoolean();

        // Read the run length and store inside run variable
        while (!BinaryStdIn.isEmpty()) {
            int run = BinaryStdIn.readInt(8);

            // Write out each bit in the given run sequence
            for (int i = 0; i < run; i++) {
                BinaryStdOut.write(currentBit);
            }

            // Move to the opposite bit value for the next run
            currentBit = !currentBit;
        }
        BinaryStdOut.close();
    }

    /**
     * When executed at the command-line, run {@code compress()} if the command-line
     * argument is "-" and {@code expand()} if it is "+".
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        if (args[0].equals("-")) compress();
        else if (args[0].equals("+")) expand();
        else throw new IllegalArgumentException("Illegal command line argument");
    }
}