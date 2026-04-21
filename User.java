public class User {
    public String name;
    public String address;
    public String accountNumber;
    public String pin;
    public double balance;

    public User(String name, String address, String accountNumber, String pin, double balance) {
        this.name = name;
        this.address = address;
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
    }

    @Override
    public String toString() {
        return name + "|" + address + "|" + accountNumber + "|" + pin + "|" + balance;
    }
}
