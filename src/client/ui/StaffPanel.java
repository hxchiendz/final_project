package client.ui;

import client.ServerConnection;
import common.Protocol;

// NHAN VIEN: tiep nhan don moi cua khach, chuyen xuong bep
public class StaffPanel extends OrderListPanel {
    public StaffPanel(ServerConnection conn) {
        super(conn, "Đơn mới chờ tiếp nhận", Protocol.NEW);
        addAction("Tiếp nhận đơn", Protocol.ACCEPT);
    }
}
