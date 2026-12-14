//RENZO PART

package main;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

public class RidersInformationFile {

    private final String fileName = "RidersInformation.txt";

    // READ RIDER INFORMATION
    public HashMap<String, String> readRiders()
            throws IOException {

        HashMap<String, String> riderNames = new HashMap<String, String>();

        List<String> riderLines = Files.readAllLines(Paths.get(fileName));

        for (String line : riderLines) {

            String[] data = line.split("\\|", -1);

            if (data.length == 5) {

                String riderID = data[0].trim();
                String riderName = data[1].trim();

                riderNames.put(riderID, riderName);
            }
        }

        return riderNames;
    }
}
