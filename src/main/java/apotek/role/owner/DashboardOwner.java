package apotek.role.owner;

import java.sql.*;
import javax.swing.*;
import java.awt.*;
import apotek.obj.Koneksi;

/**
 * Panel Dashboard untuk Owner
 */
public class DashboardOwner extends javax.swing.JPanel {

    public DashboardOwner() {
        initComponents();
        loadStats();
    }

    private void loadStats() {
        String start = txtStart.getText();
        String end = txtEnd.getText();
        String whereClause = "";
        
        if (!start.isEmpty() && !end.isEmpty()) {
            whereClause = " WHERE tgl_transaksi BETWEEN '" + start + " 00:00:00' AND '" + end + " 23:59:59'";
        }

        try {
            Connection conn = Koneksi.getKoneksi();
            Statement stmt = conn.createStatement();
            
            // 1. Total Pendapatan
            ResultSet rs1 = stmt.executeQuery("SELECT SUM(total_harga) FROM transaksi" + whereClause);
            if (rs1.next()) {
                lblIncome.setText("Rp. " + String.format("%,.0f", rs1.getDouble(1)));
            } else {
                lblIncome.setText("Rp. 0");
            }

            // 2. Produk Terlaris
            String sqlTop = "SELECT o.nama, SUM(d.jumlah) as total_qty " +
                "FROM transaksi_detail d JOIN obat o ON d.obat_id = o.id " +
                "JOIN transaksi t ON d.transaksi_id = t.id " +
                (whereClause.isEmpty() ? "" : whereClause) + 
                " GROUP BY o.id ORDER BY total_qty DESC LIMIT 1";
            ResultSet rs2 = stmt.executeQuery(sqlTop);
            if (rs2.next()) {
                lblTopProduct.setText(rs2.getString("nama") + " (" + rs2.getInt("total_qty") + ")");
            } else {
                lblTopProduct.setText("-");
            }

            // 3. Total Transaksi
            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM transaksi" + whereClause);
            if (rs3.next()) {
                lblTotalTrx.setText(String.valueOf(rs3.getInt(1)));
            } else {
                lblTotalTrx.setText("0");
            }
            
            loadChart();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showTopProducts() {
        // ... existing code ...
    }

    class ChartPanel extends JPanel {
        private java.util.List<String> labels = new java.util.ArrayList<>();
        private java.util.List<Integer> values = new java.util.ArrayList<>();

        public void setData(java.util.List<String> labels, java.util.List<Integer> values) {
            this.labels = labels;
            this.values = values;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (values.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 30;
            int barHeight = (height - (2 * padding)) / Math.max(1, values.size());
            int maxVal = values.stream().mapToInt(v -> v).max().orElse(1);

            for (int i = 0; i < values.size(); i++) {
                int barWidth = (int) ((double) values.get(i) / maxVal * (width - 150));
                g2.setColor(new Color(100, 149, 237));
                g2.fillRect(100, padding + (i * barHeight), barWidth, barHeight - 5);
                
                g2.setColor(Color.BLACK);
                g2.drawString(labels.get(i), 10, padding + (i * barHeight) + (barHeight / 2));
                g2.drawString(String.valueOf(values.get(i)), 105 + barWidth, padding + (i * barHeight) + (barHeight / 2));
            }
        }
    }

    private void loadChart() {
        String start = txtStart.getText();
        String end = txtEnd.getText();
        String whereClause = "";
        if (!start.isEmpty() && !end.isEmpty()) {
            whereClause = " WHERE t.tgl_transaksi BETWEEN '" + start + " 00:00:00' AND '" + end + " 23:59:59'";
        }

        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT o.nama, SUM(d.jumlah) as total " +
                         "FROM transaksi_detail d JOIN obat o ON d.obat_id = o.id " +
                         "JOIN transaksi t ON d.transaksi_id = t.id " +
                         whereClause +
                         " GROUP BY o.id ORDER BY total DESC LIMIT 5";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<Integer> values = new java.util.ArrayList<>();
            while (rs.next()) {
                labels.add(rs.getString("nama"));
                values.add(rs.getInt("total"));
            }
            chartPanel.setData(labels, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblIncome = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblTopProduct = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lblTotalTrx = new javax.swing.JLabel();
        btnDetail = new javax.swing.JButton();
        
        jPanelFilter = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        txtStart = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtEnd = new javax.swing.JTextField();
        btnFilter = new javax.swing.JButton();
        
        chartPanel = new ChartPanel();
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("Top 5 Penjualan Produk"));

        setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); 
        jLabel1.setText("Owner Dashboard Summary");

        jPanelFilter.setBackground(new java.awt.Color(245, 245, 245));
        jPanelFilter.setBorder(BorderFactory.createTitledBorder("Filter Periode (yyyy-mm-dd)"));
        
        jLabel7.setText("Mulai:");
        txtStart.setText(new java.text.SimpleDateFormat("yyyy-MM-01").format(new java.util.Date()));
        
        jLabel8.setText("Selesai:");
        txtEnd.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        
        btnFilter.setText("Filter Data");
        btnFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                loadStats();
            }
        });

        javax.swing.GroupLayout jPanelFilterLayout = new javax.swing.GroupLayout(jPanelFilter);
        jPanelFilter.setLayout(jPanelFilterLayout);
        jPanelFilterLayout.setHorizontalGroup(
            jPanelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelFilterLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtStart, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(btnFilter)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        jPanelFilterLayout.setVerticalGroup(
            jPanelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelFilterLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtStart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(txtEnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFilter))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(135, 206, 250));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("TOTAL PENDAPATAN"));
        jLabel2.setText("Status Keuangan");
        lblIncome.setFont(new java.awt.Font("Segoe UI", 1, 18)); 
        lblIncome.setText("Rp 0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(lblIncome))
                .addContainerGap(120, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblIncome)
                .addContainerGap(40, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(135, 206, 250));
        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("PRODUK TERLARIS"));
        jLabel4.setText("Item Favorit");
        lblTopProduct.setFont(new java.awt.Font("Segoe UI", 1, 14)); 
        lblTopProduct.setText("-");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(lblTopProduct))
                .addContainerGap(120, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTopProduct)
                .addContainerGap(40, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(135, 206, 250));
        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("TOTAL TRANSAKSI"));
        jLabel6.setText("Jumlah Trx");
        lblTotalTrx.setFont(new java.awt.Font("Segoe UI", 1, 18)); 
        lblTotalTrx.setText("0");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(lblTotalTrx))
                .addContainerGap(120, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotalTrx)
                .addContainerGap(40, Short.MAX_VALUE))
        );

        btnDetail.setBackground(new java.awt.Color(30, 144, 255));
        btnDetail.setFont(new java.awt.Font("Segoe UI", 1, 14)); 
        btnDetail.setForeground(Color.WHITE);
        btnDetail.setText("LIHAT DETAIL PRODUK TERLARIS");
        btnDetail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showTopProducts();
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanelFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(chartPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1)
                .addGap(20, 20, 20)
                .addComponent(jPanelFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addComponent(chartPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(btnDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
        );
    }

    private ChartPanel chartPanel;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnFilter;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanelFilter;
    private javax.swing.JLabel lblIncome;
    private javax.swing.JLabel lblTopProduct;
    private javax.swing.JLabel lblTotalTrx;
    private javax.swing.JTextField txtStart;
    private javax.swing.JTextField txtEnd;
}
