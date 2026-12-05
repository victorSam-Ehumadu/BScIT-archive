=======================================================================
  PHARMACY INVENTORY MANAGEMENT SYSTEM (PIMS)
  HealthFirst Pharmacy  -  PROGRAMMING 732 Assignment
=======================================================================

  Student Name   : Victor Sam-Ehumadu
  Student ITS No : 402309985
  Qualification  : Bsc IT
  Date Submitted : 21/09/2026

PIMS is a Java desktop application (Swing + JDBC + MySQL) for managing
pharmacy stock, processing sales and generating management reports.

-----------------------------------------------------------------------
DEFAULT LOGIN CREDENTIALS
-----------------------------------------------------------------------
  ROLE            USERNAME     PASSWORD
  -------------   ----------   ----------
  Administrator   admin        admin123
  Cashier         cashier      cash123

Two extra demo accounts also exist: manager / admin123 (Admin) and
cashier2 / cash123 (Cashier). Passwords are stored as SHA-256 hashes.


-----------------------------------------------------------------------
REQUIREMENTS
-----------------------------------------------------------------------
  * Windows 10 or 11
  * MySQL Server 8.0 or later, running on localhost port 3306

Java does NOT need to be installed - the victor_pims folder carries its
own Java runtime and the MySQL driver.


-----------------------------------------------------------------------
SETUP  (three steps, once only)
-----------------------------------------------------------------------
1. Import the database. Either:

       mysql -u root -p < database.sql

   or open database.sql in MySQL Workbench and click the lightning
   bolt. This creates pims_db with sample data, so every report has
   something to show immediately.

2. Enter your MySQL password. Open victor_pims\db.properties in
   Notepad and complete the password line:

       db.url=jdbc:mysql://localhost:3306/pims_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
       db.user=root
       db.password=yourpassword

   It is left blank on purpose. No recompiling is needed.

3. Open the victor_pims folder and double-click victor_pims.exe.
   Keep that folder intact - the exe reads db.properties from beside
   itself and needs the app and runtime folders next to it.


-----------------------------------------------------------------------
USING THE SYSTEM
-----------------------------------------------------------------------
CASHIER  (log in as cashier / cash123)
  * Search for a medicine or pick one from the list, set the quantity,
    then click Add to Cart. Double-clicking a row also adds it.
    Expired stock and overselling are both blocked.
  * Stock Check shows price, availability, expiry and supplier without
    making a sale.
  * Checkout & Print Bill opens the invoice, which shows a VAT
    breakdown and can be saved as a text file or printed.

ADMINISTRATOR  (log in as admin / admin123)
  * Manage Medicines - select a row to load it into the form, then
    Add New, Update or Delete. Amber rows are at or below the reorder
    level, red rows have expired.
  * Manage Suppliers - same pattern. A supplier still linked to
    medicines cannot be deleted by accident.
  * Manage Users - create or edit staff accounts. Leave the password
    blank when updating to keep the existing one. You cannot delete
    your own account or the last administrator.
  * Reports - choose Sales, Item-Wise, Low Stock or Expiry, set a date
    range where one applies, then click Generate. Any report can be
    exported to CSV.


-----------------------------------------------------------------------
TROUBLESHOOTING
-----------------------------------------------------------------------
  "Access denied for user 'root'@'localhost'"
      db.properties still has the blank password. See setup step 2.

  "Unknown database 'pims_db'"
      database.sql has not been imported. See setup step 1.

  "Cannot reach the database"
      The MySQL service is not running. Start it and try again.

  Nothing happens when Sign In is clicked
      The victor_pims folder has been split up. Keep the exe,
      db.properties and the app and runtime folders together.

  A report shows no rows
      Widen the date range, or process a sale first. Low Stock and
      Expiry read live inventory and need no date range.
