package library.model;

public class Copy {
    private final String inventoryNumber;
    private final Book book;
    private CopyStatus status = CopyStatus.AVAILABLE;
    private Loan currentLoan;

    public Copy(String inventoryNumber, Book book) {
        if (inventoryNumber == null || inventoryNumber.isBlank()) {
            throw new IllegalArgumentException("inventoryNumber must not be blank");
        }
        if (book == null) {
            throw new IllegalArgumentException("book must not be null");
        }
        this.inventoryNumber = inventoryNumber;
        this.book = book;
        book.registerCopy(this);
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public Book getBook() {
        return book;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    public Loan getCurrentLoan() {
        return currentLoan;
    }

    void setCurrentLoan(Loan loan) {
        this.currentLoan = loan;
        this.status = (loan == null) ? CopyStatus.AVAILABLE : CopyStatus.BORROWED;
    }

    public void markLost() {
        if (status != CopyStatus.AVAILABLE) {
            throw new IllegalStateException("cannot mark a non-available copy as lost");
        }
        status = CopyStatus.LOST;
    }
}
