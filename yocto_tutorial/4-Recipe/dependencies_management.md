# DEPENDS & Provider Selection trong Yocto Project

Tài liệu này tổng hợp đầy đủ cơ chế quản lý sự phụ thuộc (**Dependencies**) và lựa chọn nhà cung cấp/phiên bản (**Provider / Virtual Target Selection**) trong Yocto Project / BitBake.

---

## 1. Build-time dependencies (`DEPENDS`)

Khai báo những gói cần có mặt trên máy build **trong lúc biên dịch** để tạo ra file thực thi hoặc thư viện của recipe hiện tại.

* **Mục đích:** Cung cấp file header (`.h`), thư viện tĩnh/động (`.a`, `.so`), file `.pc` (`pkg-config`), hoặc các công cụ sinh code chạy trên máy host (`-native`).
* **Cách BitBake xử lý:** Đảm bảo các gói trong `DEPENDS` hoàn tất task `do_populate_sysroot` trước khi recipe hiện tại chạy `do_configure` và `do_compile`, sau đó nạp vào thư mục `recipe-sysroot/`.
* **Ví dụ:**
  ```bitbake
  # Thư viện cho thiết bị đích (target)
  DEPENDS = "curl openssl"

  # Công cụ chạy trên máy host (thêm hậu tố -native)
  DEPENDS += "pkgconfig-native protobuf-native"

  # Mở rộng trong file .bbappend (luôn có dấu cách ở đầu chuỗi!)
  DEPENDS:append = " zlib"
  ```

---

## 2. Run-time dependencies (`RDEPENDS:${PN}`)

Khai báo những gói không cần thiết để biên dịch, nhưng **bắt buộc phải có mặt trên rootfs của thiết bị đích (board)** để phần mềm của bạn chạy được.

* **Mục đích:** Cung cấp trình thông dịch (`bash`, `python3`), module Python, các lệnh CLI gọi từ code, file chứng chỉ, hoặc kernel module.
* **Cách BitBake xử lý:** Đưa các gói trong `RDEPENDS:${PN}` vào rootfs của image cuối cùng mỗi khi gói `${PN}` của bạn được cài đặt.
* **Ví dụ:**
  ```bitbake
  RDEPENDS:${PN} = "bash python3-core python3-requests"

  # Mở rộng trong file .bbappend (lưu ý khoảng trắng đầu chuỗi)
  RDEPENDS:${PN}:append = " ca-certificates"
  ```
* **Lưu ý về bản Yocto cũ:** Trước bản Kirkstone (4.0), dùng dấu gạch dưới `RDEPENDS_${PN}` thay vì `RDEPENDS:${PN}`.

### Cơ chế tự động nhận diện thư viện động (`shlibs`)
Nếu ứng dụng C/C++ của bạn đã khai báo thư viện động (như `curl`, `sqlite3`, `openssl`) trong `DEPENDS`, bạn **không cần** khai báo lại chúng trong `RDEPENDS:${PN}`. Sau khi `do_install`, BitBake tự quét file ELF trong `${D}` và tự động thêm các gói cung cấp `.so` tương ứng vào runtime dependency.
*(Ngoại lệ: Nếu code dùng `dlopen()` để nạp động thủ công lúc chạy, bạn vẫn phải tự thêm vào `RDEPENDS:${PN}`).*

---

## 3. So sánh nhanh `DEPENDS` vs `RDEPENDS:${PN}`

| Tiêu chí | `DEPENDS` (Build-time) | `RDEPENDS:${PN}` (Run-time) |
| :--- | :--- | :--- |
| **Thời điểm cần** | Lúc biên dịch trên máy host | Lúc chạy thực tế trên thiết bị đích |
| **Thường dùng cho** | `.h`, `.so`, `.a`, file `.pc`, tool `-native` | Script (`bash`, `python3`), lệnh CLI, config, kernel module |
| **Vị trí BitBake nạp** | `recipe-sysroot/` | `rootfs` của image cuối cùng |
| **Lỗi khi thiếu** | Lỗi lúc build (`No such file or directory`, `cannot find -l...`) | Build vẫn qua, chạy trên board báo lỗi (`command not found`, `ModuleNotFoundError`) |

---

