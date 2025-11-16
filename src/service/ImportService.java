package service;

import controller.AgendaController;
import model.Agenda;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.SpinnerNumberModel;
import org.json.simple.*;
import org.json.simple.parser.JSONParser;
import com.toedter.calendar.JDateChooser;

public class ImportService {

    private AgendaController controller;
    
    // ✨ daftar data duplikat (ditampilkan 1x di akhir)
    private List<String> duplicateList = new ArrayList<>();

    public ImportService(AgendaController controller) {
        this.controller = controller;
    }

    // helper: buat komponen form palsu dari data
    private void addAgendaFromData(String nama, String deskripsi, String tanggalStr, String waktuStr, String prioritas, String status) {
        try {
            // Nama & deskripsi
            JTextField tfNama = new JTextField(nama);
            JTextArea taDeskripsi = new JTextArea(deskripsi);

            // Tanggal
            JDateChooser dateChooser = new JDateChooser();
            if (tanggalStr != null && !tanggalStr.isBlank()) {
                try {
                    Date d = new SimpleDateFormat("yyyy-MM-dd").parse(tanggalStr);
                    dateChooser.setDate(d);
                } catch (Exception ex) {
                    // jika gagal parsing, biarkan null (atau log)
                    dateChooser.setDate(null);
                }
            }

            // Waktu -> dua spinner jam & menit
            int jam = 0, menit = 0;
            if (waktuStr != null && waktuStr.contains(":")) {
                String[] split = waktuStr.split(":");
                try {
                    jam = Integer.parseInt(split[0]);
                } catch (Exception ex) { jam = 0; }
                try {
                    menit = Integer.parseInt(split.length > 1 ? split[1] : "0");
                } catch (Exception ex) { menit = 0; }
            }

            JSpinner spinJam = new JSpinner(new SpinnerNumberModel(jam, 0, 24, 1));
            JSpinner spinMenit = new JSpinner(new SpinnerNumberModel(menit, 0, 59, 1));

            // Prioritas
            JComboBox<String> cmbPrioritas = new JComboBox<>(new String[] { "Tinggi", "Sedang", "Rendah" });
            // Set nilai prioritas jika cocok dengan salah satu item
            try {
                cmbPrioritas.setSelectedItem(prioritas);
            } catch (Exception ex) {}

            // Status -> dua checkbox
            JCheckBox cbBelum = new JCheckBox();
            JCheckBox cbSelesai = new JCheckBox();
            cbBelum.setSelected("Belum".equalsIgnoreCase(status));
            cbSelesai.setSelected("Selesai".equalsIgnoreCase(status));

            
            
            if (controller.getDao().isAgendaExists(nama, tanggalStr, waktuStr)) {

                duplicateList.add(
                    "Nama: " + nama +
                    " | Tanggal: " + tanggalStr +
                    " | Waktu: " + waktuStr
                );

                return;
            }

            
            // Panggil controller (akan mengeksekusi DAO dan menyimpan ke DB)
            controller.addAgenda(tfNama, taDeskripsi, dateChooser, spinJam, spinMenit, cmbPrioritas, cbBelum, cbSelesai);

        } catch (Exception ex) {
            // jika terjadi masalah, tampilkan pesan (atau bisa log)
            JOptionPane.showMessageDialog(null, "Gagal menambahkan data dari import: " + ex.getMessage());
        }
    }

    // ===================================================
    // IMPORT TXT
    // ===================================================
    public void importTXT() {
        duplicateList.clear();
                
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    // format: nama|deskripsi|tanggal|waktu|prioritas|status
                    String[] data = line.split("\\|");
                    if (data.length == 6) {
                        addAgendaFromData(
                                data[0].trim(),
                                data[1].trim(),
                                data[2].trim(),
                                data[3].trim(),
                                data[4].trim(),
                                data[5].trim()
                        );
                    } else {
                        // baris tidak sesuai format, lewati atau beri notifikasi
                    }
                }
                JOptionPane.showMessageDialog(null, "Import TXT berhasil!");
                showDuplicatePopup();
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Gagal import TXT: " + e.getMessage());
            }
        }
    }

    // ===================================================
    // IMPORT JSON
    // ===================================================
    public void importJSON() {
        duplicateList.clear();

        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            try {
                JSONParser parser = new JSONParser();
                JSONArray array = (JSONArray) parser.parse(new FileReader(file));

                for (Object obj : array) {
                    JSONObject json = (JSONObject) obj;

                    String nama = json.get("nama") != null ? json.get("nama").toString() : "";
                    String deskripsi = json.get("deskripsi") != null ? json.get("deskripsi").toString() : "";
                    String tanggal = json.get("tanggal") != null ? json.get("tanggal").toString() : "";
                    String waktu = json.get("waktu") != null ? json.get("waktu").toString() : "";
                    String prioritas = json.get("prioritas") != null ? json.get("prioritas").toString() : "";
                    String status = json.get("status") != null ? json.get("status").toString() : "";

                    addAgendaFromData(nama, deskripsi, tanggal, waktu, prioritas, status);
                }

                JOptionPane.showMessageDialog(null, "Import JSON berhasil!");
                showDuplicatePopup();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Gagal import JSON: " + e.getMessage());
            }
        }
    }

    // ===================================================
    // IMPORT CSV
    // ===================================================
    public void importCSV() {
        duplicateList.clear();
        
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                String line;
                while ((line = br.readLine()) != null) {
                    // CSV: nama,deskripsi,tanggal,waktu,prioritas,status
                    String[] data = line.split(",");
                    if (data.length == 6) {
                        addAgendaFromData(
                                data[0].trim(),
                                data[1].trim(),
                                data[2].trim(),
                                data[3].trim(),
                                data[4].trim(),
                                data[5].trim()
                        );
                    }
                }

                JOptionPane.showMessageDialog(null, "Import CSV berhasil!");
                showDuplicatePopup();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Gagal import CSV: " + e.getMessage());
            }
        }
    }
    
    // ===================================================
    // Popup duplikasi sekali saja
    // ===================================================
    private void showDuplicatePopup() {
        if (!duplicateList.isEmpty()) {

            StringBuilder sb = new StringBuilder("Beberapa data tidak di-import karena sudah ada:\n\n");
            for (String s : duplicateList) {
                sb.append("- ").append(s).append("\n");
            }

            JOptionPane.showMessageDialog(null, sb.toString(), "Duplikasi Ditemukan", JOptionPane.WARNING_MESSAGE);
            duplicateList.clear();
        }
    }
}
