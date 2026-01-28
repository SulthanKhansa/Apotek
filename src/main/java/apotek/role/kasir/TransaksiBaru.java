package apotek.role.kasir;

import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import apotek.obj.Koneksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TransaksiBaru extends javax.swing.JPanel {

    private DefaultTableModel model;
    private DefaultTableModel modelDaftar;
    private double totalHarga = 0;

    public TransaksiBaru() {
        initComponents();
        setupTable();
        loadDaftarObat();
        generateFaktur();
    }

    private void setupTable() {
        model = new DefaultTableModel();
        model.addColumn("ID Obat");
        model.addColumn("Nama Obat");
        model.addColumn("Harga");
        model.addColumn("Jumlah");
        model.addColumn("Subtotal");
        jTable1.setModel(model);
        
        jTable1.setSelectionBackground(new Color(135, 206, 250));
        jTable1.setSelectionForeground(Color.BLACK);

        modelDaftar = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelDaftar.addColumn("Nama");
        modelDaftar.addColumn("Stok");
        tblDaftarObat.setModel(modelDaftar);
    }

    private void loadDaftarObat() {
        modelDaftar.setRowCount(0);
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT nama, stok FROM obat ORDER BY nama ASC";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                modelDaftar.addRow(new Object[]{
                    rs.getString("nama"),
                    rs.getInt("stok")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pilihObatMulai() {
        int row = tblDaftarObat.getSelectedRow();
        if (row != -1) {
            String nama = tblDaftarObat.getValueAt(row, 0).toString();
            txtCariObat.setText(nama);
            cariObat();
        }
    }

    private void generateFaktur() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmss");
        String faktur = "FAK" + sdf.format(new Date());
        txtNoFaktur.setText(faktur);
    }

    private void hitungTotal() {
        totalHarga = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            totalHarga += (double) model.getValueAt(i, 4);
        }
        txtTotal.setText(String.valueOf(totalHarga));
        hitungKembali();
    }

    private void hitungKembali() {
        try {
            if (txtBayar.getText().isEmpty()) {
                txtKembali.setText("0");
                return;
            }
            double bayar = Double.parseDouble(txtBayar.getText());
            double kembali = bayar - totalHarga;
            txtKembali.setText(String.valueOf(kembali));
        } catch (Exception e) {
            txtKembali.setText("0");
        }
    }

    private void tambahKeKeranjang() {
        if (txtIdObat.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih obat terlebih dahulu!");
            return;
        }
        
        String idObat = txtIdObat.getText();
        String nama = txtNamaObat.getText();
        double harga = Double.parseDouble(txtHarga.getText());
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText());
            if (jumlah <= 0) throw new Exception();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus angka positif!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int stok = Integer.parseInt(txtStok.getText());
        if (jumlah > stok) {
            JOptionPane.showMessageDialog(this, "Stok tidak mencukupi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double subtotal = harga * jumlah;
        model.addRow(new Object[]{idObat, nama, harga, jumlah, subtotal});
        hitungTotal();
        
        txtIdObat.setText("");
        txtNamaObat.setText("");
        txtHarga.setText("");
        txtJumlah.setText("");
        txtStok.setText("");
    }

    private void hapusDariKeranjang() {
        int row = jTable1.getSelectedRow();
        if (row != -1) {
            model.removeRow(row);
            hitungTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpanTransaksi() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (txtBayar.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal pembayaran!");
            return;
        }

        try {
            Connection conn = Koneksi.getKoneksi();
            conn.setAutoCommit(false);

            String sqlT = "INSERT INTO transaksi (no_faktur, total_harga, bayar, kembali, user_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psT = conn.prepareStatement(sqlT, Statement.RETURN_GENERATED_KEYS);
            psT.setString(1, txtNoFaktur.getText());
            psT.setDouble(2, totalHarga);
            psT.setDouble(3, Double.parseDouble(txtBayar.getText()));
            psT.setDouble(4, Double.parseDouble(txtKembali.getText()));
            psT.setInt(5, KasirPage.U.getId());
            psT.executeUpdate();

            ResultSet rs = psT.getGeneratedKeys();
            int transaksiId = 0;
            if (rs.next()) {
                transaksiId = rs.getInt(1);
            }

            String sqlD = "INSERT INTO transaksi_detail (transaksi_id, obat_id, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psD = conn.prepareStatement(sqlD);

            String sqlU = "UPDATE obat SET stok = stok - ? WHERE id = ?";
            PreparedStatement psU = conn.prepareStatement(sqlU);

            for (int i = 0; i < model.getRowCount(); i++) {
                int idObat = Integer.parseInt(model.getValueAt(i, 0).toString());
                int qty = Integer.parseInt(model.getValueAt(i, 3).toString());
                double harga = Double.parseDouble(model.getValueAt(i, 2).toString());
                double sub = Double.parseDouble(model.getValueAt(i, 4).toString());

                psD.setInt(1, transaksiId);
                psD.setInt(2, idObat);
                psD.setInt(3, qty);
                psD.setDouble(4, harga);
                psD.setDouble(5, sub);
                psD.addBatch();

                psU.setInt(1, qty);
                psU.setInt(2, idObat);
                psU.addBatch();
            }

            psD.executeBatch();
            psU.executeBatch();

            conn.commit();
            cetakNota();
            
            model.setRowCount(0);
            generateFaktur();
            txtTotal.setText("0");
            txtBayar.setText("");
            txtKembali.setText("0");
            loadDaftarObat();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void cetakNota() {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================\n");
        sb.append("           SISTEM APOTEK            \n");
        sb.append("====================================\n");
        sb.append("No Faktur : ").append(txtNoFaktur.getText()).append("\n");
        sb.append("Kasir     : ").append(KasirPage.U.getUsername()).append("\n");
        sb.append("Tanggal   : ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())).append("\n");
        sb.append("------------------------------------\n");
        sb.append(String.format("%-15s %-4s %-10s\n", "Item", "Qty", "Subtotal"));
        sb.append("------------------------------------\n");

        for (int i = 0; i < model.getRowCount(); i++) {
            String nama = model.getValueAt(i, 1).toString();
            if (nama.length() > 15) nama = nama.substring(0, 12) + "...";
            sb.append(String.format("%-15s %-4s %-10.2f\n",
                    nama,
                    model.getValueAt(i, 3).toString(),
                    (Double) model.getValueAt(i, 4)));
        }

        sb.append("====================================\n");
        sb.append("     Terima Kasih Atas Kunjungan Anda   \n");
        sb.append("====================================\n");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Nota Penjualan", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cariObat() {
        String keyword = txtCariObat.getText();
        if (keyword.isEmpty()) return;

        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT * FROM obat WHERE id = ? OR nama LIKE ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                txtIdObat.setText(rs.getString("id"));
                txtNamaObat.setText(rs.getString("nama"));
                txtHarga.setText(rs.getString("harga"));
                txtStok.setText(rs.getString("stok"));
                txt_target_requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Obat tidak ditemukan!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void txt_target_requestFocus() {
        txtJumlah.requestFocus();
    }

    private void initComponents() {
        jPanel1 = new JPanel();
        jLabel1 = new JLabel("No Faktur:");
        txtNoFaktur = new JTextField();
        jLabel2 = new JLabel("Cari:");
        txtCariObat = new JTextField();
        btnCari = new JButton("Cari");

        jPanel2 = new JPanel();
        txtIdObat = new JTextField();
        txtNamaObat = new JTextField();
        txtHarga = new JTextField();
        txtStok = new JTextField();
        txtJumlah = new JTextField();
        btnTambah = new JButton("TAMBAH");
        btnHapus = new JButton("HAPUS");

        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        
        tblDaftarObat = new JTable();
        jScrollPaneDaftar = new JScrollPane();

        jPanel3 = new JPanel();
        txtTotal = new JTextField("0");
        txtBayar = new JTextField();
        txtKembali = new JTextField();
        btnSimpan = new JButton("CHECKOUT / SELESAI");

        setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        JPanel northMain = new JPanel(new BorderLayout());
        jPanel1.setBackground(new Color(230, 240, 250));
        jPanel1.setPreferredSize(new Dimension(800, 50));
        jPanel1.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 12));
        txtNoFaktur.setEditable(false); txtNoFaktur.setPreferredSize(new Dimension(130, 25));
        txtCariObat.setPreferredSize(new Dimension(180, 25));
        btnCari.addActionListener(e -> cariObat());
        jPanel1.add(jLabel1); jPanel1.add(txtNoFaktur);
        jPanel1.add(new JSeparator(JSeparator.VERTICAL));
        jPanel1.add(jLabel2); jPanel1.add(txtCariObat); jPanel1.add(btnCari);
        
        JPanel pnlStok = new JPanel(new BorderLayout());
        JLabel lblStok = new JLabel("  DAFTAR OBAT TERSEDIA");
        lblStok.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStok.setPreferredSize(new Dimension(800, 25));
        jScrollPaneDaftar.setViewportView(tblDaftarObat);
        jScrollPaneDaftar.setPreferredSize(new Dimension(800, 150));
        tblDaftarObat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) { pilihObatMulai(); }
        });
        pnlStok.add(lblStok, BorderLayout.NORTH);
        pnlStok.add(jScrollPaneDaftar, BorderLayout.CENTER);
        
        northMain.add(jPanel1, BorderLayout.NORTH);
        northMain.add(pnlStok, BorderLayout.CENTER);
        add(northMain, BorderLayout.NORTH);

        JPanel centerMain = new JPanel(new BorderLayout());
        jPanel2.setBackground(Color.WHITE);
        jPanel2.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        jPanel2.setBorder(BorderFactory.createTitledBorder("Input Item Belanja"));
        txtIdObat.setEditable(false); txtIdObat.setPreferredSize(new Dimension(40, 25));
        txtNamaObat.setEditable(false); txtNamaObat.setPreferredSize(new Dimension(150, 25));
        txtHarga.setEditable(false); txtHarga.setPreferredSize(new Dimension(100, 25));
        txtStok.setEditable(false); txtStok.setPreferredSize(new Dimension(50, 25));
        txtJumlah.setPreferredSize(new Dimension(50, 25));
        btnTambah.setBackground(new Color(30, 144, 255)); btnTambah.setForeground(Color.WHITE);
        btnTambah.addActionListener(e -> tambahKeKeranjang());
        btnHapus.setBackground(new Color(205, 92, 92)); btnHapus.setForeground(Color.WHITE);
        btnHapus.addActionListener(e -> hapusDariKeranjang());
        jPanel2.add(new JLabel("ID:")); jPanel2.add(txtIdObat);
        jPanel2.add(new JLabel("Nama:")); jPanel2.add(txtNamaObat);
        jPanel2.add(new JLabel("Harga:")); jPanel2.add(txtHarga);
        jPanel2.add(new JLabel("Stok:")); jPanel2.add(txtStok);
        jPanel2.add(new JLabel("Jumlah:")); jPanel2.add(txtJumlah);
        jPanel2.add(btnTambah); jPanel2.add(btnHapus);
        
        JPanel pnlCart = new JPanel(new BorderLayout());
        JLabel lblCart = new JLabel("  KERANJANG BELANJA");
        lblCart.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCart.setPreferredSize(new Dimension(800, 30));
        jScrollPane1.setViewportView(jTable1);
        pnlCart.add(lblCart, BorderLayout.NORTH);
        pnlCart.add(jScrollPane1, BorderLayout.CENTER);
        centerMain.add(jPanel2, BorderLayout.NORTH);
        centerMain.add(pnlCart, BorderLayout.CENTER);
        add(centerMain, BorderLayout.CENTER);

        jPanel3.setBackground(new Color(245, 245, 245));
        jPanel3.setPreferredSize(new Dimension(800, 120));
        jPanel3.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        jPanel3.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel lblT = new JLabel("TOTAL: "); lblT.setFont(new Font("Segoe UI", Font.BOLD, 22));
        txtTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        txtTotal.setForeground(Color.RED); txtTotal.setEditable(false); 
        txtTotal.setPreferredSize(new Dimension(180, 40));
        txtTotal.setHorizontalAlignment(JTextField.RIGHT);
        JLabel lblB = new JLabel("BAYAR: ");
        txtBayar.setPreferredSize(new Dimension(130, 30));
        txtBayar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) { hitungKembali(); }
        });
        JLabel lblK = new JLabel("KEMBALI: ");
        txtKembali.setEditable(false); txtKembali.setPreferredSize(new Dimension(130, 30));
        btnSimpan.setBackground(new Color(46, 139, 87)); btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSimpan.setPreferredSize(new Dimension(200, 50));
        btnSimpan.addActionListener(e -> simpanTransaksi());
        jPanel3.add(lblT); jPanel3.add(txtTotal);
        jPanel3.add(lblB); jPanel3.add(txtBayar);
        jPanel3.add(lblK); jPanel3.add(txtKembali);
        jPanel3.add(btnSimpan);
        add(jPanel3, BorderLayout.SOUTH);
    }

    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPaneDaftar;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable tblDaftarObat;
    private javax.swing.JTextField txtBayar;
    private javax.swing.JTextField txtCariObat;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtIdObat;
    private javax.swing.JTextField txtJumlah;
    private javax.swing.JTextField txtKembali;
    private javax.swing.JTextField txtNamaObat;
    private javax.swing.JTextField txtNoFaktur;
    private javax.swing.JTextField txtStok;
    private javax.swing.JTextField txtTotal;
}
