import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DiemForm extends JFrame {
    JComboBox<String> cboSV = new JComboBox<>(), cboMH = new JComboBox<>();
    JTextField txtDiem = new JTextField(6);
    DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Mã MH", "Tên môn", "Điểm"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable table = new JTable(model);

    public DiemForm() {
        setTitle("Quản lý điểm");
        setSize(700, 420); setLocationRelativeTo(null);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnThem = new JButton("Thêm"), btnSua = new JButton("Sửa"), btnXoa = new JButton("Xóa");
        top.add(new JLabel("Sinh viên:")); top.add(cboSV);
        top.add(new JLabel("Môn:")); top.add(cboMH);
        top.add(new JLabel("Điểm:")); top.add(txtDiem);
        top.add(btnThem); top.add(btnSua); top.add(btnXoa);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnThem.addActionListener(e -> ghi(true));
        btnSua.addActionListener(e -> ghi(false));
        btnXoa.addActionListener(e -> xoa());
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) return;
            chon(cboSV, model.getValueAt(r, 0).toString());
            chon(cboMH, model.getValueAt(r, 2).toString());
            txtDiem.setText(model.getValueAt(r, 4).toString());
        });
        loadCombo(cboSV, "SELECT MaSV, HoTen FROM SinhVien");
        loadCombo(cboMH, "SELECT MaMH, TenMH FROM MonHoc");
        load();
    }

    void chon(JComboBox<String> cb, String ma) {
        for (int i = 0; i < cb.getItemCount(); i++) if (cb.getItemAt(i).startsWith(ma + " - ")) cb.setSelectedIndex(i);
    }

    void loadCombo(JComboBox<String> cb, String sql) {
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) cb.addItem(rs.getString(1) + " - " + rs.getString(2));
        } catch (SQLException ex) { loi(ex); }
    }

    void load() {
        model.setRowCount(0);
        String sql = "SELECT d.MaSV, s.HoTen, d.MaMH, m.TenMH, d.Diem FROM Diem d "
                + "JOIN SinhVien s ON d.MaSV=s.MaSV JOIN MonHoc m ON d.MaMH=m.MaMH";
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getDouble(5)});
        } catch (SQLException ex) { loi(ex); }
    }

    String ma(JComboBox<String> cb) { return ((String) cb.getSelectedItem()).split(" - ")[0]; }

    void ghi(boolean them) {
        double d;
        try { d = Double.parseDouble(txtDiem.getText().trim()); if (d < 0 || d > 10) throw new NumberFormatException(); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Điểm phải là số từ 0 đến 10!"); return; }
        String sql = them ? "INSERT INTO Diem(Diem,MaSV,MaMH) VALUES(?,?,?)" : "UPDATE Diem SET Diem=? WHERE MaSV=? AND MaMH=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, d); ps.setString(2, ma(cboSV)); ps.setString(3, ma(cboMH));
            ps.executeUpdate(); load();
        } catch (SQLException ex) { loi(ex); }
    }

    void xoa() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Diem WHERE MaSV=? AND MaMH=?")) {
            ps.setString(1, ma(cboSV)); ps.setString(2, ma(cboMH));
            ps.executeUpdate(); load();
        } catch (SQLException ex) { loi(ex); }
    }

    void loi(SQLException ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
}
