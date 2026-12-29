# Trạng thái bản build DonutBuilder 0.5.1

- Đã cập nhật `mod_version=0.5.1` để khớp tên beta.
- Đã thêm GitHub Actions workflow dùng Java 21 và Gradle 9.2.1.
- Workflow chạy `clean smokeTest build` và tải JAR lên dưới dạng Actions artifact.

## Giới hạn chưa được giải quyết

- Chưa chạy được Gradle build trong môi trường hiện tại; không tuyên bố đã có JAR.
- `LitematicaRuntimeBridge` hiện chỉ dò mod và thử đọc tên placement; `getPendingTargets` luôn trả danh sách rỗng.
- Chưa có adapter inventory/world, transform schematic-to-world, resolver block support/orientation, executor đặt block hoặc xác nhận server.
- Auto Build không được nối vào client tick và không thể tự xây trong game.
- `fabric.mod.json` và mã nguồn vẫn phụ thuộc Fabric API; do đó hiện chưa đáp ứng yêu cầu chỉ cài Litematica, MaLiLib và DonutBuilder.

## Cách lấy JAR bằng GitHub Actions

1. Tạo repository GitHub và tải toàn bộ nội dung thư mục dự án lên (bao gồm `.github/workflows/build.yml`).
2. Mở tab Actions, chọn `Build DonutBuilder`, bấm `Run workflow`.
3. Chỉ khi workflow xanh, tải artifact `DonutBuilder-...` và lấy JAR bên trong.
4. Nếu workflow đỏ, mở log và xử lý lỗi trước khi cài vào Minecraft.

JAR tạo ra từ workflow này vẫn chỉ là bản source milestone có UI/planning; không phải Auto Builder hoàn chỉnh.
