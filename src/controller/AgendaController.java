package controller;

import com.toedter.calendar.JDateChooser;
import model.Agenda;
import model.AgendaDAO;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class AgendaController {

    private AgendaDAO agendaDAO;

    public AgendaController() {
        agendaDAO = new AgendaDAO();
    }

    // =====================================================
    // KONVERSI INPUT FORM KE FORMAT STRING
    // =====================================================

    // Ambil tanggal dari JDateChooser
    private String getTanggal(JDateChooser chooser) {
        Date date = chooser.getDate();
        if (date == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    // Gabung jam & menit: JSpinner → "HH:MM"
    private String getWaktu(JSpinner spinJam, JSpinner spinMenit) {
        int jam = (int) spinJam.getValue();
        int menit = (int) spinMenit.getValue();
        return String.format("%02d:%02d", jam, menit);
    }

    // Ambil status dari checkbox
    private String getStatus(JCheckBox cbBelum, JCheckBox cbSelesai) {
        if (cbBelum.isSelected()) return "Belum";
        if (cbSelesai.isSelected()) return "Selesai";
        return "Belum"; // default
    }

    // =====================================================
    // CRUD
    // =====================================================

    // Mengambil seluruh data agenda
    public List<Agenda> getAllAgenda() throws SQLException {
        return agendaDAO.getAllAgenda();
    }

    // Tambah agenda baru (langsung pakai komponen form)
    public void addAgenda(
            JTextField txtNamaAgenda,
            JTextArea txtDeskripsi,
            JDateChooser jDateTanggalAgenda,
            JSpinner spinWaktuAgendaJam,
            JSpinner spinWaktuAgendaMenit,
            JComboBox<String> cmbPrioritas,
            JCheckBox cbBelum,
            JCheckBox cbSelesai
    ) throws SQLException {

        String waktuAgenda = getWaktu(spinWaktuAgendaJam, spinWaktuAgendaMenit);
        String tanggalAgenda = getTanggal(jDateTanggalAgenda);
        String status = getStatus(cbBelum, cbSelesai);

        Agenda agenda = new Agenda(
                0,
                txtNamaAgenda.getText(),
                txtDeskripsi.getText(),
                tanggalAgenda,
                waktuAgenda,
                cmbPrioritas.getSelectedItem().toString(),
                status
        );

        agendaDAO.addAgenda(agenda);
    }

    // Update agenda
    public void updateAgenda(
            int id,
            JTextField txtNamaAgenda,
            JTextArea txtDeskripsi,
            JDateChooser jDateTanggalAgenda,
            JSpinner spinWaktuAgendaJam,
            JSpinner spinWaktuAgendaMenit,
            JComboBox<String> cmbPrioritas,
            JCheckBox cbBelum,
            JCheckBox cbSelesai
    ) throws SQLException {

        String waktuAgenda = getWaktu(spinWaktuAgendaJam, spinWaktuAgendaMenit);
        String tanggalAgenda = getTanggal(jDateTanggalAgenda);
        String status = getStatus(cbBelum, cbSelesai);

        Agenda agenda = new Agenda(
                id,
                txtNamaAgenda.getText(),
                txtDeskripsi.getText(),
                tanggalAgenda,
                waktuAgenda,
                cmbPrioritas.getSelectedItem().toString(),
                status
        );

        agendaDAO.updateAgenda(agenda);
    }

    // Hapus agenda
    public void deleteAgenda(int id) throws SQLException {
        agendaDAO.deleteAgenda(id);
    }

    // Cari agenda
    public List<Agenda> searchAgenda(String keyword) throws SQLException {
        return agendaDAO.searchAgenda(keyword);
    }

    // Cek duplikasi nama (opsional)
    public boolean isDuplicateNamaAgenda(String namaAgenda, Integer excludeId) throws SQLException {
        return agendaDAO.isDuplicateNamaAgenda(namaAgenda, excludeId);
    }
    
    public AgendaDAO getDao() {
        return this.agendaDAO;
    }
}
