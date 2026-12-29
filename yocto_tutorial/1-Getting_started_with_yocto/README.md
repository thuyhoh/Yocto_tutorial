# Tổng quan Kiến trúc Yocto Project & Hệ thống Build
## I. Khái niệm 
### 1. Build System trong Embedded Linux

- Trong phát triển Embedded Linux thực tế, việc biên dịch thủ công từng thành phần (Bootloader, Linux Kernel, C Library, BusyBox, và hàng trăm thư viện ứng dụng) gặp nhiều rào cản lớn:

  - **Xung đột phụ thuộc (Dependency Hell):** Các thư viện liên kết chéo với nhau và yêu cầu đúng phiên bản header/ABI tương ứng với kiến trúc đích (ví dụ: `ARMv7-A` cho BeagleBone Black).

  - **Khó tái tạo (Lack of Reproducibility):** Khó đảm bảo hai lập trình viên hoặc hệ thống CI/CD tạo ra cùng một bản firmware giống hệt nhau sau vài tháng.

  - **Khó bảo trì và cập nhật:** Việc vá lỗ hổng bảo mật (CVE) hoặc nâng cấp phiên bản một thư viện lõi đòi hỏi phải biên dịch lại toàn bộ các gói phụ thuộc phía sau.

<br>=> **Yocto Project** giải quyết bài toán này bằng cách tự động hóa toàn bộ quy trình từ mã nguồn thành một bản phân phối Linux hoàn chỉnh:

> **Fetch (Tải mã nguồn)** $\rightarrow$ **Unpack & Patch (Giải nén & Vá lỗi)** $\rightarrow$ **Configure (Cấu hình)** $\rightarrow$ **Compile (Biên dịch chéo)** $\rightarrow$ **Install (Cài đặt tạm)** $\rightarrow$ **Package (Đóng gói `.ipk`/`.deb`/`.rpm`)** $\rightarrow$ **Image Generation (Tạo RootFS & Disk Image)**.

- Yocto Project là dự án hợp tác mã nguồn mở (do Linux Foundation thành lập năm 2010) cung cấp nền tảng, công cụ và layer để xây dựng bản phân phối Linux nhúng tùy biến; luôn sinh ra các gói nhị phân (package feed) rồi lắp ghép thành rootfs.


### 2. Các thành phần cốt lõi



| Thành phần | Định dạng / Công cụ tiêu biểu | Vai trò cốt lõi |
| :--- | :--- | :--- |
|**BitBake** | `bitbake`, Python 3 | Bộ lập lịch tác vụ đọc cấu hình và công thức, phân giải phụ thuộc và thực thi tuần tự các tác vụ build (`do_fetch`, `do_compile`, `do_install`...). |
|**Metadata** | `.bb`, `.bbappend`, `.inc`, `.bbclass`, `.conf` | Tập hợp toàn bộ tệp dữ liệu đầu vào định nghĩa cách cấu hình, biên dịch và đóng gói hệ thống. |
|**Recipes** | `*.bb` | Mô tả chi tiết một gói phần mềm hoặc ảnh hệ thống: nguồn tải (`SRC_URI`), bản quyền (`LIC_FILES_CHKSUM`), phụ thuộc (`DEPENDS`, `RDEPENDS`) và quy trình cài đặt. |
|**Classes** | `*.bbclass` (`autotools`, `cmake`, `kernel`, `core-image`) | Đóng gói logic chuẩn hóa dùng chung cho nhiều công thức, kích hoạt thông qua từ khóa `inherit` hoặc `INHERIT`. |
| **Layers** | `meta-*`, `bblayers.conf`, `bitbake-layers` | Kho chứa metadata phân tách theo chức năng giúp dễ tái sử dụng, mở rộng bằng `.bbappend` và bảo trì độc lập. |
| **BSP Layer** | `conf/machine/<machine>.conf`, `MACHINE_FEATURES` | Cung cấp hỗ trợ phần cứng mục tiêu: cấu hình bo mạch, bootloader (U-Boot), nhân Linux, Device Tree và firmware. |
| **Distro Layer** | `conf/distro/<distro>.conf`, `DISTRO_FEATURES`, `TCMODE` | Quy định chính sách cấp bản phân phối: tính năng hệ thống (systemd, X11/Wayland...), toolchain và định dạng quản lý gói. |
| **OpenEmbedded-Core & Poky** | `openembedded-core`, `bitbake`, `meta-yocto`, `bitbake-setup` | `OE-Core` cung cấp công thức và class nền tảng cốt lõi; `Poky` là bản phân phối tham chiếu của Yocto Project. |
| **Downloads & Shared State Cache** | `DL_DIR`, `SSTATE_DIR` | `DL_DIR` lưu mã nguồn tải về; `SSTATE_DIR` lưu kết quả build trung gian kèm mã băm để tăng tốc các lần build lại. |
| **Sysroots** | `recipe-sysroot`, `recipe-sysroot-native` | Cô lập tệp tiêu đề (header) và thư viện giữa máy host và kiến trúc mục tiêu cho từng công thức riêng biệt. |
| **Images, Package Groups & Wic** | `core-image-*`, `packagegroup-*`, `wic` (`.wks`) | Xác định danh sách gói cài đặt, gom nhóm chức năng và tạo ảnh đĩa phân vùng hoàn chỉnh sẵn sàng nạp lên thiết bị. |
| **SDK & `devtool`** | `populate_sdk`, `meta-toolchain`, `devtool` | Cung cấp chuỗi công cụ biên dịch chéo độc lập để phát triển ứng dụng bên ngoài và quy trình tạo/sửa/nâng cấp recipe nhanh. |

