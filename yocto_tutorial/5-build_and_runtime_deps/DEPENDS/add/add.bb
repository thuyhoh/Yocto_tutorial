SUMMARY = "RDEPENDS example in yocto"
DESCRIPTION = "RDEPENDS example in yocto"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI =  "file://add.c \
            file://mathlib.c "

# PROVIDES = "libmath"

S = "${WORKDIR}"


do_compile() {
    ${CC} ${CFLAGS} -c ${S}/mathlib.c -o ${S}/mathlib.o
    ${AR} rcs ${S}/libmath.a ${S}/mathlib.o
    ${CC} ${CFLAGS} -c ${S}/add.c -o ${S}/add.o
    ${CC} ${CFLAGS} ${LDFLAGS} ${S}/add.o ${S}/mathlib.o -o ${S}/add
}

do_install() {
    install -d ${D}${libdir}
    install -m 0644 ${S}/libmath.a ${D}${libdir}/

    install -d ${D}${bindir}
    install -m 0755 ${S}/add ${D}${bindir}/
}

FILES:${PN} += "${libdir}/libmath.a"
