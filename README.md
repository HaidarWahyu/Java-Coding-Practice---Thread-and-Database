**Nama:** Haidar Wahyu Yasari
**NIM:** F1D02410114

A simple Java Swing application for managing warehouse items, connected to a MySQL database using JDBC.

## Code Explanation

### Main.java
The entry point of the program. It creates and shows the `InventoryGUI` window through `SwingUtilities.invokeLater`, so the GUI is built on the thread dedicated to the user interface (Event Dispatch Thread).

### DBConnection.java
Stores the MySQL database URL, username, and password. The `getConnection()` method is used by the DAO whenever it needs to connect to the `inventory_gudang` database.

### Barang.java
A model class that represents a single item, with id, name, stock, and price attributes along with their getters and setters. Data from the database is converted into `Barang` objects before being displayed in the table.

### BarangDAO.java
Contains all database operations, so the GUI never writes SQL queries directly.

- `tambah()` — inserts a new item into the `barang` table and returns the id generated automatically by the database.
- `ambilSemua()` — retrieves all items, reads the results row by row using a ResultSet, and stores them in a List.
- `ubah()` — updates an item's name, stock, and price based on its id.
- `hapus()` — deletes an item based on its id.
- `ubahStok()` — handles incoming and outgoing stock using a **transaction**. This method checks the current stock, calculates the new stock, updates the stock in the `barang` table, and records the history in the `riwayat_stok` table. If everything succeeds, the changes are saved with commit. If anything fails (for example, not enough stock for an outgoing item), all changes are cancelled with rollback so the data stays consistent.

All queries use PreparedStatement to protect against SQL Injection.

### InventoryGUI.java
The main application window, consisting of an input form (name, stock, price), an item table, CRUD buttons, a quantity input for incoming/outgoing stock, and a status label.

- When the application opens, the item data is loaded into the table immediately.
- When a table row is clicked, its data automatically fills the form so it can be updated or deleted.
- The **Tambah** (Add), **Update**, **Hapus** (Delete), and **Refresh** buttons call the CRUD methods in the DAO.
- The **Barang Masuk** (Stock In) and **Barang Keluar** (Stock Out) buttons call the transaction method in the DAO.
- Input is validated before processing (fields cannot be empty, and stock/price/quantity must be numbers).

Every time a button is pressed, the program performs three steps:
1. All buttons are disabled and the status label shows "Saving..." so the buttons cannot be pressed multiple times.
2. The database process runs on a **new thread** so the interface does not freeze while waiting for the database.
3. Once finished, the table and status label are updated through `SwingUtilities.invokeLater`, and the buttons are enabled again. If an error occurs, the error message is shown in a dialog window.

A 1-second delay is also added inside the thread to simulate a slow database process, so the "Saving..." status is visible.

## How to Run

1. Start MySQL in XAMPP.
2. Import `database/inventory_gudang.sql` through phpMyAdmin.
3. Put `mysql-connector-j.jar` into the `lib/` folder and add it to Referenced Libraries in VS Code.
4. Run `Main.java`.


## GUI

<img width="626" height="467" alt="image" src="https://github.com/user-attachments/assets/1c85e788-2d3d-4ada-850a-a41ed349b168" />
