# Mở rộng recipe

* **Tệp mở rộng (`.bbappend`):** Cho phép bổ sung hoặc thay đổi một phần của recipe gốc có cùng tên cơ sở (ví dụ `bbb-example_1.0.bb` đi với `bbb-example_1.0.bbappend`, hoặc dùng ký tự đại diện `bbb-example_%.bbappend` để áp dụng cho mọi phiên bản).
<br>=> **Lợi ích:** Giữ nguyên vẹn mã nguồn/recipe của Poky, BSP (`meta-ti`, `meta-beagle`) hoặc layer bên thứ ba; tránh xung đột và mất thay đổi khi cập nhật layer.

- **`Note:`** 
    - File `.bbappend` bắt buộc phải có cấu trúc đường dẫn, tên file khớp với recipe gốc
      - recipe: `meta-xyz/recipes-core/busybox/busybox_1.36.1.bb`
      - file bbappend: `meta-my-layer/recipes-core/busybox/busybox_1.36.1.bbappend`
    - Có thể dùng dấu % (wildcard) để áp dụng cho nhiều phiên bản khác nhau, ví dụ busybox_1.36%.bbappend hoặc busybox_%.bbappend (áp dụng cho mọi phiên bản).


#### Các thao tác mở rộng phổ biến trong .bbappend
1. Thêm patch hoặc file cấu hình riêng (FILESEXTRAPATHS)
``` sh
# Khai báo đường dẫn tới thư mục chứa file (thường đặt tên là "files" hoặc "${PN}")
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Thêm file patch và file config mới vào SRC_URI
SRC_URI += " \
    file://0001-fix-custom-bug.patch \
    file://my-custom.conf \
"
```
2. Mở rộng các task có sẵn bằng append/prepend
```
do_<task>:append(){
    // code
}
```
3. Thay đổi biến cấu hình (PACKAGECONFIG, DEPENDS, RDEPENDS)
```
# Bật thêm tính năng "ssl" và "http2"
PACKAGECONFIG:append = " ssl http2"

# Hoặc gỡ bỏ một tính năng mặc định
PACKAGECONFIG:remove = " ipv6"

# Thêm thư viện phụ thuộc lúc runtime
RDEPENDS:${PN}:append = " bash python3-core"
```
4. Đóng gói file mới vào package FILES:\${PN}: 
- Nếu muốn install thêm file vào một đường dẫn không nằm trong mặc định (ví dụ /opt/my-app) <br>**=>** khai báo đường dẫn trong FILES:${PN} để tránh bị lỗi installed-vs-shipped:
```
FILES:${PN} += " \
    ${sysconfdir}/my-app/my-custom.conf \
    /opt/my-app \
"
```

