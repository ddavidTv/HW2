package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    // builds a model from a file, by calling the methods of Questions 1 and 2 and
    // storing the results in the two fields.
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     * - a token with at least one English letter -> the token in lowercase
     * - a token made only of digits (an integer) -> SOME_NUM
     * - anything else is not a legal word -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * 
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1

        BufferedReader bufferedReader = new BufferedReader(new FileReader(fileName)); // Opens the input file for reading.
        String[] myVocabulary = new String[MAX_VOCABULARY_SIZE]; // Creates an array with the maximum allowed vocabulary
                                                                 // size.
        int count = 0; // Counts the number of unique words inserted into the array.
        String line = null; // Stores the current line read from the file.
        String[] tokens_in_line; // Stores the individual tokens of the current line.
        String normalize_token; // Stores the normalized version of the current token.

        while ((line = bufferedReader.readLine()) != null) { // Reads the file line by line until the end of the file.
            if (line.trim().isEmpty()) {
                continue;
            } // Skips empty lines and lines containing only whitespace.

            tokens_in_line = line.trim().split("\\s+"); // Splits the current line into tokens using whitespace as a
                                                        // separator.

            for (String token : tokens_in_line) { // Iterates over every token in the current line.
                normalize_token = normalizeWord(token); // Normalizes the token according to the assignment rules.
                if (normalize_token != null) { // Checks whether the token is a legal word.
                    if (findIndex(myVocabulary, normalize_token) == -1) { // Checks whether the normalized word is not
                                                                          // already in the vocabulary.
                        if (count < MAX_VOCABULARY_SIZE) { // Checks whether there is still room in the vocabulary
                                                           // array.
                            myVocabulary[count] = normalize_token; // Adds the new word at the next available position.
                            count++; // Increases the number of unique words stored in the array.
                        }
                    }
                }
            }
        }

        bufferedReader.close(); // Closes the file after reading all its contents.

        String[] result = Arrays.copyOf(myVocabulary, count); // Creates a new array containing only the words that were
                                                              // actually inserted.
        return result; // Returns the vocabulary array without unused empty cells.
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2 - Counts the occurrences of consecutive word pairs in the text file.

        int[][] myBigramCounts = new int[vocabulary.length][vocabulary.length]; // Creates a square matrix where each cell stores the count of a specific word pair.
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fileName)); // Opens the input file for reading.
        String line = null; // Stores the current line read from the file.
        String[] tokens_in_line; // Stores the tokens extracted from the current line.
        String p1, p2; // Stores two consecutive normalized words.
        int index_p1, index_p2; // Stores the indexes of the two words in the vocabulary array.

        while ((line = bufferedReader.readLine()) != null) { // Reads the file line by line until the end of the file.

            if (line.trim().isEmpty()) { // Checks whether the current line is empty or contains only whitespace.
                continue; // Skips the current line and moves to the next one.
            }

            tokens_in_line = line.trim().split("\\s+"); // Splits the current line into tokens using whitespace as a separator.
            for (int i = 0; i < tokens_in_line.length - 1; i++) { // Iterates over consecutive token pairs within the current line.
                p1 = normalizeWord(tokens_in_line[i]); // Normalizes the first token of the current pair.
                p2 = normalizeWord(tokens_in_line[i + 1]); // Normalizes the next token of the current pair.
                if (p1 != null && p2 != null) { // Checks whether both tokens are legal words.
                    index_p1 = findIndex(vocabulary, p1); // Finds the index of the first word in the vocabulary.
                    index_p2 = findIndex(vocabulary, p2); // Finds the index of the second word in the vocabulary.
                    if (index_p1 >= 0 && index_p2 >= 0) { // Checks whether both words exist in the vocabulary.
                        myBigramCounts[index_p1][index_p2]++; // Increases the count of the pair where the second word follows the first word.
                    }
                }
            }
        }
        bufferedReader.close(); // Closes the file after reading all its contents.
        return myBigramCounts; // Returns the completed bigram counts matrix.
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: fileName is a legal file path
     */

    public void saveModel(String fileName) throws IOException { // Question 3 - Saves the vocabulary and bigram counts into two text files.

        int mVocabulary_len = this.mVocabulary.length; // Gets the number of words in the vocabulary.

        // To create the vocabulary file - <filename>.voc:
        BufferedWriter bufferWriter1 = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX)); // Creates and opens the vocabulary file for writing.
        String first_line = mVocabulary_len + " words"; // Creates the first line containing the vocabulary size.
        bufferWriter1.write(first_line + "\n"); // Writes the vocabulary size followed by a newline.
        for (int i = 0; i < mVocabulary_len; i++) { // Iterates over all words in the vocabulary.
            bufferWriter1.write(i + "," + this.mVocabulary[i] + "\n"); // Writes each word together with its index, separated by a comma.
        }
        bufferWriter1.close(); // Closes the vocabulary file after writing all the words.

java.io.File vocFile =
        new java.io.File(fileName + VOC_FILE_SUFFIX);