### 3. Kiến trúc phân lớp (Layer Model)

Thay vì gom toàn bộ cấu hình phần cứng, hệ điều hành và ứng dụng vào một nơi, Yocto chia nhỏ dữ liệu thành các **Layer** độc lập (thường đặt tên theo tiền tố `meta-<tên-layer>`).

#### Sơ đồ phân tầng Layer chuẩn

```
+-------------------------------------------------------------------+
|  Custom / Application Layer (vd: meta-bbb-custom)                 |
|  -> Chứa ứng dụng riêng, cấu hình dịch vụ, file .bbappend         |
+-------------------------------------------------------------------+
|  Distribution Layer (vd: meta-poky)                               |
|  -> Quy định chính sách hệ thống: init manager, package format    |
+-------------------------------------------------------------------+
|  Software / Middleware Layers (vd: meta-openembedded, meta-qt6)   |
|  -> Cung cấp thư viện mở rộng: OpenCV, Python, Qt6, Mosquitto...  |
+-------------------------------------------------------------------+
|  BSP Layer (vd: meta-ti-bsp, meta-arm)                            |
|  -> Cấu hình phần cứng: MACHINE, U-Boot, Linux Kernel, Device Tree|
+-------------------------------------------------------------------+
|  OpenEmbedded-Core (meta)                                         |
|  -> Toolchain chuẩn, C library, các tiện ích Linux cơ bản         |
+-------------------------------------------------------------------+

```

#### Quy tắc hoạt động của Layer

1. **Tính kế thừa và ghi đè (Override):** Các layer xếp chồng lên nhau. Nếu hai layer cùng định nghĩa một recipe, layer có chỉ số ưu tiên (`BBFILE_PRIORITY` trong file `conf/layer.conf`) cao hơn sẽ được chọn.

2. **Mở rộng không xâm lấn (`.bbappend`):** Thay vì sửa trực tiếp mã nguồn của layer gốc (`poky` hoặc `meta-ti`), lập trình viên tạo file `.bbappend` trong custom layer để bổ sung patch, thay đổi cấu hình kernel hoặc thêm tham số biên dịch. Điều này giúp việc nâng cấp phiên bản BSP về sau không bị xung đột.

3. **Tính di động (Portability):** Khi đổi phần cứng từ BeagleBone Black sang Raspberry Pi hoặc Jetson, chỉ cần thay thế **BSP Layer** bên dưới mà vẫn giữ nguyên **Application Layer** và **Distro Layer** phía trên.

## II. Cấu trúc thư mục Build & Output (`conf/` và `tmp/`)

- Khi khởi tạo môi trường build bằng `oe-init-build-env <build-dir>`, BitBake sinh ra cấu trúc thư mục làm việc cho bản build đó. Việc nắm rõ vị trí từng thư mục giúp bạn cấu hình đúng và khoanh vùng lỗi nhanh khi build thất bại.

