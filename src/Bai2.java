import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/*
========================================================
PHẦN 1 - PHÂN TÍCH
========================================================

Đoạn code lỗi:

ResultSet rs = stmt.executeQuery("SELECT medicine_name, stock FROM Pharmacy");

if (rs.next()) {
    System.out.println("Thuốc: " + rs.getString("medicine_name"));
}

1. Vấn đề của if:
- if (rs.next()) chỉ chạy 1 lần duy nhất.
- Nó chỉ lấy dòng đầu tiên của ResultSet.
- Sau đó chương trình kết thúc, không duyệt các dòng còn lại.

=> Không đáp ứng yêu cầu "in danh sách toàn bộ thuốc".

2. Cách hoạt động của rs.next():
- Ban đầu con trỏ nằm trước dòng đầu tiên.
- Mỗi lần gọi rs.next():
    → Con trỏ di chuyển xuống 1 dòng.
    → Nếu còn dữ liệu → trả về true.
    → Nếu hết dữ liệu → trả về false.

Ví dụ:
- next() lần 1 → dòng 1
- next() lần 2 → dòng 2
- ...
- next() hết → false

3. Lỗi khi bảng rỗng:
- rs.next() trả về false
- if không chạy → không in gì
- Nếu gọi getString trước next() → lỗi runtime

=> Kết luận:
Phải dùng vòng lặp while để duyệt toàn bộ dữ liệu.

========================================================
PHẦN 2 - THỰC THI
========================================================
*/

public class Bai2 {

    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBContext.getConnection();
            stmt = conn.createStatement();

            String sql = "SELECT medicine_name, stock FROM Pharmacy";
            rs = stmt.executeQuery(sql);

            System.out.println("===== DANH SÁCH THUỐC =====");

            // Dùng while để duyệt toàn bộ ResultSet
            while (rs.next()) {
                String name = rs.getString("medicine_name");
                int stock = rs.getInt("stock");

                System.out.println("Thuốc: " + name + " | Tồn kho: " + stock);
            }

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            // Đóng tài nguyên
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                DBContext.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}