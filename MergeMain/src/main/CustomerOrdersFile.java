//RENZO PART

package main;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class CustomerOrdersFile {

    private final String fileName = "CustomerOrders.txt";

    // READ CUSTOMER ORDERS
    public List<String> readOrders() throws IOException {

        return Files.readAllLines(Paths.get(fileName));
    }
}
