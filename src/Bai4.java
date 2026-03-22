import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/*
========================================================
PHẦN 1 - PHÂN TÍCH
========================================================

Giả sử code lỗi dạng:

String name = input; 
String sql = "SELECT * FROM Patients WHERE name = '" + name + "'";
ResultSet rs = stmt.executeQuery(sql);

1. Luồng thực thi khi bị tấn công (SQL Injection):

Kẻ tấn công nhập:
    ' OR '1'='1

Câu SQL sẽ trở thành:

SELECT * FROM Patients WHERE name = '' OR '1'='1'

2. Phân tích:
- name = '' → có thể false
- '1'='1' → luôn TRUE

=> Mệnh đề WHERE:
   (false OR true) → TRUE

=> Kết quả:
- Toàn bộ bảng Patients bị trả về
- Lộ toàn bộ dữ liệu bệnh nhân ❌

3. Trường hợp dùng comment (--):

Input:
    ' OR '1'='1' --

SQL:
SELECT * FROM Patients WHERE name = '' OR '1'='1' --'

=> Phần sau dấu -- bị comment bỏ
=> Điều kiện luôn TRUE

=> Đây chính là SQL Injection

========================================================
PHẦN 2 - THỰC THI (LỌC KÝ TỰ NGUY HIỂM)
========================================================
*/

public class Bai4 {

    // Hàm lọc ký tự nguy hiểm
    public static String sanitizeInput(String input) {
        if (input == null) return null;

        // Loại bỏ các ký tự nguy hiểm
        input = input.replace("--", "");
        input = input.replace(";", "");
        input = input.replace("'", "");

        return input;
    }

    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        String userInput = "' OR '1'='1"; // giả lập input nguy hiểm

        try {
            conn = DBContext.getConnection();
            stmt = conn.createStatement();

            // Lọc input trước khi đưa vào SQL
            String safeInput = sanitizeInput(userInput);

            String sql = "SELECT * FROM Patients WHERE name = '" + safeInput + "'";

            rs = stmt.executeQuery(sql);

            System.out.println("===== KẾT QUẢ TÌM KIẾM =====");

            while (rs.next()) {
                System.out.println("Tên: " + rs.getString("name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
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