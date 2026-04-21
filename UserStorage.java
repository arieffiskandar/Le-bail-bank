import java.io.*;

public class UserStorage {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.txt";

    static {
        try {
            ensureDataDirectory();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void ensureDataDirectory() throws IOException {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        File usersFile = new File(USERS_FILE);
        if (!usersFile.exists()) {
            usersFile.createNewFile();
        }
    }

    public static void saveUser(User user) throws IOException {
        User[] users = getAllUsers();

        // Find and update existing user, or prepare to add new one
        int existingIndex = -1;
        for (int i = 0; i < users.length; i++) {
            if (users[i].accountNumber.equals(user.accountNumber)) {
                existingIndex = i;
                break;
            }
        }

        // Create updated array
        User[] updated;
        if (existingIndex != -1) {
            // Replace existing user
            updated = new User[users.length];
            for (int i = 0; i < users.length; i++) {
                if (i == existingIndex) {
                    updated[i] = user;
                } else {
                    updated[i] = users[i];
                }
            }
        } else {
            // Add new user
            updated = new User[users.length + 1];
            for (int i = 0; i < users.length; i++) {
                updated[i] = users[i];
            }
            updated[users.length] = user;
        }

        writeUsers(updated);
    }

    public static User getUser(String accountNumber) throws IOException {
        User[] users = getAllUsers();
        for (int i = 0; i < users.length; i++) {
            if (users[i].accountNumber.equals(accountNumber)) {
                return users[i];
            }
        }
        return null;
    }

    public static User[] getAllUsers() throws IOException {
        File file = new File(USERS_FILE);

        if (!file.exists()) {
            return new User[0];
        }

        // Pass 1: Count non-empty lines
        int count = 0;
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                count++;
            }
        }
        reader.close();

        // Pass 2: Read into array
        User[] users = new User[count];
        int index = 0;
        reader = new BufferedReader(new FileReader(file));
        while ((line = reader.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                String[] parts = line.split("\\|", 5);
                if (parts.length == 5) {
                    String name = parts[0];
                    String address = parts[1];
                    String accountNumber = parts[2];
                    String pin = parts[3];
                    double balance = Double.parseDouble(parts[4]);
                    users[index] = new User(name, address, accountNumber, pin, balance);
                    index++;
                }
            }
        }
        reader.close();

        return users;
    }

    private static void writeUsers(User[] users) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE));
        for (int i = 0; i < users.length; i++) {
            writer.write(users[i].toString());
            writer.newLine();
        }
        writer.close();
    }

    public static boolean userExists(String accountNumber) throws IOException {
        return getUser(accountNumber) != null;
    }

    public static String generateAccountNumber() throws IOException {
        User[] users = getAllUsers();

        // Build array of existing account numbers
        String[] existingNumbers = new String[users.length];
        for (int i = 0; i < users.length; i++) {
            existingNumbers[i] = users[i].accountNumber;
        }

        String accountNumber;
        boolean found;
        do {
            int randomNum = (int) (Math.random() * 900000) + 100000;
            accountNumber = "ACC" + randomNum;

            // Check if this number already exists
            found = false;
            for (int i = 0; i < existingNumbers.length; i++) {
                if (existingNumbers[i].equals(accountNumber)) {
                    found = true;
                    break;
                }
            }
        } while (found);

        return accountNumber;
    }
}