### 1. Thư mục `conf/` (Cấu hình)

* **`conf/bblayers.conf`:** Khai báo danh sách các layer tham gia vào quá trình build thông qua biến `BBLAYERS`. Chỉ các layer nằm trong biến này mới được BitBake quét metadata.

* **`conf/local.conf`:** Cấu hình cục bộ cho phiên build hiện tại.
#### Cấu hình local.conf
- Biến mục tiêu & bản phân phối
  - **`MACHINE`**: Chọn bo mạch hoặc kiến trúc mục tiêu tương ứng với file cấu hình machine (ví dụ beaglebone-yocto hoặc beaglebone khi dùng meta-ti)
  - **`DISTRO`**: Chọn chính sách bản phân phối (mặc định là poky)
  - **`PACKAGE_CLASSES`**: Định dạng gói nhị phân tạo ra cho rootfs/package feed (package_rpm, package_ipk, hoặc package_deb).
- Đường dẫn lưu trữ & bộ nhớ đệm
  - **`DL_DIR`**: Thư mục lưu mã nguồn và gói tải về; nên trỏ ra thư mục dùng chung ngoài build/ để tái sử dụng giữa nhiều bản build
  - **`SSTATE_DIR`**: Thư mục lưu shared state cache; nên trỏ ra thư mục dùng chung để tăng tốc biên dịch lại và chia sẻ giữa các workspace.
  - **`TMPDIR`**: Thư mục chứa file làm việc tạm, sysroot và ảnh đầu ra (mặc định ${TOPDIR}/tmp).
- Hiệu năng build & quản lý dung lượng đĩa
  - **`BB_NUMBER_THREADS`**: Số tác vụ BitBake chạy song song (thường đặt theo số nhân CPU của máy host).
  - **`PARALLEL_MAKE`**: Số tiến trình make chạy song song bên trong từng gói (thường đặt -j<số_nhân>).
  - **`BB_DISKMON_DIRS`**: Ngưỡng cảnh báo hoặc dừng build khi dung lượng đĩa trống và số inode xuống thấp.
  - **`INHERIT += "rm_work"`**: Xóa thư mục làm việc tạm trong tmp/work/ của từng recipe sau khi hoàn tất để tiết kiệm dung lượng ổ đĩa.
  - **`RM_OLD_IMAGE = "1"`**: Tự động dọn các file ảnh cũ trong thư mục deploy khi build image mới.
- Gói cài đặt & tính năng image
  - **`IMAGE_INSTALL:append`**: Thêm gói hoặc ứng dụng vào image ngay tại bản build hiện tại (luôn chừa dấu cách đầu chuỗi, ví dụ " nano htop").
  - **`EXTRA_IMAGE_FEATURES`**: Thêm tính năng cho image phục vụ phát triển hoặc gỡ lỗi (ví dụ "debug-tweaks" cho phép đăng nhập root không mật khẩu trên bản build dev).
#### Thêm layer trong conf/bblayers.conf
```
# POKY_BBLAYERS_CONF_VERSION is increased each time build/conf/bblayers.conf
# changes incompatibly
POKY_BBLAYERS_CONF_VERSION = "2"

BBPATH = "${TOPDIR}"
BBFILES ?= ""

BBLAYERS ?= " \
  # <!-- ... layer ... -->
  /home/thuy/embedded/embedded_linux/yocto/poky/meta-openembedded/meta-oe \
  /home/thuy/embedded/embedded_linux/yocto/poky/meta-arm/meta-arm-toolchain \
  /home/thuy/embedded/embedded_linux/yocto/poky/meta-arm/meta-arm \
  /home/thuy/embedded/embedded_linux/yocto/poky/meta-ti/meta-ti-bsp \
  /home/thuy/embedded/embedded_linux/yocto/poky/meta-ti/meta-beagle \
  /home/thuy/embedded/embedded_linux/yocto/poky/meta-ti/meta-ti-extras \
  "
```
### 2. Thư mục `tmp/` (Không gian biên dịch & Sản phẩm đầu ra)

* **`tmp/work/<arch>/<recipe>/<version>/`:** Nơi diễn ra toàn bộ quá trình build của riêng từng gói:

  * `temp/`: Chứa script thực thi (`run.do_*`) và log chi tiết (`log.do_*`) cho từng bước — đây là nơi đầu tiên cần kiểm tra khi một recipe báo lỗi.

  * `image/`: Thư mục cài đặt tạm thời (`DEST_DIR`) của riêng gói đó trước khi đóng gói.

