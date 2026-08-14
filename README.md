# &#x09;	**Banking Management System**



#### **## Overview**



I developed this Banking Management System using Java, JDBC, MySQL, Maven, and BCrypt.



The main purpose of this project was to build a simple banking application and understand how backend systems handle users, accounts, transactions, and database operations.



The application allows users to register, log in, create bank accounts, deposit money, withdraw money, transfer money to another account, and view their transaction history.



##### **## How the Project Works**



When a user registers, their details are stored in the MySQL database. The password is securely hashed using BCrypt instead of storing the actual password.



During login, the system checks the user's email and verifies the entered password with the stored BCrypt hash. After successful login, the user can access their banking dashboard.



From the dashboard, users can:



\- View their bank accounts and balances

\- Create Savings or Current accounts

\- Deposit money

\- Withdraw money

\- Transfer money between accounts

\- View transaction history

\- Logout



For deposits and withdrawals, the system validates the amount and checks whether the account belongs to the logged-in user.



For transfers, the system checks the sender's ownership and balance, deducts the amount from the sender, adds it to the receiver, and records the transaction. These operations are handled using JDBC transactions with commit and rollback so that the database remains consistent if something goes wrong.



The system also prevents users from withdrawing or depositing money from accounts that do not belong to them.



\## Project Structure



The project follows a simple layered architecture:



***Main***

&#x20; ***↓***

***Service Layer***

&#x20; ***↓***

***DAO Layer***

&#x20; ***↓***

***DBConnection***

&#x20; ***↓***

***MySQL Database***



***Model Layer → User, Account, Transaction***



##### **## Project Structure**



banking-management-system

│

├── pom.xml

├── README.md

├── .gitignore

│

└── src

&#x20;   └── main

&#x20;       └── java

&#x20;           └── com

&#x20;               └── banking

&#x20;                   ├── Main.java

&#x20;                   │

&#x20;                   ├── model

&#x20;                   │   ├── User.java

&#x20;                   │   ├── Account.java

&#x20;                   │   └── Transaction.java

&#x20;                   │

&#x20;                   ├── service

&#x20;                   │   ├── UserService.java

&#x20;                   │   ├── AccountService.java

&#x20;                   │   └── TransactionService.java

&#x20;                   │

&#x20;                   ├── dao

&#x20;                   │   ├── UserDAO.java

&#x20;                   │   ├── AccountDAO.java

&#x20;                   │   └── TransactionDAO.java

&#x20;                   │

&#x20;                   └── util

&#x20;                       └── DBConnection.java



* Model – Represents User, Account, and Transaction objects.
* DAO – Handles database operations using JDBC.
* Service – Contains business logic, validation, authentication, and authorization.
* Util – Provides the MySQL database connection.
* Main – Provides the banking application menu.



##### **Database**



The project uses three main tables:



users

accounts

transactions



A user can have multiple accounts, and each account can have multiple transactions.



Security and Data Integrity



The project includes:



* BCrypt password hashing
* User authentication
* Account ownership validation
* Input validation
* Prepared statements
* JDBC transaction management
* Commit and rollback for transfers



Database credentials are handled using an environment variable instead of storing the password directly in the source code.



##### **Technologies Used**



* Java
* JDBC
* MySQL
* Maven
* BCrypt
* SQL
* Git
* GitHub



##### **What I Learned**



Through this project, I learned how to connect Java applications with MySQL using JDBC, design DAO and service layers, implement authentication, work with SQL queries, handle transactions and rollbacks, and use Git and GitHub to manage my project.



##### **Future Improvements**



I plan to extend this project by adding a web interface using HTML, CSS, and JavaScript and later converting the backend into a Spring Boot REST API.

