//RENZO PART

package main;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

public class DeliveryStatusesFile {

    private final String fileName = "DeliveryStatuses.txt";

    // READ DELIVERY STATUSES
    public HashMap<String, String> readStatuses()
            throws IOException {

        HashMap<String, String> orderStatuses = new HashMap<String, String>();

        List<String> statusLines = Files.readAllLines(Paths.get(fileName));

        for (String line : statusLines) {

            String[] data = line.split("\\|", -1);

            if (data.length == 2) {

                String orderID = data[0].trim();
                String status = data[1].trim();

                orderStatuses.put(orderID, status);
            }
        }

        return orderStatuses;
    }
}
