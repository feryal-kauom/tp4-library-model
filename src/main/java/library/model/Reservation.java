package library.model;

import java.time.LocalDate;

public class Reservation {
    private final Member member;
    private final Book book;
    private final LocalDate date;

    Reservation(Member member, Book book, LocalDate date) {
        if (member == null || book == null || date == null) {
            throw new IllegalArgumentException("arguments must not be null");
        }
        this.member = member;
        this.book = book;
        this.date = date;
        member.registerReservation(this);
        book.registerReservation(this);
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public LocalDate getDate() {
        return date;
    }
}
