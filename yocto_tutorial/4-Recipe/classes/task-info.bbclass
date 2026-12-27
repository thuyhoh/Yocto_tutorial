python do_fetch_info() {
    bb.plain("Fetching %s-%s..." % (d.getVar('PN'), d.getVar('PV')))
}
addtask fetch_info before do_fetch

python do_unpack_info() {
    bb.plain("Unpacking %s-%s..." % (d.getVar('PN'), d.getVar('PV')))
}
addtask unpack_info after do_fetch before do_unpack

python do_patch_info() {
    bb.plain("Patching %s-%s..." % (d.getVar('PN'), d.getVar('PV')))
}
addtask patch_info after do_unpack before do_patch

python do_configure_info() {
    bb.plain("Configuring %s-%s..." % (d.getVar('PN'), d.getVar('PV')))
}
addtask configure_info after do_patch before do_configure

python do_compile_info() {
    bb.plain("Compiling %s-%s..." % (d.getVar('PN'), d.getVar('PV')))
}
addtask compile_info after do_configure before do_compile

python do_install_info() {
    bb.plain("Installing %s-%s..." % (d.getVar('PN'), d.getVar('PV')))
}
addtask install_info after do_compile before do_install

python do_build_info() {
    bb.plain("%s-%s built successfully!" % (d.getVar('PN'), d.getVar('PV')))
}
addtask build_info after do_install before do_build