## 4. Nhóm biến phụ thuộc lúc chạy mở rộng

Ngoài `RDEPENDS:${PN}` (bắt buộc), BitBake còn hỗ trợ các biến quan hệ gói lúc đóng gói và cài đặt vào rootfs:

| Biến | Ý nghĩa | Hành vi |
| :--- | :--- | :--- |
| **`RRECOMMENDS:${PN}`** | Phụ thuộc **khuyến nghị** | Tự cài mặc định, nhưng nếu gói không tồn tại thì build vẫn thành công. Hay dùng cho kernel module (`kernel-module-xxx`). |
| **`RSUGGESTS:${PN}`** | Phụ thuộc **gợi ý** | Không tự cài vào rootfs; chỉ hiển thị gợi ý cho package manager (`opkg`/`apt`/`dnf`). |
| **`RCONFLICTS:${PN}`** | Gói **xung đột** | Không cho phép cài đồng thời 2 gói này trên cùng một rootfs. |
| **`RREPLACES:${PN}`** | Gói **thay thế** | Kết hợp với `RCONFLICTS` để báo trình quản lý gói gỡ gói cũ và cài gói mới thay thế. |

---

## 5. Phụ thuộc nâng cao: Task-level & `PACKAGECONFIG`

### Phụ thuộc ở cấp độ Task (`[depends]` và `[rdepends]`)
Dùng khi một task cụ thể cần output từ một task khác (không chỉ dừng ở `do_populate_sysroot`):
```bitbake
# Đảm bảo bootloader hoàn thành do_deploy trước khi đóng gói image
do_image[depends] += "virtual/bootloader:do_deploy"
```

### `PACKAGECONFIG` — Quản lý Dependency có điều kiện
Gom cờ bật/tắt tính năng và các dependency tương ứng vào một chỗ:
```bitbake
# Cú pháp: [feature] = "enable_flag, disable_flag, build_deps, runtime_deps, runtime_recommends, conflict"
PACKAGECONFIG ??= "ssl"
PACKAGECONFIG[ssl] = "--enable-ssl, --disable-ssl, openssl, ca-certificates"
```
Khi tắt tính năng `"ssl"` trong `.bbappend` (`PACKAGECONFIG:remove = " ssl"`), BitBake sẽ tự động bỏ `--enable-ssl`, truyền `--disable-ssl` và không kéo theo `openssl` hay `ca-certificates`.

---

## 6. Provider / Virtual Target Selection

### `PROVIDES` (và `RPROVIDES`)
* Mặc định, mỗi recipe tự động có `PROVIDES = "${PN}"`.
* Trong thực tế có nhiều recipe khác nhau nhưng cùng làm một chức năng (ví dụ: `linux-yocto`, `linux-raspberrypi`, `linux-imx` đều là Linux Kernel). Thay vì bắt các recipe khác phải ghi cứng `DEPENDS = "linux-raspberrypi"`, Yocto dùng khái niệm **Virtual Target** (thường bắt đầu bằng `virtual/`).
* **Cách hoạt động:** Dùng `PROVIDES += "..."` bên trong file `.bb` hoặc `.bbappend` để khai báo thêm "bí danh" cho recipe đó (với runtime thì dùng `RPROVIDES:${PN} += "..."`).
  ```bitbake
  # Trong file u-boot-company_2026.01.bb
  PROVIDES += "virtual/bootloader"
  ```

### `PREFERRED_PROVIDER_<target>`
Vấn đề sẽ xảy ra khi trong dự án có **2 recipe trở lên** cùng có `PROVIDES += "virtual/bootloader"`:
* Layer `poky` có `u-boot_2026.01.bb` (cũng có `PROVIDES += "virtual/bootloader"`).
* Layer `meta-company` có `u-boot-company_2026.01.bb` (cũng có `PROVIDES += "virtual/bootloader"`).

Khi chạy `bitbake`, BitBake sẽ báo lỗi hoặc cảnh báo xung đột (`Multiple providers are available for virtual/bootloader`). Lúc này, bạn dùng `PREFERRED_PROVIDER` để chỉ định đích danh recipe muốn chọn.

