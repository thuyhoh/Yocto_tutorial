# Biên dịch với Makefile và Kiểm soát Recipe trong Yocto 

## 1. Tổng quan nhanh

| Hàm / Biến | Phạm vi sử dụng | Chức năng chính |
| :--- | :--- | :--- |
| `oe_runmake` | `do_compile()`, `do_install()` trong recipe | Gọi lệnh `make` với đầy đủ biến môi trường cross-compile của Yocto (`CC`, `CFLAGS`, `LDFLAGS`,...) |
| `EXTRA_OEMAKE` | Recipe (`.bb` hoặc `.bbappend`) | Truyền thêm đối số hoặc gán biến tùy chỉnh (`DESTDIR`, `BINDIR`, cờ biên dịch, danh sách file) cho `make` |
| `BBMASK` | `conf/local.conf` (hoặc cấu hình distro/machine) | Che/bỏ qua các tệp `.bb` hoặc `.bbappend` khớp biểu thức chính quy (regex) khỏi quá trình quét và build |

---

## 2. `oe_runmake` — Gọi `make` chuẩn Cross-compile 

### 2.1. Tại sao nên dùng `oe_runmake`?
* Khi dự án mở rộng nhiều tệp mã nguồn (`.c`, `.h`) hoặc nhiều thư viện, việc gọi thủ công `${CC} ...` trong `do_compile()` trở nên dài dòng và khó bảo trì.
* Yocto thực hiện cross-compilation cho kiến trúc đích (ví dụ ARM trên BeagleBone Black) và quản lý các đường dẫn qua biến hệ thống (`${S}`, `${B}`, `${D}`, `${bindir}`, `CC`, `CFLAGS`, `LDFLAGS`).
* Hàm `oe_runmake` giúp kích hoạt `make` trực tiếp trong môi trường cross-compile của BitBake và tái sử dụng các target `all`, `install`, `clean` có sẵn trong `Makefile`.

### 2.2. Ví dụ `Makefile` và Recipe (`.bb`)

**Tệp `files/Makefile`:**
```makefile
CC ?= gcc
CFLAGS ?= -O2 -Wall
DESTDIR ?=
BINDIR ?= /usr/bin

TARGET = adv-calculator
OBJS = advanced_calculator.o mathlib.o

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(CFLAGS) $(LDFLAGS) $(OBJS) -o $(TARGET)

%.o: %.c
	$(CC) $(CFLAGS) -c $< -o $@

install: $(TARGET)
	install -d $(DESTDIR)$(BINDIR)
	install -m 0755 $(TARGET) $(DESTDIR)$(BINDIR)/

clean:
	rm -f $(OBJS) $(TARGET)
```

**Tệp `adv-calculator_1.0.bb`:**
```bitbake
SUMMARY = "Build C application with Makefile using oe_runmake"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://advanced_calculator.c \
    file://mathlib.c \
    file://Makefile \
"

S = "${WORKDIR}"

do_compile() {
    oe_runmake
}

do_install() {
    oe_runmake install DESTDIR=${D} BINDIR=${bindir}
}
```

---

## 3. `EXTRA_OEMAKE` — Truyền tham số và biến tùy chỉnh cho `make` 

### 3.1. Công dụng
* Gom các tham số đường dẫn (`DESTDIR`, `BINDIR`), cờ tối ưu hóa (`-O...`), cờ gỡ lỗi (`-g`), hoặc biến động (`${PN}`, danh sách thư viện) vào một chỗ thay vì viết lặp lại trên mỗi lệnh `oe_runmake`.
* Giúp `Makefile` tránh bị hardcode bằng cách kết hợp toán tử gán mặc định có điều kiện (`?=`) trong `Makefile` với giá trị truyền từ recipe qua `EXTRA_OEMAKE:append`.

### 3.2. Ví dụ cấu hình

**Trong `files/Makefile`:**
```makefile
TARGET ?= adv-calculator
LIBS ?=
DESTDIR ?=
BINDIR ?= /usr/bin
```

**Trong `adv-calculator_1.0.bb`:**
```bitbake
LIBS_LIST = "libadd.c libsub.c libmul.c"

# Truyền biến cài đặt và biến động cho make
EXTRA_OEMAKE:append = " DESTDIR=${D} BINDIR=${bindir}"
EXTRA_OEMAKE:append = " TARGET=${PN} LIBS=\"${LIBS_LIST}\""

do_compile() {
    oe_runmake
}

do_install() {
    oe_runmake install
}
```

> **Lưu ý quan trọng:**
> * Khi giá trị biến truyền cho `make` chứa khoảng trắng (như `LIBS_LIST`), cần escape dấu ngoặc kép (`\"...\"`) để `make` không tách nhầm thành các đối số riêng lẻ.
> * Mỗi khi chỉnh sửa `Makefile` hoặc `EXTRA_OEMAKE`, hãy chạy `bitbake -c cleansstate <tên-recipe>` trước khi build lại để xóa cache cũ.

---

## 4. `BBMASK` — Che hoặc loại trừ Recipe khi build 

### 4.1. Công dụng
* `BBMASK` nhận một hoặc nhiều biểu thức chính quy (regex) so khớp với đường dẫn đầy đủ của các tệp `.bb` hoặc `.bbappend`.
* Khi đường dẫn tệp khớp với `BBMASK`, BitBake sẽ bỏ qua tệp đó hoàn toàn trong quá trình phân tích cú pháp (parse) và build.
* **Ứng dụng:** Cô lập recipe đang lỗi khi debug, tắt tạm thời một nhóm recipe thử nghiệm, hoặc vô hiệu hóa một layer/thư mục con mà không cần xóa file hay sửa `conf/bblayers.conf`.

### 4.2. Ví dụ sử dụng trong `conf/local.conf`

```bitbake
# 1. Che một recipe cụ thể
BBMASK:append = " /meta-custom/recipes-example/subtract/subtract\.bb$"

# 2. Che toàn bộ thư mục của một recipe (gồm cả .bb và .bbappend nếu có)
BBMASK:append = " /meta-custom/recipes-example/bbb-example/"

# 3. Che toàn bộ thư mục recipes-example bên trong layer meta-custom
BBMASK:append = " /meta-custom/recipes-example/"
```

### 4.3. Lưu ý khi dùng `BBMASK`
* Nếu recipe bị che đang được liệt kê trong `IMAGE_INSTALL` hoặc là phụ thuộc bắt buộc (`DEPENDS` / `RDEPENDS`) của một gói khác đang build, BitBake sẽ báo lỗi không tìm thấy provider (ví dụ `Nothing RPROVIDES ...`).
* Để kích hoạt lại recipe (`unmask`), chỉ cần xóa hoặc comment (`#`) dòng `BBMASK` tương ứng trong `conf/local.conf` rồi chạy lại `bitbake`.

