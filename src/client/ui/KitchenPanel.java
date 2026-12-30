package client.ui;

import client.ServerConnection;
import common.Protocol;

// BEP: cap nhat tien do nau (Da tiep nhan -> Dang nau -> Da xong)
public class KitchenPanel extends OrderListPanel {
    public KitchenPanel(ServerConnection conn) {
        super(conn, "Đơn cần nấu", Protocol.ACCEPTED, Protocol.COOKING);
        addAction("Bắt đầu nấu", Protocol.COOK);
        addAction("Nấu xong", Protocol.DONE);
    }
}
