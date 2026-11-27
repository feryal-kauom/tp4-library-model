package library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    static final LocalDate DAY = LocalDate.of(2026, 10, 1);

    Author author;
    Book book;
    Copy copy1;
    Copy copy2;
    StudentMember student;

    @BeforeEach
    void setUp() {
        author = new Author("Author One");
        book = new Book("ISBN-1", "Test Book", 2026, author);
        copy1 = new Copy("C1", book);
        copy2 = new Copy("C2", book);
        student = new StudentMember("S1", "Student", "s@u.dz", "L3");
    }

    @Test
    void bookAuthorBidirectional() {
        assertTrue(book.getAuthors().contains(author));
        assertTrue(author.getBooks().contains(book));
    }

    @Test
    void newCopyAvailableAndRegistered() {
        Copy c = new Copy("C3", book);
        assertEquals(CopyStatus.AVAILABLE, c.getStatus());
        assertTrue(c.isAvailable());
        assertTrue(book.getCopies().contains(c));
    }

    @Test
    void newCopyEmptyLoanHistory() {
        Copy c = new Copy("C4", book);
        assertTrue(c.getLoans().isEmpty());
    }

    @Test
    void borrowingCreatesLoanRegisteredBoth() {
        Loan loan = student.borrow(copy1, DAY);
        assertNotNull(loan);
        assertTrue(student.getLoans().contains(loan));
        assertEquals(copy1, loan.getCopy());
        assertEquals(student, loan.getMember());
        assertEquals(CopyStatus.BORROWED, copy1.getStatus());
        assertEquals(loan, copy1.getCurrentLoan());
        assertTrue(copy1.getLoans().contains(loan));
    }

    @Test
    void firstBorrowingAddsOneLoanToCopyHistory() {
        student.borrow(copy1, DAY);
        assertEquals(1, copy1.getLoans().size());
    }

    @Test
    void secondBorrowingAfterClosingAddsSecondLoan() {
        Loan l1 = student.borrow(copy1, DAY);
        l1.close(DAY.plusDays(5));
        Loan l2 = student.borrow(copy1, DAY.plusDays(6));
        assertEquals(2, copy1.getLoans().size());
        assertTrue(copy1.getLoans().contains(l1));
        assertTrue(copy1.getLoans().contains(l2));
    }

    @Test
    void closingLoanDoesNotRemoveFromHistory() {
        Loan loan = student.borrow(copy1, DAY);
        loan.close(DAY.plusDays(5));
        assertTrue(copy1.getLoans().contains(loan));
    }

    @Test
    void copyLoansUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> copy1.getLoans().add(null));
    }

    @Test
    void copyCannotHaveTwoActiveLoans() {
        student.borrow(copy1, DAY);
        StudentMember other = new StudentMember("S2", "Other", "o@u.dz", "L3");
        assertThrows(IllegalStateException.class, () -> other.borrow(copy1, DAY));
    }

    @Test
    void studentCannotBorrowSixth() {
        for (int i = 0; i < 5; i++) {
            Copy c = new Copy("SX" + i, book);
            student.borrow(c, DAY);
        }
        Copy extra = new Copy("EXTRA", book);
        assertThrows(IllegalStateException.class, () -> student.borrow(extra, DAY));
    }

    @Test
    void teacherCanBorrowTen() {
        TeacherMember teacher = new TeacherMember("T1", "Teacher", "t@u.dz", "CS");
        for (int i = 0; i < 10; i++) {
            Copy c = new Copy("TX" + i, book);
            teacher.borrow(c, DAY);
        }
        assertEquals(10, teacher.getLoans().size());
    }

    @Test
    void copyCannotBeBorrowedTwice() {
        student.borrow(copy1, DAY);
        StudentMember other = new StudentMember("S2", "Other", "o@u.dz", "L3");
        assertThrows(IllegalStateException.class, () -> other.borrow(copy1, DAY));
    }

    @Test
    void closingLoanMakesCopyAvailable() {
        Loan loan = student.borrow(copy1, DAY);
        loan.close(DAY.plusDays(5));
        assertTrue(copy1.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy1.getStatus());
        assertNull(copy1.getCurrentLoan());
    }

    @Test
    void closingLoanPreservesHistory() {
        Loan loan = student.borrow(copy1, DAY);
        loan.close(DAY.plusDays(5));
        assertTrue(student.getLoans().contains(loan));
        assertTrue(copy1.getBook().getCopies().contains(copy1));
    }

    @Test
    void loanLateStartingDayAfterDue() {
        Loan loan = student.borrow(copy1, DAY);
        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }

    @Test
    void collectionGettersUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> book.getAuthors().add(author));
        assertThrows(UnsupportedOperationException.class, () -> book.getCopies().add(copy1));
        assertThrows(UnsupportedOperationException.class, () -> student.getLoans().add(null));
    }

    @Test
    void reservationsOrderedByDate() {
        TeacherMember teacher = new TeacherMember("T1", "Teacher", "t@u.dz", "CS");
        teacher.reserve(book, DAY.plusDays(2));
        teacher.reserve(book, DAY);
        List<Reservation> res = book.getReservations();
        assertEquals(DAY, res.get(0).getDate());
        assertEquals(DAY.plusDays(2), res.get(1).getDate());
    }

    @Test
    void borrowedCopyCannotBeMarkedLost() {
        student.borrow(copy1, DAY);
        assertThrows(IllegalStateException.class, copy1::markLost);
    }

    @Test
    void availableCopyCanBeMarkedLost() {
        copy1.markLost();
        assertEquals(CopyStatus.LOST, copy1.getStatus());
    }

    @Test
    void bookCannotBeCreatedWithoutAuthor() {
        assertThrows(IllegalArgumentException.class, () -> new Book("X", "T", 2026, null));
    }

    @Test
    void bookConstructionRegistersFirstAuthorBidirectionally() {
        Author a = new Author("A2");
        Book b = new Book("Y", "T2", 2026, a);
        assertTrue(b.getAuthors().contains(a));
        assertTrue(a.getBooks().contains(b));
    }

    @Test
    void additionalAuthorsCanBeAdded() {
        Author a2 = new Author("A3");
        book.addAuthor(a2);
        assertTrue(book.getAuthors().contains(a2));
        assertTrue(a2.getBooks().contains(book));
    }

    @Test
    void duplicateBookAuthorPrevented() {
        book.addAuthor(author);
        int count = 0;
        for (Author a : book.getAuthors()) if (a == author) count++;
        assertEquals(1, count);
    }

    @Test
    void returnedLoanLatenessUsesReturnDate() {
        Loan loan = student.borrow(copy1, DAY);
        loan.close(DAY.plusDays(20));
        assertTrue(loan.isLate(DAY.plusDays(100)));
    }

    @Test
    void cannotCloseTwice() {
        Loan loan = student.borrow(copy1, DAY);
        loan.close(DAY.plusDays(1));
        assertThrows(IllegalStateException.class, () -> loan.close(DAY.plusDays(2)));
    }

    @Test
    void availableCopiesReturnsInt() {
        assertEquals(2, book.availableCopies());
        student.borrow(copy1, DAY);
        assertEquals(1, book.availableCopies());
    }

    @Test
    void availableCopiesReturnsZeroWhenAllBorrowed() {
        student.borrow(copy1, DAY);
        student.borrow(copy2, DAY);
        assertEquals(0, book.availableCopies());
    }

    @Test
    void scenarioPartE() {
        Copy c1 = new Copy("P1", book);
        Copy c2 = new Copy("P2", book);
        StudentMember stu = new StudentMember("SS", "Stu", "s@u.dz", "L3");
        TeacherMember tea = new TeacherMember("TT", "Tea", "t@u.dz", "CS");
        Loan l1 = stu.borrow(c1, DAY);
        Loan l2 = stu.borrow(c2, DAY);
        Reservation r = tea.reserve(book, DAY.plusDays(1));
        assertTrue(c1.getStatus() == CopyStatus.BORROWED && c2.getStatus() == CopyStatus.BORROWED);
        assertTrue(stu.getLoans().contains(l1) && stu.getLoans().contains(l2));
        assertEquals(c1, l1.getCopy());
        assertEquals(c2, l2.getCopy());
        assertEquals(tea, r.getMember());
        assertEquals(book, r.getBook());
    }
}
