import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SinhVienForm extends JFrame {
    JTextField txtMa = new JTextField(), txtTen = new JTextField(), txtNgaySinh = new JTextField(),
            txtDiaChi = new JTextField(), txtTim = new JTextField(15);
    JComboBox<String> cboGT = new JComboBox<>(new String[]{"Nam", "Nữ"});
    JComboBox<String> cboKhoa = new JComboBox<>();
    DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Địa chỉ", "Khoa"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable table = new JTable(model);

    public SinhVienForm() {
        setTitle("Quản lý sinh viên");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 520); setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));
        form.add(new JLabel("Mã SV:")); form.add(txtMa);
        form.add(new JLabel("Họ tên:")); form.add(txtTen);
        form.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); form.add(txtNgaySinh);
        form.add(new JLabel("Giới tính:")); form.add(cboGT);
        form.add(new JLabel("Địa chỉ:")); form.add(txtDiaChi);
        form.add(new JLabel("Khoa:")); form.add(cboKhoa);

        JButton btnThem = new JButton("Thêm"), btnSua = new JButton("Sửa"), btnXoa = new JButton("Xóa"),
                btnMoi = new JButton("Làm mới"), btnTim = new JButton("Tìm"), btnDiem = new JButton("Quản lý điểm"),
                btnMon = new JButton("Quản lý môn học"), btnOut = new JButton("Đăng xuất");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);
        btns.add(new JLabel("   Tìm (mã/tên):")); btns.add(txtTim); btns.add(btnTim); btns.add(btnDiem); btns.add(btnMon); btns.add(btnOut);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER); north.add(btns, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> { lamMoi(); load(""); });
        btnTim.addActionListener(e -> load(txtTim.getText().trim()));
        btnDiem.addActionListener(e -> new DiemForm().setVisible(true));
        btnMon.addActionListener(e -> new MonHocForm().setVisible(true));
        btnOut.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Bạn muốn đăng xuất?", "Đăng xuất",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                dispose();
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) chonDong(); });

        loadKhoa(); load("");
    }

    void loadKhoa() {
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT MaKhoa, TenKhoa FROM Khoa")) {
            while (rs.next()) cboKhoa.addItem(rs.getString(1) + " - " + rs.getString(2));
        } catch (SQLException ex) { loi(ex); }
    }

    String maKhoa() {
        String s = (String) cboKhoa.getSelectedItem();
        return s == null ? null : s.split(" - ")[0];
    }

    void load(String kw) {
        model.setRowCount(0);
        String sql = "SELECT * FROM SinhVien WHERE MaSV LIKE ? OR HoTen LIKE ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kw + "%"); ps.setString(2, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                model.addRow(new Object[]{rs.getString("MaSV"), rs.getString("HoTen"), rs.getDate("NgaySinh"),
                        rs.getString("GioiTinh"), rs.getString("DiaChi"), rs.getString("MaKhoa")});
        } catch (SQLException ex) { loi(ex); }
    }

    void chonDong() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtTen.setText(model.getValueAt(r, 1).toString());
        txtNgaySinh.setText(String.valueOf(model.getValueAt(r, 2)));
        cboGT.setSelectedItem(model.getValueAt(r, 3));
        Object dc = model.getValueAt(r, 4);
        txtDiaChi.setText(dc == null ? "" : dc.toString());
        String mk = String.valueOf(model.getValueAt(r, 5));
        for (int i = 0; i < cboKhoa.getItemCount(); i++)
            if (cboKhoa.getItemAt(i).startsWith(mk + " - ")) cboKhoa.setSelectedIndex(i);
        txtMa.setEditable(false);
    }

    void lamMoi() {
        txtMa.setText(""); txtTen.setText(""); txtNgaySinh.setText(""); txtDiaChi.setText("");
        txtTim.setText(""); txtMa.setEditable(true); table.clearSelection();
    }

    boolean hopLe() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã SV và Họ tên không được để trống!"); return false;
        }
        try { Date.valueOf(txtNgaySinh.getText().trim()); }
        catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Ngày sinh phải đúng dạng yyyy-MM-dd (vd 2005-03-12)"); return false;
        }
        return true;
    }

    void them() {
        if (!hopLe()) return;
        String sql = "INSERT INTO SinhVien(MaSV,HoTen,NgaySinh,GioiTinh,DiaChi,MaKhoa) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim()); ps.setString(2, txtTen.getText().trim());
            ps.setDate(3, Date.valueOf(txtNgaySinh.getText().trim()));
            ps.setString(4, (String) cboGT.getSelectedItem()); ps.setString(5, txtDiaChi.getText().trim());
            ps.setString(6, maKhoa());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) { loi(ex); }
    }

    void sua() {
        if (table.getSelectedRow() < 0) { JOptionPane.showMessageDialog(this, "Hãy chọn sinh viên cần sửa!"); return; }
        if (!hopLe()) return;
        String sql = "UPDATE SinhVien SET HoTen=?,NgaySinh=?,GioiTinh=?,DiaChi=?,MaKhoa=? WHERE MaSV=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim()); ps.setDate(2, Date.valueOf(txtNgaySinh.getText().trim()));
            ps.setString(3, (String) cboGT.getSelectedItem()); ps.setString(4, txtDiaChi.getText().trim());
            ps.setString(5, maKhoa()); ps.setString(6, txtMa.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            lamMoi(); load("");
        } catch (SQLException ex) { loi(ex); }
    }

    void xoa() {
        if (table.getSelectedRow() < 0) { JOptionPane.showMessageDialog(this, "Hãy chọn sinh viên cần xóa!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa sinh viên này (kèm điểm)?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM SinhVien WHERE MaSV=?")) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            lamMoi(); load("");
        } catch (SQLException ex) { loi(ex); }
    }

    void loi(SQLException ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
}