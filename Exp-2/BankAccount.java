public class BankAccount {

    // Private state: outside code cannot read or write these directly.
    private final String owner;
    private long balanceCents;          // stored in cents to avoid floating-point errors

    // Invariant: balanceCents >= 0 at all times.

    public BankAccount(String owner, long initialCents) {
        if (owner == null || owner.isBlank())
            throw new IllegalArgumentException("owner is required");
        if (initialCents < 0)
            throw new IllegalArgumentException("opening balance cannot be negative");
        this.owner = owner;
        this.balanceCents = initialCents;
    }

    // ---- accessors (read-only) ----
    public String getOwner() {
        return owner;
    }

    public long getBalanceCents() {
        return balanceCents;
    }

    // ---- mutators (each one checks the invariant before changing state) ----
    public void setBalanceCents(long cents) {
        if (cents < 0)
            throw new IllegalArgumentException("balance cannot be negative");
        this.balanceCents = cents;
    }

    public void deposit(long cents) {
        if (cents <= 0)
            throw new IllegalArgumentException("deposit must be positive");
        if (balanceCents > Long.MAX_VALUE - cents)
            throw new IllegalArgumentException("deposit would overflow the balance");
        balanceCents += cents;
    }

    public void withdraw(long cents) {
        if (cents <= 0)
            throw new IllegalArgumentException("withdrawal must be positive");
        if (cents > balanceCents)
            throw new IllegalStateException("insufficient funds");
        balanceCents -= cents;
    }

    @Override
    public String toString() {
        return owner + ": " + balanceCents / 100 + "." + String.format("%02d", balanceCents % 100);
    }

    // ---- demo: runs when you execute this class directly ----
    public static void main(String[] args) {
        BankAccount acct = new BankAccount("Asha", 10000);
        System.out.println(acct);          // Asha: 100.00

        acct.deposit(500);
        System.out.println(acct);          // Asha: 105.00

        acct.withdraw(2550);
        System.out.println(acct);          // Asha: 79.50

        try {
            acct.withdraw(999999);
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        System.out.println(acct);          // balance unchanged: Asha: 79.50
    }
}
