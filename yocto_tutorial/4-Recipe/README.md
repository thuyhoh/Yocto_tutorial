# Recipe
## I. Giới thiệu chung 
- Trong Yocto Project, recipe (công thức, file có đuôi .bb) là một tệp định nghĩa chi tiết cách BitBake tải về, giải nén, vá lỗi (patch), cấu hình, biên dịch, đóng gói và cài đặt một phần mềm, thư viện, kernel module hoặc image vào hệ thống Linux nhúng đích.

- Một phần mềm mã nguồn mở khi đưa lên board nhúng (như BeagleBone Black) không chỉ gồm một lệnh gcc đơn lẻ. Recipe chuẩn hóa toàn bộ vòng đời build của gói đó:
    - Nguồn gốc (SRC_URI): Lấy mã nguồn từ Git, tarball (.tar.gz), file local, hoặc patch.

    - Phụ thuộc (DEPENDS, RDEPENDS): Xác định các gói cần có lúc build hoặc lúc chạy trên target.

    - Cách build (inherit): Chọn hệ thống build phù hợp như cmake, autotools, meson, module (kernel module), hoặc tự định nghĩa các task (do_configure, do_compile, do_install).

    - Đóng gói (PACKAGES, FILES): Chia sản phẩm sau khi build thành các package nhỏ (ví dụ: package chính, -dev header, -dbg debug symbols) để đưa vào rootfs.

    - Siêu dữ liệu (SUMMARY, LICENSE, LIC_FILES_CHKSUM, PV): Ghi thông tin mô tả, giấy phép bắt buộc kiểm tra checksum, và phiên bản.

## II. Cấu trúc cơ bản của một file .bb

- Quy ước tên tệp: <recipename>_<version>.bb (ví dụ bash_5.1.bb)
- một recipe thành 3 khối logic rõ ràng: The header (what/who), The sources (where), và The tasks (how)
### 1. The header (Mô tả & Bản quyền)

- **`SUMMARY / DESCRIPTION`**: Mô tả ngắn gọn và chi tiết chức năng của gói.

- **`LICENSE`** Khai báo loại giấy phép (ví dụ MIT, Apache-2.0, GPL-2.0-only, CLOSED).

- **`LIC_FILES_CHKSUM`**: Đường dẫn tới file license kèm mã hash (như md5=...) để BitBake kiểm tra tính toàn vẹn của văn bản bản quyền.

- **`PV / PR`**: Phiên bản phần mềm (thường suy ra từ tên file .bb) và revision của recipe.

### B. The Sources & Dependencies (Nguồn mã & Phụ thuộc)

- **`SRC_URI`**: Khai báo nguồn đầu vào theo cú pháp scheme://url;param1;param2

    - file://...: Tệp cục bộ, BitBake tìm theo thứ tự ưu tiên trong biến FILESPATH (kết hợp ${BP}, ${BPN}, files/ cùng FILESOVERRIDES từ phải sang trái như arm:armv7a:ti-soc:ti33x:beaglebone:poky). Các tệp .patch hoặc .diff sẽ được tự động áp dụng trong task do_patch theo thứ tự liệt kê

    - https://... / http://...: Bắt buộc đi kèm SRC_URI[sha256sum] (hoặc SRC_URI[<name>.sha256sum] nếu có nhiều tệp)

    - git://...;protocol=https;branch=<branch>: Bắt buộc đi kèm SRCREV là mã commit hash cụ thể (không dùng tag để đảm bảo khả năng build offline và tái lập)

- **`DEPENDS`**: Phụ thuộc lúc biên dịch (tạo quan hệ giữa do_prepare_recipe_sysroot của recipe hiện tại với do_populate_sysroot của thư viện cần dùng)


- **`RDEPENDS:${PN}`**: Phụ thuộc lúc chạy trên target (gắn theo tên gói cụ thể, hỗ trợ toán tử so sánh phiên bản như >= 1.2)


