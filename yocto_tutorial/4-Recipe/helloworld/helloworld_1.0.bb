SUMMARY = "Simple hello world recipe"
DESCRIPTION = "Minimal recipe demonstrating in Yocto."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://helloworld.c\
    file://Makefile\
    "

S = "${WORKDIR}"

# EXTRA_OEMAKE:append = " DESTDIR=${D} BINDIR=${bindir}"

do_compile() {
    ${CC} ${CFLAGS} ${LDFLAGS} ${S}/helloworld.c -o ${B}/helloworld
#    oe_runmake
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/helloworld ${D}${bindir}/helloworld
#    oe_runmake install DESTDIR="${D}" BINDIR="${bindir}"
}