* **Nơi khai báo:** Đặt trong file cấu hình máy đích (`conf/machine/<ten-board>.conf`), file distro (`conf/distro/<ten-distro>.conf`), hoặc `conf/local.conf`. **Không** đặt trong file `.bb`.
  ```bitbake
  PREFERRED_PROVIDER_virtual/bootloader = "u-boot-company"
  PREFERRED_PROVIDER_virtual/kernel = "linux-raspberrypi"
  ```

### `PREFERRED_VERSION_<recipe>`
Khác với `PREFERRED_PROVIDER` (chọn giữa các recipe khác tên), `PREFERRED_VERSION` dùng để chọn giữa các **phiên bản khác nhau của cùng một recipe**.

Mặc định, nếu trong layer tồn tại nhiều phiên bản của cùng một gói, BitBake luôn tự động chọn phiên bản cao nhất (trừ khi recipe đó đặt `DEFAULT_PREFERENCE = "-1"`).

**Ví dụ:** Trong các layer đang tồn tại cả 3 file recipe cho OpenSSL:
* `openssl_3.0.15.bb`
* `openssl_3.2.3.bb`
* `openssl_3.4.0.bb`

Mặc định BitBake sẽ build `3.4.0`. Để ép dùng dòng `3.2.x`, thêm vào `conf/local.conf` (hoặc `conf/distro/*.conf`):
```bitbake
# Ép BitBake dùng đúng phiên bản 3.2.3
PREFERRED_VERSION_openssl = "3.2.3"

# Hoặc dùng dấu % (wildcard) để khớp với mọi bản vá nhỏ của dòng 3.2
PREFERRED_VERSION_openssl = "3.2%"
```

### Kịch bản kết hợp cả 3 biến
Giả sử `meta-myboard` có `linux-myboard_6.1.bb` và `linux-myboard_6.6.bb` (đều `PROVIDES += "virtual/kernel"`), còn `poky` có `linux-yocto_6.6.bb`:
```bitbake
# Trong conf/machine/myboard.conf
PREFERRED_PROVIDER_virtual/kernel = "linux-myboard"
PREFERRED_VERSION_linux-myboard = "6.1%"
```
Luồng xử lý của BitBake: Cần `virtual/kernel` $\rightarrow$ chọn recipe **`linux-myboard`** $\rightarrow$ chọn đúng phiên bản **`6.1%`**.

---

## 7. Bảng tóm tắt Provider & Version

| Biến | Giải quyết bài toán | Nơi khai báo | Ví dụ |
| :--- | :--- | :--- | :--- |
| **`PROVIDES`** | Khai báo gói này đại diện cho target ảo nào | `.bb` / `.bbappend` | `PROVIDES += "virtual/kernel"` |
| **`PREFERRED_PROVIDER_...`** | Chọn **recipe nào** khi nhiều recipe cùng cung cấp 1 target | `local.conf`, `machine.conf`, `distro.conf` | `PREFERRED_PROVIDER_virtual/kernel = "linux-myboard"` |
| **`PREFERRED_VERSION_...`** | Chọn **phiên bản nào** khi 1 recipe có nhiều file `.bb` | `local.conf`, `distro.conf` | `PREFERRED_VERSION_linux-myboard = "6.1%"` |

---

## 8. Lệnh kiểm tra và gỡ lỗi thực tế

```bash
# Xem giá trị cuối cùng của các biến phụ thuộc sau khi parse xong
bitbake -e <tên-recipe> | grep -E "^(DEPENDS|RDEPENDS:|RRECOMMENDS:|PROVIDES)="

# Kiểm tra recipe nào và phiên bản nào đang được BitBake chọn
bitbake-layers show-recipes <tên-recipe>

# Kiểm tra PREFERRED_PROVIDER thực tế đang áp dụng
bitbake -e virtual/kernel | grep -E "^(PN|PV|PREFERRED_PROVIDER_virtual/kernel)="

# Xuất sơ đồ phụ thuộc toàn bộ task/recipe (tạo file task-depends.dot và pn-buildlist)
bitbake -g <tên-recipe-hoặc-image>

# Mở giao diện đồ họa (Tk) để tra cứu cây phụ thuộc trực quan
bitbake -g -u taskexp <tên-recipe-hoặc-image>
```