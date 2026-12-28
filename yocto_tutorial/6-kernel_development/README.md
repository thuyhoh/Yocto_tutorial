# Kernel development with yocto

## 1. Config kernel
- Cấu trúc của linux recipe
```
meta-mylayer/
└── recipes-kernel/
    └── linux/
        ├── linux-yocto_%.bbappend   (hoặc theo phiên bản cụ thể, vd: linux-yocto_5.15.bbappend)
        └── linux-yocto/
            ├── file.cfg
            └── defconfig
```
- Mở menuconfig
```
bitbake -c menuconfig virtual/kernel
```
- Lưu lại cấu hình thành file defconfig
```
bitbake -c savedefconfig virtual/kernel
```
- lưu lại cấu hình về dạng file diffconfig
```
bitbake -c diffconfig virtual/kernel
```

## 2. Kernel module
### out-of tree module
### build in tree module

**`Note`**: inherit module phải được thêm vào recipe

