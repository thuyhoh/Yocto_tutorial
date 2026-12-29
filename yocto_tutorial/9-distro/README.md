# Custom Distribution (Distro)

## 1. Distro là gì và tại sao cần tạo Distro riêng?

Trong Yocto Project, **Distro** (viết tắt của *Distribution*) là tập hợp các cấu hình **phần mềm cấp toàn hệ thống** định hình bản Linux bạn sẽ build ra (dùng `systemd` hay `sysvinit`, thư viện C là `glibc` hay `musl`, định dạng gói `.rpm`/`.ipk`/`.deb`, bật/tắt tính năng Wi-Fi, Bluetooth, X11, Wayland, tên OS, phiên bản...).

### Tại sao không nên dùng mặc định `Poky` cho sản phẩm thật?
* Khi build mà không thay đổi metadata của distro, Yocto mặc định dùng **Poky** (`DISTRO = "poky"`, nằm tại `meta-poky/conf/distro/poky.conf`).
* **Poky chỉ là bản phân phối tham khảo (reference distribution)** để thử nghiệm và phát triển.
* Nó bật sẵn rất nhiều tính năng phần cứng và phần mềm $\rightarrow$ dung lượng nặng và **bề mặt tấn công (attack surface) rất lớn**, không an toàn cho sản phẩm thương mại (production).
* Tạo Distro riêng giúp bạn kiểm soát sâu các lựa chọn gói (`package alternatives`), tùy chọn biên dịch (`compile-time options`), và dễ tái tạo bản build trên nhiều máy khác nhau (**reproducible builds**).

---

## 2. Tạo Custom Distribution trong Yocto

### Bước 1: Tạo một Layer riêng cho Distro
Tách biệt toàn bộ metadata và cấu hình của distro khỏi `local.conf` để dễ quản lý bằng Git và chia sẻ giữa các máy build.

```bash
bitbake-layers create-layer ../meta-mydistro
bitbake-layers add-layer ../meta-mydistro
```

### Bước 2: Tạo file cấu hình Distro (`conf/distro/<tên>.conf`)
Tạo thư mục `conf/distro/` và file `.conf` bên trong layer vừa tạo:

```text
meta-mydistro/conf/distro/mydistro.conf
```

* Có thể tham khảo `conf/distro/defaultsetup.conf` (từ OE-Core, tối giản nhất — khuyên dùng cho production) hoặc `conf/distro/poky.conf` (từ `meta-poky`, dễ kế thừa nhanh) bằng lệnh `require`.
* Có thể tách nhỏ các phần cấu hình (như khóa phiên bản gói phần mềm) vào thư mục `conf/distro/include/` rồi dùng `require` để nhúng vào file chính.



### Bước 3: Khai báo các biến bổ sung (Miscellaneous Variables)
Đưa các biến cấu hình toàn hệ thống từ `local.conf` vào trong `mydistro.conf` để áp dụng mặc định hoặc bắt buộc cho mọi bản build sử dụng distro này (ví dụ: `INIT_MANAGER`, `PACKAGE_CLASSES`, `MAINTAINER`, `PREFERRED_VERSION`, `PREFERRED_PROVIDER`, `DISTRO_FEATURES`...).

### Bước 4: Trỏ biến `DISTRO` trong `local.conf` tới Distro mới
Mở file `conf/local.conf` trong **thư mục Build** và đặt tên khớp với tên file `.conf` (bỏ đuôi `.conf`):

```bitbake
DISTRO = "mydistro"
```

**Kiểm tra bằng dòng lệnh BitBake:**
```bash
bitbake -e | grep -E "^DISTRO=|^DISTRO_NAME=|^DISTRO_VERSION="
```

**Kiểm tra trực tiếp trên thiết bị sau khi nạp:**
```bash
cat /etc/os-release
```

### Bước 5: Bổ sung các thành phần riêng vào Layer (nếu cần)
* **Recipe cài đặt file cấu hình riêng:** Đóng gói các file cấu hình hệ thống đặc thù (mạng, phân quyền, thông tin phiên bản...) vào rootfs.
* **File `.bbappend`:** Tùy chỉnh các recipe có sẵn mà không cần sửa trực tiếp vào layer gốc.
* **Image recipe riêng:** Định nghĩa danh sách gói phần mềm đặc thù cho sản phẩm.
* **Đổi màn hình khởi động (`psplash`):** Dùng file `.bbappend` cho `psplash` cùng biến `SPLASH_IMAGES` để gắn logo thương hiệu riêng.