* **`tmp/sysroots-components/` & `<recipe>/recipe-sysroot/`:** Chứa các file header (`.h`), thư viện tĩnh/động (`.a`, `.so`) và công cụ native/target cần thiết để các gói liên kết với nhau một cách cô lập.

* **`tmp/deploy/images/<MACHINE>/`:** Nơi chứa các file thành phẩm cuối cùng để nạp lên bo mạch:

  * **Bootloader:** `MLO` (SPL) và `u-boot.img`.

  * **Kernel & Device Tree:** `zImage` và file `.dtb` (ví dụ: `am335x-boneblack.dtb`).

  * **Root Filesystem & Image:** File nén rootfs (`.tar.xz`, `.tar.bz2`) và image ghi trực tiếp ra thẻ nhớ/ổ đĩa (`.wic`, `.wic.xz`).

### 3. Cơ chế Shared State Cache (`sstate-cache`)

`sstate-cache` là cơ chế giúp Yocto tăng tốc độ biên dịch cho các lần build tiếp theo hoặc giữa nhiều thư mục build khác nhau:

1. Mỗi task trong BitBake tính toán một mã băm (checksum/signature) dựa trên mã nguồn, biến cấu hình, cờ biên dịch và phụ thuộc.

2. Nếu mã băm đã tồn tại trong `SSTATE_DIR` (và hợp lệ), BitBake bỏ qua bước biên dịch lại, giải nén trực tiếp artifact đã lưu vào `tmp/`.

3. Khi chia sẻ một `SSTATE_DIR` chung giữa các thư mục build (hoặc các nhánh lab), những gói không thay đổi đầu vào sẽ hoàn tất rất nhanh.

## III. Các lệnh BitBake cơ bản
### 1. Khởi tạo môi trường và build cơ bản
- Khởi tạo môi trường
```
source oe-init-build-env <build_dir>
```
- Build một recipe hoặc image:
```
bitbake <recipe/image>
``` 
- Build SDK / toolchain:
```
bitbake -c populate_sdk <image>
```
### 2. Làm việc với Task của Recipe
- Liệt kê các task của một recipe
```
bitbake -c listtasks <recipe>
```
- Chạy một task cụ thể
```
bitbake -c <task> <recipe>
bitbake -c <task> -f <recipe>
```
- Mở shell tương tác bên trong môi trường build của recipe (rất hữu ích khi debug code/patch)
```
bitbake -c devshell <recipe>
```
### 3. Dọn dẹp và rebuild (clean, cleansstate, cleanall)
- Xóa thư mục làm việc (work) của recipe => Muốn build lại từ đầu ở lần chạy sau nhưng giữ shared state cache
```
bitbake -c clean <recipe>
```
- Xóa work + sstate cache của recipe => Sửa recipe, .bbappend, biến cấu hình và muốn buộc rebuild sạch
```
bitbake -c cleansstate <recipe>
```
- Xóa work, sstate cache + file tải về (downloads) => File nguồn bị lỗi/hỏng hoặc muốn tải lại hoàn toàn từ đầu
```
bitbake -c cleanall <recipe>
```

### 4. Kiểm tra cấu hình, biến và phụ thuộc
- Xem giá trị biến sau khi BitBake phân giải (gồm layer, .conf, .bbappend)
```
bitbake -e <recipe> | grep "^VAR_NAME="
```
- Kiểm tra các layer đang được kích hoạt
```
bitbake-layers show-layers
```
- Liệt kê tất cả recipe và layer chứa chúng
```
bitbake-layers show-recipes
```
```
bitbake-layers show-appends <recipe>
```
```
bitbake -g <recipe>
```

### 5. Làm việc với Layer (bitbake-layers)
```
bitbake-layers create-layer <path/to/meta-\<layer>>
bitbake-layers add-layer <path/to/meta-\<layer>>
bitbake-layers remove-layer <path/to/meta-\<layer>>
bitbake-layers show-overlayed
```
### 6. Tạo và thêm Recipe tự động (recipetool)
```
recipetool create -o <recipe_name/path_to_des> <path/uri_source>
```
