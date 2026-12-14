//RENZO PART

package main;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DeliverySummaryFile {

    private final String fileName = "DeliverySummary.txt";

    // READ DASHBOARD SUMMARY
    public String[] readSummary() throws IOException {

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(fileName))) {

            String line = reader.readLine();

            if (line != null) {
                return line.split("\\|", -1);
            }
        }

        return null;
    }
}
