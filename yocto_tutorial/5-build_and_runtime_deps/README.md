# Quản lý Phụ thuộc, Tên thay thế và Xung đột gói trong Yocto (Video 12–17)


## 1. Tổng quan: Build-time vs. Runtime

Trong Yocto Project / BitBake, việc quản lý mối quan hệ giữa các gói phần mềm được chia làm hai nhóm rõ rệt dựa theo thời điểm chúng phát huy tác dụng:

* **Build-time (Lúc biên dịch/liên kết):** Xảy ra trên máy host trong quá trình BitBake chạy các tác vụ `do_configure`, `do_compile`. Các biến thuộc nhóm này áp dụng ở cấp độ **recipe** (tên tệp `.bb`), không có hậu tố tên gói.
* **Runtime (Lúc cài đặt vào rootfs và chạy trên thiết bị đích):** Xảy ra khi đóng gói, tạo root filesystem và vận hành trên target (như BeagleBone Black hoặc QEMU). Các biến thuộc nhóm này thường bắt đầu bằng chữ **`R`** và áp dụng ở cấp độ **package**, bắt buộc đi kèm hậu tố tên gói (ví dụ `:${PN}`).

| Đặc điểm | Build-time | Runtime |
| :--- | :--- | :--- |
| **Khai báo phụ thuộc** | `DEPENDS = "<ten-recipe>"` | `RDEPENDS:${PN} = "<ten-package>"` |
| **Khai báo tên thay thế (Alias)** | `PROVIDES = "<ten-ao-build>"` | `RPROVIDES:${PN} = "<ten-ao-runtime>"` |
| **Giải quyết trùng / xung đột** | `PREFERRED_PROVIDER_<ten> = "<recipe>"` | `RCONFLICTS:${PN} = "<goi-xung-dot>"` |
| **Chọn phiên bản ưu tiên** | `PREFERRED_VERSION_<recipe> = "<phien-ban>"` | *(Quản lý qua ràng buộc phiên bản trong gói)* |
| **Tự động đưa vào rootfs?** | **Không** (chỉ đưa vào `recipe-sysroot`) | **Có** (nếu gói chính được cài vào image) |

---

## 2. Nhóm biến Runtime 

### 2.1. `RDEPENDS` — Phụ thuộc lúc chạy
Khai báo các **package** bắt buộc phải có mặt trên hệ thống đích để gói hiện tại có thể thực thi (ví dụ: một script shell dùng `#!/bin/bash` cần gói `bash` trên target). Khi gói chính được thêm vào `IMAGE_INSTALL`, BitBake sẽ tự động kéo theo các gói nằm trong `RDEPENDS`.

```bitbake
# Script check-status.sh cần trình thông dịch bash khi chạy trên target
RDEPENDS:${PN} = "bash"
```

### 2.2. `RPROVIDES` — Đặt tên thay thế lúc chạy 
Gán thêm một hoặc nhiều tên gọi thay thế (alias) hoặc tên tính năng ảo cho một package ở thời điểm runtime. Điều này giúp `RDEPENDS` ở các recipe khác hoặc `IMAGE_INSTALL` có thể tham chiếu tới một tên chức năng chung thay vì khóa cứng tên recipe cụ thể.

* **Trong recipe cung cấp (`bbb-uart-helper_1.0.bb`):**
  ```bitbake
  # Gán bí danh runtime "serial-helper" cho gói chính ${PN}
  RPROVIDES:${PN} = "serial-helper"
  ```
* **Trong recipe sử dụng (`telemetry-app_1.0.bb`):**
  ```bitbake
  # BitBake sẽ tự động ánh xạ "serial-helper" về gói bbb-uart-helper
  RDEPENDS:${PN} = "serial-helper"
  ```

### 2.3. `RCONFLICTS` — Quản lý xung đột gói lúc chạy 
Khai báo danh sách các package không thể cùng tồn tại trên một rootfs (do dùng chung tài nguyên, cổng mạng, hoặc ghi đè tệp cấu hình). Nếu cả hai gói xung đột cùng được đưa vào image, BitBake sẽ dừng quá trình tạo rootfs và báo lỗi.

