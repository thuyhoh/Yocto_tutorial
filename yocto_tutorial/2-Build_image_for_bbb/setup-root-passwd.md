# Setup root password

- Tạo chuỗi mật khẩu đã mã hóa 
``` sh
# ~/
printf "%q\n" "$(openssl passwd <passwd>)"
```

``` sh
# conf/local.conf
EXTRA_IMAGE_FEATURES:remove = " debug-tweaks"
EXTRA_IMAGE_FEATURES:append = " allow-root-login"

ROOT_PASSWORD = "<passwd_code>"

INHERIT += "extrausers"
EXTRA_USERS_PARAMS = "usermod -p '${ROOT_PASSWORD}' root;"
```

- rebuild and flash