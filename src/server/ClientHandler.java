package server;

import common.Protocol;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// Moi client 1 thread: doc lenh -> xu ly -> tra loi
public class ClientHandler extends Thread {
    private final Socket socket;
    private final RestaurantData data;

    public ClientHandler(Socket socket, RestaurantData data) {
        this.socket = socket;
        this.data = data;
    }

    @Override
    public void run() {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                String res = handle(line);
                out.println(res);
                if (!line.startsWith(Protocol.LIST) && !line.startsWith(Protocol.STATUS))   // bot log lenh lam moi
                    System.out.println(s.getRemoteSocketAddress() + " > " + line + "  =>  " + res);
            }
        } catch (IOException e) {
            // client ngat ket noi
        }
        System.out.println("Client roi: " + socket.getRemoteSocketAddress());
    }

    // Phan tich lenh va goi RestaurantData
    private String handle(String line) {
        try {
            String[] p = line.split(Protocol.SEP);
            switch (p[0]) {
                case Protocol.MENU:   return "OK|" + data.getMenu();
                case Protocol.ORDER:  return "OK|" + data.createOrder(Integer.parseInt(p[1]), p[2]);
                case Protocol.STATUS: return "OK|" + data.getStatus(Integer.parseInt(p[1]));
                case Protocol.LIST:   return "OK|" + data.listOrders();
                case Protocol.ACCEPT: data.changeStatus(id(p), Protocol.NEW, Protocol.ACCEPTED); return "OK|Da tiep nhan";
                case Protocol.COOK:   data.changeStatus(id(p), Protocol.ACCEPTED, Protocol.COOKING); return "OK|Dang nau";
                case Protocol.DONE:   data.changeStatus(id(p), Protocol.COOKING, Protocol.READY); return "OK|Da xong";
                case Protocol.PAY:    return "OK|" + data.pay(id(p));
                case Protocol.REPORT: return "OK|" + data.report();
                default:              return "ERR|Lenh khong hop le";
            }
        } catch (Exception e) {
            return "ERR|" + e.getMessage();
        }
    }

    private int id(String[] p) {
        return Integer.parseInt(p[1]);
    }
}
