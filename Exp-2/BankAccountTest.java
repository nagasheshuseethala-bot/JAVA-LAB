import java.lang.reflect.Field;
import java.util.Random;

class BankAccount {

    private String owner;
    private long balanceCents;

    public BankAccount(String owner, long balanceCents) {
        if (owner == null || owner.trim().isEmpty()) {
            throw new IllegalArgumentException("Blank owner");
        }

        if (balanceCents < 0) {
            throw new IllegalArgumentException("Negative balance");
        }

        this.owner = owner;
        this.balanceCents = balanceCents;
    }

    public long getBalanceCents() {
        return balanceCents;
    }

    public void setBalanceCents(long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Negative balance");
        }
        balanceCents = amount;
    }

    public void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid deposit");
        }

        if (amount > Long.MAX_VALUE - balanceCents) {
            throw new IllegalArgumentException("Balance overflow");
        }

        balanceCents += amount;
    }

    public void withdraw(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid withdrawal");
        }

        if (amount > balanceCents) {
            throw new IllegalStateException("Insufficient balance");
        }

        balanceCents -= amount;
    }
}

public class BankAccountTest {

    static int passed = 0;
    static int failed = 0;

    static void check(String name, boolean result) {
        if (result) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    static void expectThrows(String name,
            Class<? extends RuntimeException> type,
            Runnable action) {

        try {
            action.run();
            check(name, false);
        } catch (RuntimeException e) {
            check(name, type.isInstance(e));
        }
    }

    public static void main(String[] args) throws Exception {

        System.out.println("== Constructor ==");

        expectThrows("Negative balance",
                IllegalArgumentException.class,
                () -> new BankAccount("Asha", -1));

        expectThrows("Blank owner",
                IllegalArgumentException.class,
                () -> new BankAccount("  ", 100));

        System.out.println("\n== Balance Operations ==");

        BankAccount a = new BankAccount("Asha", 10000);

        expectThrows("Excess withdrawal",
                IllegalStateException.class,
                () -> a.withdraw(20000));

        check("Balance unchanged", a.getBalanceCents() == 10000);

        a.withdraw(10000);
        check("Exact withdrawal", a.getBalanceCents() == 0);

        expectThrows("Negative set balance",
                IllegalArgumentException.class,
                () -> a.setBalanceCents(-1));

        a.setBalanceCents(500);
        check("Set balance", a.getBalanceCents() == 500);

        expectThrows("Zero deposit",
                IllegalArgumentException.class,
                () -> a.deposit(0));

        expectThrows("Negative deposit",
                IllegalArgumentException.class,
                () -> a.deposit(-100));

        expectThrows("Zero withdrawal",
                IllegalArgumentException.class,
                () -> a.withdraw(0));

        expectThrows("Negative withdrawal",
                IllegalArgumentException.class,
                () -> a.withdraw(-100));

        check("Balance remains 500", a.getBalanceCents() == 500);

        BankAccount big = new BankAccount("Max", Long.MAX_VALUE);

        expectThrows("Overflow protection",
                IllegalArgumentException.class,
                () -> big.deposit(1));

        check("Overflow balance unchanged",
                big.getBalanceCents() == Long.MAX_VALUE);

        System.out.println("\n== Random Test ==");

        Random rnd = new Random(42);
        BankAccount fuzz = new BankAccount("Fuzz", 5000);

        boolean safe = true;

        for (int i = 0; i < 10000; i++) {

            long amount = rnd.nextInt(20000) - 5000;

            try {
                switch (rnd.nextInt(3)) {
                    case 0:
                        fuzz.deposit(amount);
                        break;
                    case 1:
                        fuzz.withdraw(amount);
                        break;
                    default:
                        fuzz.setBalanceCents(amount);
                        break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                // Expected invalid operation
            }

            if (fuzz.getBalanceCents() < 0) {
                safe = false;
            }
        }

        check("Balance never negative", safe);

        System.out.println("\n== Reflection Test ==");

        BankAccount victim = new BankAccount("Victim", 100);

        Field field = BankAccount.class.getDeclaredField("balanceCents");
        field.setAccessible(true);
        field.setLong(victim, -500);

        System.out.println("Reflection balance: "
                + victim.getBalanceCents());

        System.out.println("\n== Final Result ==");

        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        if (failed > 0) {
            System.exit(1);
        }
    }
}