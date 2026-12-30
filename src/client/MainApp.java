package client;

import client.ui.*;
import common.Protocol;
import javax.swing.*;

// Man hinh chinh: nhap IP server + chon vai tro -> mo giao dien tuong ung
public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainApp::start);
    }

    private static void start() {
        String[] roles = {"Khách hàng", "Nhân viên", "Bếp", "Thu ngân"};
        JTextField host = new JTextField(Protocol.HOST);
        JComboBox<String> role = new JComboBox<>(roles);
        Object[] form = {"IP server:", host, "Vai trò:", role};
        if (JOptionPane.showConfirmDialog(null, form, "Đăng nhập - Nhà hàng", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        try {
            ServerConnection conn = new ServerConnection(host.getText().trim());
            JPanel panel;
            switch (role.getSelectedIndex()) {
                case 0:  panel = new CustomerPanel(conn); break;
                case 1:  panel = new StaffPanel(conn); break;
                case 2:  panel = new KitchenPanel(conn); break;
                default: panel = new CashierPanel(conn);
            }
            JFrame f = new JFrame(roles[role.getSelectedIndex()] + " - Hệ thống đặt món nhà hàng");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(panel);
            f.setSize(720, 460);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Không kết nối được server: " + e.getMessage());
        }
    }
}
