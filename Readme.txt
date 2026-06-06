================================================================================
BÁO CÁO TỔNG KẾT DỰ ÁN: HỆ THỐNG ĐẶT HÀNG NHẬP KHẨU (20252)
================================================================================

1. THÔNG TIN CHUNG
--------------------------------------------------------------------------------
- Tên dự án: Hệ thống quản lý Đặt hàng nhập khẩu
- Nền tảng: Java Desktop Application (Java Swing)
- Kiến trúc: Single-Window (CardLayout)
- Số lượng thành viên: 6 người
- Ngôn ngữ & Công cụ: Java, Eclipse IDE, WindowBuilder

2. TỔNG KẾT PHÂN CÔNG CÔNG VIỆC VÀ TỶ LỆ ĐÓNG GÓP
--------------------------------------------------------------------------------
Dự án được chia thành 6 module Use-Case độc lập do 6 thành viên đảm nhận. Sau đó
tất cả được thiết kế chuẩn hóa và tích hợp lại thành một hệ thống hợp nhất duy nhất.

[1] Vũ Tiến Lợi (Trưởng nhóm) - Đóng góp: 17.0%
    - Phụ trách Use case: Tính toán phân bổ tự động cho yêu cầu nhập hàng.
    - Nhiệm vụ bổ sung: Xây dựng bộ khung giao diện chính (Main Dashboard), tích
      hợp CardLayout, xử lý lỗi Mojibake (bể font tiếng Việt) trên toàn hệ thống
      và ghép nối 5 phân hệ của các thành viên khác vào luồng chạy chung.

[2] Trịnh Ngọc Quý (Thành viên) - Đóng góp: 16.6%
    - Phụ trách Use case: Tạo yêu cầu nhập hàng.
    - Nhiệm vụ: Xây dựng màn hình danh sách yêu cầu và form chức năng chọn sản
      phẩm, điền số lượng và xác nhận tạo yêu cầu nhập hàng mới.

[3] Nguyễn Hải Đăng (Thành viên) - Đóng góp: 16.6%
    - Phụ trách Use case: Lọc Site theo mặt hàng.
    - Nhiệm vụ: Xây dựng luồng nhận diện mặt hàng, phân nhóm và tìm kiếm các Site
      cung ứng phù hợp với từng danh mục sản phẩm được yêu cầu.

[4] Trần Văn Mạnh (Thành viên) - Đóng góp: 16.6%
    - Phụ trách Use case: Nhập số lượng tồn kho.
    - Nhiệm vụ: Xây dựng màn hình cập nhật số lượng tồn kho thực tế tại các Site,
      hỗ trợ cho việc tính toán phân bổ số lượng tự động.

[5] Nguyễn Đức Toàn (Thành viên) - Đóng góp: 16.6%
    - Phụ trách Use case: Xem chi tiết đơn hàng.
    - Nhiệm vụ: Thiết kế giao diện Dashboard quản lý đơn hàng, danh sách các đơn
      hàng gần đây và chi tiết từng đơn hàng (bao gồm thông tin vận tải, trạng thái).

[6] Hà Trọng Thắng (Thành viên) - Đóng góp: 16.6%
    - Phụ trách Use case: Đối chiếu hàng thực tế với đơn hàng.
    - Nhiệm vụ: Xây dựng chức năng kiểm tra và đối chiếu số lượng hàng thực tế
      nhận được so với số lượng trên đơn đặt hàng gốc.

3. KẾT QUẢ ĐẠT ĐƯỢC
--------------------------------------------------------------------------------
- Hoàn thành 100% các Use Case đã được giao trong đặc tả SRS.
- Ứng dụng chạy mượt mà theo kiến trúc 1 cửa sổ (Single-page Application trên Desktop).
- Không có lỗi biên dịch (0 compile errors), giao diện hiển thị tiếng Việt chuẩn 100%.

================================================================================
TỔNG CỘNG ĐÓNG GÓP: 100%
================================================================================
