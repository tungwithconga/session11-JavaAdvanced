import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
========================================================
PHẦN 1 - PHÂN TÍCH VẤN ĐỀ
========================================================

1. Vấn đề chính:
- Mỗi lần gọi hàm getConnection() sẽ tạo ra một kết nối mới đến database.
- Nhưng không có cơ chế đóng (close) connection sau khi sử dụng.

2. Hậu quả:

a. Rò rỉ tài nguyên (Connection Leak)
- Connection không được đóng sẽ vẫn tồn tại trong hệ thống.
- Sau một thời gian, số lượng connection đạt giới hạn max_connections của MySQL.
- Khi đó hệ thống không thể tạo connection mới → bị treo.

b. Lỗi "Communications link failure"
- MySQL sẽ tự động đóng các connection idle sau một khoảng thời gian.
- Ứng dụng vẫn giữ reference đến connection cũ.
- Khi sử dụng lại → xảy ra lỗi mất kết nối.

c. Không quản lý tập trung
- Hardcode URL, username, password.
- Khó bảo trì và thay đổi cấu hình.
- Không thể mở rộng (ví dụ: connection pool).

d. Nguy hiểm với hệ thống bệnh viện (24/7)
- Hệ thống cần hoạt động liên tục.
- Nếu hết connection → không truy xuất được dữ liệu bệnh nhân.
- Có thể ảnh hưởng trực tiếp đến việc khám chữa bệnh.

=> Kết luận:
Cần đảm bảo:
- Luôn đóng connection sau khi sử dụng.
- Tách cấu hình ra hằng số.
- Quản lý connection tập trung.

========================================================
PHẦN 2 - TRIỂN KHAI
========================================================
*/

public class Bai1 {

    // Hằng số cấu hình database
    private static final String DB_URL = "jdbc:mysql://192.168.1.10:3306/Hospital_DB";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "med123";

    // Hàm lấy connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // Hàm đóng connection an toàn
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /*
    ========================================================
    Ví dụ sử dụng đúng (luôn đóng connection trong finally)
    ========================================================
    */
    public static void main(String[] args) {
        Connection conn = null;

        try {
            // Mở connection
            conn = Bai1.getConnection();

            // Giả lập truy vấn dữ liệu bệnh nhân
            System.out.println("Đang truy vấn dữ liệu bệnh nhân...");

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            // Đóng connection (QUAN TRỌNG)
            Bai1.closeConnection(conn);
            System.out.println("Đã đóng connection.");
        }
    }
}