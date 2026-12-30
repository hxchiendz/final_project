package client;

import common.Protocol;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// Ket noi TCP toi server: gui 1 lenh, nhan 1 dong tra loi
public class ServerConnection {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public ServerConnection(String host) throws IOException {
        socket = new Socket(host, Protocol.PORT);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    // synchronized: nhieu nut/timer cung goi thi khong bi lan cau tra loi
    public synchronized String send(String command) throws IOException {
        out.println(command);
        String res = in.readLine();
        if (res == null) throw new IOException("Mat ket noi server");
        String[] p = res.split(Protocol.SEP, 2);
        if (p[0].equals("ERR")) throw new IOException(p.length > 1 ? p[1] : "Loi");
        return p.length > 1 ? p[1] : "";
    }

    public void close() {
        try { socket.close(); } catch (IOException ignored) { }
    }
}
