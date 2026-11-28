import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SistemBagasiGUI extends JFrame {
    private ManajemenBagasi manajemenBagasi;

    // Komponen Form Input Check-In
    private JTextField txtIdTag, txtPenumpang, txtPenerbangan, txtAsal, txtTujuan, txtBerat, txtInfoTambahan;
    private JComboBox<String> cmbJenisBagasi;
    private JLabel lblInfoTambahan;

    // Komponen Pencarian (Polymorphism Overloading)
    private JComboBox<String> cmbModeCari;
    private JTextField txtCariTag, txtCariNama, txtCariFlight;

    // Komponen Tabel & Kontrol Lokasi (Encapsulation)
    private JTable tabelBagasi;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbUpdateLokasi;

    public SistemBagasiGUI() {
        manajemenBagasi = new ManajemenBagasi();
        inisialisasiDataAwal();
        inisialisasiUI();
        muatDataKeTabel(manajemenBagasi.getSemuaBagasi());
    }

    private void inisialisasiDataAwal() {
        // Contoh data bagasi penerbangan internasional awal di heap memory
        try {
            Bagasi b1 = new BagasiReguler("TAG-INT-101", "Andi Wijaya", "GA-880", "CGK", "NRT", 18.5);
            Bagasi b2 = new BagasiFragile("TAG-INT-102", "Siti Rahma", "SQ-953", "CGK", "SIN", 12.0, "Keramik & Optik Kamera");
            b2.perbaruiLokasi(Bagasi.TAHAPAN_LOKASI[1]);

            Bagasi b3 = new BagasiOversize("TAG-INT-103", "Budi Santoso", "QR-957", "CGK", "DOH", 32.0, "180x65x50 cm (Stick Golf)");
            b3.perbaruiLokasi(Bagasi.TAHAPAN_LOKASI[2]);

            Bagasi b4 = new BagasiFragile("TAG-INT-104", "Andi Wijaya", "GA-880", "CGK", "NRT", 8.5, "Alat Musik Biola");
            b4.perbaruiLokasi(Bagasi.TAHAPAN_LOKASI[3]);

            manajemenBagasi.tambahBagasi(b1);
            manajemenBagasi.tambahBagasi(b2);
            manajemenBagasi.tambahBagasi(b3);
            manajemenBagasi.tambahBagasi(b4);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data awal: " + ex.getMessage(), "Error Inisialisasi", JOptionPane.ERROR_MESSAGE);        
        }
        
    }

    private void inisialisasiUI() {
        setTitle("Cross-Border Baggage Tracking System - Manajemen Bagasi Lintas Negara");
        setSize(1120, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        mainPanel.setBackground(new Color(245, 247, 250));

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(22, 58, 95));
        headerPanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel lblJudul = new JLabel("SISTEM PELACAKAN & MANAJEMEN BAGASI LINTAS NEGARA");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJudul.setForeground(Color.WHITE);
        JLabel lblSubJudul = new JLabel("Real-Time Check-In, Security Screening, Transit Hold & Destination Conveyor Tracking");
        lblSubJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubJudul.setForeground(new Color(200, 220, 240));
        headerPanel.add(lblJudul, BorderLayout.NORTH);
        headerPanel.add(lblSubJudul, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // PANEL ATAS (Form Registrasi di Kiri + Panel Pencarian di Kanan)
        JPanel topGridPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        topGridPanel.setOpaque(false);
        topGridPanel.add(buatPanelRegistrasi());
        topGridPanel.add(buatPanelPencarian());

        // PANEL TENGAH & BAWAH (Tabel + Kontrol Tracking)
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(topGridPanel, BorderLayout.NORTH);
        centerPanel.add(buatPanelTabelDanTracking(), BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel buatPanelRegistrasi() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 195, 210)),
                "1. Registrasi Bagasi Baru (Konter Check-In)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13), new Color(22, 58, 95)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtIdTag = new JTextField("TAG-INT-105");
        txtPenumpang = new JTextField();
        txtPenerbangan = new JTextField("SQ-961");
        txtAsal = new JTextField("CGK");
        txtTujuan = new JTextField("LHR");
        txtBerat = new JTextField();
        cmbJenisBagasi = new JComboBox<>(new String[]{"Reguler", "Fragile", "Oversize"});
        lblInfoTambahan = new JLabel("Catatan Tambahan:");
        txtInfoTambahan = new JTextField();
        txtInfoTambahan.setEnabled(false);

        cmbJenisBagasi.addActionListener(e -> {
            String jenis = (String) cmbJenisBagasi.getSelectedItem();
            if ("Fragile".equals(jenis)) {
                lblInfoTambahan.setText("Isi Barang Fragile:");
                txtInfoTambahan.setEnabled(true);
            } else if ("Oversize".equals(jenis)) {
                lblInfoTambahan.setText("Dimensi (P x L x T):");
                txtInfoTambahan.setEnabled(true);
            } else {
                lblInfoTambahan.setText("Catatan Tambahan:");
                txtInfoTambahan.setText("");
                txtInfoTambahan.setEnabled(false);
            }
        });

        tambahBarisForm(panel, gbc, 0, "ID Tag Bagasi:", txtIdTag, "No. Penerbangan:", txtPenerbangan);
        tambahBarisForm(panel, gbc, 1, "Nama Penumpang:", txtPenumpang, "Berat (kg):", txtBerat);
        tambahBarisForm(panel, gbc, 2, "Bandara Asal:", txtAsal, "Bandara Tujuan:", txtTujuan);

        gbc.gridy = 3;
        gbc.gridx = 0; gbc.weightx = 0.2;
        panel.add(new JLabel("Kategori Bagasi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        panel.add(cmbJenisBagasi, gbc);
        gbc.gridx = 2; gbc.weightx = 0.2;
        panel.add(lblInfoTambahan, gbc);
        gbc.gridx = 3; gbc.weightx = 0.3;
        panel.add(txtInfoTambahan, gbc);

        JButton btnDaftar = new JButton("+ Daftarkan Bagasi ke Sistem");
        btnDaftar.setBackground(new Color(34, 139, 34));
        btnDaftar.setForeground(Color.WHITE);
        btnDaftar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnDaftar.addActionListener(e -> prosesRegistrasiBagasi());

        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 4;
        panel.add(btnDaftar, gbc);

        return panel;
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int row,
                                 String label1, JComponent comp1, String label2, JComponent comp2) {
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.weightx = 0.2; panel.add(new JLabel(label1), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3; panel.add(comp1, gbc);
        gbc.gridx = 2; gbc.weightx = 0.2; panel.add(new JLabel(label2), gbc);
        gbc.gridx = 3; gbc.weightx = 0.3; panel.add(comp2, gbc);
    }

    private JPanel buatPanelPencarian() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 195, 210)),
                "2. Pencarian Bagasi (Polymorphism: Method Overloading)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13), new Color(22, 58, 95)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbModeCari = new JComboBox<>(new String[]{
            "Mode 1: cariBagasi(String nomorTag)",
            "Mode 2: cariBagasi(String namaPenumpang, String nomorPenerbangan)"
        });

        txtCariTag = new JTextField();
        txtCariNama = new JTextField();
        txtCariFlight = new JTextField();
        txtCariNama.setEnabled(false);
        txtCariFlight.setEnabled(false);

        cmbModeCari.addActionListener(e -> {
            boolean modeTag = cmbModeCari.getSelectedIndex() == 0;
            txtCariTag.setEnabled(modeTag);
            txtCariNama.setEnabled(!modeTag);
            txtCariFlight.setEnabled(!modeTag);
        });

        gbc.gridy = 0; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(cmbModeCari, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; gbc.weightx = 0.35;
        panel.add(new JLabel("Nomor Tag Bagasi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(txtCariTag, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Nama Penumpang:"), gbc);
        gbc.gridx = 1;
        panel.add(txtCariNama, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        panel.add(new JLabel("Nomor Penerbangan:"), gbc);
        gbc.gridx = 1;
        panel.add(txtCariFlight, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnCari = new JButton("Cari Bagasi");
        btnCari.setBackground(new Color(22, 58, 95));
        btnCari.setForeground(Color.WHITE);
        btnCari.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCari.addActionListener(e -> prosesPencarianBagasi());

        JButton btnReset = new JButton("Tampilkan Semua");
        btnReset.addActionListener(e -> muatDataKeTabel(manajemenBagasi.getSemuaBagasi()));

        btnPanel.add(btnCari);
        btnPanel.add(btnReset);

        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        return panel;
    }

    private JPanel buatPanelTabelDanTracking() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 195, 210)),
                "3. Monitoring Pergerakan Bagasi & Kontrol Lokasi (Encapsulation)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 13), new Color(22, 58, 95)
        ));

        String[] kolom = {
            "ID Tag", "Nama Penumpang", "Penerbangan", "Rute",
            "Jenis Bagasi", "Berat (kg)", "Biaya Penanganan", "Lokasi Terkini"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelBagasi = new JTable(tableModel);
        tabelBagasi.setRowHeight(26);
        tabelBagasi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelBagasi.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane scrollPane = new JScrollPane(tabelBagasi);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel Kontrol Pembaruan Lokasi di Bagian Bawah
        JPanel kontrolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        kontrolPanel.setBackground(new Color(238, 243, 248));

        kontrolPanel.add(new JLabel("Set Checkpoint Manual:"));
        cmbUpdateLokasi = new JComboBox<>(Bagasi.TAHAPAN_LOKASI);
        kontrolPanel.add(cmbUpdateLokasi);

        JButton btnSetLokasi = new JButton("Perbarui Lokasi");
        btnSetLokasi.addActionListener(e -> prosesUpdateLokasiManual());
        kontrolPanel.add(btnSetLokasi);

        JButton btnNextTahap = new JButton("Lanjut Tahap Berikutnya >>");
        btnNextTahap.setBackground(new Color(0, 102, 204));
        btnNextTahap.setForeground(Color.WHITE);
        btnNextTahap.addActionListener(e -> prosesLanjutTahap());
        kontrolPanel.add(btnNextTahap);

        JButton btnDetail = new JButton("Lihat Instruksi & Log Riwayat");
        btnDetail.addActionListener(e -> tampilkanDetailBagasi());
        kontrolPanel.add(btnDetail);

        // Tambahkan pada kontrolPanel di buatPanelTabelDanTracking():
        JButton btnSimulasiAuto = new JButton("Simulasi Transit Otomatis (Thread)");
        btnSimulasiAuto.setBackground(new Color(180, 95, 6));
        btnSimulasiAuto.setForeground(Color.WHITE);
        btnSimulasiAuto.addActionListener(e -> prosesSimulasiOtomatis());
        kontrolPanel.add(btnSimulasiAuto);

        JButton btnEksporCSV = new JButton("Simpan CSV");
        btnEksporCSV.addActionListener(e -> prosesSimpanCSV());
        kontrolPanel.add(btnEksporCSV);

        JButton btnImporCSV = new JButton("Muat CSV");
        btnImporCSV.addActionListener(e -> prosesMuatCSV());
        kontrolPanel.add(btnImporCSV);

        panel.add(kontrolPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void prosesRegistrasiBagasi() {
        String idTag = txtIdTag.getText().trim();
        String nama = txtPenumpang.getText().trim();
        String flight = txtPenerbangan.getText().trim();
        String asal = txtAsal.getText().trim();
        String tujuan = txtTujuan.getText().trim();
        String beratStr = txtBerat.getText().trim();
        String jenis = (String) cmbJenisBagasi.getSelectedItem();
        String infoTambahan = txtInfoTambahan.getText().trim();

        if (idTag.isEmpty() || nama.isEmpty() || flight.isEmpty() || asal.isEmpty() || tujuan.isEmpty() || beratStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double berat;
        try {
            berat = Double.parseDouble(beratStr);
            if (berat <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Berat harus berupa angka positif (contoh: 15.5)!", "Validasi Berat", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Instansiasi objek berdasarkan jenis bagasi (Inheritance & Polymorphism)
        try {
            Bagasi bagasiBaru;
            if ("Fragile".equals(jenis)) {
                bagasiBaru = new BagasiFragile(idTag, nama, flight, asal, tujuan, berat, infoTambahan);
            } else if ("Oversize".equals(jenis)) {
                bagasiBaru = new BagasiOversize(idTag, nama, flight, asal, tujuan, berat, infoTambahan);
            } else {
                bagasiBaru = new BagasiReguler(idTag, nama, flight, asal, tujuan, berat);
            }

            if (manajemenBagasi.tambahBagasi(bagasiBaru)) {
                muatDataKeTabel(manajemenBagasi.getSemuaBagasi());
                JOptionPane.showMessageDialog(this,
                        "Bagasi " + bagasiBaru.getIdTag() + " berhasil didaftarkan!\n" +
                        "Biaya Penanganan: Rp " + String.format("%,.0f", bagasiBaru.hitungBiayaPenanganan()),
                        "Check-In Berhasil", JOptionPane.INFORMATION_MESSAGE);
                txtPenumpang.setText("");
                txtBerat.setText("");
                txtInfoTambahan.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "ID Tag " + idTag + " sudah terdaftar di sistem!", "Duplikasi Tag", JOptionPane.ERROR_MESSAGE);
            }
        } catch (BagasiException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Bagasi Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesPencarianBagasi() {
        if (cmbModeCari.getSelectedIndex() == 0) {
            // Memanggil overload 1: cariBagasi(String nomorTag)
            String tag = txtCariTag.getText().trim();
            if (tag.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Masukkan Nomor Tag yang ingin dicari.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Bagasi hasil = manajemenBagasi.cariBagasi(tag);
            if (hasil != null) {
                muatDataKeTabel(List.of(hasil));
            } else {
                muatDataKeTabel(List.of());
                JOptionPane.showMessageDialog(this, "Bagasi dengan tag '" + tag + "' tidak ditemukan.", "Hasil Pencarian", JOptionPane.WARNING_MESSAGE);
            }
        } else {
            // Memanggil overload 2: cariBagasi(String namaPenumpang, String nomorPenerbangan)
            String nama = txtCariNama.getText().trim();
            String flight = txtCariFlight.getText().trim();
            if (nama.isEmpty() || flight.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Masukkan Nama Penumpang dan Nomor Penerbangan.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            List<Bagasi> hasilList = manajemenBagasi.cariBagasi(nama, flight);
            muatDataKeTabel(hasilList);
            if (hasilList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ditemukan bagasi untuk penumpang '" + nama + "' pada penerbangan '" + flight + "'.", "Hasil Pencarian", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private Bagasi ambilBagasiTerpilih() {
        int row = tabelBagasi.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris bagasi pada tabel terlebih dahulu!", "Pilih Bagasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String idTag = (String) tableModel.getValueAt(row, 0);
        return manajemenBagasi.cariBagasi(idTag);
    }

    private void prosesUpdateLokasiManual() {
        Bagasi terpilih = ambilBagasiTerpilih();
        if (terpilih == null) return;

        String lokasiBaru = (String) cmbUpdateLokasi.getSelectedItem();
        terpilih.perbaruiLokasi(lokasiBaru); // Mengubah field private lokasiTerkini melalui metode terkontrol
        muatDataKeTabel(manajemenBagasi.getSemuaBagasi());
    }

    private void prosesLanjutTahap() {
        Bagasi terpilih = ambilBagasiTerpilih();
        if (terpilih == null) return;

        if (terpilih.lanjutTahapBerikutnya()) {
            muatDataKeTabel(manajemenBagasi.getSemuaBagasi());
        } else {
            JOptionPane.showMessageDialog(this, "Bagasi " + terpilih.getIdTag() + " sudah tiba di Conveyor Belt Bandara Tujuan!", "Status Akhir", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void tampilkanDetailBagasi() {
        Bagasi b = ambilBagasiTerpilih();
        if (b == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("ID Tag           : ").append(b.getIdTag()).append("\n");
        sb.append("Penumpang        : ").append(b.getNamaPenumpang()).append("\n");
        sb.append("Penerbangan      : ").append(b.getNomorPenerbangan())
          .append(" (").append(b.getBandaraAsal()).append(" -> ").append(b.getBandaraTujuan()).append(")\n");
        sb.append("Kategori & Berat : ").append(b.getJenisBagasi()).append(" (").append(b.getBerat()).append(" kg)\n");
        sb.append("Biaya Penanganan : Rp ").append(String.format("%,.0f", b.hitungBiayaPenanganan())).append("\n\n");
        sb.append("PROSEDUR PENANGANAN:\n").append(b.getInstruksiPenanganan()).append("\n\n");
        sb.append("RIWAYAT PELACAKAN (ENCAPSULATED LOG):\n");
        for (String log : b.getRiwayatPelacakan()) {
            sb.append("  • ").append(log).append("\n");
        }

        JTextArea textArea = new JTextArea(sb.toString(), 14, 48);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Detail & Log Pelacakan - " + b.getIdTag(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void muatDataKeTabel(List<Bagasi> data) {
        tableModel.setRowCount(0);
        for (Bagasi b : data) {
            tableModel.addRow(new Object[]{
                b.getIdTag(),
                b.getNamaPenumpang(),
                b.getNomorPenerbangan(),
                b.getBandaraAsal() + " -> " + b.getBandaraTujuan(),
                b.getJenisBagasi(),
                b.getBerat(),
                "Rp " + String.format("%,.0f", b.hitungBiayaPenanganan()),
                b.getLokasiTerkini()
            });
        }
    }
    private void prosesSimulasiOtomatis() {
        Bagasi terpilih = ambilBagasiTerpilih();
        if (terpilih == null) return;

        if (Bagasi.TAHAPAN_LOKASI[Bagasi.TAHAPAN_LOKASI.length - 1].equals(terpilih.getLokasiTerkini())) {
            JOptionPane.showMessageDialog(this, "Bagasi " + terpilih.getIdTag() + " sudah berada di tahap akhir.");
            return;
        }

        SimulasiTransitThread thread = new SimulasiTransitThread(
            terpilih,
            () -> muatDataKeTabel(manajemenBagasi.getSemuaBagasi()),
            () -> {
                muatDataKeTabel(manajemenBagasi.getSemuaBagasi());
                JOptionPane.showMessageDialog(this, "Simulasi selesai: Bagasi " + terpilih.getIdTag() + " telah tiba di Conveyor Belt tujuan!");
            }
        );
        thread.start();
    }

    private void prosesSimpanCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("data_bagasi_internasional.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                PenyimpananBagasi.simpanKeCSV(manajemenBagasi.getSemuaBagasi(), chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke berkas CSV.");
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan berkas: " + ex.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void prosesMuatCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                List<Bagasi> dataImpor = PenyimpananBagasi.muatDariCSV(chooser.getSelectedFile());
                int berhasil = 0;
                for (Bagasi b : dataImpor) {
                    if (manajemenBagasi.tambahBagasi(b)) berhasil++;
                }
                muatDataKeTabel(manajemenBagasi.getSemuaBagasi());
                JOptionPane.showMessageDialog(this, berhasil + " data bagasi baru berhasil dimuat dari CSV.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal memuat berkas: " + ex.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new SistemBagasiGUI().setVisible(true);
        });
    }
}