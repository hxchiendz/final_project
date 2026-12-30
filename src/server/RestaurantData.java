package server;

import common.Protocol;
import java.util.*;

// Du lieu dung chung (thuc don + don hang). synchronized vi nhieu client truy cap cung luc
public class RestaurantData {
    private final Map<Integer, MenuItem> menu = new LinkedHashMap<>();
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private int nextId = 1;

    public RestaurantData() {
        addMenu(1, "Pho bo", 45000);
        addMenu(2, "Bun cha", 40000);
        addMenu(3, "Com tam", 35000);
        addMenu(4, "Banh mi", 20000);
        addMenu(5, "Tra da", 5000);
        addMenu(6, "Ca phe sua", 25000);
    }

    private void addMenu(int id, String name, int price) {
        menu.put(id, new MenuItem(id, name, price));
    }

    // ===== Khach hang =====
    public synchronized String getMenu() {
        StringJoiner sj = new StringJoiner(Protocol.ROW);
        for (MenuItem m : menu.values()) sj.add(m.id + Protocol.COL + m.name + Protocol.COL + m.price);
        return sj.toString();
    }

    // items dang "1:2,5:1" -> tra ve ma don
    public synchronized int createOrder(int table, String items) {
        Order o = new Order(nextId, table, Protocol.NEW);
        for (String part : items.split(",")) {
            String[] p = part.split(":");
            MenuItem m = menu.get(Integer.parseInt(p[0].trim()));
            int qty = Integer.parseInt(p[1].trim());
            if (m == null || qty <= 0) throw new IllegalArgumentException("Mon khong hop le");
            o.items.merge(m, qty, Integer::sum);
        }
        orders.put(nextId, o);
        return nextId++;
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

    // Chuyen trang thai, chi cho phep dung thu tu
    public synchronized void changeStatus(int id, String from, String to) {
        Order o = find(id);
        if (!o.status.equals(from)) throw new IllegalStateException("Don #" + id + " dang o trang thai: " + o.status);
        o.status = to;
    }

    // Thu ngan lap hoa don -> tra ve tong tien
    public synchronized int pay(int id) {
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
