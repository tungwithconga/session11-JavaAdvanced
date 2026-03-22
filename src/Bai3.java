import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/*
========================================================
PHẦN 1 - PHÂN TÍCH
========================================================

Đoạn code lỗi:

String sql = "UPDATE Beds SET bed_status = 'Occupied' WHERE bed_id = " + inputId;
stmt.executeUpdate(sql);
System.out.println("Đã cập nhật giường bệnh thành công!");

1. Vấn đề:
- executeUpdate() vẫn chạy ngay cả khi KHÔNG có dòng nào bị cập nhật.
- Hệ thống luôn in "thành công" → gây hiểu nhầm.

2. Ý nghĩa của executeUpdate():
- Trả về số INT = số dòng bị ảnh hưởng (affected rows)

Ví dụ:
- = 1 → cập nhật thành công 1 dòng
- = 0 → KHÔNG có dòng nào được cập nhật (bed_id không tồn tại)
- >1 → cập nhật nhiều dòng (hiếm trong trường hợp này)

3. Cách xử lý đúng:
- Lưu giá trị trả về của executeUpdate()
- Kiểm tra:
    + Nếu = 0 → báo lỗi: "Mã giường không tồn tại"
    + Nếu > 0 → cập nhật thành công

=> Đây là cách phản hồi chính xác cho y tá.

========================================================
PHẦN 2 - THỰC THI
========================================================
*/

public class Bai3 {

    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;

        int inputId = 999;

        try {
            conn = DBContext.getConnection();
            stmt = conn.createStatement();

            String sql = "UPDATE Beds SET bed_status = 'Occupied' WHERE bed_id = " + inputId;

            // Lấy số dòng bị ảnh hưởng
            int rowsAffected = stmt.executeUpdate(sql);

            // Kiểm tra kết quả
            if (rowsAffected == 0) {
                System.out.println(" Lỗi: Mã giường không tồn tại!");
            } else {
                System.out.println(" Đã cập nhật giường bệnh thành công!");
            }

        } catch (SQLException e) {
            e.printStackTrace();

        } finally {
            // Đóng tài nguyên
            try {
                if (stmt != null) stmt.close();
                DBContext.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}