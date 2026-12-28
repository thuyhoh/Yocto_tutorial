# Class

- Trong Yocto Project, class (file có đuôi .bbclass) là cơ chế dùng để tái sử dụng code và logic build giữa nhiều recipe khác nhau. vidu: cmake, qmake, module, ...
- Trong từng recipe 
``` 
inherit <class>
```
- Toàn cục (INHERIT) local.conf/distro.conf
```
INHERIT += "<class>"
```
- meta-*/classes/*.bbclass
### Cấu trúc file .bbclass
- Các biến mặc định (nên dùng ?= để recipe con có thể ghi đè nếu muốn).
- Các hàm shell hoặc Python dùng chung.
- Các task (do_compile, do_install, hoặc task tự định nghĩa bằng addtask).


