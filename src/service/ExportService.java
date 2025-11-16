package service;

import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.TableModel;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class ExportService {

    // ===================================================
    // EXPORT TXT
    // ===================================================
    public void exportTXT(JTable table) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("agenda.txt"));

        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            try (PrintWriter pw = new PrintWriter(file)) {

                TableModel model = table.getModel();

                for (int i = 0; i < model.getRowCount(); i++) {
                    pw.println(
                            model.getValueAt(i, 2) + "|" + // nama
                            model.getValueAt(i, 5) + "|" + // deskripsi
                            model.getValueAt(i, 3) + "|" + // tanggal
                            model.getValueAt(i, 4) + "|" + // waktu
                            model.getValueAt(i, 6) + "|" + // prioritas
                            model.getValueAt(i, 7)         // status
                    );
                }

                JOptionPane.showMessageDialog(null, "Export TXT berhasil!");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Gagal export TXT: " + e.getMessage());
            }
        }
    }

    // ===================================================
    // EXPORT JSON
    // ===================================================
    public void exportJSON(JTable table) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("agenda.json"));

        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            try {
                TableModel model = table.getModel();
                JSONArray arr = new JSONArray();

                for (int i = 0; i < model.getRowCount(); i++) {

                    JSONObject obj = new JSONObject();
                    obj.put("nama", model.getValueAt(i, 2));
                    obj.put("deskripsi", model.getValueAt(i, 5));
                    obj.put("tanggal", model.getValueAt(i, 3));
                    obj.put("waktu", model.getValueAt(i, 4));
                    obj.put("prioritas", model.getValueAt(i, 6));
                    obj.put("status", model.getValueAt(i, 7));

                    arr.add(obj);
                }

                FileWriter fw = new FileWriter(file);
                fw.write(arr.toJSONString());
                fw.close();

                JOptionPane.showMessageDialog(null, "Export JSON berhasil!");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Gagal export JSON: " + e.getMessage());
            }
        }
    }

    // ===================================================
    // EXPORT PDF (iText)
    // ===================================================
    public void exportPDF(JTable table) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("agenda.pdf"));

        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {

            try {
                File file = chooser.getSelectedFile();
                Document doc = new Document();
                PdfWriter.getInstance(doc, new FileOutputStream(file));
                doc.open();

                PdfPTable pdfTable = new PdfPTable(table.getColumnCount());

                // header
                for (int i = 0; i < table.getColumnCount(); i++) {
                    pdfTable.addCell(new PdfPCell(new Phrase(table.getColumnName(i))));
                }

                // rows
                for (int row = 0; row < table.getRowCount(); row++) {
                    for (int col = 0; col < table.getColumnCount(); col++) {
                        pdfTable.addCell(table.getValueAt(row, col).toString());
                    }
                }

                doc.add(pdfTable);
                doc.close();

                JOptionPane.showMessageDialog(null, "Export PDF berhasil!");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Gagal export PDF: " + e.getMessage());
            }
        }
    }

    // ===================================================
    // EXPORT CSV
    // ===================================================
    public void exportCSV(JTable table) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("agenda.csv"));

        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {

            try (PrintWriter pw = new PrintWriter(chooser.getSelectedFile())) {

                TableModel model = table.getModel();

                for (int i = 0; i < model.getRowCount(); i++) {
                    pw.println(
                            model.getValueAt(i, 2) + "," +
                            model.getValueAt(i, 5) + "," +
                            model.getValueAt(i, 3) + "," +
                            model.getValueAt(i, 4) + "," +
                            model.getValueAt(i, 6) + "," +
                            model.getValueAt(i, 7)
                    );
                }

                JOptionPane.showMessageDialog(null, "Export CSV berhasil!");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Gagal export CSV: " + e.getMessage());
            }
        }
    }
}
