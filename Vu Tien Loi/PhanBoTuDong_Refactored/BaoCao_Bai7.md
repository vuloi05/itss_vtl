# Báo cáo Bài tập 7 - Lập trình và kiểm thử

**Thành viên:** Vũ Tiến Lợi
**Use Case:** Tính toán phân bổ tự động

---

## 1. Mô tả module kiểm thử

- **Lớp cần kiểm thử:** `service.PhanBoService` (cụ thể hơn là bên trong có ủy quyền cho `GreedyPhanBoStrategy`)
- **Phương thức cần kiểm thử:** `public List<KetQuaPhanBo> tinhToanPhanBoTuDong(String yeuCauID)`
- **Chức năng:** Nhận đầu vào là mã yêu cầu nhập hàng, tiến hành tải chi tiết yêu cầu, thông tin kho/site thông qua Interfaces. Sau đó chạy thuật toán phân bổ ưu tiên đường Tàu, tiếp theo là Hàng không để thỏa mãn số lượng. Trả về danh sách kết quả phân bổ hoặc cảnh báo thiếu hàng.
- **Framework tự động:** JUnit 4
- **Tên lớp kiểm thử (Full name):** `test.PhanBoServiceTest`

---

## 2. Thiết kế Unit Test

### 2.1. Phân tích Kỹ thuật Kiểm thử Hộp đen (Black-box Testing)

Kỹ thuật Hộp đen được áp dụng để kiểm tra hành vi đầu ra dựa trên đặc tả (Specification), không quan tâm đến code thực tế bên trong.

**A. Phân vùng tương đương (Equivalence Partitioning):**
| Điều kiện đầu vào | Lớp hợp lệ (Valid) | Lớp không hợp lệ / Ngoại lệ (Invalid) |
|---|---|---|
| ID Yêu cầu | Tồn tại trong hệ thống (`YC-2025-001`, `YC-2025-002`) | Null hoặc ID sai (`YC-INVALID`) |
| Tổng Tồn kho so với SL yêu cầu | Tổng kho $\ge$ SL yêu cầu (Phân bổ đủ) | Tổng kho $<$ SL yêu cầu (Thiếu hàng) |
| Thời hạn (Deadline) | Đủ thời gian vận chuyển bằng Tàu | Quá gấp, phải đi Hàng không |

**B. Phân tích Giá trị biên (Boundary-Value Analysis):**
Biên quan trọng nhất của bài toán là điểm thỏa mãn hoặc không thỏa mãn đủ số lượng yêu cầu:
- **Biên đủ SL (`slConThieu == 0`):** Tổng SL phân bổ chạm ngưỡng chính xác số lượng yêu cầu $\rightarrow$ Phải phân bổ vừa đủ, không được lấy dư hàng từ kho của site cuối cùng.
- **Biên thiếu hàng (`slConThieu > 0`):** Tổng phân bổ kết hợp (Tàu + Hàng không) nhỏ hơn giới hạn cần thiết $\rightarrow$ Kích hoạt tạo kết quả cảnh báo.

### 2.2. Phân tích Kỹ thuật Kiểm thử Hộp trắng (White-box Testing - Độ đo C1)

Với độ đo C1 (Branch Coverage), các test case được thiết kế để đảm bảo 100% các nhánh rẽ (`if-else`) trong luồng điều khiển của thuật toán phân bổ đều được chạy qua.

**Các nhánh (Branches) cần bao phủ:**
1. **Nhánh kiểm tra ID:** `if (yeuCau == null)` $\rightarrow$ Trả về `List` rỗng (Phủ bởi TC-WB03).
2. **Nhánh chuyển vận chuyển Hàng Không:** `if (slConThieu > 0)` sau khi đã chia hết bằng Tàu $\rightarrow$ Kích hoạt logic Hàng không (Phủ bởi TC-WB01, TC-WB02).
3. **Nhánh cảnh báo thiếu hàng:** `if (slConThieu > 0)` sau khi đã tính cả Hàng không $\rightarrow$ Tạo `KetQuaPhanBo` thiếu hàng (Phủ bởi TC-WB02, TC-WB04).
4. **Nhánh ngắt vòng lặp tối ưu:** `if (slDaPhanBo >= soLuongYeuCau)` $\rightarrow$ Lệnh `break` vòng lặp ngay khi đã gom đủ hàng (Phủ bởi TC-WB05).

---

## 3. Danh sách Test Case Unit Test (JUnit)

