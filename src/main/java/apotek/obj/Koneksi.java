package apotek.obj;

import com.mysql.cj.jdbc.MysqlDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class Koneksi {
    
    public static Connection Go(){
        return getKoneksi();
    }

    public static Connection getKoneksi(){
        try {
            MysqlDataSource M = new MysqlDataSource();
            M.setServerName("localhost"); 
            M.setDatabaseName("apotek_kasir");
            M.setUser("root"); 
            M.setPassword(""); 
            M.setPort(3306); 
            M.setServerTimezone("Asia/Jakarta");
            Connection C = M.getConnection();
            return C;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error Koneksi: " + e.getMessage());
        }
        return null;        
    }
}
