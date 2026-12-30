package client.ui;

import client.ServerConnection;
import common.Protocol;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// KHACH HANG: xem thuc don, gui mon, theo doi trang thai don
public class CustomerPanel extends JPanel {
    private final ServerConnection conn;
    private final DefaultTableModel menuModel = UiUtil.model(new String[]{"Mã", "Món", "Giá", "Số lượng"}, 3);
    private final DefaultTableModel myOrders = UiUtil.model(new String[]{"Mã đơn", "Trạng thái"});
    private final List<Integer> orderIds = new ArrayList<>();
    private final JSpinner table = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));

    public CustomerPanel(ServerConnection conn) {
        this.conn = conn;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton send = new JButton("Gửi món");
        top.add(new JLabel("Bàn số:"));
        top.add(table);
        top.add(send);
        top.add(new JLabel("(nhập số lượng vào cột 'Số lượng')"));

        JPanel center = new JPanel(new GridLayout(1, 2, 8, 0));
        center.add(titled(new JScrollPane(new JTable(menuModel)), "Thực đơn"));
        center.add(titled(new JScrollPane(new JTable(myOrders)), "Đơn của tôi"));

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        send.addActionListener(e -> sendOrder());
        loadMenu();
        new Timer(2000, e -> refreshStatus()).start(); // 2 giay cap nhat trang thai 1 lan
    }

    private void loadMenu() {
        try {
            for (String row : conn.send(Protocol.MENU).split(Protocol.ROW)) {
                String[] c = row.split(Protocol.COL);
                menuModel.addRow(new Object[]{c[0], c[1], UiUtil.money(Integer.parseInt(c[2])), 0});
            }
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    // Gom cac mon co so luong > 0 thanh "maMon:soLuong,..."
    private void sendOrder() {
        try {
            StringBuilder items = new StringBuilder();
            for (int r = 0; r < menuModel.getRowCount(); r++) {
                int qty = Integer.parseInt(menuModel.getValueAt(r, 3).toString().trim());
                if (qty > 0) items.append(items.length() > 0 ? "," : "").append(menuModel.getValueAt(r, 0)).append(":").append(qty);
            }
            if (items.length() == 0) {
                JOptionPane.showMessageDialog(this, "Chưa chọn món nào!");
                return;
            }
            int id = Integer.parseInt(conn.send(Protocol.ORDER + "|" + table.getValue() + "|" + items));
            orderIds.add(id);
            myOrders.addRow(new Object[]{id, Protocol.NEW});
            for (int r = 0; r < menuModel.getRowCount(); r++) menuModel.setValueAt(0, r, 3); // reset so luong
            JOptionPane.showMessageDialog(this, "Đã gửi đơn #" + id);
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }

    private void refreshStatus() {
        try {
            for (int i = 0; i < orderIds.size(); i++)
                myOrders.setValueAt(conn.send(Protocol.STATUS + "|" + orderIds.get(i)), i, 1);
        } catch (Exception ignored) { }
    }

    static JComponent titled(JComponent c, String title) {
        c.setBorder(BorderFactory.createTitledBorder(title));
        return c;
    }
}
