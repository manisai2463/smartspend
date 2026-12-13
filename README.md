# SmartSpend

SmartSpend is a Java Swing personal-finance app backed by MySQL. It supports individual accounts, income and expense tracking, monthly category budgets, and monthly reports.

## Requirements

- JDK 17 or newer
- Maven 3.8+
- MySQL 8+

## Set up the database

Run the schema in MySQL Workbench, or from PowerShell with the MySQL command-line client:

```powershell
mysql -u root -p < database\schema.sql
```

Configure the connection before starting the application. The defaults are `jdbc:mysql://localhost:3306/smartspend`, user `root`, and an empty password.

```powershell
$env:SMARTSPEND_DB_URL = "jdbc:mysql://localhost:3306/smartspend"
$env:SMARTSPEND_DB_USER = "root"
$env:SMARTSPEND_DB_PASSWORD = "your-mysql-password"
```

The database user must be allowed to create and modify records in the `smartspend` database.

## Run

```powershell
mvn clean package
mvn exec:java -Dexec.mainClass="com.smartspend.Main"
```

Alternatively, run `com.smartspend.Main` from IntelliJ IDEA after importing this folder as a Maven project.

## Features

- Register and log in with per-account data isolation; passwords are stored as salted PBKDF2 hashes.
- Dashboard with current-month income, expenses, balance, and recent activity.
- Add, edit, delete, and search dated income and expense transactions.
- Set category-specific budgets for the current month and monitor spending against each limit.
- Monthly income/expense totals and category-level expense summaries.
- All financial values use decimal arithmetic and parameterized SQL.

## Notes

The MySQL schema is in `database/schema.sql`. The schema must be applied once before the first launch. Do not expose the database to the public internet; use a restricted database account for the application in production.
