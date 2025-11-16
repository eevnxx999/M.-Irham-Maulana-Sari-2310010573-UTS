package model;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AgendaDAO {

    // ======================================================
    // GET ALL
    // ======================================================
    public List<Agenda> getAllAgenda() throws SQLException {
        List<Agenda> list = new ArrayList<>();
        String sql = "SELECT * FROM agenda ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Agenda agenda = new Agenda(
                    rs.getInt("id"),
                    rs.getString("nama_agenda"),
                    rs.getString("deskripsi"),
                    rs.getString("tanggal_agenda"),
                    rs.getString("waktu_agenda"),
                    rs.getString("prioritas"),
                    rs.getString("status")
                );
                list.add(agenda);
            }
        }

        return list;
    }

    // ======================================================
    // INSERT
    // ======================================================
    public void addAgenda(Agenda agenda) throws SQLException {
        String sql = "INSERT INTO agenda (nama_agenda, deskripsi, tanggal_agenda, waktu_agenda, prioritas, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, agenda.getNamaAgenda());
            pstmt.setString(2, agenda.getDeskripsi());
            pstmt.setString(3, agenda.getTanggalAgenda());
            pstmt.setString(4, agenda.getWaktuAgenda());   // ← gabungan HH:MM
            pstmt.setString(5, agenda.getPrioritas());
            pstmt.setString(6, agenda.getStatus());
            pstmt.executeUpdate();
        }
    }

    // ======================================================
    // UPDATE
    // ======================================================
    public void updateAgenda(Agenda agenda) throws SQLException {
        String sql = "UPDATE agenda SET nama_agenda = ?, deskripsi = ?, tanggal_agenda = ?, "
                   + "waktu_agenda = ?, prioritas = ?, status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, agenda.getNamaAgenda());
            pstmt.setString(2, agenda.getDeskripsi());
            pstmt.setString(3, agenda.getTanggalAgenda());
            pstmt.setString(4, agenda.getWaktuAgenda());
            pstmt.setString(5, agenda.getPrioritas());
            pstmt.setString(6, agenda.getStatus());
            pstmt.setInt(7, agenda.getId());
            pstmt.executeUpdate();
        }
    }

    // ======================================================
    // DELETE
    // ======================================================
    public void deleteAgenda(int id) throws SQLException {
        String sql = "DELETE FROM agenda WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    // ======================================================
    // SEARCH: nama & deskripsi
    // ======================================================
    public List<Agenda> searchAgenda(String keyword) throws SQLException {
        List<Agenda> list = new ArrayList<>();
        String sql = "SELECT * FROM agenda WHERE nama_agenda LIKE ? OR deskripsi LIKE ? ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Agenda agenda = new Agenda(
                    rs.getInt("id"),
                    rs.getString("nama_agenda"),
                    rs.getString("deskripsi"),
                    rs.getString("tanggal_agenda"),
                    rs.getString("waktu_agenda"),
                    rs.getString("prioritas"),
                    rs.getString("status")
                );
                list.add(agenda);
            }
        }

        return list;
    }

    // ======================================================
    // CEK DUPLIKASI NAMA AGENDA
    // ======================================================
    public boolean isDuplicateNamaAgenda(String namaAgenda, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM agenda WHERE nama_agenda = ?"
                   + (excludeId != null ? " AND id != ?" : "");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, namaAgenda);

            if (excludeId != null) {
                pstmt.setInt(2, excludeId);
            }

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

        return false;
    }
    
    public boolean isAgendaExists(String namaAgenda, String tanggal, String waktu) {
        String sql = "SELECT COUNT(*) FROM agenda WHERE nama_agenda = ? AND tanggal_agenda = ? AND waktu_agenda = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, namaAgenda);
            stmt.setString(2, tanggal);
            stmt.setString(3, waktu);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


}