### Kế thừa 
- **`inherit`**: Nạp .bbclass có sẵn như cmake, autotools, meson, module (kernel module), hoặc systemd.
### 4. Build task (do_*)
- Trong BitBake, mỗi task là một đơn vị thực thi (thường là hàm shell như do_compile() hoặc hàm Python) đảm nhiệm một giai đoạn cụ thể trong vòng đời xây dựng một recipe hoặc image
- Các task chuẩn: do_fetch, do_unpack, do_patch, do_configure, do_compile, do_install, do_package.
- Lệnh liệt kê task của một recipe thông qua lệnh 
```
bitbake -c listtasks <recipe>
```
- build recipe
```
bitbake <recipe>
```
- Chạy từng task riêng lẻ cho recipe thông qua
```
bitbake -c do_<task> <recipe>
```
- Đưa package của recipe vào image
```
IMAGE_INSTALL:append = " <package>"
```
#### Thứ tự và cơ chế từng task cốt lõi
> **Fetch (Tải mã nguồn)** $\rightarrow$ **Unpack & Patch (Giải nén & Vá lỗi)** $\rightarrow$ **Configure (Cấu hình)** $\rightarrow$ **Compile (Biên dịch chéo)** $\rightarrow$ **Install (Cài đặt tạm)** $\rightarrow$ **Package (Đóng gói `.ipk`/`.deb`/`.rpm`)** $\rightarrow$ **Image Generation (Tạo RootFS & Disk Image)**.

##### do_fetch
- Tải mã nguồn hoặc file khai báo trong SRC_URI về thư mục tải xuống
##### do_unpack
- Đưa dữ liệu đã fetch sang ${WORKDIR}, giải nén archive hoặc sao chép repo/file vào thư mục làm việc để chuẩn bị xử lý

```
bitbake -c do_unpack <recipe>
```
##### do_patch
- Tìm các file patch (.patch) khai báo trong SRC_URI (thường dùng SRC_URI:append hoặc nối dòng bằng \) và áp dụng thay đổi vào mã nguồn bên trong ${S}
bitbake -c do_patch <recipe>
##### do_configure
Chạy trong ${S} để bật/tắt tùy chọn build hoặc sinh cấu hình trước khi biên dịch
```
bitbake -c do_configure <recipe>
```
##### do_compile
- Chạy trong ${S} để biên dịch mã nguồn thành file thực thi hoặc thư viện/objec

##### do_install
Chạy với thư mục hiện hành là ${S}, sao chép các file cần đóng gói (như file nhị phân vừa compile) vào vùng holding area ${D} theo đúng cấu trúc thư mục đích của rootfs


<!-- 

Phần 4: Mở rộng, Tái sử dụng & Chia tách gói

Để tài liệu có giá trị tra cứu lâu dài, bạn cần tổng hợp các cơ chế mở rộng của Yocto:

    Tái sử dụng mã nguồn dùng chung:

        .inc + require / include: Tách phần metadata không phụ thuộc phiên bản ra file <app>.inc, các file <app>_<ver>.bb chỉ cần require <app>.inc (require báo lỗi nếu thiếu file, include thì bỏ qua)
        .

        .bbclass + inherit: Kế thừa logic build có sẵn (autotools, cmake, meson, kernel, module, systemd, useradd, bin_package)
        .

    Ghi đè mà không sửa layer gốc (.bbappend):

        Đặt tệp <recipe>_<version>.bbappend (hoặc dùng wildcard <recipe>_0.%.bbappend) trong meta-custom
        .

        Luôn nhớ FILESEXTRAPATHS:prepend := "${THISDIR}/files:" khi thêm patch hoặc file cấu hình mới để đường dẫn của layer mình được ưu tiên tìm trước
        .

        Mở rộng task bằng do_install:append() hoặc theo kiến trúc cụ thể như do_install:append:beaglebone()
        .

    Chia tách gói (PACKAGES & FILES):

        Giải thích cơ chế do_package chia tệp từ ${D} vào ${PN}-dbg, ${PN}-dev, ${PN}-doc, và gói chính ${PN} dựa trên biến FILES:${PN}*
        .


Phần 5: Quy trình Debug & Kiểm tra RecipeKết thúc tài liệu bằng bảng tra cứu lệnh thực chiến từ slide 128–129 và 157:Mục đíchLệnh / Tệp cần kiểm traLiệt kê toàn bộ task của recipebitbake <recipe> -c listtasks   Kiểm tra giá trị cuối cùng và lịch sử gán của 1 biếnbitbake-getvar -r <recipe> <VARIABLE>   Xuất toàn bộ môi trường và nội dung các hàm taskbitbake -e <recipe>   Mở shell với đầy đủ biến môi trường cross-compilebitbake -c devshell <recipe>   Xem script thực tế BitBake đã chạy và log lỗi${WORKDIR}/temp/run.do_<task> và log.do_<task>    -->
