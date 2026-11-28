import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MonHocForm extends JFrame {
    JTextField txtMa = new JTextField(), txtTen = new JTextField(), txtTinChi = new JTextField();
    DefaultTableModel model = new DefaultTableModel(new String[]{"Mã môn", "Tên môn", "Số tín chỉ"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable table = new JTable(model);

    public MonHocForm() {
        setTitle("Quản lý môn học");
        setSize(650, 420); setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin môn học"));
        form.add(new JLabel("Mã môn:")); form.add(txtMa);
        form.add(new JLabel("Tên môn:")); form.add(txtTen);
        form.add(new JLabel("Số tín chỉ:")); form.add(txtTinChi);

        JButton btnThem = new JButton("Thêm"), btnSua = new JButton("Sửa"),
                btnXoa = new JButton("Xóa"), btnMoi = new JButton("Làm mới");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER); north.add(btns, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> lamMoi());
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (e.getValueIsAdjusting() || r < 0) return;
            txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
            txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
            Object tc = model.getValueAt(r, 2);
            txtTinChi.setText(tc == null ? "" : tc.toString());
            txtMa.setEditable(false);
        });
        load();
    }

    void load() {
        model.setRowCount(0);
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT MaMH, TenMH, SoTinChi FROM MonHoc")) {
            while (rs.next())
                model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getObject(3)});
        } catch (SQLException ex) { loi(ex); }
    }

    void lamMoi() {
        txtMa.setText(""); txtTen.setText(""); txtTinChi.setText("");
        txtMa.setEditable(true); table.clearSelection();
    }

    Integer tinChi() {
        String t = txtTinChi.getText().trim();
        if (t.isEmpty()) return null;
        try {
            int n = Integer.parseInt(t);
            if (n < 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tín chỉ phải là số nguyên không âm!");
            return -1;
        }
    }

    boolean hopLe() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã môn và Tên môn không được để trống!");
            return false;
        }
        Integer n = tinChi();
        return n == null || n >= 0;
    }

    void ghi(String sql, boolean them) {
        if (!hopLe()) return;
        Integer n = tinChi();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            if (n == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, n);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, them ? "Thêm thành công!" : "Cập nhật thành công!");
            lamMoi(); load();
        } catch (SQLException ex) { loi(ex); }
    }

    void them() {
        ghi("INSERT INTO MonHoc(MaMH,TenMH,SoTinChi) VALUES(?,?,?)", true);
    }

    void sua() {
        if (table.getSelectedRow() < 0) { JOptionPane.showMessageDialog(this, "Hãy chọn môn cần sửa!"); return; }
        // Lệnh UPDATE: tham số 1 = MaMH (điều kiện), nên đổi thứ tự bằng cách dùng câu lệnh riêng
        if (!hopLe()) return;
        Integer n = tinChi();
        String sql = "UPDATE MonHoc SET TenMH=?, SoTinChi=? WHERE MaMH=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            if (n == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, n);
            ps.setString(3, txtMa.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            lamMoi(); load();
        } catch (SQLException ex) { loi(ex); }
    }

    void xoa() {
        if (table.getSelectedRow() < 0) { JOptionPane.showMessageDialog(this, "Hãy chọn môn cần xóa!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa môn này (kèm điểm của môn)?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM MonHoc WHERE MaMH=?")) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            lamMoi(); load();
        } catch (SQLException ex) { loi(ex); }
    }

    void loi(SQLException ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
}