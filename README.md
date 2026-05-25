# ⚡ Electricity Billing & Customer Management System

[![Java Version](https://img.shields.io/badge/Java-11%2B-orange?style=for-the-badge&logo=java)](https://www.oracle.com/java/)
[![GUI Framework](https://img.shields.io/badge/GUI-Swing--NetBeans-blue?style=for-the-badge)](https://netbeans.apache.org/)
[![Database](https://img.shields.io/badge/Database-CSV%20Flat%20File-green?style=for-the-badge)](https://en.wikipedia.org/wiki/Comma-separated_values)
[![Email Service](https://img.shields.io/badge/Email-JavaMail%20API-red?style=for-the-badge&logo=gmail)](https://javaee.github.io/javamail/)

A robust, lightweight, and offline-first **Electricity Billing and Management Desktop Application** written in Java. Built using **Java Swing** for the graphical user interface, this application implements a full-featured role-based access control system for administrators, operators, and customers. It stores data locally using flat-file CSV databases and incorporates automatic email notification features via the **JavaMail API** to warn overdue customers and monitor system irregularities.

---

## 🚀 Key Features

### 👤 Role-Based Portals

#### 1. **Administrator Dashboard (`AdminFrame`)**
*   **User Management**: Register, view, edit, and delete Operator accounts.
*   **System Analytics**: View overall system stats (total customers, total revenue, unpaid bills, regions, etc.).
*   **Tariff Management**: Set and update the cost per Kilowatt-hour (kWh) for both **Residential** and **Commercial** contracts.
*   **Complaints Handling**: View, track, and directly reply to customer complaints.

#### 2. **Operator Dashboard (`OperatorFrame`)**
*   **Meter Readings Management**: View all submitted meter readings and approve/reject them.
*   **Billing Generation**: Automatically generate bills for customers once their submitted readings are approved.
*   **Customer Directory**: View comprehensive profile details for all registered customers.
*   **Warning Systems**: Identify overdue payments and send warnings manually or automatically.

#### 3. **Customer Portal (`CustomerFrame`)**
*   **Register & Login**: Register a new meter account or log in with an existing meter code.
*   **Consumption Tracking**: Submit meter readings (current consumption) and view past submissions.
*   **Bill Payment**: View pending/paid bills, view bill details, and settle payments.
*   **Support & Complaints**: Submit detailed complaints and track responses/status updates from the administration.

---

## 📧 Automated Notification & Guard System
The application utilizes an **automated email reminder system** powered by the **JavaMail API**:
*   **Overdue Bills Warning**: Automatically monitors if a customer has 3 or more unpaid bills that have passed their due date. Sends a warning email to prompt payment.
*   **Readings Without Payment Warning**: Flags accounts that have submitted 3 or more approved meter readings consecutively without making any payments.

---

## 📁 File Database & Storage Structure

The application uses plain-text CSV files as a lightweight database system. Below is the schema layout for the files located in the root directory:

| File Name | Fields Description |
| :--- | :--- |
| `users.csv` | `ID`, `Username`, `Name`, `Role (ADMIN/OPERATOR)`, `Region`, `Password` |
| `customers.csv` | `Meter Number`, `Name`, `Region`, `Contract Type (RESIDENTIAL/COMMERCIAL)`, `Email`, `Customer Type`, `Active Status (true/false)`, `Approved Status (true/false)` |
| `readings.csv` | `Reading ID`, `Meter Number`, `Submission Date`, `Consumption Value (kWh)`, `Status (PENDING/APPROVED)`, `Submitted By` |
| `bills.csv` | `Bill ID`, `Meter Number`, `Amount`, `Due Date`, `Paid Status (true/false)`, `Paid Date` |
| `tariff.csv` | `Residential Tariff (Rate per kWh)`, `Commercial Tariff (Rate per kWh)` |
| `complaints.csv` | `Complaint ID`, `Meter Number`, `Title`, `Description`, `Status (PENDING/RESOLVED)`, `Date`, `Admin Response` |

---

## 🛠️ Installation & Setup

### Prerequisites
*   **Java Development Kit (JDK)**: Version 11 or later installed.
*   **Git**: Installed on your system to clone the repository.
*   **IDE (Optional)**: [Apache NetBeans](https://netbeans.apache.org/) (highly recommended for Swing `.form` designer support) or IntelliJ IDEA.

### Setup Instructions
1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/MazenAlhadah/Electricity-Billing-System.git
    cd Electricity-Billing-System
    ```

2.  **Add Libraries**:
    Ensure the JavaMail `.jar` dependency resides in the project class path. If running or building from a terminal, include:
    *   `src/electricitybilling/lib/javax.mail.jar` (or use the one in your NetBeans library paths).

3.  **Configure Email Service (Optional)**:
    Open `src/electricitybilling/EmailService.java` and specify the SMTP configurations (sender email and app-specific password) to enable email alerts.

---

## 💻 How to Run

### Via Command Line
You can compile and execute the application directly from your shell:

```bash
# Compile all source files including the JavaMail library
javac -cp ".;src/electricitybilling/lib/*" src/electricitybilling/*.java -d bin

# Run the Main application class
java -cp "bin;src/electricitybilling/lib/*" electricitybilling.MainApp
```

### Via NetBeans IDE
1.  Open Apache NetBeans.
2.  Click **File** -> **Open Project** and navigate to this repository folder.
3.  Right-click the project and select **Clean and Build**.
4.  Right-click and select **Run** to launch `MainApp`.

---

## 🔐 Default Credentials (Seed)

If the database (`users.csv`) is empty on first boot, the system automatically seeds a default Administrator account:

*   **Role**: Administrator (`ADMIN`)
*   **Username**: `admin`
*   **Password**: `123`

---

## 🤝 Contributing
Contributions, issues, and feature requests are welcome! Feel free to check the [issues page](https://github.com/MazenAlhadah/Electricity-Billing-System/issues) if you want to contribute.

## 📄 License
This project is licensed under the MIT License - see the LICENSE file for details.
