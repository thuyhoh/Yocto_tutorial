# Create a patch for recipe


sudo apt-get install screen -y
OE_TERMINAL = "screen"

bitbake -c devshell <recipe>
- Bên trong devshell (tại thư mục mã nguồn), khởi tạo kho lưu trữ Git, thêm toàn bộ file và thực hiện commit ban đầu
```
git init
git add *
git commit -m "Initialization"
```
3. Chỉnh sửa mã nguồn và tạo file .patch

git status
git add bbb-example.c
git commit -m "Changed the goodbye message"

git format-patch HEAD~1

SRC_URI:append = " file://0001-Changed-the-goodbye-message.patch"

bitbake -c cleanstate bbb-example