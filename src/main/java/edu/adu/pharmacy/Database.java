package edu.adu.pharmacy;

import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.sql.*;
import java.nio.file.*;

@Component
public class Database {
    private final String url = "jdbc:sqlite:pharmacy.db";

    public Connection connection() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    @PostConstruct
    public void initialize() {
        try (Connection c = connection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS employees(
                id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL,
                username TEXT NOT NULL UNIQUE, password TEXT NOT NULL, role TEXT NOT NULL)""");
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS medicines(
                id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL,
                barcode TEXT UNIQUE, unit_price REAL NOT NULL CHECK(unit_price >= 0),
                prescription_required INTEGER NOT NULL DEFAULT 0)""");
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS suppliers(
                id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL,
                phone TEXT, address TEXT)""");
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS batches(
                id INTEGER PRIMARY KEY AUTOINCREMENT, medicine_id INTEGER NOT NULL REFERENCES medicines(id),
                batch_number TEXT NOT NULL, quantity INTEGER NOT NULL CHECK(quantity >= 0),
                expiry_date TEXT NOT NULL, purchase_price REAL NOT NULL CHECK(purchase_price >= 0),
                UNIQUE(medicine_id,batch_number))""");
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS purchases(
                id INTEGER PRIMARY KEY AUTOINCREMENT, supplier_id INTEGER NOT NULL REFERENCES suppliers(id),
                purchase_date TEXT NOT NULL DEFAULT CURRENT_DATE, total_cost REAL NOT NULL DEFAULT 0)""");
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS purchase_items(
                id INTEGER PRIMARY KEY AUTOINCREMENT, purchase_id INTEGER NOT NULL REFERENCES purchases(id),
                medicine_id INTEGER NOT NULL REFERENCES medicines(id), batch_number TEXT NOT NULL,
                quantity INTEGER NOT NULL CHECK(quantity > 0), unit_cost REAL NOT NULL CHECK(unit_cost >= 0),
                expiry_date TEXT NOT NULL)""");
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS sales(
                id INTEGER PRIMARY KEY AUTOINCREMENT, employee_id INTEGER REFERENCES employees(id),
                sale_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, total_amount REAL NOT NULL DEFAULT 0,
                payment_method TEXT NOT NULL DEFAULT 'CASH')""");
            s.executeUpdate("""
CREATE TABLE IF NOT EXISTS sale_items(
                id INTEGER PRIMARY KEY AUTOINCREMENT, sale_id INTEGER NOT NULL REFERENCES sales(id),
                medicine_id INTEGER NOT NULL REFERENCES medicines(id),
                quantity INTEGER NOT NULL CHECK(quantity > 0), unit_price REAL NOT NULL,
                line_total REAL NOT NULL)""");
            try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM employees")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    s.executeUpdate("INSERT INTO employees(full_name,username,password,role) VALUES('System Administrator','admin','admin123','ADMIN')");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not initialize SQLite database", e);
        }
    }
}
