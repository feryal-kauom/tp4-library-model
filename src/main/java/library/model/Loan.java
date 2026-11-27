package library.model;

import java.time.LocalDate;

public class Loan {
    private final Member member;
    private final Copy copy;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    Loan(Member member, Copy copy, LocalDate loanDate) {
        if (member == null || copy == null || loanDate == null) {
            throw new IllegalArgumentException("arguments must not be null");
        }
        this.member = member;
        this.copy = copy;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(14);
        member.registerLoan(this);
        copy.registerLoan(this);
        copy.setCurrentLoan(this);
    }

    public Member getMember() {
        return member;
    }

    public Copy getCopy() {
        return copy;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isLate(LocalDate today) {
        LocalDate relevant = (returnDate != null) ? returnDate : today;
        return relevant.isAfter(dueDate);
    }

    public void close(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("date must not be null");
        }
        if (returnDate != null) {
            throw new IllegalStateException("loan already closed");
        }
        returnDate = date;
        copy.setCurrentLoan(null);
    }
}
