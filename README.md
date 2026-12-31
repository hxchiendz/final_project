# Final Project – Hệ thống đặt món và điều phối đơn hàng nhà hàng

**Đề tài 9** – Môn Lập trình mạng (Java Socket TCP)
**Nhóm:** Hà Xuân Chiến (2380612351) – Lý Văn Kha (2380600948)

## Ý tưởng
1 **Server** giữ thực đơn + đơn hàng. Nhiều **Client** (Swing) kết nối qua **TCP cổng 6789**.
Mỗi client chọn 1 vai trò: **Khách hàng, Nhân viên, Bếp, Thu ngân**.
Server tạo **1 thread cho mỗi client** → nhiều người dùng cùng lúc.

## Luồng trạng thái đơn
```
Khách gửi món → [Mới đặt] → Nhân viên tiếp nhận → [Đã tiếp nhận]
→ Bếp bắt đầu nấu → [Đang nấu] → Bếp nấu xong → [Đã xong]
→ Thu ngân lập hóa đơn → [Đã thanh toán]
```
Sai thứ tự (vd thanh toán đơn chưa nấu) → server trả lỗi.

## Chức năng ↔ file code
| Chức năng (theo đề) | Vai trò | File |
|---|---|---|
| Xem thực đơn, gửi món, theo dõi trạng thái | Khách | `client/ui/CustomerPanel.java` |
| Tiếp nhận đơn | Nhân viên | `client/ui/StaffPanel.java` |
| Cập nhật tiến độ nấu | Bếp | `client/ui/KitchenPanel.java` |
| Lập hóa đơn, báo cáo doanh thu | Thu ngân | `client/ui/CashierPanel.java` |
| Bảng đơn hàng dùng chung, tự làm mới 2 giây | Nhân viên/Bếp/Thu ngân | `client/ui/OrderListPanel.java` |
| Hàm giao diện dùng chung (bảng, định dạng tiền, hộp lỗi) | Client | `client/ui/UiUtil.java` |
| Đăng nhập: nhập IP + chọn vai trò | Tất cả | `client/MainApp.java` |
| Gửi lệnh / nhận kết quả qua socket | Client | `client/ServerConnection.java` |
| Nhận kết nối, mỗi client 1 thread | Server | `server/RestaurantServer.java`, `server/ClientHandler.java` |
| Lưu thực đơn, đơn hàng, xử lý nghiệp vụ | Server | `server/RestaurantData.java`, `Order.java`, `MenuItem.java` |
| Kết nối database Supabase (REST API) | Server | `server/SupabaseClient.java`, `server/DbConfig.java` |
| Tạo bảng database | Supabase | `database/schema.sql` |
| Định nghĩa lệnh, cổng, trạng thái | Chung | `common/Protocol.java` |

## Giao thức (1 dòng gửi – 1 dòng trả về)
| Lệnh | Ý nghĩa | Trả về |
|---|---|---|
| `MENU` | Xem thực đơn | `OK|1,Pho bo,45000;2,...` |
| `ORDER|ban|maMon:sl,...` | Đặt món | `OK|maDon` |
| `STATUS|maDon` | Trạng thái đơn | `OK|Dang nau` |
| `LIST` | Danh sách đơn | `OK|id,ban,mon,trangthai,tong;...` |
| `ACCEPT` / `COOK` / `DONE` `|maDon` | Đổi trạng thái | `OK|...` |
| `PAY|maDon` | Thanh toán | `OK|tongTien` |
| `REPORT` | Báo cáo | `OK|tongDon,daThanhToan,doanhThu` |
Lỗi luôn trả về `ERR|thông báo`.

## Cách chạy (Eclipse)
1. **File → Import → Existing Projects into Workspace**, chọn thư mục `final_project`.
2. Run `server/RestaurantServer.java` (chạy 1 lần, để yên).
3. Run `client/MainApp.java` nhiều lần, mỗi lần chọn 1 vai trò. IP để `localhost`.
4. Thử: Khách nhập số lượng → **Gửi món** → Nhân viên **Tiếp nhận** → Bếp **Bắt đầu nấu**, **Nấu xong** → Thu ngân **Lập hóa đơn** → **Báo cáo doanh thu**.

**2 máy:** máy server đọc IP dòng Wi-Fi in ra ở console, máy kia nhập IP đó ở ô *IP server*. Hai máy cùng mạng, tắt tường lửa (Avast/Windows) nếu không kết nối được.

## Database (Supabase)
Dữ liệu lưu trên **Supabase** (PostgreSQL trên cloud), gồm 3 bảng:

| Bảng | Nội dung |
|---|---|
| `menu_items` | Thực đơn: mã, tên món, giá |
| `orders` | Đơn hàng: mã đơn, bàn, trạng thái, tổng tiền, thời gian |
| `order_items` | Món trong từng đơn: mã đơn, mã món, số lượng |

- Server khởi động → đọc thực đơn và đơn cũ từ Supabase. Đặt món / đổi trạng thái → ghi vào Supabase ngay.
- Tắt server mở lại vẫn còn đơn cũ, báo cáo doanh thu vẫn đúng.
- Server gọi REST API của Supabase bằng `java.net.http.HttpClient` (có sẵn trong JDK), nhận dữ liệu dạng CSV.
- Client **không** kết nối database, chỉ nói chuyện với server qua TCP như cũ.
- Máy chạy server cần có Internet.

## Ghi chú
- Không dùng thư viện ngoài, chỉ JDK (java.net, java.net.http, Swing).
