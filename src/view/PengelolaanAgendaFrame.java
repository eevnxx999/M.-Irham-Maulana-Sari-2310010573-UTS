/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import com.toedter.calendar.JDateChooser;
import controller.AgendaController;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.InputVerifier;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

// Hanya ini, jangan ditambah wildcard
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import model.Agenda;
import service.ExportService;
import service.ImportService;



/**
 *
 * @author ACER
 */
public class PengelolaanAgendaFrame extends javax.swing.JFrame {

    private AgendaController controller;
    private int selectedId = -1;  // untuk update/hapus
    private ExportService exportService;
    private ImportService importService;

    /**
     * Creates new form PengelolaanAgendaFrame1
     */
    public PengelolaanAgendaFrame() throws java.sql.SQLException {
        initComponents();
        controller = new AgendaController();
        loadDataAgenda();
        setupListeners();
        
        // ==========================================================
        // 1. INISIALISASI SERVICE
        // ==========================================================
        exportService = new ExportService();
        importService = new ImportService(controller);

        // ==========================================================
        // 2. ISI DROPDOWN FORMAT IMPORT & EXPORT
        // ==========================================================
        cmbImport.removeAllItems();
        cmbImport.addItem("TXT");
        cmbImport.addItem("JSON");
        cmbImport.addItem("CSV");

        cmbExport.removeAllItems();
        cmbExport.addItem("TXT");
        cmbExport.addItem("JSON");
        cmbExport.addItem("PDF");
        cmbExport.addItem("CSV");

        // ==========================================================
        // 3. ACTION UNTUK TOMBOL IMPORT
        // ==========================================================
        btnImport.addActionListener(e -> {
            String jenis = cmbImport.getSelectedItem().toString();

            switch (jenis) {
                case "TXT":
                    importService.importTXT();
                    break;
                case "JSON":
                    importService.importJSON();
                    break;
                case "CSV":
                    importService.importCSV();
                    break;
            }

            try { loadDataAgenda(); } catch (Exception ex) {}
        });

        // ==========================================================
        // 4. ACTION UNTUK TOMBOL EXPORT
        // ==========================================================
        btnExport.addActionListener(e -> {
            String jenis = cmbExport.getSelectedItem().toString();

            switch (jenis) {
                case "TXT":
                    exportService.exportTXT(tblAgenda);
                    break;
                case "JSON":
                    exportService.exportJSON(tblAgenda);
                    break;
                case "PDF":
                    exportService.exportPDF(tblAgenda);
                    break;
                case "CSV":
                    exportService.exportCSV(tblAgenda);
                    break;
            }
        });
       

        // JDateChooser tidak bisa diketik
        ((JTextField) jDateTanggalAgenda.getDateEditor().getUiComponent()).setEditable(false);

        // setup default jam & menit
        java.time.LocalTime now = java.time.LocalTime.now();
        int jamSekarang = now.getHour();
        int menitSekarang = now.getMinute();

        spinWaktuAgendaJam.setModel(new SpinnerNumberModel(jamSekarang, 0, 24, 1));
        spinWaktuAgendaMenit.setModel(new SpinnerNumberModel(menitSekarang, 0, 59, 1));

        // dapatkan editor text
        JSpinner.DefaultEditor edJam = (JSpinner.DefaultEditor) spinWaktuAgendaJam.getEditor();
        JSpinner.DefaultEditor edMenit = (JSpinner.DefaultEditor) spinWaktuAgendaMenit.getEditor();
        JFormattedTextField txtJam = edJam.getTextField();
        JFormattedTextField txtMenit = edMenit.getTextField();

        txtJam.setEditable(true);
        txtMenit.setEditable(true);

        // validasi tombol panah jam
        spinWaktuAgendaJam.addChangeListener(e -> {
            int jam = (int) spinWaktuAgendaJam.getValue();
            if (jam > 24) {
                JOptionPane.showMessageDialog(this, "Jam max 24!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                spinWaktuAgendaJam.setValue(24);
            }
        });

        // validasi tombol panah menit
        spinWaktuAgendaMenit.addChangeListener(e -> {
            int menit = (int) spinWaktuAgendaMenit.getValue();
            if (menit > 59) {
                JOptionPane.showMessageDialog(this, "Menit max 59!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                spinWaktuAgendaMenit.setValue(59);
            }
        });

        // validasi input ketik jam
        txtJam.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                try {
                    int jam = Integer.parseInt(txtJam.getText());
                    if (jam > 24) {
                        JOptionPane.showMessageDialog(null, "Jam max 24!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                        spinWaktuAgendaJam.setValue(24);
                    }
                } catch (Exception ex) {
                    spinWaktuAgendaJam.setValue(0);
                }
            }
        });

        // validasi input ketik menit
        txtMenit.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                try {
                    int menit = Integer.parseInt(txtMenit.getText());
                    if (menit > 59) {
                        JOptionPane.showMessageDialog(null, "Menit max 59!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                        spinWaktuAgendaMenit.setValue(59);
                    }
                } catch (Exception ex) {
                    spinWaktuAgendaMenit.setValue(0);
                }
            }
        });

        JFormattedTextField tfJam = ((JSpinner.DefaultEditor) spinWaktuAgendaJam.getEditor()).getTextField();
        JFormattedTextField tfMenit = ((JSpinner.DefaultEditor) spinWaktuAgendaMenit.getEditor()).getTextField();

        // Nonaktifkan formatter bawaan
        tfJam.setFormatterFactory(null);
        tfMenit.setFormatterFactory(null);

        // Pasang filter angka
        ((AbstractDocument) tfJam.getDocument()).setDocumentFilter(new TwoDigitNumberFilter(24, jPanel3));
        ((AbstractDocument) tfMenit.getDocument()).setDocumentFilter(new TwoDigitNumberFilter(59, jPanel3));

    }
    
    private void loadDataAgenda() throws java.sql.SQLException {
        List<Agenda> list = controller.getAllAgenda();

        // Urutkan berdasarkan tanggal dulu, lalu waktu
        Collections.sort(list, (a1, a2) -> {
            int compareTanggal = a1.getTanggalAgenda().compareTo(a2.getTanggalAgenda());
            if (compareTanggal != 0) {
                return compareTanggal; // urut berdasarkan tanggal dulu
            } else {
                return a1.getWaktuAgenda().compareTo(a2.getWaktuAgenda()); // kalau tanggal sama, urut berdasarkan waktu
            }
        });

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("No");
        model.addColumn("ID");
        model.addColumn("Nama");
        model.addColumn("Tanggal");
        model.addColumn("Waktu");
        model.addColumn("Deskripsi");
        model.addColumn("Prioritas");
        model.addColumn("Status");

        int no = 1;
        for (Agenda a : list) {
            model.addRow(new Object[]{
                no++,
                a.getId(),
                a.getNamaAgenda(),
                a.getTanggalAgenda(),
                a.getWaktuAgenda(),
                a.getDeskripsi(),
                a.getPrioritas(),
                a.getStatus()
            });
        }

        tblAgenda.setModel(model);

        if (tblAgenda.getColumnModel().getColumnCount() > 1) {
            tblAgenda.getColumnModel().getColumn(1).setMinWidth(0);
            tblAgenda.getColumnModel().getColumn(1).setMaxWidth(0);
            tblAgenda.getColumnModel().getColumn(1).setWidth(0);
        }
    }


    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        txtNamaAgenda = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtDeskripsi = new javax.swing.JTextArea();
        lblNamaAgenda = new javax.swing.JLabel();
        cmbPrioritas = new javax.swing.JComboBox<>();
        lblTanggalAgenda = new javax.swing.JLabel();
        jDateTanggalAgenda = new com.toedter.calendar.JDateChooser();
        cbBelum = new javax.swing.JCheckBox();
        lblWaktuAgenda = new javax.swing.JLabel();
        lblDeskripsi = new javax.swing.JLabel();
        cbSelesai = new javax.swing.JCheckBox();
        lblPrioritas = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        spinWaktuAgendaJam = new javax.swing.JSpinner();
        spinWaktuAgendaMenit = new javax.swing.JSpinner();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblAgenda = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lblPencarianAgenda = new javax.swing.JLabel();
        txtPencarian = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        cmbImport = new javax.swing.JComboBox<>();
        lblImport = new javax.swing.JLabel();
        btnImport = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cmbExport = new javax.swing.JComboBox<>();
        btnExport = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblJudul.setText("Aplikasi Agenda Harian");
        jPanel1.add(lblJudul);

        getContentPane().add(jPanel1, java.awt.BorderLayout.NORTH);

        jPanel3.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(204, 102, 255)));

        txtDeskripsi.setColumns(20);
        txtDeskripsi.setRows(5);
        jScrollPane1.setViewportView(txtDeskripsi);

        lblNamaAgenda.setText("Nama Agenda");

        cmbPrioritas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tinggi", "Sedang", "Rendah" }));

        lblTanggalAgenda.setText("Tanggal Agenda");

        buttonGroup1.add(cbBelum);
        cbBelum.setSelected(true);
        cbBelum.setText("Belum");

        lblWaktuAgenda.setText("Waktu Agenda");

        lblDeskripsi.setText("Deskripsi");

        buttonGroup1.add(cbSelesai);
        cbSelesai.setText("Selesai");

        lblPrioritas.setText("Prioritas");

        lblStatus.setText("Status");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(lblPrioritas, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTanggalAgenda, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblNamaAgenda, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblWaktuAgenda, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblDeskripsi, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtNamaAgenda)
                    .addComponent(jDateTanggalAgenda, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(cbBelum, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(spinWaktuAgendaJam, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(spinWaktuAgendaMenit))
                    .addComponent(cmbPrioritas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(44, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaAgenda)
                    .addComponent(txtNamaAgenda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTanggalAgenda)
                    .addComponent(jDateTanggalAgenda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblWaktuAgenda)
                    .addComponent(spinWaktuAgendaJam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spinWaktuAgendaMenit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDeskripsi)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPrioritas)
                    .addComponent(cmbPrioritas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbBelum)
                    .addComponent(cbSelesai)
                    .addComponent(lblStatus))
                .addContainerGap(41, Short.MAX_VALUE))
        );

        jScrollPane2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(204, 102, 255)));

        tblAgenda.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblAgenda.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblAgendaMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblAgenda);

        jPanel4.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(204, 102, 255)));

        lblPencarianAgenda.setText("Pencarian Agenda");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(lblPencarianAgenda)
                .addGap(26, 26, 26)
                .addComponent(txtPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, 452, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPencarianAgenda)
                    .addComponent(txtPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13))
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(204, 102, 255)));

        cmbImport.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TXT", "JSON", "CSV" }));

        lblImport.setText("Pilih Import dari");

        btnImport.setText("Import");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblImport)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cmbImport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnImport, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblImport)
                    .addComponent(cmbImport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnImport))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(204, 102, 255)));

        jLabel1.setText("Pilih Export ke");

        cmbExport.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TXT", "JSON", "PDF", "CSV" }));

        btnExport.setText("Export");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cmbExport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cmbExport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExport))
                .addGap(15, 15, 15))
        );

        jPanel7.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(204, 102, 255)));

        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        btnEdit.setText("Edit");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        jButton1.setText("Bersihkan");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEdit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus)
                    .addComponent(jButton1))
                .addGap(15, 15, 15))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(96, 96, 96)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING))
                .addContainerGap(65, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(66, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblAgendaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblAgendaMouseClicked
        int row = tblAgenda.getSelectedRow();
        if (row == -1) return;

        // Karena kolom pertama sekarang adalah "No", ID ada di kolom index 1
        selectedId = Integer.parseInt(tblAgenda.getValueAt(row, 1).toString());

        txtNamaAgenda.setText(tblAgenda.getValueAt(row, 2).toString());
        txtDeskripsi.setText(tblAgenda.getValueAt(row, 4).toString()); // perbaikan: deskripsi tidak ditampilkan di tabel; kalau butuh tampilkan deskripsi, tambahkan kolomnya
        // ... lanjutkan seperti semula (tanggal ada di kolom 3, waktu kolom 4 sebelum penggantian)
        try {
            String tanggal = tblAgenda.getValueAt(row, 3).toString();
            java.util.Date date = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tanggal);
            jDateTanggalAgenda.setDate(date);
        } catch (Exception e) {}

        String waktu = tblAgenda.getValueAt(row, 4).toString();
        String[] split = waktu.split(":");
        spinWaktuAgendaJam.setValue(Integer.parseInt(split[0]));
        spinWaktuAgendaMenit.setValue(Integer.parseInt(split[1]));
        
        txtDeskripsi.setText(tblAgenda.getValueAt(row, 5).toString());

        cmbPrioritas.setSelectedItem(tblAgenda.getValueAt(row, 6).toString());

        String status = tblAgenda.getValueAt(row, 7).toString();
        cbBelum.setSelected(status.equals("Belum"));
        cbSelesai.setSelected(status.equals("Selesai"));
    }//GEN-LAST:event_tblAgendaMouseClicked

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        tambahAgenda();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        try {
            editAgenda(); 
        } catch (java.sql.SQLException ex) {
            Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        try {
            hapusAgenda();
        } catch (java.sql.SQLException ex) {
            Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        clearForm();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void setupListeners() {
        // Hapus penambahan ActionListener untuk tombol di sini karena
        // initComponents() sudah membuat btnTambahActionPerformed / btnEditActionPerformed / btnHapusActionPerformed.
        // Hanya pasang listener yang diperlukan di luar generated code (pencarian realtime).

        // pencarian realtime
        txtPencarian.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                try {
                    search();
                } catch (java.sql.SQLException ex) {
                    Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                try {
                    search();
                } catch (java.sql.SQLException ex) {
                    Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                try {
                    search();
                } catch (java.sql.SQLException ex) {
                    Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    
    private void tambahAgenda() {
       try {
            controller.addAgenda(
                txtNamaAgenda,
                txtDeskripsi,
                jDateTanggalAgenda,
                spinWaktuAgendaJam,
                spinWaktuAgendaMenit,
                cmbPrioritas,
                cbBelum,
                cbSelesai
            );

            JOptionPane.showMessageDialog(this, "Agenda berhasil ditambahkan!");

            clearForm();
            loadDataAgenda();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal tambah agenda: " + ex.getMessage());
        }
    }

    // ===============================================
    // EDIT DATA
    // ===============================================
    private void editAgenda() throws java.sql.SQLException {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih agenda yang akan diedit!");
            return;
        }

        controller.updateAgenda(
                selectedId,
                txtNamaAgenda,
                txtDeskripsi,
                jDateTanggalAgenda,
                spinWaktuAgendaJam,
                spinWaktuAgendaMenit,
                cmbPrioritas,
                cbBelum,
                cbSelesai
        );
        JOptionPane.showMessageDialog(this, "Agenda berhasil diupdate!");
        clearForm();
        loadDataAgenda();
    }

    // ===============================================
    // HAPUS DATA
    // ===============================================
    private void hapusAgenda() throws java.sql.SQLException {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih agenda yang akan dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus agenda ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            controller.deleteAgenda(selectedId);
            JOptionPane.showMessageDialog(this, "Agenda berhasil dihapus!");
            clearForm();
            loadDataAgenda();
        }
    }

    // ===============================================
    // SEARCH / PENCARIAN
    // ===============================================
    private void search() throws java.sql.SQLException {
        String key = txtPencarian.getText();

        List<Agenda> list = controller.searchAgenda(key);
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("No");
        model.addColumn("ID");
        model.addColumn("Nama");
        model.addColumn("Tanggal");
        model.addColumn("Waktu");
        model.addColumn("Deskripsi");
        model.addColumn("Prioritas");
        model.addColumn("Status");

        int no = 1;
        for (Agenda a : list) {
            model.addRow(new Object[]{
                no++,
                a.getId(),
                a.getNamaAgenda(),
                a.getTanggalAgenda(),
                a.getWaktuAgenda(),
                a.getDeskripsi(),
                a.getPrioritas(),
                a.getStatus()
            });
        }
        tblAgenda.setModel(model);

        // sembunyikan kolom ID seperti di loadDataAgenda
        if (tblAgenda.getColumnModel().getColumnCount() > 1) {
            tblAgenda.getColumnModel().getColumn(1).setMinWidth(0);
            tblAgenda.getColumnModel().getColumn(1).setMaxWidth(0);
            tblAgenda.getColumnModel().getColumn(1).setWidth(0);
        }
    }


    // ===============================================
    // CLEAR FORM
    // ===============================================
    private void clearForm() {
        selectedId = -1;
        txtNamaAgenda.setText("");
        txtDeskripsi.setText("");
        jDateTanggalAgenda.setDate(null);
        spinWaktuAgendaJam.setValue(0);
        spinWaktuAgendaMenit.setValue(0);
        cmbPrioritas.setSelectedIndex(0);
        cbBelum.setSelected(true);
        cbSelesai.setSelected(false);
    }
    
    


    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    new PengelolaanAgendaFrame().setVisible(true);
                } catch (java.sql.SQLException ex) {
                    Logger.getLogger(PengelolaanAgendaFrame.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnImport;
    private javax.swing.JButton btnTambah;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JCheckBox cbBelum;
    private javax.swing.JCheckBox cbSelesai;
    private javax.swing.JComboBox<String> cmbExport;
    private javax.swing.JComboBox<String> cmbImport;
    private javax.swing.JComboBox<String> cmbPrioritas;
    private javax.swing.JButton jButton1;
    private com.toedter.calendar.JDateChooser jDateTanggalAgenda;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblImport;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblNamaAgenda;
    private javax.swing.JLabel lblPencarianAgenda;
    private javax.swing.JLabel lblPrioritas;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTanggalAgenda;
    private javax.swing.JLabel lblWaktuAgenda;
    private javax.swing.JSpinner spinWaktuAgendaJam;
    private javax.swing.JSpinner spinWaktuAgendaMenit;
    private javax.swing.JTable tblAgenda;
    private javax.swing.JTextArea txtDeskripsi;
    private javax.swing.JTextField txtNamaAgenda;
    private javax.swing.JTextField txtPencarian;
    // End of variables declaration//GEN-END:variables

    // ===========================================================
    // FILTER ANGKA: hanya angka, max 2 digit, batas nilai (00-24)
    // ===========================================================
    class TwoDigitNumberFilter extends DocumentFilter {

        private int maxValue;
        private JComponent parent;

        public TwoDigitNumberFilter(int maxValue, JComponent parent) {
            this.maxValue = maxValue;
            this.parent = parent;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attrs)
                throws BadLocationException {

            String current = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newValue = current.substring(0, offset)
                    + string
                    + current.substring(offset + length);

            // Hanya angka
            if (!newValue.matches("\\d*")) {
                JOptionPane.showMessageDialog(parent, "Hanya boleh angka!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Maksimum 2 digit
            if (newValue.length() > 2) {
                JOptionPane.showMessageDialog(parent, "Maksimal 2 digit!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validasi nilai maksimum
            if (!newValue.isEmpty()) {
                int val = Integer.parseInt(newValue);
                if (val > maxValue) {
                    JOptionPane.showMessageDialog(parent,
                            "Nilai tidak boleh lebih dari " + maxValue + "!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            super.replace(fb, offset, length, string, attrs);
        }
    }
}
