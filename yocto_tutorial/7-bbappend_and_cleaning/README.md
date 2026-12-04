# Mở rộng Recipe và Dọn dẹp Build/Cache trong Yocto 


## 1. Tổng quan nhanh

| Thành phần / Lệnh | Phạm vi áp dụng | Chức năng chính |
| :--- | :--- | :--- |
| `<recipe>.bbappend` | Layer tùy chỉnh (ví dụ `meta-custom`) | Mở rộng, nối thêm hoặc ghi đè hành vi của recipe `.bb` gốc mà không sửa trực tiếp file gốc |
| `FILESEXTRAPATHS` | Bên trong tệp `.bbappend` | Bổ sung thư mục tìm kiếm tệp cấu hình hoặc tệp `.patch` riêng cho `SRC_URI` |
| `bitbake -c clean <recipe>` | Terminal môi trường build | Xóa thư mục làm việc (`WORKDIR`) và stamp của recipe |
| `bitbake -c cleansstate <recipe>` | Terminal môi trường build | Xóa `WORKDIR`, stamp và các tệp cache tương ứng trong `sstate-cache` |
| `bitbake -c cleanall <recipe>` | Terminal môi trường build | Xóa giống `cleansstate` đồng thời xóa cả mã nguồn đã tải về trong `DL_DIR` |

---

## 2. Mở rộng Recipe bằng `.bbappend` 

### 2.1. Khái niệm và lợi ích

* **Recipe gốc (`.bb`):** Quy định cách tải mã nguồn, cấu hình, biên dịch, cài đặt và đóng gói ban đầu cho một gói phần mềm.
* **Tệp mở rộng (`.bbappend`):** Cho phép bổ sung hoặc thay đổi một phần của recipe gốc có cùng tên cơ sở (ví dụ `bbb-example.bb` đi với `bbb-example.bbappend`, hoặc dùng ký tự đại diện `bbb-example_%.bbappend` để áp dụng cho mọi phiên bản).
* **Lợi ích:** Giữ nguyên vẹn mã nguồn/recipe của Poky, BSP (`meta-ti`, `meta-beagle`) hoặc layer bên thứ ba; tránh xung đột và mất thay đổi khi cập nhật layer.

### 2.2. Ví dụ nối thêm hành vi vào Task

Giả sử bạn muốn chèn thêm một định nghĩa preprocessor vào tệp header trước khi biên dịch mà không sửa `bbb-example.bb` gốc:

```bitbake
# Tệp: meta-custom/recipes-example/bbb-example/bbb-example.bbappend

do_configure:append() {
    echo "#define goodbye 1" >> ${S}/bbb-example.h
}
```

---

## 3. Bổ sung đường dẫn tệp với `FILESEXTRAPATHS` 

### 3.1. Cơ chế hoạt động

* Khi bạn thêm một tệp `.patch` hoặc tệp cấu hình mới vào `SRC_URI:append` bên trong `.bbappend`, BitBake sẽ tìm kiếm tệp đó dựa theo danh sách thư mục lưu trong biến `FILESEXTRAPATHS`.
* Nếu không khai báo `FILESEXTRAPATHS`, BitBake thường chỉ tìm trong thư mục chứa file `.bb` gốc và không thấy file đặt trong thư mục của `.bbappend` ở layer riêng.
* Sử dụng toán tử `:prepend :=` kết hợp với biến `${THISDIR}` (trỏ tới chính thư mục chứa tệp `.bbappend` đang xét) để ưu tiên tìm trong thư mục cục bộ của bạn trước.

### 3.2. Cấu trúc thư mục và ví dụ thực hành

```text
meta-custom/
└── recipes-example/
    └── bbb-example/
        ├── bbb-example.bbappend
        └── files/
            └── 0001-Changed-the-goodbye-message.patch
```

**Nội dung tệp `bbb-example.bbappend`:**

```bitbake
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " file://0001-Changed-the-goodbye-message.patch"
```

### 3.3. Lệnh kiểm tra đường dẫn tìm kiếm thực tế

Dùng lệnh `bitbake -e` để kiểm tra xem BitBake đã nhận diện đúng thứ tự thư mục trong `FILESEXTRAPATHS` hay chưa:

```bash
bitbake -e bbb-example | grep ^FILESEXTRAPATHS=
```

---

## 4. Dọn dẹp Build, Cache và Nguồn tải về 

Trong quá trình phát triển trên BeagleBone Black, nếu bạn chỉnh sửa patch, đổi biến trong recipe hoặc gặp cảnh báo stamp bị ép chạy (`do_compile is tainted from a forced run`), hãy dùng các task dọn dẹp chuẩn của BitBake thay vì xóa thủ công thư mục bên trong `tmp/`:

| Lệnh BitBake | Xóa `WORKDIR` & Stamp | Xóa `sstate-cache` của recipe | Xóa nguồn trong `DL_DIR` | Tình huống sử dụng phù hợp |
| :--- | :---: | :---: | :---: | :--- |
| `bitbake -c clean <recipe>` | Có | Không | Không | Muốn chạy lại quá trình giải nén, vá lỗi và biên dịch nhưng vẫn tận dụng được cache nếu không có gì thay đổi |
| `bitbake -c cleansstate <recipe>` | Có | Có | Không | **Dùng phổ biến nhất:** Khi sửa recipe, `.bbappend`, `Makefile`, patch hoặc xử lý lỗi stamp bị `tainted` |
| `bitbake -c cleanall <recipe>` | Có | Có | Có | Khi file tải về bị hỏng checksum, đổi nguồn tải ở cùng URL, hoặc muốn ép BitBake chạy lại từ bước `do_fetch` |

### Ví dụ quy trình làm sạch và build lại trên `bbb-yocto-lab`

```bash
# 1. Xóa sạch workdir và shared state cache của recipe vừa chỉnh sửa
bitbake -c cleansstate bbb-example

# 2. Build lại riêng recipe để kiểm tra patch và biên dịch
bitbake bbb-example

# 3. Build lại toàn bộ image (ví dụ core-image-minimal) để cập nhật rootfs
bitbake core-image-minimal
```