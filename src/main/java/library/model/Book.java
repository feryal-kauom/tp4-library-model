package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Book {
    private final String isbn;
    private final String title;
    private final int year;
    private final List<Author> authors = new ArrayList<>();
    private final List<Copy> copies = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public Book(String isbn, String title, int year, List<Author> authors) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("isbn must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (authors == null || authors.isEmpty()) {
            throw new IllegalArgumentException("a book must have at least one author");
        }
        this.isbn = isbn;
        this.title = title;
        this.year = year;
        for (Author a : authors) {
            addAuthor(a);
        }
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public List<Author> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    public List<Copy> getCopies() {
        return Collections.unmodifiableList(copies);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public void addAuthor(Author author) {
        if (author == null) {
            throw new IllegalArgumentException("author must not be null");
        }
        if (!authors.contains(author)) {
            authors.add(author);
            author.addBook(this);
        }
    }

    void registerCopy(Copy copy) {
        if (copy != null && !copies.contains(copy)) {
            copies.add(copy);
        }
    }

    void registerReservation(Reservation reservation) {
        if (reservation != null && !reservations.contains(reservation)) {
            reservations.add(reservation);
            reservations.sort(Comparator.comparing(r -> r.getDate()));
        }
    }

    public Reservation firstReservation() {
        return reservations.isEmpty() ? null : reservations.get(0);
    }

    public List<Copy> availableCopies() {
        List<Copy> result = new ArrayList<>();
        for (Copy c : copies) {
            if (c.isAvailable()) {
                result.add(c);
            }
        }
        return Collections.unmodifiableList(result);
    }
}
