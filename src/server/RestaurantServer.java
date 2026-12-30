package server;

import common.Protocol;
import java.net.*;
import java.util.Collections;

// Server TCP: nhan ket noi, moi client chay 1 ClientHandler (da luong)
public class RestaurantServer {
    public static void main(String[] args) throws Exception {
        System.out.println("Hà Xuân Chiến (2380612351) – Lý Văn Kha (2380600948)");
        RestaurantData data = new RestaurantData();
        try (ServerSocket server = new ServerSocket(Protocol.PORT)) {
            System.out.println("Server nha hang dang chay o cong " + Protocol.PORT);
            printIPs();
            while (true) {
                Socket s = server.accept();
                System.out.println("Client ket noi: " + s.getRemoteSocketAddress());
                new ClientHandler(s, data).start();
            }
        }
    }

    // In IP may chu de client may khac ket noi
    private static void printIPs() throws SocketException {
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces()))
            if (ni.isUp() && !ni.isLoopback())
                for (InetAddress a : Collections.list(ni.getInetAddresses()))
                    if (a instanceof Inet4Address) System.out.println("  IP: " + a.getHostAddress() + " (" + ni.getDisplayName() + ")");
    }
}
