SUMMARY = "Simple Qt5 Hello World application"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

DEPENDS += "qtbase"

SRC_URI = " \
    file://main.cpp \
    file://hello-qt.pro \
"

S = "${WORKDIR}"

inherit qmake5
# inherit cmake

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/hello-qt ${D}${bindir}/hello-qt
}
