# Bài làm CinemaBox – Database + Backend

Họ tên:
Mã sinh viên:
Lớp:

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [X] I1  - [X] I2  - [X] I3  - [X] Endpoint GET /api/bookings/{id}
- [X] F1  - [X] F2  - [X] F3  - [X] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Đã sử dụng khóa pessimistic write trên dòng suất chiếu bằng `PESSIMISTIC_WRITE` trong repository và đọc lại `availableSeats` bên trong transaction. Mỗi request đặt vé lần lượt giữ khóa suất chiếu, kiểm tra ghế vừa trước thanh toán rồi mới trừ ghế. Cách này kiểm chứng bằng test 15 luồng cùng đặt vé suất chiếu còn 10 ghế: đúng 10 request thành công và 5 request trả 409, không có ghế âm.

(2–5 câu: chọn cách nào, vì sao, đã kiểm chứng bằng gì)

### Cách bạn hoàn tác khi thanh toán lỗi

Luồng đặt vé được đặt trong `@Transactional`. Vé chỉ được tạo sau khi `PaymentGateway.charge()` trả thành công và ghế chỉ trừ sau khi lưu vé. Nếu cổng ném `PaymentFailedException`, runtime transaction được rollback; vé chưa lưu và ghế không đổi. Test đã kiểm chứng số ghế và số vé CONFIRMED trước/sau khi thanh toán bị từ chối.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- `BookingApiTest.thanhToanTuChoiThiRollbackVeVaSoGhe`: thanh toán > 1.000.000 đồng phải trả 402 và không thay đổi ghế/vé.
- `BookingApiTest.soLuongVuotGioiHanKhongTaoVe`: quantity = 9 phải trả 400 VALIDATION_FAILED và không tạo vé.
- `BookingApiTest.datVeDongThoiKhongBanVuotSoGhe`: 15 luồng đặt vé suất còn 10 ghế phải có đúng 10 vé thành công, 5 vé bị từ chối và ghế còn lại bằng 0.
- `TuKiemTraTest.apiMauTraVePhim`: môi trường và API mẫu hoạt động.
- `TuKiemTraTest.loiKhongTimThayDungDinhDangChung`: lỗi 404 có định dạng chung.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Thiết kế cách xử lý đặt vé đồng thời, rollback thanh toán và các lỗi API | Khóa pessimistic trên suất chiếu, `@Transactional`, tạo DTO, thêm test nhiều luồng và cập nhật ràng buộc CSDL | Giữ khóa suất chiếu, transaction và DTO; sửa test để kiểm chứng số ghế/vé thực tế; thêm ràng buộc CHECK ghế không âm |
| 2 | Cách kiểm chứng thanh toán bị từ chối không làm thay đổi dữ liệu | Viết test đọc số ghế và số vé CONFIRMED trước/sau request, chọn trường hợp amount > 1.000.000 đồng | Giữ quyết định; đã kiểm chứng test riêng bằng booking suất 14, quantity 8 |
| 3 | Cách kiểm chứng không bán vượt trong nhiều luồng | Tạo 15 luồng đặt vé suất còn 10 ghế, dùng latch/ExecutorService và so sánh 201/409 | Giữ test và tối giản theo `ExecutorService`; đã chạy Gradle test để kiểm chứng |
