# Written Answers

## a) Why should the Loan constructor not be public?

Restricting the Loan constructor prevents arbitrary creation of loans that bypass Member borrowing rules (limits, availability checks). Only Member.borrow() can create loans, ensuring invariants.

## b) How can the Book–Author minimum multiplicity be guaranteed at construction time? Which other multiplicity constraints cannot be guaranteed solely by constructors?

A Book must have at least one Author. This minimum can be enforced by the Book constructor by requiring a non-null first Author. The Author-side multiplicity cannot be guaranteed by the Book constructor alone: an Author object can exist without being associated with any Book. Constructor-level guarantees ensure initial consistency, while association consistency over time is maintained by the model methods (addAuthor, registerCopy, etc.).

## c) Why should collection getters return unmodifiable views?

To protect internal state from external modification, preserving encapsulation and invariants.

## d) Difference between isLate() in domain diagram and isLate(LocalDate today) in Java design. Why date parameter necessary?

Domain diagram abstracts; Java needs explicit date to evaluate lateness at a given "today". The parameter allows testing and historical evaluation. If returned, uses return date.

## e) What happens if a StudentMember becomes a TeacherMember? Discuss design alternatives.

Changing class is impossible in Java without creating new object. Alternatives: change hierarchy to role/strategy-based Member with a loan policy strategy; trade-offs: flexibility vs complexity.

## f) Purpose of bidirectional associations and implementation cost.

Bidirectional associations allow navigation both ways, simplifying operations. Cost: maintaining consistency on both sides, risk of synchronization bugs, extra memory.
