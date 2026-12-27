# Build Task (`do_*`) & Task clean (`clean*`)

## 1. Build Task (`do_*`) — Vòng đời xây dựng Recipe

Trong BitBake, mỗi task là một đơn vị thực thi (thường là hàm Shell như `do_compile()` hoặc hàm Python) đảm nhiệm một giai đoạn cụ thể trong vòng đời xây dựng một recipe hoặc image.

### Thứ tự thực thi các task cốt lõi

> **Fetch (Tải mã nguồn)** $\rightarrow$ **Unpack & Patch (Giải nén & Vá lỗi)** $\rightarrow$ **Configure (Cấu hình)** $\rightarrow$ **Compile (Biên dịch chéo)** $\rightarrow$ **Install (Cài đặt tạm)** $\rightarrow$ **Populate Sysroot / Package (Đóng gói `.ipk`/`.deb`/`.rpm`)** $\rightarrow$ **Deploy / Image Generation (Tạo RootFS & Disk Image)**.

- Kiểm tra build-task có trong recipe
```
bitbake <recipe> -c listtasks
```
- Chạy riêng các task
```
bitbake -c do_<task> <recipe>
```
- Ép chạy lại một task (-f / --force) dù trước đó đã hoàn thành
```
bitbake -c compile -f <recipe> && bitbake <recipe>
```
### Chi tiết từng task chuẩn

| Task | Chức năng chính |
| :--- | :--- |
| **`do_fetch`** |  Tải mã nguồn hoặc file khai báo trong `SRC_URI` về thư mục do biến `DL_DIR` quy định (mặc định là `build/downloads/`; riêng Git lưu dạng bare repo tại `${DL_DIR}/git2/`). |
| **`do_unpack`** |  Đưa dữ liệu đã fetch sang `${WORKDIR}`, giải nén archive hoặc sao chép repo/file vào thư mục làm việc để chuẩn bị xử lý. |
| **`do_patch`** |  Tìm các file patch (`.patch`) khai báo trong `SRC_URI` (thường dùng `SRC_URI:append` hoặc nối dòng bằng `\`) và áp dụng thay đổi vào mã nguồn bên trong `${S}`. |
| **`do_configure`** |  Bật/tắt tùy chọn build hoặc sinh cấu hình trước khi biên dịch. *(Với Makefile thuần thường `${B} = ${S}`; với CMake/Meson thường là `${WORKDIR}/build`).* |
| **`do_compile`** |  Biên dịch mã nguồn thành file thực thi hoặc thư viện/object. |
| **`do_install`** |  Sao chép các file cần đóng gói (như file nhị phân, thư viện, config) vào vùng holding area **`${D}`** theo đúng cấu trúc thư mục đích của rootfs. |
| **`do_populate_sysroot`** | Sao chép header (`.h`), thư viện (`.so`/`.a`), file `.pc` sang `recipe-sysroot` để các recipe khác khai báo `DEPENDS` vào recipe này có thể tìm thấy. |
| **`do_package`** *(và `do_package_write_*`)* |  Quét `${D}`, tách file theo `FILES:${PN}`, tự động phát hiện phụ thuộc thư viện động (`shlibs`), rồi đóng gói thành `.ipk`, `.rpm`, hoặc `.deb`. |
| **`do_deploy`** *(tùy recipe)* | Thường dùng ở kernel, bootloader, device tree để copy file thành phẩm (`zImage`, `u-boot.bin`, `.dtb`) phục vụ nạp flash / tạo image. |


---

## 2. Các lệnh dọn dẹp (`clean`, `cleansstate`, `cleanall`)

Khi sửa recipe, gặp lỗi build hoặc muốn build lại một gói từ đầu, BitBake cung cấp 3 mức độ `clean` từ nhẹ đến mạnh:

| Lệnh | Dữ liệu bị xóa | Dữ liệu được giữ lại | Khi nào nên dùng? |
| :--- | :--- | :--- | :--- |
| **`bitbake -c clean <recipe>`** | Xóa thư mục làm việc `${WORKDIR}` (`tmp/work/.../<recipe>/`). | Giữ nguyên **sstate-cache** và file tải về trong **`DL_DIR`**. | Chỉ muốn dọn thư mục build tạm của recipe cho gọn ổ cứng. *(Lưu ý: nếu build lại ngay, BitBake vẫn lấy lại từ sstate-cache).* |
| **`bitbake -c cleansstate <recipe>`** | Xóa `${WORKDIR}` **và** toàn bộ **sstate-cache** của recipe đó. | Giữ nguyên file mã nguồn đã tải trong **`DL_DIR`**. | **Khuyên dùng thường xuyên nhất** khi sửa recipe/patch/cấu hình và muốn ép BitBake build lại từ đầu (từ `do_unpack`) mà không phải tải lại source từ mạng. |
| **`bitbake -c cleanall <recipe>`** | Xóa `${WORKDIR}`, **sstate-cache**, **và** file mã nguồn/archive trong **`DL_DIR`**. | Không giữ lại gì của recipe đó. | Khi file tải về trong `DL_DIR` bị lỗi/corrupt, hoặc muốn kiểm tra quá trình `do_fetch` từ đầu trên máy sạch. |



> **Lưu ý:** Hạn chế dùng `cleanall` cho các gói lớn (như `linux-yocto`, `gcc`, `qtwebengine`) nếu đường truyền mạng chậm vì sẽ phải tải lại toàn bộ mã nguồn từ đầu.