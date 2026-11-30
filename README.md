# Electronics Repair Service Center POS

A JavaFX desktop application for an electronics repair shop. Staff can register a repair order with customer details, track each device through the repair process, and record the final labor charge when the order is closed.

## Features

- Record customer contact details and one or more devices on a repair order.
- Track each device as pending, processing, or completed and record the parts used in the repair.
- Close orders, record labor charges, and open the JasperReports bill preview.
- Use the owner dashboard to manage employee accounts and view customer and order reports.
- Send optional order completion emails and password reset codes by SMTP.

The standalone Customers and Sales Reports screens are placeholders. Customer details are captured during order entry and appear in the owner's customer report. The bill preview currently uses a template without order data.

## Run locally

You need JDK 11, Maven 3.9.x, MySQL 8, and a graphical desktop session. Set `JAVA_HOME` to JDK 11, put its `bin` directory on `PATH`, and confirm with `java -version` and `mvn -version`. Maven downloads the JavaFX dependencies for the current platform.

```sh
git clone https://github.com/minuraDinupriya/pos-electronic-electrical-service-center.git
cd pos-electronic-electrical-service-center
```

1. Create a database and a dedicated local user from an administrative MySQL session. Replace the example password with one you choose.

   ```sql
   CREATE DATABASE electronic_service_center CHARACTER SET utf8mb4;
   CREATE USER 'pos_app'@'localhost' IDENTIFIED BY 'replace-with-your-local-password';
   GRANT ALL PRIVILEGES ON electronic_service_center.* TO 'pos_app'@'localhost';
   ```

2. Set the database credentials in the terminal that will launch the application. Set `POS_DB_URL` if your URL differs from `jdbc:mysql://localhost:3306/electronic_service_center`.

   ```powershell
   $env:POS_DB_USERNAME = 'pos_app'
   $env:POS_DB_PASSWORD = 'replace-with-your-local-password'
   ```

   On macOS or Linux, use `export POS_DB_USERNAME=pos_app` and `export POS_DB_PASSWORD='replace-with-your-local-password'`.

3. On an empty database, create the first owner from an interactive terminal. The command prompts for an email address and a password of at least 12 characters. A database with existing accounts can skip this step.

   ```sh
   mvn clean verify
   java -jar target/maven-pos-v2-1.0-SNAPSHOT-desktop.jar --create-owner
   ```

   Hibernate creates or updates the tables in the configured database. Use a dedicated development database for local runs.

4. Launch the application and sign in with the owner account. Open **Employees** to create the account used for the repair workflow.

   ```sh
   mvn javafx:run
   ```

### Try the repair workflow

Sign in as an employee. In **Place Order**, enter customer details, add a device with **Save**, then submit with **Place Order**. In **Items**, select the device to record a part or change its repair status. In **Orders**, choose **Close** and enter the labor charge.

### Optional email configuration

Set `POS_SMTP_USERNAME` to the sender email address and `POS_SMTP_PASSWORD` to its SMTP password. `POS_SMTP_HOST` defaults to `smtp.gmail.com`, and `POS_SMTP_PORT` defaults to `587`. Use an SMTP provider that supports authenticated STARTTLS. With email configuration omitted, repair status updates still save and password reset by email is unavailable.

### Existing accounts

Existing accounts with MD5 password hashes can sign in with their current passwords. The application upgrades those hashes after a successful sign-in and uses salted PBKDF2 hashes for new and reset passwords.

## Build and test

```sh
mvn clean verify
```

`verify` compiles the application, runs the automated tests, and packages the project in `target/`. With the database environment variables still set, you can also launch the packaged application on the build platform.

```sh
java -jar target/maven-pos-v2-1.0-SNAPSHOT-desktop.jar
```

## How the application is organized

- `controller` handles JavaFX events and screen navigation. FXML layouts live in `src/main/resources/view`.
- `bo` contains business operations and coordinates data access. DTOs carry data between the UI and business layer.
- `dao` manages Hibernate sessions and database operations. `entity` defines the mapped MySQL records and their relationships.
- `src/main/resources/reports` contains the JasperReports templates for bills and reports.
