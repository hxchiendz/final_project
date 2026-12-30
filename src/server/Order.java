package server;

import java.util.LinkedHashMap;
import java.util.Map;

// Mot don hang cua khach
public class Order {
    public final int id;
    public final int table;
    public final Map<MenuItem, Integer> items = new LinkedHashMap<>(); // mon -> so luong
    public String status;

    public Order(int id, int table, String status) {
        this.id = id;
        this.table = table;
        this.status = status;
    }

    public int total() {
        int sum = 0;
        for (Map.Entry<MenuItem, Integer> e : items.entrySet()) sum += e.getKey().price * e.getValue();
        return sum;
    }

    // "Pho bo x2 + Tra da x1"
    public String itemsText() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<MenuItem, Integer> e : items.entrySet()) {
            if (sb.length() > 0) sb.append(" + ");
            sb.append(e.getKey().name).append(" x").append(e.getValue());
        }
        return sb.toString();
    }
}
