# Hướng dẫn viết file `.service` của `systemd` và tích hợp vào Yocto (BeagleBone Black)



## 1. Cấu trúc chuẩn của một file `.service`

Một tệp `.service` của `systemd` luôn gồm 3 mục chính: `[Unit]`, `[Service]`, và `[Install]`.

```ini
[Unit]
Description=My Custom Embedded Application Service
After=network-online.target
Wants=network-online.target

[Service]
Type=simple
ExecStart=/usr/bin/my-app
WorkingDirectory=/usr/bin
User=root
Restart=always
RestartSec=3
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

---

## 2. Giải thích từng phần và các tham số quan trọng

### A. Phần `[Unit]` — Mô tả và thứ tự khởi chạy
* **`Description=`**: Mô tả ngắn gọn hiển thị khi chạy `systemctl status`.
* **`After=`**: Chỉ định service này khởi chạy **sau** các unit được liệt kê (ví dụ: `network.target`, `network-online.target`, `local-fs.target`, hoặc thiết bị phần cứng). *Lưu ý:* `After=` chỉ quy định thứ tự chứ không tự kích hoạt unit phụ thuộc.
* **`Wants=` / `Requires=`**:
  * `Wants=`: Kéo theo unit phụ thuộc chạy cùng; nếu unit kia lỗi thì service của bạn vẫn tiếp tục chạy.
  * `Requires=`: Bắt buộc unit phụ thuộc phải chạy thành công; nếu unit kia lỗi, service của bạn cũng dừng theo.

### B. Phần `[Service]` — Cách thực thi và giám sát tiến trình
* **`Type=`** (quan trọng nhất — chọn sai sẽ khiến `systemd` báo timeout hoặc hiểu nhầm trạng thái tiến trình):

| Giá trị `Type` | Khi nào sử dụng? | Hành vi của `systemd` |
| :--- | :--- | :--- |
| `simple` | Ứng dụng chạy liên tục ở foreground (vòng lặp `while(1)`, server, GUI app) và **không tự `fork()`**. | Coi service hoạt động ngay khi tiến trình bắt đầu chạy. |
| `oneshot` | Lệnh hoặc script chạy một lần rồi thoát hẳn (cấu hình GPIO, nạp module/overlay, thiết lập pinmux). | Đợi lệnh chạy xong hoàn toàn mới chuyển sang unit tiếp theo. Thường dùng kèm `RemainAfterExit=yes`. |
| `forking` | Daemon kiểu truyền thống tự gọi `fork()` để chạy nền rồi tiến trình cha thoát. | Đợi tiến trình cha thoát và theo dõi tiến trình con (nên khai báo thêm `PIDFile=`). |
| `notify` | Ứng dụng có tích hợp `libsystemd` và gọi `sd_notify("READY=1")`. | Chỉ báo service sẵn sàng sau khi nhận tín hiệu từ ứng dụng. |

* **`ExecStart=`**: Lệnh khởi chạy chính — **bắt buộc dùng đường dẫn tuyệt đối** (ví dụ `/usr/bin/my-app`), có thể truyền kèm tham số dòng lệnh.
* **`ExecStartPre=` / `ExecStopPost=`**: Lệnh chuẩn bị trước khi start hoặc dọn dẹp sau khi stop. Thêm dấu `-` phía trước đường dẫn (ví dụ `ExecStartPre=-/bin/mkdir -p /tmp/app`) để bỏ qua lỗi nếu lệnh trả về mã khác `0`.
* **`Environment=`**: Khai báo biến môi trường cho tiến trình (ví dụ: `Environment="QT_QPA_PLATFORM=linuxfb:fb=/dev/fb0"`).
* **`Restart=` & `RestartSec=`**:
  * `Restart=always`: Luôn tự khởi động lại bất kể tiến trình thoát với mã `0` hay khác `0`.
  * `Restart=on-failure`: Chỉ khởi động lại khi tiến trình gặp sự cố hoặc thoát với mã lỗi khác `0`.
  * `RestartSec=3`: Chờ 3 giây trước khi khởi động lại để tránh vòng lặp chiếm CPU.
* **`StandardOutput=journal` & `StandardError=journal`**: Đẩy toàn bộ `stdout` và `stderr` vào `systemd-journald` để theo dõi qua `journalctl`.

> **Lưu ý quan trọng với ứng dụng C/C++:** Khi xuất log qua `systemd-journald`, luồng `stdout` mặc định ở chế độ *block-buffered* (4 KB). Hãy tắt buffer đầu hàm `main()` bằng `setvbuf(stdout, NULL, _IONBF, 0);` hoặc gọi `fflush(stdout);` sau mỗi lần `printf()` để log hiển thị tức thì trên `journalctl`.

### C. Phần `[Install]` — Mốc tự động kích hoạt khi boot
* **`WantedBy=multi-user.target`**: Mốc tiêu chuẩn cho hệ thống Linux nhúng chạy dòng lệnh và dịch vụ nền. Khi service được kích hoạt (`systemctl enable` hoặc qua Yocto), `systemd` tạo symlink trong `/etc/systemd/system/multi-user.target.wants/`.

---

## 3. Các mẫu file `.service` thông dụng trên Embedded Linux

### Mẫu 1: Ứng dụng C chạy vòng lặp liên tục (`Type=simple`)
```ini
[Unit]
Description=My Loop Application Service
After=network.target

