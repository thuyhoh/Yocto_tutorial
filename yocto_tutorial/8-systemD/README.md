# Yocto Project Tutorial (24 & 25): Tích hợp SystemD & Tạo SystemD Service Recipes

Tài liệu tổng hợp nội dung thực hành tích hợp trình quản lý khởi tạo **systemd** vào bản phân phối Yocto Linux và cách đóng gói một dịch vụ tự khởi chạy (SystemD Service) thông qua Yocto Recipe.

* **Nguồn Playlist:** [Yocto Tutorial - Tech-A-Byte](https://www.google.com/search?q=https%3A%2F%2Fwww.youtube.com%2Fplaylist%3Flist%3DPLwqS94HTEwpQmgL1UsSwNk_2tQdzq3eVJ)

* **Video 24:** [Integrating SystemD (Part-1) | Understanding Init Manager](https://www.google.com/search?q=http%3A%2F%2Fwww.youtube.com%2Fwatch%3Fv%3D_M1EjgY2S0Q)

* **Video 25:** [SystemD Service Recipes (Part-1) | A Step-by-Step Tutorial](https://www.google.com/search?q=http%3A%2F%2Fwww.youtube.com%2Fwatch%3Fv%3DnSeaZ1khchA)

## Phần 1: Tích hợp SystemD vào Yocto Image (Video 24)

### 1. Tổng quan về Init Manager & SystemD

* **Init Manager:** Là tiến trình đầu tiên được kernel khởi chạy khi hệ điều hành boot với mã định danh tiến trình **`PID = 1`**. Nó chịu trách nhiệm khởi tạo hệ thống, gắn kết filesystem, quản lý vòng đời các dịch vụ (start/stop/restart), giải quyết thứ tự phụ thuộc và xử lý quá trình tắt/khởi động lại hệ thống.

* **Các lựa chọn trong Yocto Project:**

  * `SysVinit`: Trình quản lý khởi tạo truyền thống mặc định trong Yocto.

  * `BusyBox init`: Giải pháp siêu nhẹ, đơn giản hóa.

  * `systemd`: Trình quản lý khởi tạo hiện đại với khả năng **khởi chạy dịch vụ song song (parallel startup)** giúp rút ngắn thời gian boot, giảm phụ thuộc shell script và hỗ trợ giám sát/tự động khôi phục tiến trình khi gặp lỗi.

### 2. Cấu hình SystemD trong `conf/local.conf`

Để chuyển trình quản lý khởi tạo từ `SysVinit` sang `systemd`, thêm các thiết lập sau vào tệp `conf/local.conf`:

```
# Khai báo systemd là tính năng của bản phân phối
DISTRO_FEATURES:append = " systemd usrmerge"

# Chỉ định systemd làm init manager chính thức
VIRTUAL-RUNTIME_init_manager = "systemd"

# Đảm bảo tương thích ngược với các dịch vụ SysVinit cũ
DISTRO_FEATURES_BACKFILL_CONSIDERED += "sysvinit"
VIRTUAL-RUNTIME_initscripts = "systemd-compat-units"

```

> **Lưu ý cho Yocto nhánh Scarthgap trở lên:**
>
> * `systemd` yêu cầu phải bật kèm tính năng `usrmerge` trong `DISTRO_FEATURES` để tránh lỗi xung đột gói cung cấp `udev`.
>
> * Bạn cũng có thể sử dụng cú pháp rút gọn chuẩn của Yocto hiện đại thay cho 4 dòng trên:
>
>   ```
>   INIT_MANAGER = "systemd"
>   DISTRO_FEATURES:append = " usrmerge"
>   
>   ```

### 3. Build và kiểm tra trên phần cứng đích

1. Build lại image (ví dụ `core-image-minimal` hoặc `core-image-base`):

   ```
   bitbake core-image-minimal
   
   ```

2. Nạp rootfs mới lên thẻ nhớ hoặc giải nén vào thư mục NFS rootfs, khởi động bo mạch và kiểm tra PID 1:

   ```
   cat /proc/1/comm
   # Kết quả mong đợi: systemd
   
   systemctl status
   systemctl --failed
   
   ```

## Phần 2: Viết Recipe tích hợp SystemD Service (Video 25)

### 1. Cấu trúc thư mục Recipe

Tạo một recipe mới bên trong custom layer của bạn (ví dụ `meta-custom/recipes-apps/systemd-example/`):

```
meta-custom/recipes-apps/systemd-example/
├── systemd-example.bb
└── files/
    ├── hello-world.sh
    └── hello-world.service

```

### 2. Tạo Script/Ứng dụng thực thi (`files/hello-world.sh`)

Ví dụ một tập lệnh chạy nền đơn giản:

```
#!/bin/sh
while true; do
    echo "Hello World from SystemD service!"
    sleep 5
done

```

### 3. Tạo Unit File (`files/hello-world.service`)

Định nghĩa cách `systemd` khởi chạy và quản lý ứng dụng:

```
[Unit]
Description=Example SystemD Service in Yocto
After=multi-user.target

[Service]
Type=simple
ExecStart=/usr/bin/hello-world.sh
Restart=always
RestartSec=3

[Install]
WantedBy=multi-user.target

```

### 4. Viết tệp Recipe (`systemd-example.bb`)

Kế thừa lớp `systemd`, cài đặt script vào `/usr/bin`, tệp unit vào `${systemd_system_unitdir}` và kích hoạt chế độ tự khởi chạy khi boot:

```
SUMMARY = "Example recipe to install and enable a systemd service"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit systemd

SRC_URI = " \
    file://hello-world.sh \
    file://hello-world.service \
"

# Khai báo phụ thuộc runtime nếu dùng shell script
RDEPENDS:${PN} = "bash"

# Khai báo service và bật tự động khởi chạy khi boot
SYSTEMD_SERVICE:${PN} = "hello-world.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    # Cài đặt script thực thi
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/hello-world.sh ${D}${bindir}/hello-world.sh

    # Cài đặt tệp systemd unit
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/hello-world.service ${D}${systemd_system_unitdir}/hello-world.service
}

FILES:${PN} += " \
    ${bindir}/hello-world.sh \
    ${systemd_system_unitdir}/hello-world.service \
"

```

### 5. Tích hợp vào Image và Build

Thêm tên recipe vào `IMAGE_INSTALL:append` trong tệp `conf/local.conf`:

```
IMAGE_INSTALL:append = " systemd-example"

```

Sau đó tiến hành build lại image:

```
bitbake core-image-minimal

```

## Phần 3: Các lệnh `systemctl` cơ bản để quản lý và kiểm tra

Sau khi nạp image mới lên bo mạch, sử dụng các lệnh sau để giám sát dịch vụ:

| Mục đích | Lệnh thực thi | 
| ----- | ----- | 
| Kiểm tra trạng thái chi tiết của dịch vụ | `systemctl status hello-world.service` | 
| Xem log đầu ra của dịch vụ | `journalctl -u hello-world.service -f` | 
| Khởi động / Dừng / Khởi động lại dịch vụ | `systemctl start | stop | restart hello-world.service` | 
| Bật / Tắt tự chạy khi khởi động hệ thống | `systemctl enable | disable hello-world.service` | 
| Nạp lại cấu hình khi sửa tệp `.service` | `systemctl daemon-reload` | 
