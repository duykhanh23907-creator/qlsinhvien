import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginForm extends JFrame {
    JTextField txtUser = new JTextField(15);
    JPasswordField txtPass = new JPasswordField(15);

    public LoginForm() {
        setTitle("Đăng nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.add(new JLabel("Tên đăng nhập:")); p.add(txtUser);
        p.add(new JLabel("Mật khẩu:")); p.add(txtPass);
        JButton btn = new JButton("Đăng nhập");
        JButton btnThoat = new JButton("Thoát");
        p.add(btn); p.add(btnThoat);
        add(p);
        btn.addActionListener(e -> dangNhap());
        btnThoat.addActionListener(e -> System.exit(0));
        pack(); setLocationRelativeTo(null);
    }

    void dangNhap() {
        String sql = "SELECT 1 FROM TaiKhoan WHERE TenDN=? AND MatKhau=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtUser.getText().trim());
            ps.setString(2, new String(txtPass.getPassword()));
            if (ps.executeQuery().next()) {
                new SinhVienForm().setVisible(true);
                dispose();
            } else JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
