package client.ui;

import client.ServerConnection;
import common.Protocol;
import javax.swing.*;

// THU NGAN: lap hoa don, thanh toan va xem bao cao doanh thu
public class CashierPanel extends OrderListPanel {
    public CashierPanel(ServerConnection conn) {
        super(conn, "Đơn chờ thanh toán / đã thanh toán", Protocol.READY, Protocol.PAID);
        addAction("Lập hóa đơn & thanh toán", Protocol.PAY);
        JButton report = new JButton("Báo cáo doanh thu");
        report.addActionListener(e -> showReport());
        buttons.add(report);
    }

    // Hien hoa don sau khi thanh toan
    @Override
    protected void onResult(String command, int id, String result) {
        int r = tableView.getSelectedRow();
        String bill = "===== HÓA ĐƠN #" + id + " =====\n"
                + "Bàn: " + model.getValueAt(r, 1) + "\n"
                + "Món: " + model.getValueAt(r, 2) + "\n"
                + "Tổng tiền: " + UiUtil.money(Integer.parseInt(result));
        JOptionPane.showMessageDialog(this, bill, "Hóa đơn", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showReport() {
        try {
            String[] c = conn.send(Protocol.REPORT).split(Protocol.COL);
            JOptionPane.showMessageDialog(this,
                    "Tổng số đơn: " + c[0] + "\nĐơn đã thanh toán: " + c[1] + "\nDoanh thu: " + UiUtil.money(Integer.parseInt(c[2])),
                    "Báo cáo", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            UiUtil.error(this, e);
        }
    }
}
