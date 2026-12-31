package server;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Goi REST API cua Supabase bang HttpClient cua JDK (khong can thu vien ngoai)
public class SupabaseClient {
    private final HttpClient http = HttpClient.newHttpClient();

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(DbConfig.URL + "/rest/v1/" + path))
                .header("apikey", DbConfig.KEY);
    }

    // SELECT: lay du lieu dang CSV, tra ve cac dong (bo dong tieu de)
    public List<String[]> select(String path) throws IOException {
        String body = send(request(path).header("Accept", "text/csv").GET().build());
        List<String[]> rows = new ArrayList<>();
        String[] lines = body.split("\r?\n");
        for (int i = 1; i < lines.length; i++)
            if (!lines[i].isBlank()) rows.add(lines[i].split(",", -1));
        return rows;
    }

    // INSERT: them 1 dong, tra ve id do database cap
    public long insert(String table, String json) throws IOException {
        String body = send(request(table)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=representation")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build());
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(body);
        return m.find() ? Long.parseLong(m.group(1)) : -1;
    }

    // INSERT nhieu dong, khong can ket qua
    public void insertMany(String table, String jsonArray) throws IOException {
        send(request(table).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonArray)).build());
    }

    // UPDATE: vd path = "orders?id=eq.5"
    public void update(String path, String json) throws IOException {
        send(request(path).header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(json)).build());
    }

    private String send(HttpRequest req) throws IOException {
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 300) throw new IOException("Supabase loi " + res.statusCode() + ": " + res.body());
            return res.body();
        } catch (InterruptedException e) {
            throw new IOException("Bi ngat khi goi Supabase");
        }
    }
}
