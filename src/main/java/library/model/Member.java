package library.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Member {
    private final String memberNumber;
    private final String name;
    private final String email;
    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    protected Member(String memberNumber, String name, String email) {
        if (memberNumber == null || memberNumber.isBlank()) {
            throw new IllegalArgumentException("memberNumber must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.memberNumber = memberNumber;
        this.name = name;
        this.email = email;
    }

    public String getMemberNumber() {
        return memberNumber;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public abstract int maxLoans();

    public boolean canBorrow() {
        int active = 0;
        for (Loan l : loans) {
            if (l.getReturnDate() == null) {
                active++;
            }
        }
        return active < maxLoans();
    }

    public Loan borrow(Copy copy, LocalDate date) {
        if (copy == null) {
            throw new IllegalArgumentException("copy must not be null");
        }
        if (date == null) {
            throw new IllegalArgumentException("date must not be null");
        }
        if (!canBorrow()) {
            throw new IllegalStateException("borrowing limit reached");
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("copy is not available");
        }
        return new Loan(this, copy, date);
    }

    public Reservation reserve(Book book, LocalDate date) {
        if (book == null) {
            throw new IllegalArgumentException("book must not be null");
        }
        if (date == null) {
            throw new IllegalArgumentException("date must not be null");
        }
        return new Reservation(this, book, date);
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    void registerLoan(Loan loan) {
        if (loan != null && !loans.contains(loan)) {
            loans.add(loan);
        }
    }

    void registerReservation(Reservation reservation) {
        if (reservation != null && !reservations.contains(reservation)) {
            reservations.add(reservation);
        }
    }
}
