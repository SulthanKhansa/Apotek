package apotek.role.admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.table.DefaultTableModel;
import apotek.obj.Koneksi;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

/**
 * Panel untuk Laporan Transaksi
 */
public class ManageLaporan extends javax.swing.JPanel {

    private int filterUserId = -1;

    public ManageLaporan() {
        initComponents();
        RefreshData();
        setupTable();
    }
    
    public ManageLaporan(int userId) {
        this.filterUserId = userId;
        initComponents();
        RefreshData();
        setupTable();
    }

    private void setupTable() {
        jTable1.setSelectionBackground(new Color(135, 206, 250)); // Light Sky Blue
        jTable1.setSelectionForeground(Color.BLACK);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        if (filterUserId != -1) {
            btnSummary.setText("SUMMARY HARI INI");
        }
    }

    public void RefreshData() {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("No Faktur");
        model.addColumn("Tanggal");
        model.addColumn("Total");
        model.addColumn("Bayar");
        model.addColumn("Kembali");
        model.addColumn("Kasir");

        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT t.*, u.username FROM transaksi t " +
                         "LEFT JOIN user u ON t.user_id = u.id ";
            
            if (filterUserId != -1) {
                sql += "WHERE t.user_id = " + filterUserId + " ";
            }
            
            sql += "ORDER BY t.tgl_transaksi DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getString("tgl_transaksi"),
                    rs.getDouble("total_harga"),
                    rs.getDouble("bayar"),
                    rs.getDouble("kembali"),
                    rs.getString("username")
                });
            }
            jTable1.setModel(model);
        } catch (Exception e) {
            System.err.println("Error RefreshData: " + e.getMessage());
        }
    }

    private void showDetail() {
        int row = jTable1.getSelectedRow();
        if (row == -1) return;

        String noFaktur = jTable1.getValueAt(row, 0).toString();
        
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT d.*, o.nama FROM transaksi_detail d " +
                         "JOIN obat o ON d.obat_id = o.id " +
                         "JOIN transaksi t ON d.transaksi_id = t.id " +
                         "WHERE t.no_faktur = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, noFaktur);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            sb.append("Detail Transaksi: ").append(noFaktur).append("\n");
            sb.append("--------------------------------------------------\n");
            sb.append(String.format("%-20s %-10s %-10s %-10s\n", "Obat", "Harga", "Qty", "Subtotal"));
            sb.append("--------------------------------------------------\n");

            while (rs.next()) {
                sb.append(String.format("%-20s %-10.2f %-10d %-10.2f\n",
                    rs.getString("nama"),
                    rs.getDouble("harga_satuan"),
                    rs.getInt("jumlah"),
                    rs.getDouble("subtotal")
                ));
            }
            
            JOptionPane.showMessageDialog(this, new JTextArea(sb.toString()), "Detail Transaksi", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showRingkasanKasir() {
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql;
            String judul;
            
            if (filterUserId != -1) {
                // Today's summary for specific user (Daily Report for Cashier)
                sql = "SELECT u.username, COUNT(t.id) as total_trx, SUM(t.total_harga) as total_omset " +
                      "FROM user u JOIN transaksi t ON u.id = t.user_id " +
                      "WHERE t.user_id = " + filterUserId + " AND t.tgl_transaksi >= CURDATE() " +
                      "GROUP BY u.username";
                judul = "LAPORAN KEUANGAN HARIAN";
            } else {
                // All time summary for all users (Admin/Owner)
                sql = "SELECT u.username, COUNT(t.id) as total_trx, SUM(t.total_harga) as total_omset " +
                      "FROM user u JOIN transaksi t ON u.id = t.user_id " +
                      "GROUP BY u.username";
                judul = "RINGKASAN PENJUALAN PER KASIR";
            }
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            StringBuilder sb = new StringBuilder();
            sb.append(judul).append("\n");
            sb.append("--------------------------------------------------\n");
            sb.append(String.format("%-15s %-15s %-15s\n", "Nama Kasir", "Jml Transaksi", "Total Omset"));
            sb.append("--------------------------------------------------\n");

            boolean adaData = false;
            while (rs.next()) {
                adaData = true;
                sb.append(String.format("%-15s %-15d %-15.2f\n",
                    rs.getString("username"),
                    rs.getInt("total_trx"),
                    rs.getDouble("total_omset")
                ));
            }
            
            if (!adaData) {
                sb.append("Belum ada transaksi hari ini.\n");
            }
            
            JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 40)), "Ringkasan", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cariLaporan(String keyword) {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("No Faktur");
        model.addColumn("Tanggal");
        model.addColumn("Total");
        model.addColumn("Bayar");
        model.addColumn("Kembali");
        model.addColumn("Kasir");

        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT t.*, u.username FROM transaksi t " +
                         "LEFT JOIN user u ON t.user_id = u.id " +
                         "WHERE (t.no_faktur LIKE ? " +
                         "OR u.username LIKE ? " +
                         "OR t.tgl_transaksi LIKE ?) ";
            
            if (filterUserId != -1) {
                sql += "AND t.user_id = ? ";
            }
            
            sql += "ORDER BY t.tgl_transaksi DESC";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            
            if (filterUserId != -1) {
                ps.setInt(4, filterUserId);
            }
            
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getString("tgl_transaksi"),
                    rs.getDouble("total_harga"),
                    rs.getDouble("bayar"),
                    rs.getDouble("kembali"),
                    rs.getString("username")
                });
            }
            jTable1.setModel(model);
        } catch (Exception e) {
            System.err.println("Error cariLaporan: " + e.getMessage());
        }
    }

    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setPreferredSize(new java.awt.Dimension(100, 80));

        jButton1.setBackground(new java.awt.Color(30, 144, 255));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Refresh");
        jButton1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RefreshData();
            }
        });

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Cari :");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 10, -1, 30));

        jTextField1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTextField1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                cariLaporan(jTextField1.getText());
            }
        });
        jPanel2.add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 10, 145, 30));

        btnSummary = new javax.swing.JButton();
        btnSummary.setBackground(new java.awt.Color(70, 130, 180));
        btnSummary.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSummary.setForeground(new java.awt.Color(255, 255, 255));
        btnSummary.setText("RINGKASAN KASIR");
        btnSummary.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showRingkasanKasir();
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 40, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No Faktur", "Tanggal", "Total", "Bayar", "Kembali", "Kasir"
            }
        ));
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if(evt.getClickCount() == 2){
                    showDetail();
                }
            }
        });
        jScrollPane1.setViewportView(jTable1);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);
    }

    private javax.swing.JButton jButton1;
    private javax.swing.JButton btnSummary;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
}
