// lib sqlite-jdbc: https://github.com/xerial/sqlite-jdbc/

package database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseSetup {

    public static void main(String[] args) {
        
        String sql = "CREATE TABLE IF NOT EXISTS agenda (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nama_agenda TEXT NOT NULL," +
                    "deskripsi TEXT," +
                    "tanggal_agenda TEXT NOT NULL," +
                    "waktu_agenda TEXT NOT NULL," +   // <= 1 kolom saja
                    "prioritas TEXT NOT NULL," +
                    "status TEXT NOT NULL" +
                    ");";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sql);
            System.out.println("Tabel 'agenda' berhasil dibuat atau sudah ada.");
        
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
