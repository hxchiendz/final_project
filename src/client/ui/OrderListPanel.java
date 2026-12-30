package client.ui;

import client.ServerConnection;
import common.Protocol;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Khung chung cho Nhan vien / Bep / Thu ngan: bang don hang tu lam moi + hang nut thao tac
public abstract class OrderListPanel extends JPanel {
    protected final ServerConnection conn;
    protected final DefaultTableModel model = UiUtil.model(new String[]{"Mã đơn", "Bàn", "Món", "Trạng thái", "Tổng tiền"});
    protected final JTable tableView = new JTable(model);
    protected final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final List<String> showStatuses;

    // showStatuses: chi hien cac don o nhung trang thai nay
    protected OrderListPanel(ServerConnection conn, String title, String... showStatuses) {
        this.conn = conn;
        this.showStatuses = Arrays.asList(showStatuses);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(CustomerPanel.titled(new JScrollPane(tableView), title), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        refresh();
        new Timer(2000, e -> refresh()).start();
    }

    protected void refresh() {
        try {
            String data = conn.send(Protocol.LIST);
            int selected = selectedId();
            model.setRowCount(0);
            if (data.isEmpty()) return;
            for (String row : data.split(Protocol.ROW)) {
                String[] c = row.split(Protocol.COL);
                if (showStatuses.contains(c[3]))
                    model.addRow(new Object[]{c[0], c[1], c[2], c[3], UiUtil.money(Integer.parseInt(c[4]))});
            }
            for (int r = 0; r < model.getRowCount(); r++)            // giu lai dong dang chon
                if (model.getValueAt(r, 0).toString().equals(String.valueOf(selected))) tableView.setRowSelectionInterval(r, r);
        } catch (Exception ignored) { }
    }

    protected int selectedId() {
        int r = tableView.getSelectedRow();
        return r < 0 ? -1 : Integer.parseInt(model.getValueAt(r, 0).toString());
    }

    // Them nut: bam -> gui "LENH|maDon" cho don dang chon
    protected void addAction(String text, String command) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            int id = selectedId();
            if (id < 0) { JOptionPane.showMessageDialog(this, "Hãy chọn 1 đơn trong bảng"); return; }
            try {
                onResult(command, id, conn.send(command + "|" + id));
                refresh();
            } catch (Exception ex) {
                UiUtil.error(this, ex);
            }
        });
        buttons.add(b);
    }

    // Lop con ghi de neu can xu ly ket qua (vd: in hoa don)
    protected void onResult(String command, int id, String result) { }
}
