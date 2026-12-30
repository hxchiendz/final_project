package common;

// Giao thuc TCP dang text: moi yeu cau 1 dong, moi tra loi 1 dong
// Yeu cau : LENH|thamso1|thamso2
// Tra loi : OK|du lieu   hoac   ERR|thong bao
public class Protocol {
    public static final String HOST = "localhost";
    public static final int PORT = 6789;

    public static final String SEP = "\\|";    // tach truong (regex)
    public static final String ROW = ";";      // tach dong du lieu
    public static final String COL = ",";      // tach cot du lieu

    // Lenh
    public static final String MENU = "MENU";       // xem thuc don
    public static final String ORDER = "ORDER";     // ORDER|ban|maMon:soLuong,...
    public static final String STATUS = "STATUS";   // STATUS|maDon
    public static final String LIST = "LIST";       // danh sach don
    public static final String ACCEPT = "ACCEPT";   // nhan vien tiep nhan
    public static final String COOK = "COOK";       // bep bat dau nau
    public static final String DONE = "DONE";       // bep nau xong
    public static final String PAY = "PAY";         // thu ngan thanh toan
    public static final String REPORT = "REPORT";   // bao cao doanh thu

    // Trang thai don
    public static final String NEW = "Moi dat";
    public static final String ACCEPTED = "Da tiep nhan";
    public static final String COOKING = "Dang nau";
    public static final String READY = "Da xong";
    public static final String PAID = "Da thanh toan";
}
