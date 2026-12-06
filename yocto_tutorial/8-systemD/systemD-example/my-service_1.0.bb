SUMMARY = "MY SYSTEMD SERVICE EXAMPLE"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://my-app.c \
    file://my-app.service\
"


EXTRA_OEMAKE:append = " DESTDIR=${D} BINDIR=${bindir}"
EXTRA_OEMAKE:append = " TARGET=${PN} "
S = "${WORKDIR}"

inherit systemd

SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "my-app.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

do_compile() {
    ${CC} ${CFLAGS} ${LDFLAGS} ${WORKDIR}/my-app.c -o ${B}/my-app
}

do_install() {
    # Cài binary ứng dụng
    install -d ${D}${bindir}
    install -m 0755 ${B}/my-app ${D}${bindir}/my-app

    # Cài file systemd unit vào /lib/systemd/system
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/my-app.service ${D}${systemd_system_unitdir}/my-app.service
}