System.out.println("VOC path: " + vocFile.getAbsolutePath());
System.out.println("VOC exists: " + vocFile.exists());



        // To create the counts file - <filename>.counts:
        BufferedWriter bufferWriter2 = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX)); // Creates and opens the bigram counts file for writing.
        for (int i = 0; i < mVocabulary_len; i++) { // Iterates over all rows of the bigram counts matrix.
            for (int j = 0; j < mVocabulary_len; j++) { // Iterates over all columns of the current row.
                if (mBigramCounts[i][j] > 0) { // Checks whether the current word pair appeared at least once in the text.
                    bufferWriter2.write(i + "," + j + ":" + mBigramCounts[i][j] + "\n"); // Writes the two word indexes and their occurrence count.
                }
            }
        }
        bufferWriter2.close(); // Closes the bigram counts file after writing all non-zero counts.

java.io.File countsFile =
        new java.io.File(fileName + COUNTS_FILE_SUFFIX);

System.out.println("COUNTS path: " + countsFile.getAbsolutePath());
System.out.println("COUNTS exists: " + countsFile.exists());



    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4 - Loads the vocabulary and bigram counts from two text files.

        String[] loadedVocabulary; // Stores the vocabulary loaded from the file.
        int[][] loadedBigramCounts; // Stores the bigram counts matrix loaded from the file.

        // Reading the vocabulary file (.voc).
        BufferedReader bufferedReader1 = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX)); // Opens the vocabulary file for reading.
        String line = bufferedReader1.readLine(); // Reads the first line containing the vocabulary size.
        int arr_len = Integer.parseInt(line.split(" ")[0]); // Extracts the number of words from the first line.
        loadedVocabulary = new String[arr_len]; // Creates a new vocabulary array with the required size.
        while ((line = bufferedReader1.readLine()) != null) { // Reads the remaining lines until the end of the file.
            int commaIndex = line.indexOf(','); // Finds the position of the first comma.
            int index = Integer.parseInt(line.substring(0, commaIndex)); // Extracts the word's index.
            String word = line.substring(commaIndex + 1); // Extracts the word while preserving punctuation.
            loadedVocabulary[index] = word; // Stores the word at its corresponding index.
        }
        bufferedReader1.close(); // Closes the vocabulary file.

        // Creating a new bigram counts matrix.
        int vocabulary_len = loadedVocabulary.length; // Gets the number of words in the vocabulary.
        loadedBigramCounts = new int[vocabulary_len][vocabulary_len]; // Creates a new square matrix initialized with zeros.

        // Reading the bigram counts file (.counts).
        BufferedReader bufferedReader2 = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX)); // Opens the countsfile for reading.
        line = null; // Resets the line variable before reading the second file.
        while ((line = bufferedReader2.readLine()) != null) { // Reads the counts file line by line.
            int commaIndex = line.indexOf(','); // Finds the comma separating the two word indexes.
            int colonIndex = line.indexOf(':'); // Finds the colon separating the indexes from the count.
            int i = Integer.parseInt(line.substring(0, commaIndex)); // Extracts the index of the first word.
            int j = Integer.parseInt(line.substring(commaIndex + 1, colonIndex)); // Extracts the index of the second word.
            int val = Integer.parseInt(line.substring(colonIndex + 1)); // Extracts the number of occurrences of the word pair.
            loadedBigramCounts[i][j] = val; // Stores the count at the corresponding matrix position.
        }
        bufferedReader2.close(); // Closes the counts file.

        // Replacing the current model with the newly loaded model.
        this.mVocabulary = loadedVocabulary; // Replaces the current vocabulary with the newly loaded vocabulary.
        this.mBigramCounts = loadedBigramCounts; // Replaces the current counts matrix with the newly loaded matrix.
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else,
     * $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5 - Checks whether a sentence is legal according to the language model.

        if (sentence.isEmpty()) { // Checks whether the sentence is empty.
            return true; // An empty sentence is considered legal.
        }
        String[] splittedSentence = sentence.split(" "); // Splits the sentence into words using a single space as a separator.
        int index_i, index_j; // Stores the indexes of two consecutive words in the vocabulary.
        if (splittedSentence.length == 1) { // Checks whether the sentence contains only one word.
           return findIndex(this.mVocabulary, splittedSentence[0]) != -1; // Checks whether the single word exists in the vocabulary and returns the result.

        } else { // Handles sentences containing two or more words.
            for (int i = 0; i < splittedSentence.length - 1; i++) { // Iterates over all consecutive word pairs in the sentence.
                index_i = findIndex(this.mVocabulary, splittedSentence[i]); // Finds the index of the first word in the vocabulary.
                index_j = findIndex(this.mVocabulary, splittedSentence[i + 1]); // Finds the index of the next word in the vocabulary.

                if (index_i != -1 && index_j != -1) { // Checks whether both words exist in the vocabulary.
                    if (this.mBigramCounts[index_i][index_j] == 0) { // Checks whether the current word pair never appeared in the original text.
                        return false; // Returns false if the word pair does not exist in the language model.
                    }
                } else { // Handles the case where at least one of the words is missing from the vocabulary.
                    return false; // A sentence cannot be legal if one of its words is not in the vocabulary.
                }
            }
            return true; // Returns true if all consecutive word pairs appeared at least once in the original text.
        }
    }

    ///////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of
     * word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words
     * does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the word with the lowest vocabulary index that appears most
     * frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * 
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise
     * calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = w implies that w is the word with the largest
     * cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
