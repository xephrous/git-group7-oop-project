//RENZO PART

package main;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class FileHandlerLogin {

    private final String filePath = "data/login credentials.txt";

    public FileHandlerLogin() {
        createCredentials();
    }

    
    public void createCredentials() {

        try {
            File folder = new File("data");

            if (!folder.exists()) {
                folder.mkdirs();
            }

            File file = new File(filePath);

            // Only creates default credentials if file does not exist
            if (!file.exists()) {

                FileWriter writer = new FileWriter(file);

                writer.write("RestaurantAdmin,123456");
                writer.close();
            }

        } catch (IOException e) {
            System.out.println("Error creating credentials: " + e);
        }
    }

    // Checks the entered username and password
    public boolean checkCredentials(String username, String password) {

        try {
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {

                String line = scanner.nextLine();
                String[] credentials = line.split(",", 2);

                if (credentials.length == 2
                        && username.equals(credentials[0])
                        && password.equals(credentials[1])) {

                    scanner.close();
                    return true;
                }
            }

            scanner.close();

        } catch (IOException e) {
            System.out.println("Error reading credentials: " + e);
        }

        return false;
    }
}
