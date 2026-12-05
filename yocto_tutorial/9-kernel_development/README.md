# Hướng Dẫn Cấu Hình Linux Kernel & Phát Triển Device Driver Trên Yocto Project




## Cấu hình Linux Kernel cơ bản với Menuconfig

### 1. Khái niệm cốt lõi
* **Linux Kernel:** Đóng vai trò là cầu nối trung gian giữa ứng dụng ở không gian người dùng (User Space) và phần cứng (Hardware), cung cấp các giao diện/API để truy cập GPIO, I2C, SPI, bộ nhớ,...
* **Menuconfig:** Giao diện cấu hình dựa trên menu tương tác giúp tùy chỉnh các tính năng và driver của Kernel trước khi biên dịch.

### 2. Quy trình thực hiện (Ví dụ: Kích hoạt giao diện GPIO sysfs)
1. **Chuẩn bị môi trường trên máy Host:**
   * Cài đặt gói `screen` (nếu cấu hình mở menuconfig trực tiếp trên cùng một cửa sổ terminal):
     ```bash
     sudo apt install screen
     ```
   * Sử dụng biến ảo `virtual/kernel` để BitBake tự động trỏ tới recipe kernel tương thích mới nhất của board mạch mục tiêu (ví dụ: `linux-yocto`).
2. **Khởi chạy Menuconfig:**
   ```bash
   bitbake -c menuconfig virtual/kernel
   ```
3. **Thao tác trong giao diện Menuconfig:**
   * Dùng phím mũi tên để di chuyển, `Enter` để truy cập mục con, `Esc` hai lần để quay lại, và phím `?` hoặc `H` để xem trợ giúp.
   * Phím tắt chọn cấu hình: **`Y`** (tích hợp trực tiếp vào kernel image), **`N`** (loại bỏ), **`M`** (biên dịch thành module rời `.ko`).
   * *Thao tác mẫu bật GPIO sysfs:* Vào **General setup** $\rightarrow$ bật **Prompt for development and/or incomplete code/drivers (Expert mode)** $\rightarrow$ quay lại vào **Device Drivers** $\rightarrow$ **GPIO Support** $\rightarrow$ nhấn `Y` tại mục **`/sys/class/gpio/... (sysfs interface)`** $\rightarrow$ chọn **Save** và **Exit**.
4. **Biên dịch lại Image và kiểm tra:**
   ```bash
   bitbake core-image-full-cmdline
   ```
   * Sau khi nạp image lên thiết bị mục tiêu (như BeagleBone Black), kiểm tra thư mục `/sys/class/` sẽ thấy xuất hiện thư mục `gpio`.

> **Lưu ý quan trọng:** Mọi thay đổi thực hiện trực tiếp qua `menuconfig` chỉ mang tính tạm thời trong thư mục build. Nếu chạy lệnh dọn dẹp (`cleansstate`), toàn bộ cấu hình này sẽ bị mất.

---

## Bài 27: Lưu cấu hình Kernel vĩnh viễn với `defconfig` (`savedefconfig`)

### 1. Mục đích
Lưu trữ toàn bộ cấu hình Kernel đã tùy chỉnh thành một tệp chuẩn (`defconfig`) bên trong custom meta-layer của dự án để Yocto tự động áp dụng lại sau mỗi lần làm sạch bộ nhớ đệm (`sstate-cache`).

### 2. Quy trình thực hiện
1. **Tạo cấu trúc thư mục trong Custom Layer (ví dụ `meta-mylayer`):**
   ```text
   meta-mylayer/
   └── recipes-kernel/
       └── linux/
           ├── linux-yocto_%.bbappend   (hoặc theo phiên bản cụ thể, vd: linux-yocto_5.15.bbappend)
           └── linux-yocto/
               └── defconfig
   ```
2. **Cấu hình và xuất tệp `defconfig`:**
   * Chạy `bitbake -c menuconfig virtual/kernel`, bật các tính năng cần thiết và lưu lại (lưu vào `.config`).
   * Xuất ra tệp cấu hình tối giản `defconfig`:
     ```bash
     bitbake -c savedefconfig virtual/kernel
     ```
