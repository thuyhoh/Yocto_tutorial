# Devtool

**`devtool`** là một công cụ dòng lệnh (command-line tool) chính thức trong **Yocto Project**, được thiết kế để giúp lập trình viên phát triển, chỉnh sửa, kiểm thử và tích hợp phần mềm vào hệ điều hành Linux nhúng một cách nhanh chóng và dễ dàng.

* Kiểm tra thông tin chi tiết và các tùy chọn của từng lệnh:
```sh
devtool <cmd> --help
```

---

## Các lệnh thông dụng

### 1. Tạo recipe mới
Tự động phân tích mã nguồn (Git, local, tarball) để sinh ra file recipe `.bb` trong `workspace`.
```sh
devtool add [<option>] <recipe-name> <source-code>
```
* *Ví dụ:* `devtool add myapp https://github.com/user/myapp.git -B main`

### 2. Build recipe
Biên dịch riêng lẻ recipe đang nằm trong `workspace` (nhanh hơn nhiều so với chạy `bitbake` cả image).
```sh
devtool build <recipe-name>
```

### 3. Deploy lên thiết bị đích (Target)
Đẩy file đã build (binary, thư viện...) từ máy host thẳng lên board/QEMU qua SSH để test nhanh mà không cần flash lại image.
```sh
devtool deploy-target <recipe-name> <username>@<ip>
```
* *Ví dụ:* `devtool deploy-target myapp root@192.168.7.2`

### 4. Gỡ bỏ khỏi thiết bị đích (Undeploy)
Xóa các file đã được đẩy lên thiết bị đích bằng lệnh `deploy-target` trước đó.
```sh
devtool undeploy-target <recipe-name> <username>@<ip>
```

### 5. Xuất recipe/thay đổi vào layer (Export to layer)
Chuyển file `.bb` (hoặc tạo `.bbappend` + `.patch`) từ `workspace` sang layer riêng của bạn và đồng thời xóa recipe khỏi `workspace`.
```sh
devtool finish <recipe-name> <~/meta-*>
```
* *Ví dụ:* `devtool finish myapp ../meta-custom`

### 6. Tạo patch cho recipe (Sửa đổi mã nguồn có sẵn)
* **Quy trình chuẩn:**
```text
devtool modify <recipe>
   => Chỉnh sửa mã nguồn trong workspace/sources/<recipe>
   => Build lại recipe (devtool build <recipe>)
   => Test trên thiết bị đích (devtool deploy-target)
   => Commit thay đổi bằng Git (git add . && git commit -m "...")
   => Xuất patch vào layer (devtool finish <recipe> <path-to-layer>)
```
* *Lưu ý:* `devtool` chỉ xuất phần code khác biệt thành file `.patch` (kèm `.bbappend`), **không** copy toàn bộ mã nguồn vào layer.

### 7. Nâng cấp phiên bản recipe (Upgrade)
Hỗ trợ nâng cấp một recipe có sẵn lên phiên bản mới (tự động cập nhật `PV`, `SRCREV` và thử áp dụng lại các patch cũ).
```sh
devtool upgrade <recipe-name> -S <srcrev> -V <new-version>
```
* *Ví dụ:* `devtool upgrade curl -V 8.5.0`