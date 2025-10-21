class BankAccount {
    private double balance;
    private final int accountNumber;

    public BankAccount(int accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    // Synchronized deposit method
    public synchronized void deposit(double amount) {
        balance += amount;
        System.out.println(Thread.currentThread().getName() + 
            " deposited $" + amount + " to Account #" + accountNumber +
            " | New Balance: $" + balance);
    }

    // Synchronized withdraw method
    public synchronized void withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            System.out.println(Thread.currentThread().getName() + 
                " withdrew $" + amount + " from Account #" + accountNumber +
                " | New Balance: $" + balance);
        } else {
            System.out.println(Thread.currentThread().getName() + 
                " failed to withdraw $" + amount + " from Account #" + accountNumber +
                " | Insufficient funds! Current Balance: $" + balance);
        }
    }

    // Synchronized transfer method between accounts
    public synchronized void transfer(BankAccount toAccount, double amount) {
        if (balance >= amount) {
            this.withdraw(amount);
            toAccount.deposit(amount);
            System.out.println(Thread.currentThread().getName() + 
                " transferred $" + amount + " from Account #" + this.accountNumber +
                " to Account #" + toAccount.accountNumber);
        } else {
            System.out.println(Thread.currentThread().getName() + 
                " failed to transfer $" + amount + " from Account #" + this.accountNumber +
                " to Account #" + toAccount.accountNumber + " (Insufficient funds)");
        }
    }

    public double getBalance() {
        return balance;
    }
}

// Runnable transaction task
class TransactionTask implements Runnable {
    private final BankAccount fromAccount;
    private final BankAccount toAccount;
    private final double amount;

    public TransactionTask(BankAccount from, BankAccount to, double amount) {
        this.fromAccount = from;
        this.toAccount = to;
        this.amount = amount;
    }

    @Override
    public void run() {
        fromAccount.transfer(toAccount, amount);
    }
}

public class BankTransactionSystem {
    public static void main(String[] args) {
        BankAccount acc1 = new BankAccount(1001, 1000);
        BankAccount acc2 = new BankAccount(1002, 800);
        BankAccount acc3 = new BankAccount(1003, 500);

        // Create threads to simulate concurrent transactions
        Thread t1 = new Thread(new TransactionTask(acc1, acc2, 200), "Thread-1");
        Thread t2 = new Thread(new TransactionTask(acc2, acc3, 150), "Thread-2");
        Thread t3 = new Thread(new TransactionTask(acc3, acc1, 300), "Thread-3");
        Thread t4 = new Thread(() -> acc1.deposit(100), "Thread-4");
        Thread t5 = new Thread(() -> acc2.withdraw(50), "Thread-5");

        // Start all threads
        t1.start();
        t2.start();
        t3.start();
        t4.start();
        t5.start();

        // Wait for all threads to complete
        try {
            t1.join();
            t2.join();
            t3.join();
            t4.join();
            t5.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n--- Final Balances ---");
        System.out.println("Account #1001: $" + acc1.getBalance());
        System.out.println("Account #1002: $" + acc2.getBalance());
        System.out.println("Account #1003: $" + acc3.getBalance());
    }
}