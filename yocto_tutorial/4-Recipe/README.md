# Recipe
## 1. Giới thiệu chung 
- Trong Yocto Project, recipe (file .bb) là một tệp định nghĩa chi tiết cách BitBake tải về, giải nén, vá lỗi (patch), cấu hình, biên dịch, đóng gói và cài đặt một phần mềm, thư viện, kernel module hoặc image vào hệ thống Linux nhúng đích.

- Một phần mềm mã nguồn mở khi đưa lên board nhúng (như BeagleBone Black) không chỉ gồm một lệnh gcc đơn lẻ. Recipe chuẩn hóa toàn bộ vòng đời build của gói đó:
    - Nguồn gốc (SRC_URI): Lấy mã nguồn từ Git, tarball (.tar.gz), file local, hoặc patch.

    - Phụ thuộc (DEPENDS, RDEPENDS): Xác định các gói cần có lúc build hoặc lúc chạy trên target.

    - Cách build (inherit): Chọn hệ thống build phù hợp như cmake, autotools, meson, module (kernel module), hoặc tự định nghĩa các task (do_configure, do_compile, do_install).

    - Đóng gói (PACKAGES, FILES): Chia sản phẩm sau khi build thành các package nhỏ (ví dụ: package chính, -dev header, -dbg debug symbols) để đưa vào rootfs.

    - Siêu dữ liệu (SUMMARY, LICENSE, LIC_FILES_CHKSUM, PV): Ghi thông tin mô tả, giấy phép bắt buộc kiểm tra checksum, và phiên bản.

## 2. Cấu trúc cơ bản của một file .bb

- Quy ước tên tệp: \<recipe_name>_\<version>.bb (ví dụ bash_5.1.bb)
- một recipe thành 3 khối logic rõ ràng: The header, The sources, và The tasks 
### A. The header (Mô tả & Bản quyền)

- **`SUMMARY / DESCRIPTION`**: Mô tả ngắn gọn và chi tiết chức năng của gói.

- **`LICENSE`** Khai báo loại giấy phép (ví dụ MIT, Apache-2.0, GPL-2.0-only, CLOSED).

- **`LIC_FILES_CHKSUM`**: Đường dẫn tới file license kèm mã hash (như md5=...) để BitBake kiểm tra tính toàn vẹn của văn bản bản quyền.

- **`PV / PR`**: Phiên bản phần mềm (thường suy ra từ tên file .bb) và revision của recipe.

### B. The Sources & Dependencies
#### SRC_URI
##### Local file
```
meta-*/
└── recipes-*/
    └── <recipe>/
        ├── <recipe>_%.bbappend   
        └── files/
            ├── main.c
            ├── ...
            └── Makefile
```
```
SRC_URI = " \
    file://main.c\
    ... \
    file://Makefile\
    "
```
##### Github
![SRC_URI Git](imgs/srcuri_git.png)
```
SRC_URI =  "git://github.com/<user/org>/<repo_name>.git;protocol=https;branch=<main>"
SRCREV = <SRC revision>
```
- SRCREV là mã commit hash cụ thể 
##### HTTP/HTTPS (file nén .tar.gz, .tar.bz2, .zip...)
```
SRC_URI = "https://github.com/username/my-repo/archive/refs/tags/v${PV}.tar.gz"
SRC_URI[sha256sum] = "<sha256sum code>"
```
- SRC_URI[sha256sum]: mã băm (checksum) của file lấy được bằng cách 
```
# ~/
sha256sum <path_to_file>
```
#### DEPENDS

- [dependencies management](./dependencies_management.md)

#### Inherit
- **`inherit`**: Nạp .bbclass có sẵn như cmake, autotools, meson, module (kernel module), hoặc systemd.
- [class](./class.md)

## 3. Task
[Task](./Task.md)
## 4. Build recipe
- Them vao conf/local.conf
```
IMAGE_INSTALL:append = " <package>"
```
- Build recipe
```
bitbake <recipe>
```
## 5. Tạo patch(bản vá) cho recipe
[create patch for recipe](./create_patch_for_recipe.md)
## 6. mở rộng recipe bằng .bbappend file
[append recipe](./append-recipe.md)
## 7. Run Makefile trong recipe
[run Makefile](./run-Makefile.md)


