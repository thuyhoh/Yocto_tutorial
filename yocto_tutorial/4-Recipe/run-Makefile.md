# run Makefile in recipe

- Khi dự án mở rộng nhiều tệp mã nguồn (.c, .h) hoặc nhiều thư viện, việc gọi thủ công ${CC} ... trong do_compile() trở nên dài dòng và khó bảo trì.
- Yocto thực hiện cross-compilation cho kiến trúc đích (ví dụ ARM trên BeagleBone Black) và quản lý các đường dẫn qua biến hệ thống (${S}, ${B}, ${D}, ${bindir}, CC, CFLAGS, LDFLAGS).
- Hàm oe_runmake giúp kích hoạt make trực tiếp trong môi trường cross-compile của BitBake và tái sử dụng các target all, install, clean có sẵn trong Makefile.

```
do_compile() {
    oe_runmake
}

do_install() {
    oe_runmake install DESTDIR=${D} BINDIR=${bindir} 
}
```

### Truyền tham số và biến tùy chỉnh cho make thông qua EXTRA_OEMAKE
- Gom các tham số đường dẫn (DESTDIR, BINDIR), cờ tối ưu hóa (-O...), cờ gỡ lỗi (-g), hoặc biến động (${PN}, danh sách thư viện) vào một chỗ thay vì viết lặp lại trên mỗi lệnh oe_runmake.
- Giúp Makefile tránh bị hardcode bằng cách kết hợp toán tử gán mặc định có điều kiện (?=) trong Makefile với giá trị truyền từ recipe qua EXTRA_OEMAKE:append.
- `Makefile`:
```
TARGET ?= adv-calculator
LIBS ?=
DESTDIR ?=
BINDIR ?= /usr/bin
```
- `file .bb`:
``` 
LIBS_LIST = "libadd.c libsub.c libmul.c"

EXTRA_OEMAKE:append = " DESTDIR=${D} BINDIR=${bindir}"
EXTRA_OEMAKE:append = " TARGET=${PN} LIBS=\"${LIBS_LIST}\""

do_compile() {
    oe_runmake
}

do_install() {
    oe_runmake install
}
```