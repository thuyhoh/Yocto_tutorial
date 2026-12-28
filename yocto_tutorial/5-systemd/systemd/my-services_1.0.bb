SUMMARY = "Simple hello world recipe"
DESCRIPTION = "Minimal recipe demonstrating in Yocto."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://helloworld.c \
    file://my-app.service \
    "

S = "${WORKDIR}"

do_compile() {
    ${CC} ${CFLAGS} ${LDFLAGS} ${S}/helloworld.c -o 
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/helloworld ${D}${bindir}/helloworld

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/my-app.service ${D}${systemd_system_unitdir}/my-app.service
}

FILES:${PN} += " \
    ${systemd_system_unitdir}/my-app.service \
"
