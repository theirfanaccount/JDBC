# 🗄️ Java JDBC with MySQL

Learning how Java connects to a database using JDBC, one day at a time. 🚀

---

## Day 1: JDBC basics (`Day2.java`)

Connected Java to MySQL and read data from an `employees` table using `try-catch-finally`.

**6 steps of JDBC:**
1. Load the driver
2. Establish the connection
3. Create a `Statement`
4. Execute the query
5. Process the `ResultSet`
6. Close the resources (in `finally`)

**Learned:** `private static final` constants, separate methods, `printf` output formatting.

---

## Day 2: try-with-resources (`Day2P1.java`)

Same idea with a cleaner approach on a `products` table. Connection, `Statement`, and `ResultSet` are **closed automatically**, so there is no manual `finally` and no resource leaks.

**Learned:** `try-with-resources`, reading columns by name or index (index starts at **1**).

---

## Day 3: CRUD part 1 (`Day3.java`, `Day3P2.java`)

Changed data in a `departments` table instead of only reading it. `Day3.java` **inserts** a row and `Day3P2.java` **deletes** a row.

**Learned:** `executeUpdate()` for `INSERT`, `UPDATE`, and `DELETE` (returns the **number of rows affected**), `executeQuery()` for `SELECT`, and always use `WHERE` with `DELETE`.

---

## Day 4: PreparedStatement (`Day4.java`, `Day4P2.java`)

Took input from the user with `Scanner` and used `?` placeholders instead of joining values into the SQL. `Day4.java` **searches** a department by name and `Day4P2.java` **updates** product prices by category.

**Learned:** `PreparedStatement` with `setString()` and `setInt()` (parameter index starts at **1**), why it prevents **SQL injection**, handling "not found" and invalid input, and now all four CRUD operations are done ✅

---

## Day 5: Java Records + insert with user input (`Day5.java`)

Showed the `products` table, then took product details from the user and inserted them in a loop until the user says "No". The six values are grouped into one `record Product(...)`.

**Learned:** Java **records** (Java 16+) as immutable data carriers, accessors like `p.name()` instead of `getName()`, input validation with `while(true)` and `try-catch`, and splitting code into input, database, and output methods.

---

## Day 6: Batch processing (`Day6.java`)

Collected several products from the user and inserted them together instead of one at a time. One `PreparedStatement` is reused for every product, the rows are queued, and then sent in one go.

**Learned:** `addBatch()` queues a row, `executeBatch()` sends the whole queue and returns an `int[]` with one result per row, and reusing methods from `Day5.java` instead of copying code. Without a transaction, a batch is **not all or nothing**, which leads to Day 7.

---

## Day 7: Transactions, a bank transfer (`Day7.java`)

Transferred money between two accounts in a `bank` database. The transfer happens only if **both** updates succeed and the user confirms.

**Learned:**
- `setAutoCommit(false)` starts a transaction, `commit()` saves it, `rollback()` undoes it
- One reusable `updateBalance()` for both accounts (negative amount debits, positive credits)
- Checking that each update changed exactly **1 row** before committing
- Validating the amount and the sender's balance, and rolling back on any `SQLException`
- Atomicity: **all or nothing**

---

## Day 8: Safer transactions (`Day8.java`)

Same bank transfer, made safer and cleaner.

**Learned:**
- Checking the **sender's balance** before the transfer, and allowing only amounts greater than 0
- Rejecting a transfer where the sender and receiver are the same
- Calling `rollback()` when any `SQLException` happens
- Closing every `Connection`, `PreparedStatement`, `ResultSet`, and `Scanner` with `try-with-resources`
- Small input helpers: `readText()`, `readPositiveInt()`, and `askYesNo()`

---

## Day 9: Stored procedures (`Day9.java`)

Called a MySQL stored procedure, `GetStudentById`, from Java and printed the student's details. The SQL lives in the database and Java only calls it.

**Learned:** `CallableStatement` with `con.prepareCall("{call GetStudentById(?)}")`, setting the input with `setInt()`, reading the returned rows with `getResultSet()`, and showing "No Student of this id" when nothing matches.

---

## Day 10: INOUT parameters (`Day10.java`)

Called a procedure that counts the accounts with a balance greater than an amount. The same parameter carries the amount **in** and the count **out**.

**Learned:** the three parameter modes `IN`, `OUT`, and `INOUT`, `registerOutParameter()` (called before `execute()`), and reading the result with `getInt(1)`.

---

## ⚙️ Run it

**Needs:** JDK 16+ (for records), MySQL (InnoDB tables), MySQL Connector/J

1. Create your database and table in MySQL.
2. Change the credentials in the code:
   ```java
   private static final String USERNAME = "your_username";
   private static final String PASSWORD = "your_password";
   ```
3. Run the file.

---
