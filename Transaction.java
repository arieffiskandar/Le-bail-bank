import java.text.SimpleDateFormat;
import java.util.Date;

public class Transaction {
    public String accountNumber;
    public String type;
    public double amount;
    public double balanceAfter;
    public String timestamp;

    public Transaction(String accountNumber, String type, double amount, double balanceAfter) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    public Transaction(String accountNumber, String type, double amount, double balanceAfter, String timestamp) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return accountNumber + "|" + type + "|" + amount + "|" + balanceAfter + "|" + timestamp;
    }
}
