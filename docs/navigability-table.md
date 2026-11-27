# Navigability Table

| Association | Navigability | Justification |
|---|---|---|
| Member ↔ Loan | Bidirectional | Member needs loans for limit/history; Loan needs member. |
| Member ↔ Reservation | Bidirectional | Member tracks reservations; Reservation needs member. |
| Loan ↔ Copy | Bidirectional | Loan references copy; Copy tracks currentLoan. |
| Reservation ↔ Book | Bidirectional | Reservation references book; Book orders reservations. |
| Book ↔ Copy | Bidirectional | Book lists copies; Copy references book. |
| Book ↔ Author | Bidirectional | Book lists authors; Author lists books. |
