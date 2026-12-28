# SystemD Service Recipes


### 1. Tổng quan về Init Manager & SystemD

* **Init Manager:** Là tiến trình đầu tiên được kernel khởi chạy khi hệ điều hành boot với mã định danh tiến trình **`PID = 1`**. Nó chịu trách nhiệm khởi tạo hệ thống, gắn kết filesystem, quản lý vòng đời các dịch vụ (start/stop/restart), giải quyết thứ tự phụ thuộc và xử lý quá trình tắt/khởi động lại hệ thống.

* **Các lựa chọn trong Yocto Project:**

  * `SysVinit`: Trình quản lý khởi tạo truyền thống mặc định trong Yocto.

  * `BusyBox init`: Giải pháp siêu nhẹ, đơn giản hóa.

  * `systemd`: Trình quản lý khởi tạo hiện đại với khả năng **khởi chạy dịch vụ song song (parallel startup)** giúp rút ngắn thời gian boot, giảm phụ thuộc shell script và hỗ trợ giám sát/tự động khôi phục tiến trình khi gặp lỗi.

### 2. Cấu hình SystemD, build và kiểm tra trên phần cứng đích
1. Để chuyển trình quản lý khởi tạo từ `SysVinit` sang `systemd`, thêm các thiết lập sau vào tệp `conf/local.conf`:

```
# Khai báo systemd là tính năng của bản phân phối
DISTRO_FEATURES:append = " systemd usrmerge"

# Chỉ định systemd làm init manager chính thức
VIRTUAL-RUNTIME_init_manager = "systemd"

# Đảm bảo tương thích ngược với các dịch vụ SysVinit cũ
DISTRO_FEATURES_BACKFILL_CONSIDERED += "sysvinit"
VIRTUAL-RUNTIME_initscripts = "systemd-compat-units"

```

2. Build lại image 

   ```
   bitbake core-image-minimal
   
   ```

3. Nạp rootfs mới lên thẻ nhớ hoặc giải nén vào thư mục NFS rootfs, khởi động bo mạch và kiểm tra PID 1:

   ```
   cat /proc/1/comm
   # Kết quả mong đợi: systemd
   
   systemctl status
   systemctl --failed
   ```


## Phần 3: Các lệnh `systemctl` cơ bản để quản lý và kiểm tra

Sau khi nạp image mới lên bo mạch, sử dụng các lệnh sau để giám sát dịch vụ:

| commands | Mục đích | 
| ----- | ----- | 
| `systemctl status <file.service>` | Kiểm tra trạng thái chi tiết của dịch vụ | 
| `journalctl -u <file.service> -f` | Xem log đầu ra của dịch vụ | 
| `systemctl <start / stop / restart> <file.service>` | Khởi động / Dừng / Khởi động lại dịch vụ | 
| `systemctl <enable / disable> <file.service>` | Bật / Tắt tự chạy khi khởi động hệ thống | 
| `systemctl daemon-reload` | Nạp lại cấu hình khi sửa tệp `.service` | 
