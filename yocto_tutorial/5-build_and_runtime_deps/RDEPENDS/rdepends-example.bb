SUMMARY = "RDEPENDS example in yocto"
DESCRIPTION = "RDEPENDS example in yocto"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://helloworld.sh"

S = "${WORKDIR}"

# RDEPENDS:${PN} = " bash"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/helloworld.sh ${D}${bindir}/
}