---

## 3. Tạo distro từ Pok

Nếu chọn cách copy cấu hình Poky từ `meta-poky` sang layer riêng thay vì viết từ đầu, cần lưu ý 3 việc:
1. **Đổi toàn bộ tham chiếu tới Poky:** Đổi tên thư mục và cú pháp override (ví dụ `:poky`) sang tên distro mới (ví dụ `:mydistro`).
2. **Xóa các biến thể không dùng:** Xóa bỏ `poky-tiny`, `poky-altcfg`, `poky-bleeding` và mọi tham chiếu liên quan nếu không sử dụng.
3. **Rà soát và cắt giảm:** Đánh giá lại từng tùy chọn cấu hình để tắt bớt các tính năng dư thừa không cần thiết cho sản phẩm.

---

## 4. Tổng hợp các biến quan trọng trong file cấu hình Distro

### Nhóm định danh (Bắt buộc & Cơ bản)
* **`DISTRO`**: Tên ngắn của distro (bắt buộc khớp với tên file `.conf`).
* **`DISTRO_NAME`**: Tên đầy đủ, mang tính mô tả (hiển thị trong `/etc/os-release`).
* **`DISTRO_VERSION`**: Số phiên bản của distro (ví dụ: `"1.0.0"`).
* **`DISTRO_CODENAME`**: Tên mã nhánh phát hành (ví dụ: `"scarthgap"`, `"kirkstone"`).
* **`MAINTAINER`**: Email hoặc thông tin người/nhóm bảo trì.

### Nhóm tính năng & Hệ thống lõi
* **`DISTRO_FEATURES`**: Bật/tắt các tính năng cốt lõi trên toàn hệ thống (`systemd`, `wifi`, `bluetooth`, `wayland`, `x11`, `opengl`, `ipv6`, `pam`...). Thường dùng với `:append` hoặc `:remove`.
* **`INIT_MANAGER`**: Chọn trình quản lý khởi động PID 1 (`"systemd"`, `"sysvinit"`, hoặc `"mdev-busybox"`).
* **`TCLIBC`**: Chọn thư viện C chuẩn (`"glibc"` hoặc `"musl"`).
* **`VIRTUAL-RUNTIME_init_manager`** / **`VIRTUAL-RUNTIME_login_manager`**: Chỉ định gói cụ thể cho khởi động/đăng nhập ở mức thấp.

### Nhóm quản lý gói phần mềm (Package Management)
* **`PACKAGE_CLASSES`**: Định dạng gói đầu ra (`"package_rpm"`, `"package_ipk"`, `"package_deb"`).
* **`DISTRO_EXTRA_RDEPENDS`**: Các gói **bắt buộc cài sẵn** vào mọi image dùng distro này.
* **`DISTRO_EXTRA_RRECOMMENDS`**: Các gói **khuyến nghị cài thêm** (nếu lỗi/thiếu vẫn tiếp tục build).

### Nhóm khóa phiên bản & Chọn nhà cung cấp
* **`PREFERRED_VERSION_<tên-gói>`**: Ép toàn hệ thống dùng phiên bản cụ thể (ví dụ: `PREFERRED_VERSION_linux-yocto = "6.6%"`).
* **`PREFERRED_PROVIDER_virtual/<tên>`**: Chọn một gói duy nhất khi có nhiều recipe cùng cung cấp một chức năng ảo.

### Nhóm khác
* **`SANITY_TESTED_DISTROS`**: Danh sách các bản Linux máy host đã kiểm chứng build ổn định.
* **`SKIP_RECIPE[<tên-recipe>]`**: Chặn không cho phép build một số recipe/image không phù hợp (ví dụ cách `poky-tiny` chặn các image nặng).
* **`EXTRA_IMAGE_FEATURES`** / **`IMAGE_FEATURES`**: Có thể đưa từ `local.conf` vào để áp dụng chung cho mọi image.