| ID | Tên Test Case (Method Name) | Kỹ thuật áp dụng | Kịch bản / Mục đích | Kết quả mong đợi |
|---|---|---|---|---|
| 1 | `testTC01_PhanBoThanhCongBangTau` | Hộp đen | Input `YC-2025-001`. Đủ thời gian đi Tàu, đủ kho. | Phân bổ thành công 100% bằng Tàu, không lỗi. |
| 2 | `testTC02_TongSLPhanBoBangSLYeuCau` | Hộp đen | Tính toán học. | Tổng SL phân bổ = Đúng SL yêu cầu. |
| 3 | `testTC03_CanhBaoThieuHang` | Hộp đen | Input `YC-2025-002`. Có mặt hàng vượt kho. | Xuất hiện `KetQuaPhanBo` có `isThieuHang()=true`. |
| 4 | `testTC04_SoLuongThieuChinhXac` | Hộp đen | Tính toán học. | SL thiếu = SL yêu cầu - Tổng tồn kho. |
| 5 | `testTC05_UuTienDuongTau` | Hộp đen | Check rule ưu tiên. | Phương tiện ưu tiên là "Tàu" nếu kịp deadline. |
| 6 | `testTC06_YeuCauKhongTonTai` | Hộp đen | Input sai biên (Invalid). | Trả về `List` rỗng, không sập chương trình. |
| 7 | `testTC07_LayDSYeuCauSanSang` | Hộp đen | Ràng buộc DB. | Yêu cầu trả về chỉ có trạng thái `CHO_PHAN_BO`. |
| 8 | `testTC08_SapXepSLKhoGiamDan` | Hộp đen | Thuật toán Greedy. | Site ưu tiên đứng trước có số lượng kho lớn hơn. |
| 9 | `testWB01_DuHangSauBuocTau` | Hộp trắng C1 | Phủ nhánh false của `slConThieu>0`. | Bỏ qua luồng Hàng không. |
| 10| `testWB02_ThieuHangSauCaHaiBuoc` | Hộp trắng C1 | Phủ nhánh true của `slConThieu>0`. | Bắt buộc chèn cảnh báo thiếu hàng. |
| 11| `testWB03_YeuCauNull` | Hộp trắng C1 | Phủ nhánh `yeuCau==null`. | Thoát hàm trả về rỗng sớm. |
| 12| `testWB04_TinhSLConThieu` | Hộp trắng C1 | Phủ phép toán biên. | `tongPhanBo + slThieu = SLYeuCau`. |
| 13| `testWB05_DungKhiDuSL` | Hộp trắng C1 | Phủ nhánh `break`. | Vòng lặp lấy hàng ngắt sớm, lấy đúng số lượng khít. |

*(Thay dòng này bằng cách chèn hình ảnh kết quả chạy JUnit 13/13 xanh lè của bạn vào đây)*

---

## 4. Kiểm thử Use Case (System/Scenario Testing)

Ngoài Unit Test ở mức hàm, Use Case "Tính toán phân bổ tự động" được kiểm tra theo hướng luồng sự kiện end-to-end từ góc nhìn người dùng (tương ứng với Sequence Diagram Bài 5).

### Thiết kế Test Case Use Case từ Scenarios:

| UC Test ID | Kịch bản kiểm thử (Scenario) | Điều kiện ban đầu (Pre-conditions) | Kết quả mong đợi (Post-conditions / Output) | KQ Test |
|---|---|---|---|---|
| **UC_TC01** | Phân bổ thành công hoàn toàn bằng Tàu (Luồng cơ bản) | Hệ thống có Yêu cầu đang chờ. Các Site có đủ hàng và kịp deadline đi Tàu. | Giao diện hiện bảng kết quả phân bổ. Trạng thái Yêu cầu đổi thành "Đã xử lý". Các Dự thảo Đơn hàng (Tàu) được lưu. | PASSED |
| **UC_TC02** | Phân bổ kết hợp Tàu và Hàng không (Luồng thay thế 1) | Yêu cầu cần gấp. Vài Site đi Tàu bị trễ deadline, nhưng đi Hàng không kịp. | Kết quả hiển thị cả Site đi "Tàu" và Site đi "Hàng không". Tạo dự thảo tương ứng. | PASSED |
| **UC_TC03** | Cảnh báo thiếu hàng (Luồng thay thế 2) | Yêu cầu có số lượng cực lớn, vượt quá tổng tồn kho thực tế của tất cả các Site. | Hiện Popup cảnh báo: "Đã xảy ra thiếu hàng". Bảng kết quả bôi đỏ dòng bị thiếu. Không tạo đơn hàng cho phần bị thiếu. | PASSED |
