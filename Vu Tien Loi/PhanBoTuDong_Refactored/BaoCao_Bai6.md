# Báo cáo Bài tập 6 - Refactoring & Áp dụng Design Patterns

**Use Case:** Tính toán phân bổ tự động

## 1. Lý do thực hiện Refactoring
Trong bản thiết kế ở Bài 5, thuật toán phân bổ (Greedy) và việc truy xuất dữ liệu giả lập (Mock Data) bị gắn cứng (hardcode) bên trong lớp `PhanBoService`. 
Điều này vi phạm các nguyên lý thiết kế:
- **Nguyên lý Đóng/Mở (Open/Closed Principle - OCP):** Khi muốn thay đổi hoặc thêm thuật toán phân bổ mới, lập trình viên buộc phải sửa code của lớp `PhanBoService`, có nguy cơ ảnh hưởng tới các logic khác.
- **Dependency Inversion Principle (DIP):** Lớp Service đang phụ thuộc trực tiếp vào các lớp DAO cụ thể, tạo ra tính kết dính cao (Tight Coupling), rất khó khăn trong việc gắn Database thật sau này.

## 2. Các Mẫu thiết kế và Nguyên lý đã áp dụng

### A. Strategy Pattern (Mẫu thiết kế Chiến lược)
- **Cách áp dụng:** Trích xuất toàn bộ logic của thuật toán phân bổ ưu tiên đường Tàu ra thành một lớp riêng biệt mang tên `GreedyPhanBoStrategy`. Lớp này implement một interface chung là `IPhanBoStrategy`. `PhanBoService` giờ đây chỉ giữ một tham chiếu đến `IPhanBoStrategy`.
- **Ý nghĩa đem lại:**
  - Code tuân thủ **OCP**: Nếu tương lai hệ thống cần phân bổ theo tỷ lệ chia đều hoặc tối ưu chi phí, ta chỉ cần tạo thêm class `CostOptimalStrategy` implements `IPhanBoStrategy` mà không cần đụng đến `PhanBoService`.
  - Giảm độ phức tạp của `PhanBoService`, giúp class này tập trung vào luồng điều phối nghiệp vụ chung (High Cohesion).

### B. Dependency Inversion Principle (DIP)
- **Cách áp dụng:** Thay vì `PhanBoService` khởi tạo `new YeuCauNhapHangDAO()`, tôi đã tạo ra các Interfaces (ví dụ: `IYeuCauNhapHangDAO`). Các class Mock cũ đổi tên thành `MockYeuCauNhapHangDAO` và implement Interface đó. `PhanBoService` nhận các dependency thông qua Constructor (Dependency Injection).
- **Ý nghĩa đem lại:**
  - Tách bạch hoàn toàn tầng Logic (Service) khỏi tầng Dữ liệu (DAO) (Low Coupling).
  - Cực kỳ thuận lợi cho việc viết Unit Test bằng cách truyền (inject) các mock object.
  - Chuẩn bị sẵn sàng cho việc tích hợp MySQL/PostgreSQL: chỉ cần viết thêm `MySQLYeuCauNhapHangDAO implements IYeuCauNhapHangDAO` là hệ thống chạy bình thường.

### C. GRASP - Creator & Information Expert
- **Cách áp dụng:** Trong lúc phân bổ xong, để tạo ra dự thảo đơn hàng, `PhanBoService` đã ủy quyền cho phương thức tĩnh (static method) `DonHang.taoDuThaoDonHang(dsKetQua)`.
- **Ý nghĩa đem lại:** Tuân thủ High Cohesion. Lớp `DonHang` chứa toàn bộ cấu trúc và thông tin về Đơn hàng, do đó lớp này là "Chuyên gia thông tin" (Information Expert) phù hợp nhất để chịu trách nhiệm (Responsibility) khởi tạo các thực thể Đơn hàng từ kết quả phân bổ.

## 3. Bản vẽ Class Diagram (Cập nhật)

*(Chèn bản vẽ Class Diagram cập nhật tại đây: Có thêm mũi tên Interface realization từ Mock DAO tới Interface, có Interface IPhanBoStrategy được PhanBoService composition vào)*

## 4. Kết quả kiểm thử sau khi Refactor
Toàn bộ 13 test case (cả Hộp đen lẫn Hộp trắng) đã được chạy lại trên JUnit với kiến trúc mới. Mọi test case đều báo xanh (Passed), chứng tỏ cấu trúc mới đã hoạt động hoàn hảo mà không làm ảnh hưởng đến chức năng ban đầu.
