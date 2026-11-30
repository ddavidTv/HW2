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

    //////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    //////////////////////////////////////////////////////////////////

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

    //////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    //////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
    
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1

        BufferedReader bufferedReader = new BufferedReader(new FileReader(fileName));

        String[] myVocabulary;
        String[] myHelperArray;
        int myHelperArrayCounter = 0;

        int tokensCounter = 0;
        String line, normalize_token;
        String[] tokens_in_line;

        // to get count a file's tokens length.
        while ((line = bufferedReader.readLine()) != null) {
            tokens_in_line = line.split(" ");
            tokensCounter += tokens_in_line.length;
        }
        bufferedReader.close();

        myHelperArray = new String[tokensCounter];

        bufferedReader = new BufferedReader(new FileReader(fileName));
        line = null;

        while ((line = bufferedReader.readLine()) != null) {

            tokens_in_line = line.split(" ");

            for (String token : tokens_in_line) {

                normalize_token = normalizeWord(token);

                if (normalize_token != null && normalize_token != SOME_NUM) {

                    if (findIndex(myHelperArray, normalize_token) == -1) {

                        if (myHelperArrayCounter < MAX_VOCABULARY_SIZE) {
                            myHelperArrayCounter++;
                            myHelperArray[myHelperArrayCounter - 1] = normalize_token;
                        }

                    }
                }
            }

        }

        bufferedReader.close();

        if (myHelperArrayCounter != -1) {
            myVocabulary = Arrays.copyOf(myHelperArray, myHelperArrayCounter);
            return myVocabulary;
        }
        return null;

    }

    /*
     * @post: mVocabulary = prev(mVocabulary)

     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2

        int[][] myBigramCounts = new int[vocabulary.length][vocabulary.length];

        BufferedReader bufferedReader = new BufferedReader(new FileReader(fileName));

        String line = null;
        String[] tokens_in_line;
        String p1, p2;
        int index_p1, index_p2;

        // to get count a file's tokens length.
        while ((line = bufferedReader.readLine()) != null) {
            tokens_in_line = line.split(" ");

            if (tokens_in_line.length > 0) {

                for (int i = 0; i < tokens_in_line.length - 1; i++) {

                    p1 = normalizeWord(tokens_in_line[i]);
                    p2 = normalizeWord(tokens_in_line[i + 1]);

                    if (p1 != null && p1 != SOME_NUM && p2 != null && p2 != SOME_NUM) {

                        index_p1 = findIndex(vocabulary, p1);
                        index_p2 = findIndex(vocabulary, p2);

                        if (index_p1 >= 0 && index_p2 >= 0) {
                            myBigramCounts[index_p1][index_p2]++;
                        }

                    }
                }
            }
        }

        bufferedReader.close();

        if (line == null) {
            return myBigramCounts;
        } else
            return null;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3

        int mVocabulary_len = this.mVocabulary.length;
        // To create the vocabulary file - <filename>.voc:

        BufferedWriter bufferWriter1 = new BufferedWriter(new FileWriter(fileName + "1" + VOC_FILE_SUFFIX));
        String first_line = mVocabulary_len + " words";
        bufferWriter1.write(first_line + "\n");
        for (int i = 0; i < mVocabulary_len; i++) {
            bufferWriter1.write(i + ", " + this.mVocabulary[i] + "\n");
        }
        bufferWriter1.close();

        // To create the counts file - <filename>.counts:
        BufferedWriter bufferWriter2 = new BufferedWriter(new FileWriter(fileName + "1" + COUNTS_FILE_SUFFIX));
        for (int i = 0; i < mVocabulary_len; i++) {
            for (int j = 0; j < mVocabulary_len; j++) {
                if (mBigramCounts[i][j] > 0) {
                    bufferWriter2.write(i + "," + j + ":" + mBigramCounts[i][j] + "\n");
                }
            }
        }
        bufferWriter2.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4

        String[] loadedVocabulary = null;
        int[][] loadedBigramCounts;

        BufferedReader bufferedReader1 = new BufferedReader(new FileReader(fileName + ".voc"));
        String line = null;
        // String[] tokens_in_line;

        boolean first_line_flag1 = false;

        while ((line = bufferedReader1.readLine()) != null) {
            if (first_line_flag1 != true) {
                int arr_len = Integer.parseInt(line.split(" ")[0]);
                loadedVocabulary = new String[arr_len];
                first_line_flag1 = true;
            } else {
                loadedVocabulary[Integer.parseInt(line.split(",")[0])] = line.split(",")[1];
            }
        }
        bufferedReader1.close();

        this.mVocabulary = loadedVocabulary;

        BufferedReader bufferedReader2 = new BufferedReader(new FileReader(fileName + ".counts"));
        int vocabulary_len = loadedVocabulary.length;
        loadedBigramCounts = new int[vocabulary_len][vocabulary_len];
        line = null;
        int i, j, val;
        while ((line = bufferedReader2.readLine()) != null) {
            i = Integer.parseInt(line.split(",")[0]);
            j = Integer.parseInt(line.split(",")[1].split(":")[0]);
            val = Integer.parseInt(line.split(",")[1].split(":")[1]);
            loadedBigramCounts[i][j] = val;
        }
        bufferedReader2.close();

        this.mBigramCounts = loadedBigramCounts;

    }

    /*
     * @pre: sentence is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: each two words in the sentence are separated with a single space
     * 
     * @post: if sentence is probable, according to the model, $ret = true, else,
     * $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5

        String[] splittedSentence = sentence.split(" ");
        int index_i, index_j;

        if (splittedSentence.length == 0) {
            return true;
        } else if (splittedSentence.length == 1) {
            if (findIndex(this.mVocabulary, splittedSentence[0]) != -1) {
                return true;
            }
        } else if (splittedSentence.length > 1) {
            for (int i = 0; i < splittedSentence.length - 1; i++) {
                index_i = findIndex(this.mVocabulary, splittedSentence[i]);
                index_j = findIndex(this.mVocabulary, splittedSentence[i + 1]);

                if (index_i != -1 && index_j != -1) { // if index_i and index_j exist (not -1)
                    if (this.mBigramCounts[index_i][index_j] == 0) {
                        return false;
                    }
                } else { // if index_i || index_j not exist (is -1)
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    //////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    //////////////////////////////////////////////////////////////////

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
