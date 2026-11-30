# conf file
## local.conf
- `local.conf` chứa cấu hình riêng cho một build Yocto
```
local.conf
   │
   ├── Target hardware
   ├── Distribution
   ├── Package format
   ├── Download/cache
   ├── Image features
   └── Build options 
```
### MACHINE — build cho phần cứng nào
- xác định target hardware
```
MACHINE ?= "beaglebone-yocto"
```
### DL_DIR - lưu source code đã lưu
```
DL_DIR ?= "${TOPDIR}/downloads"
```
-Lưu các source archive: 
```
downloads/
├── linux-*.tar.xz
├── gcc-*.tar.xz
└── ...
```
<br>Không phải download lại source nếu đã có.
### TMPDIR — thư mục build chính
```
tmp/
├── work/
├── deploy/
├── sysroots/
└── ...
```
### DISTRO — cấu hình distribution
- Xác định distribution configuration.
```
DISTRO ?= "poky"
```
- poky là reference distribution của Yocto Project.
### PACKAGE_CLASSES — định dạng package
```
PACKAGE_CLASSES ?= "package_rpm"
```
- Các lựa chọn phổ biến
```
PACKAGE_CLASSES ?= "package_rpm"
```

### USER_CLASSES
```
USER_CLASSES ?= "buildstats"
```
- buildstats thu thập thông tin hiệu năng build:
```
CPU
Time
I/O
Task performance
```
<br>=> hữu ích để phân tích build chậm. 
### BB_DISKMON_DIRS — theo dõi dung lượng
```
BB_DISKMON_DIRS = "\
    STOPTASKS,${TMPDIR},1G,100K \
    HALT,${TMPDIR},100M,1K \
"
```
- Theo dõi Disk space, Inodes => tránh tràn ổ đĩa
### Một số cái khác

IMAGE_INSTALL:append = " package_name"
IMAGE_INSTALL:append = " python3"

IMAGE_INSTALL:append = " git"
## bblayers.conf
- `bblayers.conf` dùng để khai báo các layer mà Yocto\BitBake được phép sử dụng khi build.
- bblayers.conf là một tệp cấu hình được các hệ thống xây dựng (build systems) sử dụng.
- Tệp này xác định tập hợp các lớp (layers) cần được đưa vào quá trình xây dựng.
- Tệp bblayers.conf chỉ định vị trí của từng lớp trên hệ thống tệp cục bộ.
### Layer
- Lớp (layer) là tập hợp các siêu dữ liệu có liên quan, cung cấp thông tin cấu hình—chẳng hạn như các công thức (recipe), tệp cấu hình và các dữ liệu khác—cần thiết để xây dựng và tùy chỉnh một ảnh hệ thống (image).
- Layer là tập hợp các metadata liên quan đến một chức năng hoặc nền tảng.
- Layer có thể chứa:
	- Recipe
	- Configuration
	- Machine configuration
	- Device Tree
	- Class
	- Image configuration

- Layer ví dụ: meta meta-poky meta-yocto-bsp

### Recipe
- Recipe (.bb) là tập hợp các hướng dẫn để BitBake build một software/package.
- Một bộ hướng dẫn để xây dựng các gói phần mềm
- Một "công thức" mô tả nơi lấy mã nguồn
- Các bản vá cần áp dụng
- Cách cấu hình mã nguồn
- Cách biên dịch mã nguồn, v.v.

Example "meta/recipes-extended/minicom/minicom_2.8.bb"

### Them du lieu package 
``` sh
# ~/poky/build/conf/local.conf
IMAGE_INSTALL:append = " package"
# Ex: IMAGE_INSTALL:append = " python3"
# Ex: IMAGE_INSTALL:append = " git"
```

### Các lệnh quan trọng 
- xem layer
```
bitbake-layers show-layers
```
```
layer                 path                                                                    priority
========================================================================================================
core                  /home/thuy/embedded_linux/yocto_project/poky/meta                       5
yocto                 /home/thuy/embedded_linux/yocto_project/poky/meta-poky                  5
yoctobsp              /home/thuy/embedded_linux/yocto_project/poky/meta-yocto-bsp             5
openembedded-layer    /home/thuy/embedded_linux/yocto_project/poky/meta-openembedded/meta-oe  5
arm-toolchain         /home/thuy/embedded_linux/yocto_project/poky/meta-arm/meta-arm-toolchain  5
meta-arm              /home/thuy/embedded_linux/yocto_project/poky/meta-arm/meta-arm          5
meta-ti-bsp           /home/thuy/embedded_linux/yocto_project/poky/meta-ti/meta-ti-bsp        6
meta-ti-extras        /home/thuy/embedded_linux/yocto_project/poky/meta-ti/meta-ti-extras     6
meta-beagle           /home/thuy/embedded_linux/yocto_project/poky/meta-ti/meta-beagle        6
meta-mylayer          /home/thuy/embedded_linux/yocto_project/poky/meta-mylayer               6

```
- thêm layer
```
bitbake-layers create-layer <path>
bitbake-layers add-layer <path>
```
- Xóa layer
```
bitbake-layers remove-layer <path>
```
- 
```
bitbake-layers show-recipes 
bitbake-layers show-recipes python3
bitbake-layers show-recipes git
```

































