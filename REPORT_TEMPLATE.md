# Implementation Report - Assignment 04

**Course Code:** CS02310  **Assignment:** 04
**Student Name:** ________  **Student ID:** ________  **Section:** ________
**GitHub Repository:** https://github.com/<username>/<repo>

## 1. Application Description
Student Counter is an Android app (Java + XML) that saves student name and
section into the `students` collection of Cloud Firestore and displays all saved
records. Each document gets a sequential ID: Student-01, Student-02, ...

## 2. Counter-Persistence Approach
The next number is stored in a Firestore document `counters/studentCounter`
(field `nextNumber`). On every save, one Firestore transaction reads the
counter, creates `students/Student-XX`, and sets `nextNumber` to the next value.
Because the transaction is atomic, the counter only increases when the student
document is written successfully. Because the value lives in Firestore, it does
not reset when the app is closed.

## 3. Screenshots (paste your own)
- [ ] Input screen
- [ ] Student records display screen

## 4. Firebase Console Screenshots (paste your own)
- [ ] `students` collection showing Student-01, Student-02, Student-03 (open one so its fields are visible)
- [ ] `counters/studentCounter` document (optional but helpful)

## 5. Restart Evidence (paste your own)
- [ ] Screenshot of Student-04 created after closing and reopening the app

## 6. Testing Table (fill "Actual Result" from what you really observed)
| Test | Action | Expected Result | Actual Result |
|---|---|---|---|
| 1 | Save 3 different records | Student-01, 02, 03 in Firestore | |
| 2 | Close & reopen, save another | Student-04 (no restart at 01) | |
| 3 | Open student display screen | All records and details shown | |
| 4 | Save with empty field(s) | Save blocked + validation message | |

## 7. Issue Encountered and Resolution
(Write ONE real problem you hit and how you fixed it - 3 to 4 sentences.)
