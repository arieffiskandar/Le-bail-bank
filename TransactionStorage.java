import java.io.*;

public class TransactionStorage {
    private static final String DATA_DIR = "data";
    private static final String TRANSACTIONS_FILE = DATA_DIR + File.separator + "transactions.txt";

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
        File transFile = new File(TRANSACTIONS_FILE);
        if (!transFile.exists()) {
            transFile.createNewFile();
        }
    }

    public static void logTransaction(Transaction transaction) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE, true));
        writer.write(transaction.toString());
        writer.newLine();
        writer.close();
    }

    public static Transaction[] getLastTransactions(String accountNumber, int limit) throws IOException {
        Transaction[] allTransactions = getAllTransactions();

        // Filter transactions for this account
        Transaction[] userTransactions = new Transaction[allTransactions.length];
        int userCount = 0;
        for (int i = 0; i < allTransactions.length; i++) {
            if (allTransactions[i].accountNumber.equals(accountNumber)) {
                userTransactions[userCount] = allTransactions[i];
                userCount++;
            }
        }

        // Get last 'limit' transactions
        int startIndex = Math.max(0, userCount - limit);
        Transaction[] lastTransactions = new Transaction[userCount - startIndex];
        int index = 0;
        for (int i = startIndex; i < userCount; i++) {
            lastTransactions[index] = userTransactions[i];
            index++;
        }

        // Reverse the array (most recent first)
        reverseArray(lastTransactions);

        return lastTransactions;
    }

    public static Transaction[] getAllTransactions() throws IOException {
        File file = new File(TRANSACTIONS_FILE);

        if (!file.exists()) {
            return new Transaction[0];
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
        Transaction[] transactions = new Transaction[count];
        int index = 0;
        reader = new BufferedReader(new FileReader(file));
        while ((line = reader.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                String[] parts = line.split("\\|", 5);
                if (parts.length == 5) {
                    String accountNum = parts[0];
                    String type = parts[1];
                    double amount = Double.parseDouble(parts[2]);
                    double balanceAfter = Double.parseDouble(parts[3]);
                    String timestamp = parts[4];
                    transactions[index] = new Transaction(accountNum, type, amount, balanceAfter, timestamp);
                    index++;
                }
            }
        }
        reader.close();

        return transactions;
    }

    private static void reverseArray(Transaction[] arr) {
        int n = arr.length;
        for (int i = 0; i < n / 2; i++) {
            // Swap elements at i and (n-1-i)
            Transaction temp = arr[i];
            arr[i] = arr[n - 1 - i];
            arr[n - 1 - i] = temp;
        }
    }
}
