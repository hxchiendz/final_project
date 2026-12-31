package server;

import common.Protocol;
import java.io.IOException;
import java.util.*;

// Du lieu nha hang: luu tren Supabase, giu ban sao trong RAM de tra loi nhanh.
// synchronized vi nhieu client truy cap cung luc
public class RestaurantData {
    private final SupabaseClient db = new SupabaseClient();
    private final Map<Integer, MenuItem> menu = new LinkedHashMap<>();
    private final Map<Integer, Order> orders = new LinkedHashMap<>();

    // Khoi dong: doc thuc don va don hang cu tu database
    public RestaurantData() throws IOException {
        for (String[] r : db.select("menu_items?select=id,name,price&order=id")) {
            int id = Integer.parseInt(r[0]);
            menu.put(id, new MenuItem(id, r[1], Integer.parseInt(r[2])));
        }
        for (String[] r : db.select("orders?select=id,table_no,status&order=id")) {
            int id = Integer.parseInt(r[0]);
            orders.put(id, new Order(id, Integer.parseInt(r[1]), r[2]));
        }
        for (String[] r : db.select("order_items?select=order_id,menu_id,qty")) {
            Order o = orders.get(Integer.parseInt(r[0]));
            if (o != null) o.items.put(menu.get(Integer.parseInt(r[1])), Integer.parseInt(r[2]));
        }
        System.out.println("Da tai tu Supabase: " + menu.size() + " mon, " + orders.size() + " don");
    }

    // ===== Khach hang =====
    public synchronized String getMenu() {
        StringJoiner sj = new StringJoiner(Protocol.ROW);
        for (MenuItem m : menu.values()) sj.add(m.id + Protocol.COL + m.name + Protocol.COL + m.price);
        return sj.toString();
    }

    // items dang "1:2,5:1" -> luu don vao database, tra ve ma don
    public synchronized int createOrder(int table, String items) throws IOException {
        Map<MenuItem, Integer> chosen = new LinkedHashMap<>();
        for (String part : items.split(",")) {
            String[] p = part.split(":");
            MenuItem m = menu.get(Integer.parseInt(p[0].trim()));
            int qty = Integer.parseInt(p[1].trim());
            if (m == null || qty <= 0) throw new IllegalArgumentException("Mon khong hop le");
            chosen.merge(m, qty, Integer::sum);
        }
        int total = 0;
        for (Map.Entry<MenuItem, Integer> e : chosen.entrySet()) total += e.getKey().price * e.getValue();

        // 1 dong trong bang orders + cac dong trong bang order_items
        int id = (int) db.insert("orders", "{\"table_no\":" + table + ",\"status\":\"" + Protocol.NEW + "\",\"total\":" + total + "}");
        StringJoiner rows = new StringJoiner(",", "[", "]");
        for (Map.Entry<MenuItem, Integer> e : chosen.entrySet())
            rows.add("{\"order_id\":" + id + ",\"menu_id\":" + e.getKey().id + ",\"qty\":" + e.getValue() + "}");
        db.insertMany("order_items", rows.toString());

        Order o = new Order(id, table, Protocol.NEW);
        o.items.putAll(chosen);
        orders.put(id, o);
        return id;
    }

    public synchronized String getStatus(int id) {
        return find(id).status;
    }

    // ===== Nhan vien / Bep / Thu ngan =====
    public synchronized String listOrders() {
        StringJoiner sj = new StringJoiner(Protocol.ROW);
        for (Order o : orders.values())
            sj.add(o.id + Protocol.COL + o.table + Protocol.COL + o.itemsText() + Protocol.COL + o.status + Protocol.COL + o.total());
        return sj.toString();
    }

    // Chuyen trang thai dung thu tu, cap nhat ca database
    public synchronized void changeStatus(int id, String from, String to) throws IOException {
        Order o = find(id);
        if (!o.status.equals(from)) throw new IllegalStateException("Don #" + id + " dang o trang thai: " + o.status);
        db.update("orders?id=eq." + id, "{\"status\":\"" + to + "\"}");
        o.status = to;
    }

    // Thu ngan lap hoa don -> tra ve tong tien
    public synchronized int pay(int id) throws IOException {
        changeStatus(id, Protocol.READY, Protocol.PAID);
        return find(id).total();
    }

    // Bao cao: tong don | so don da thanh toan | doanh thu
    public synchronized String report() {
        int paid = 0, revenue = 0;
        for (Order o : orders.values())
            if (o.status.equals(Protocol.PAID)) { paid++; revenue += o.total(); }
        return orders.size() + Protocol.COL + paid + Protocol.COL + revenue;
    }

    private Order find(int id) {
        Order o = orders.get(id);
        if (o == null) throw new IllegalArgumentException("Khong tim thay don #" + id);
        return o;
    }
}
