# How to write a systemd service 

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


## 2. Thành phần của một service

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

> **Note với app C/C++:** Khi xuất log qua `systemd-journald`, luồng `stdout` mặc định ở chế độ *block-buffered* (4 KB). Hãy tắt buffer đầu hàm `main()` bằng `setvbuf(stdout, NULL, _IONBF, 0);` hoặc gọi `fflush(stdout);` sau mỗi lần `printf()` để log hiển thị tức thì trên `journalctl`.

### C. Phần `[Install]` — Mốc tự động kích hoạt khi boot
* **`WantedBy=multi-user.target`**: Mốc tiêu chuẩn cho hệ thống Linux nhúng chạy dòng lệnh và dịch vụ nền. Khi service được kích hoạt (`systemctl enable` hoặc qua Yocto), `systemd` tạo symlink trong `/etc/systemd/system/multi-user.target.wants/`.

rvice
```