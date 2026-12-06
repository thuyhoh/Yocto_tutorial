SUMMARY = "Advanced calculator built with oe_runmake and Makefile"
DESCRIPTION = "Example recipe compiling multiple C sources via Makefile using oe_runmake."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
	file://main.c\
    file://Makefile \
    "

EXTRA_OEMAKE:append = " DESTDIR=${D} BINDIR=${bindir}"

S = "${WORKDIR}"

do_compile() {
    oe_runmake
}

do_install() {
    oe_runmake install DESTDIR="${D}" BINDIR="${bindir}"
}