Có thể liệt kê nhiều gói cách nhau bởi dấu cách và kèm theo điều kiện so sánh phiên bản trong ngoặc đơn (`=`, `<=`, `>=`, `<`, `>`):

```bitbake
# Cấm cài chung với gói net-daemon-legacy ở mọi phiên bản
RCONFLICTS:${PN} = "net-daemon-legacy"

# Chỉ báo xung đột nếu gói old-logger có phiên bản nhỏ hơn hoặc bằng 1.2
RCONFLICTS:${PN} = "old-logger (<= 1.2)"
```

---

## 3. Nhóm biến Build-time

### 3.1. `DEPENDS` — Phụ thuộc lúc biên dịch (Video 14)
Khai báo các **recipe** cần được build trước và cài đặt header/thư viện (như thư viện tĩnh `.a` hoặc thư viện động `.so`) vào thư mục `recipe-sysroot` trước khi recipe hiện tại biên dịch.

* **Ví dụ thực tế (từ Video 14):**
  1. Recipe `add.bb` biên dịch `mathlib.c` thành thư viện tĩnh `libmath.a` và cài vào `${libdir}`.
  2. Recipe `calculator.bb` cần liên kết với `-lmath` lúc biên dịch nên khai báo:
     ```bitbake
     DEPENDS = "add"
     ```
  3. **Lưu ý quan trọng:** Nếu bạn chỉ thêm `calculator` vào `IMAGE_INSTALL` mà không thêm `add`, chương trình `calculator` vẫn chạy bình thường trên target (vì đã liên kết tĩnh `libmath.a`), nhưng tệp thực thi của `add` sẽ **không** xuất hiện trên rootfs.

### 3.2. `PROVIDES` — Đặt tên thay thế lúc biên dịch (Video 15)
Khai báo tên thay thế (alias) hoặc tên giao diện chức năng cho một **recipe** ở mức build-time, giúp khớp với biến `DEPENDS` của các recipe khác.

* **Trong recipe cung cấp (`add.bb`):**
  ```bitbake
  PROVIDES = "libmath"
  ```
* **Trong recipe tiêu thụ (`calculator.bb`):**
  ```bitbake
  # Tham chiếu qua tên đại diện thay vì tên recipe gốc "add"
  DEPENDS = "libmath"
  ```

---

## 4. Xử lý trùng nhà cung cấp & Chọn phiên bản 

### 4.1. `PREFERRED_PROVIDER` — Chọn nhà cung cấp ưu tiên (Video 16)
Khi có **hai hoặc nhiều recipe** cùng khai báo `PROVIDES` cho một tên chung (ví dụ cả `add.bb` và `subtract.bb` đều có `PROVIDES = "libmath"`), BitBake sẽ đưa ra thông báo trùng lặp và mặc định chọn recipe đầu tiên nó tìm thấy.

Để ép BitBake sử dụng đúng recipe mong muốn (ví dụ `subtract` có chứa hàm nhân `multiply` mà `add` không có), hãy khai báo trong tệp cấu hình (như `conf/local.conf` hoặc cấu hình machine/distro):

```bitbake
# Cú pháp: PREFERRED_PROVIDER_<tên_được_cung_cấp> = "<tên_recipe_ưu_tiên>"
PREFERRED_PROVIDER_libmath = "subtract"
```

### 4.2. `PREFERRED_VERSION` — Chọn phiên bản recipe ưu tiên 
Khi tồn tại **nhiều phiên bản** của cùng một recipe trong các layer (ví dụ `add_1.0.bb` và `add_1.2.bb`), BitBake mặc định chọn phiên bản cao nhất (`1.2`). Để chỉ định phiên bản cụ thể, dùng `PREFERRED_VERSION`:

```bitbake
# Cú pháp: PREFERRED_VERSION_<tên_recipe> = "<phiên_bản>"
PREFERRED_VERSION_add = "1.0"

# Có thể dùng ký tự đại diện (%) ở cuối để lấy bản mới nhất trong một nhánh phiên bản
PREFERRED_VERSION_add = "1.2.%"
```