3. **Sao chép tệp `defconfig` vào Layer:**
   * Tệp `defconfig` được sinh ra trong thư mục làm việc tạm của kernel (thường nằm tại `tmp/work/<machine>/linux-yocto/<version>/linux-<machine>-standard-build/defconfig`).
   * Sao chép tệp này vào thư mục `meta-mylayer/recipes-kernel/linux/linux-yocto/`.
4. **Cập nhật tệp `.bbappend`:**
   ```bitbake
   FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"
   SRC_URI += "file://defconfig"
   KCONFIG_MODE = "alldefconfig"
   ```
   *(Biến `KCONFIG_MODE = "alldefconfig"` yêu cầu hệ thống giữ các thiết lập mặc định của Yocto và ghi đè bằng các tùy chỉnh từ `defconfig`)*.
5. **Kiểm tra tính bền vững:**
   * Chạy `bitbake -c cleansstate virtual/kernel` để xóa sạch cấu hình cũ.
   * Mở lại `bitbake -c menuconfig virtual/kernel` để xác nhận các thiết lập GPIO sysfs vẫn được tự động kích hoạt.

---

## Bài 28: Cấu hình Kernel theo mô-đun bằng Config Fragments (`diffconfig`)


### 1. Khái niệm & Ưu điểm
* **Config Fragment (`.cfg`):** Là các tệp văn bản nhỏ chỉ chứa *những dòng cấu hình thay đổi* so với bản gốc thay vì lưu toàn bộ hàng nghìn dòng như `defconfig`.
* **Ưu điểm:** Tính mô-đun hóa cao, dễ đọc, dễ bảo trì và dễ dàng bật/tắt từng nhóm driver riêng biệt.
* **Độ ưu tiên:** Config Fragments có **độ ưu tiên cao nhất**. Nếu có xung đột giữa `defconfig` và tệp `.cfg`, giá trị trong tệp `.cfg` sẽ ghi đè lên `defconfig`.

### 2. Quy trình thực hiện
1. **Tạo thay đổi và xuất Fragment:**
   * Chạy `bitbake -c menuconfig virtual/kernel`, chỉnh sửa các tùy chọn mong muốn và lưu lại.
   * Chạy lệnh `diffconfig` để tạo tệp chênh lệch:
     ```bash
     bitbake -c diffconfig virtual/kernel
     ```
   * Lệnh này sẽ tạo ra một tệp `fragment.cfg` trong thư mục làm việc của kernel (`tmp/work/.../linux-yocto/.../`).
2. **Đổi tên và đưa vào Layer:**
   * Sao chép `fragment.cfg` vào thư mục `meta-mylayer/recipes-kernel/linux/linux-yocto/` và đổi tên gợi nhớ (dùng dấu gạch nối `-`, đuôi `.cfg`, ví dụ: `gpio-sysfs.cfg`).
   * Nội dung bên trong tệp chỉ chứa các dòng cấu hình cụ thể:
     ```ini
     CONFIG_EXPERT=y
     CONFIG_GPIO_SYSFS=y
     ```
3. **Khai báo trong tệp `.bbappend`:**
   ```bitbake
   FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"
   SRC_URI += "file://gpio-sysfs.cfg"
   ```
4. **Xác minh:** Chạy `bitbake -c cleansstate virtual/kernel` và kiểm tra lại qua `menuconfig` để đảm bảo fragment đã được nạp chính xác.

---

## Bài 29: Phát triển Out-of-Tree Kernel Module

### 1. Khái niệm
* **Out-of-Tree Kernel Module:** Là các trình điều khiển (driver) được biên dịch bên ngoài cây mã nguồn chính của Linux Kernel.
* Sau khi biên dịch, nó tạo ra tệp đối tượng kernel (`.ko`) nằm trong Root Filesystem (tại `/lib/modules/<kernel-version>/extra/`) thay vì nhúng cứng vào tệp ảnh kernel (`zImage`/`uImage`), cho phép nạp (`modprobe`) hoặc gỡ (`rmmod`) linh hoạt khi hệ thống đang chạy.

### 2. Quy trình tích hợp trong Yocto
1. **Sử dụng mẫu từ `meta-skeleton`:**
   * Poky cung cấp sẵn mẫu module tại `meta-skeleton/recipes-kernel/hello-mod`. Sao chép thư mục này vào `meta-mylayer/recipes-kernel/`.
   * Cấu trúc thư mục gồm: `hello-mod_0.1.bb` và thư mục `files/` chứa `hello.c`, `Makefile`, `COPYING`.