[Service]
Type=simple
ExecStart=/usr/bin/my-app
Restart=always
RestartSec=3
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

### Mẫu 2: Script khởi tạo phần cứng chạy 1 lần lúc boot (`Type=oneshot`)
```ini
[Unit]
Description=Initialize Board GPIOs
After=local-fs.target

[Service]
Type=oneshot
ExecStart=/usr/bin/init-gpio.sh
RemainAfterExit=yes

[Install]
WantedBy=multi-user.target
```

<!-- ---

## 4. Tích hợp `.service` vào Yocto (Scarthgap - BeagleBone Black)

### Bước 1: Bật `systemd` làm init manager trong `conf/local.conf`
```bitbake
INIT_MANAGER = "systemd"
DISTRO_FEATURES:append = " systemd usrmerge"
IMAGE_INSTALL:append = " my-app"
```

### Bước 2: Cấu trúc thư mục recipe trong `meta-custom`
```text
meta-custom/recipes-example/my-app/
├── files/
│   ├── my-app.c
│   └── my-app.service
└── my-app_1.0.bb
```

### Bước 3: Nội dung recipe `my-app_1.0.bb`
```bitbake
SUMMARY = "Custom application managed by systemd"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://my-app.c \
    file://my-app.service \
"

S = "${WORKDIR}"

inherit systemd

SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "my-app.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

do_compile() {
    ${CC} ${CFLAGS} ${LDFLAGS} ${WORKDIR}/my-app.c -o ${B}/my-app
}

do_install() {
    # Cài đặt file thực thi
    install -d ${D}${bindir}
    install -m 0755 ${B}/my-app ${D}${bindir}/my-app

    # Cài đặt unit file vào đường dẫn chuẩn của Yocto
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/my-app.service ${D}${systemd_system_unitdir}/my-app.service
}
```

### Bước 4: Build image và cập nhật NFS rootfs
```bash
bitbake my-app
bitbake core-image-minimal
sudo rm -rf /nfs/*
sudo tar -xJpf tmp/deploy/images/beaglebone/core-image-minimal-beaglebone.rootfs.tar.xz -C /nfs
sync
```

--- -->

## 5. Các lệnh kiểm tra và gỡ lỗi trên BeagleBone Black

```bash
# Kiểm tra PID 1 có phải là systemd không
cat /proc/1/comm

# Kiểm tra service đã được bật tự khởi động khi boot chưa
systemctl is-enabled my-app.service

# Kiểm tra service có đang chạy không và xem trạng thái chi tiết
systemctl is-active my-app.service
systemctl status my-app.service

# Nạp lại cấu hình unit sau khi chỉnh sửa file .service
systemctl daemon-reload
systemctl restart my-app.service

# Theo dõi log thời gian thực của service
journalctl -u my-app.service -f

# Kiểm tra đường dẫn file .service đang được nạp và kiểm tra cú pháp
systemctl show -p FragmentPath my-app.service
systemd-analyze verify /usr/lib/systemd/system/my-app.service
```