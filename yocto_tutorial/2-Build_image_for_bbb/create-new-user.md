# Create new user
- Tạo chuỗi mật khẩu đã mã hóa 
``` sh
# ~/
printf "%q\n" "$(openssl passwd -6 <passwd>)"
```
- Cấu trúc recipe
``` sh
meta-*/newuser/
└── newuser.bb
```

- File recipe 
``` bb
LICENSE = "CLOSED"

inherit useradd

NEW_USER = "<new_user>"
PASSWD = "<passwd_code>"

USERADD_PACKAGES = "${PN}"

USERADD_PARAM:${PN} = "-d /home/${NEW_USER} -p '${PASSWD}' -s /bin/sh ${NEW_USER}"

do_install() {
    install -d ${D}/home/${NEW_USER}
}

FILES:${PN} += "/home/${NEW_USER}"
```

- rebuild and flash