2. **Cấu trúc Recipe (`.bb`):**
   * Điểm quan trọng nhất trong recipe là dòng **`inherit module`**. Class `module.bbclass` của Yocto tự động đảm nhận toàn bộ các tác vụ biên dịch (`do_compile`), cài đặt (`do_install`) và đóng gói với tiền tố `kernel-module-`.
3. **Thêm Module vào Image:**
   * Trong tệp `conf/local.conf` (hoặc tệp image recipe), thêm tên recipe vào biến cài đặt:
     ```bitbake
     IMAGE_INSTALL:append = " hello-mod"
     ```
4. **Biên dịch và kiểm thử trên thiết bị:**
   * Build image:
     ```bash
     bitbake core-image-full-cmdline
     ```
   * Trên thiết bị đích, sử dụng các lệnh quản lý module:
     * Nạp module: `modprobe hello`
     * Kiểm tra danh sách module đang chạy: `lsmod`
     * Xem thông báo log từ Kernel Space: `dmesg | tail`
     * Gỡ module: `rmmod hello`

---

## Bài 30: Xây dựng Character Device Driver (Out-of-Tree)

### 1. Khái niệm Character Device Driver
* **Character Device:** Thiết bị truyền/nhận dữ liệu theo từng luồng ký tự/byte tuần tự (như bàn phím, chuột, cổng nối tiếp), khác với Block Device (ổ cứng, thẻ nhớ truyền theo khối).
* Giao tiếp với User Space thông qua một nút thiết bị (Device Node) nằm trong thư mục `/dev/` (ví dụ: `/dev/tab-device`).

### 2. Thành phần cốt lõi của mã nguồn Driver (`tab-module.c`)
* **Cấp phát số định danh:** Sử dụng hàm cấp phát **Major Number** (định danh duy nhất cho driver) và **Minor Number** (định danh các thực thể/instance của driver), sau đó tự động tạo class và device node trong `/dev/`.
* **Cấu trúc `file_operations`:** Ánh xạ các lời gọi hệ thống từ User Space vào các hàm xử lý tương ứng trong driver:
  * `.open` / `.release`: Mở và đóng tệp thiết bị.
  * `.read`: Sử dụng hàm `copy_to_user()` để sao chép dữ liệu từ vùng đệm Kernel Space lên User Space.
  * `.write`: Sử dụng hàm `copy_from_user()` để nhận dữ liệu từ User Space ghi xuống vùng đệm Kernel Space.
* **Hàm khởi tạo và thoát:** Đăng ký bằng macro `module_init(...)` (khi `modprobe`) và `module_exit(...)` (khi `rmmod`).

### 3. Đóng gói và Kiểm thử
1. Tạo recipe (ví dụ `tab-module.bb` kế thừa `inherit module`) kèm `Makefile` tương tự Bài 29 và thêm vào `IMAGE_INSTALL:append`.
2. Sau khi nạp image và chạy `modprobe tab-module`:
   * Kiểm tra sự tồn tại của nút thiết bị:
     ```bash
     ls /dev/tab-device
     ```
   * Ghi dữ liệu từ User Space vào driver:
     ```bash
     echo "Hello Tech-A-Byte" > /dev/tab-device
     ```
   * Đọc dữ liệu từ driver ra màn hình:
     ```bash
     cat /dev/tab-device | head -n 1
     ```
   * Theo dõi quá trình gọi các hàm `open`, `write`, `read`, `release` thông qua `dmesg | tail`.

---

## Bài 31: Tích hợp Device Driver vào Mainline Linux Kernel (In-Tree)
**Nguồn video:**

### 1. Tổng quan phương pháp
Khác với Out-of-Tree (tạo tệp `.ko` rời), tích hợp In-Tree đưa mã nguồn driver trực tiếp vào bên trong cây mã nguồn của Linux Kernel. Driver sẽ hiển thị như một tùy chọn chính thức trong `menuconfig` (cho phép chọn `Y` để nhúng thẳng vào `zImage`/`uImage`, hoặc `M` để build thành module) và được quản lý dưới dạng bản vá (**Git Patch**) trong Yocto.

### 2. Quy trình thực hiện chi tiết

