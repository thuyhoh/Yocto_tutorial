# Qt in yocto
## Add qt to bbb image
- Clone layer meta-qt5 đúng nhánh Yocto
```
# poky/
git clone -b <scarthgap> https://github.com/meta-qt5/meta-qt5.git
```

- Thêm meta-qt5 vào bblayers.conf
```
bitbake-layers add-layer ../meta-qt5
```
- Cấu hình backend đồ họa và font chữ
```
# build/conf/local.conf
IMAGE_INSTALL:append = " \
    qtbase \
    qtbase-plugins \
    qtdeclarative \
    qtdeclarative-qmlplugins \
    qtquickcontrols2 \
    qtquickcontrols2-qmlplugins \
    liberation-fonts \
"

DISTRO_FEATURES:remove = "opengl"
PACKAGECONFIG:append:pn-qtbase = " linuxfb fontconfig freetype"
PACKAGECONFIG:remove:pn-qtbase = "x11 wayland opengl gles2 eglfs gbm kms"

PREFERRED_PROVIDER_virtual/libgl = "mesa"
PREFERRED_PROVIDER_virtual/mesa = "mesa"
BBMASK += "ti-sgx-ddk-um ti-sgx-ddk-km mesa-pvr"
```
- build image
```
bitbake core-image-base
```
- flash image into sd-card

## Qt recipe
- **`Note`**: inherit qmake5/cmake phải có trong recipe tủy vào build system generator của qt project

## Run qt app
- set up the runtime environment
``` sh
# ~/
export XDG_RUNTIME_DIR=/tmp/runtime-root
mkdir -p "$XDG_RUNTIME_DIR"
chmod 0700 "$XDG_RUNTIME_DIR"
export QT_QPA_PLATFORM=linuxfb:fb=/dev/fb0
```
- run qt app
```
# ~/
<qt-app>
```
