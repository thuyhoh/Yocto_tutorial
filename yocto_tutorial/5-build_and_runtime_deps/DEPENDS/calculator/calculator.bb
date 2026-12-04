SUMMARY = "RDEPENDS example in yocto"
DESCRIPTION = "RDEPENDS example in yocto"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI =  "file://calculate.c "

DEPENDS = "add"
# DEPENDS = "libmath"

S = "${WORKDIR}"


do_compile() {
    ${CC} ${CFLAGS} ${LDFLAGS} ${S}/calculator.c -L${STAGING_LIBDIR} -lmath -o ${S}/calculator
}

do_install() {

    install -d ${D}${bindir}
    install -m 0755 ${S}/calculator ${D}${bindir}/
}