#### Giai đoạn 1: Chuẩn bị mã nguồn Kernel & Khởi tạo Git
1. **Làm sạch và mở môi trường mã nguồn Kernel:**
   ```bash
   bitbake -c cleansstate virtual/kernel
   bitbake -c devshell virtual/kernel
   ```
2. **Khởi tạo kho lưu trữ Git tại thư mục mã nguồn kernel** (để theo dõi thay đổi và tạo patch):
   ```bash
   git init
   git add .
   git commit -m "Initialize kernel source"
   ```

#### Giai đoạn 2: Tổ chức thư mục và cấu hình Kconfig / Makefile
3. **Tìm thư mục phân loại phù hợp:** Di chuyển vào thư mục `drivers/` và chọn thư mục cha đúng chức năng (ví dụ: `drivers/char/` cho Character Device).
4. **Tạo thư mục riêng cho Driver:**
   ```bash
   mkdir drivers/char/tab_driver
   # Sao chép tệp mã nguồn tab_driver.c vào thư mục vừa tạo
   ```
5. **Tạo tệp `Kconfig` trong thư mục driver (`drivers/char/tab_driver/Kconfig`):**
   *(Lưu ý: Phải thụt đầu dòng bằng phím **Tab** chuẩn xác trước `tristate`/`bool` và `help`)*
   ```kconfig
   config TAB_DRIVER
   	tristate "TAB Hello World Driver"
   	help
   	  Custom character device driver integrated into mainline kernel.
   ```
   *(Dùng `tristate` để hỗ trợ cả 3 tùy chọn Y/N/M trong menuconfig, hoặc `bool` nếu chỉ cần Y/N)*.
6. **Tạo tệp `Makefile` trong thư mục driver (`drivers/char/tab_driver/Makefile`):**
   ```makefile
   obj-$(CONFIG_TAB_DRIVER) += tab_driver.o
   ```
7. **Liên kết vào `Kconfig` và `Makefile` của thư mục cha (`drivers/char/`):**
   * Trong `drivers/char/Kconfig`, thêm dòng trỏ tới tệp Kconfig con:
     ```kconfig
     source "drivers/char/tab_driver/Kconfig"
     ```
   * Trong `drivers/char/Makefile`, thêm dòng trỏ tới thư mục con:
     ```makefile
     obj-$(CONFIG_TAB_DRIVER) += tab_driver/
     ```

#### Giai đoạn 3: Tạo Git Patch và tích hợp vào Yocto Layer
8. **Tạo bản vá (Patch) bằng Git:**
   ```bash
   git add drivers/char/tab_driver drivers/char/Kconfig drivers/char/Makefile
   git commit -m "Add TAB character driver"
   git format-patch HEAD~1
   ```
   Lệnh này tạo ra tệp bản vá (ví dụ: `0001-Add-TAB-character-driver.patch`). Thoát khỏi `devshell` bằng lệnh `exit`.
9. **Đưa Patch vào Custom Layer:**
   * Sao chép tệp `.patch` vào thư mục `meta-mylayer/recipes-kernel/linux/linux-yocto/`.
   * Khai báo bản vá trong tệp `linux-yocto_%.bbappend`:
     ```bitbake
     FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"
     SRC_URI += "file://0001-Add-TAB-character-driver.patch"
     ```

#### Giai đoạn 4: Kích hoạt qua Menuconfig, Build và Kiểm thử
10. **Kiểm tra và bật Driver trong Menuconfig:**
    * Chạy `bitbake -c cleansstate virtual/kernel` và mở `bitbake -c menuconfig virtual/kernel`.
    * Điều hướng tới **Device Drivers** $\rightarrow$ **Character devices**, chọn **`<*> TAB Hello World Driver`** (nhấn `Y` để nhúng thẳng vào nhân). Lưu và thoát.
11. **Biên dịch toàn bộ Image:**
    ```bash
    bitbake core-image-full-cmdline
    ```
12. **Kiểm thử trên phần cứng thực tế:**
    * Khởi động board mạch với image mới. Vì driver đã được nhúng trực tiếp vào kernel nên không cần chạy `modprobe`.
    * Kiểm tra log khởi động bằng `dmesg | grep -i insert` sẽ thấy driver đã tự động nạp lúc boot, đồng thời nút thiết bị `/dev/tab-device` đã sẵn sàng để đọc/ghi bằng `echo` và `cat`.