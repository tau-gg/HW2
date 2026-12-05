package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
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
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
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

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] vocabulary = new String[MAX_VOCABULARY_SIZE];
        int word_count = 0;
        File file = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            String[] tokens = line.trim().split("\\s+");
            for (String token : tokens) {
                String word = normalizeWord(token);
                if (word != null && findIndex(vocabulary, word) == ELEMENT_NOT_FOUND) {
                    vocabulary[word_count++] = word;
                    if (word_count == MAX_VOCABULARY_SIZE) {
                        bufferedReader.close();
                        return vocabulary;
                    }
                }
            }
        }
        bufferedReader.close();
        return Arrays.copyOfRange(vocabulary, 0, word_count);
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] counts = new int[vocabulary.length][vocabulary.length];
        File file = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            String[] tokens = line.trim().split("\\s+");
            for (int i = 0; i < tokens.length - 1; i++) {
                String curr = normalizeWord(tokens[i]);
                String next = normalizeWord(tokens[i+1]);
                int curr_index;
                int next_index;
                if ((curr_index = findIndex(vocabulary, curr)) != ELEMENT_NOT_FOUND &&
                    (next_index = findIndex(vocabulary, next)) != ELEMENT_NOT_FOUND)
                {
                    counts[curr_index][next_index]++;
                }
            }
        }
        bufferedReader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        String voc_filename = fileName + VOC_FILE_SUFFIX;
        String counts_filename = fileName + COUNTS_FILE_SUFFIX;
        File voc_file = new File(voc_filename);
        File counts_file = new File(counts_filename);
        BufferedWriter voc_writer = new BufferedWriter(new FileWriter(voc_file));
        BufferedWriter counts_writer = new BufferedWriter(new FileWriter(counts_file));

        voc_writer.write(String.format("%d words", mVocabulary.length)); voc_writer.newLine();

        for (int i = 0; i < mVocabulary.length; i++) {
            voc_writer.write(String.format("%d,%s", i, mVocabulary[i]));
            voc_writer.newLine();

            for (int j = 0; j < mVocabulary.length; j++) {
                if (mBigramCounts[i][j] > 0) {
                    counts_writer.write(String.format("%d,%d:%d", i, j, mBigramCounts[i][j]));
                    counts_writer.newLine();
                }
            }
        }

        voc_writer.close();
        counts_writer.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        String voc_filename = fileName + VOC_FILE_SUFFIX;
        String counts_filename = fileName + COUNTS_FILE_SUFFIX;
        File voc_file = new File(voc_filename);
        File counts_file = new File(counts_filename);
        BufferedReader voc_reader = new BufferedReader(new FileReader(voc_file));
        BufferedReader counts_reader = new BufferedReader(new FileReader(counts_file));

        int word_count = Integer.parseInt(voc_reader.readLine().split(" ")[0]);
        mVocabulary = new String[word_count];
        mBigramCounts = new int[word_count][word_count];

        String line;
        while ((line = voc_reader.readLine()) != null) {
            String[] word_data = line.split(",");
            int index = Integer.parseInt(word_data[0]);
            String word = word_data[1];

            mVocabulary[index] = word;
        }

        voc_reader.close();

        while ((line = counts_reader.readLine()) != null) {
            String[] counts_data = line.split(",|:");
            int i = Integer.parseInt(counts_data[0]);
            int j = Integer.parseInt(counts_data[1]);
            int count = Integer.parseInt(counts_data[2]);

            mBigramCounts[i][j] = count;
        }

        counts_reader.close();
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        sentence = sentence.trim();

        // empty sentence
        if (sentence.length() == 0) {
            return true;
        }

        String[] words = sentence.split("\\s+");

        // one-word sentence
        if (words.length == 1) {
            return findIndex(mVocabulary, words[0]) != ELEMENT_NOT_FOUND;
        }

        // sentence is two or more words
        for (int i = 0; i < words.length - 1; i++) {
            String curr = words[i];
            String next = words[i+1];
            int curr_index;
            int next_index;
            if ((curr_index = findIndex(mVocabulary, curr)) == ELEMENT_NOT_FOUND ||
                (next_index = findIndex(mVocabulary, next)) == ELEMENT_NOT_FOUND ||
                mBigramCounts[curr_index][next_index] == 0)
            {
                return false;
            }
        }
        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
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
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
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
