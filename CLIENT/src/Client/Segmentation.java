package Client;

import com.qcri.farasa.segmenter.Farasa;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

public class Segmentation {

    private Farasa farasaSegmenter;

    // Constructor to initialize FarasaSegmenter
    public Segmentation() throws FileNotFoundException, ClassNotFoundException, IOException {
        farasaSegmenter = new Farasa();
    }

    // Method to segment Arabic text using Farasa
    public String segmentArabicText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Input text cannot be null or empty.");
        }

        try {
            List<String> segmentedWords = farasaSegmenter.segmentLine(text);
            // Join the segmented words into a single string with spaces in between
            return String.join(" , ", segmentedWords);
        } catch (Exception e) {
            throw new RuntimeException("Error during Farasa segmentation", e);
        }
    }
}
