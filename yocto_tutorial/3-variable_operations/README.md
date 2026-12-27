# Yocto Variable Operators

## 1. Các biến cơ bản trong Yocto (Recipe Variables)
* **`PN`** (*Package Name*): Tên của package/recipe.
* **`PV`** (*Package Version*): Phiên bản của package.
* **`PR`** (*Package Revision*): Số lần chỉnh sửa/build lại của package (mặc định thường là `r0`).
* **`WORKDIR`**: Thư mục làm việc chính nơi BitBake thực hiện giải nén, cấu hình, biên dịch và đóng gói recipe.
* **`S`** (*Source Directory*): Thư mục chứa mã nguồn đã được giải nén.
* **`B`** (*Build Directory*): Thư mục nơi mã nguồn được biên dịch (mặc định thường trùng với `S`).
* **`D`** (*Destination Directory*): Thư mục đích dùng để cài đặt các file output (giả lập root filesystem cho package đó).

## 2. Các toán tử gán biến trong BitBake

#### Gán và ghi đè (Basic & Immediate Assignment)
* **`=` (Simple Assignment):** Gán giá trị bình thường. Giá trị của biến sẽ được đánh giá (expand) ở giai đoạn cuối của quá trình parse (*lazy evaluation*).
* **`=` vs `:=` (Immediate Variable Expansion):** Toán tử `:=` đánh giá và gán giá trị **ngay lập tức** tại thời điểm BitBake đọc dòng đó.

#### Thiết lập giá trị mặc định (Default Assignment)
* **`?=` (Setting a default value):** Chỉ gán giá trị nếu biến chưa được gán trước đó. Nếu có nhiều câu lệnh `?=`, câu lệnh **đầu tiên** sẽ được áp dụng.
* **`??=` (Setting a weak default value):** Thiết lập giá trị mặc định yếu hơn `?=`. Nếu có nhiều câu lệnh `??=`, câu lệnh **cuối cùng** sẽ được áp dụng. Giá trị chỉ được gán ở cuối quá trình parse nếu không có `=` hay `?=` nào ghi đè.

#### Nối chuỗi (Appending & Prepending)
* **`+=`** (*Append with space*): Thêm giá trị vào **cuối** biến, tự động chèn thêm một khoảng trắng.
* **`=+`** (*Prepend with space*): Thêm giá trị vào **đầu** biến, tự động chèn thêm một khoảng trắng.
* **`.=`** (*Append without space*): Thêm giá trị vào **cuối** biến, **không** chèn khoảng trắng.
* **`=.`** (*Prepend without space*): Thêm giá trị vào **đầu** biến, **không** chèn khoảng trắng.

#### Override Syntax (Cú pháp nâng cao)
* **`:append`**: Nối thêm giá trị vào cuối biến ở giai đoạn cuối cùng của quá trình parse (không tự động thêm khoảng trắng, bạn phải tự thêm nếu cần, ví dụ: `" foo"`).
* **`:prepend`**: Chèn thêm giá trị vào đầu biến ở giai đoạn cuối (cần tự thêm khoảng trắng nếu cần, ví dụ: `"foo "`).
* **`:remove`**: Xóa một chuỗi/từ cụ thể ra khỏi giá trị của biến ở giai đoạn cuối.



## 3. Show variable value
``` 
# Xem giá trị cuối cùng và lịch sử gán của một biến cụ thể
bitbake -e <recipe-name> | grep "^<var-name>="

# Xem giá trị cuối cùng và lịch sử gán của biến
bitbake-getvar -r <recipe-name> <recipe-name>

# Chỉ lấy đúng giá trị 
bitbake-getvar -r <recipe-name> <recipe-name> --value
```


