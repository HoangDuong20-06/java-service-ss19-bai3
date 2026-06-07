# VẬN DỤNG CHUYÊN SÂU: TỐI ƯU HÓA QUY TRÌNH REFRESH TOKEN

## 1. Bối cảnh & Nghiệp vụ

Trong hệ thống thanh toán điện tử hiện đại, JWT (JSON Web Token) được sử dụng rộng rãi để xác thực và phân quyền người dùng. Thông thường hệ thống sẽ sử dụng hai loại token:

- Access Token: thời gian sống ngắn, dùng để truy cập các API được bảo vệ.
- Refresh Token: thời gian sống dài hơn, dùng để cấp lại Access Token mới khi Access Token hết hạn.

Mỗi khi người dùng đăng nhập thành công, hệ thống sẽ tạo một Access Token và một Refresh Token. Access Token được gửi trong các request để xác thực người dùng, còn Refresh Token được lưu trữ an toàn phía client và được sử dụng để yêu cầu cấp lại Access Token mới mà không cần đăng nhập lại.

Hiện tại hệ thống đang phục vụ số lượng lớn người dùng và hỗ trợ đăng nhập trên nhiều thiết bị khác nhau như:

- Điện thoại Android
- Điện thoại iPhone
- Máy tính cá nhân
- Máy tính bảng

Mỗi lần đăng nhập trên một thiết bị mới, hệ thống sẽ tạo một Refresh Token riêng.

Tuy nhiên cơ chế hiện tại chỉ cho phép thu hồi một Refresh Token cụ thể khi người dùng đăng xuất. Điều này dẫn đến nhiều vấn đề về bảo mật và quản lý phiên làm việc, đặc biệt đối với các hệ thống thanh toán điện tử yêu cầu mức độ an toàn cao.

---

# 2. Phân tích cơ chế hiện tại

## 2.1 RefreshTokenService hiện tại

Thông thường RefreshTokenService sẽ bao gồm các phương thức:

```java
createRefreshToken()

findByToken()

verifyExpiration()

deleteByToken()
```

### createRefreshToken()

Chức năng:

- Tạo Refresh Token mới.
- Gán thời gian hết hạn.
- Lưu token vào database.

Ưu điểm:

- Triển khai đơn giản.
- Dễ quản lý đối với hệ thống nhỏ.

Nhược điểm:

- Không lưu thông tin thiết bị.
- Không hỗ trợ quản lý đa thiết bị.

---

### findByToken()

Chức năng:

- Tìm Refresh Token dựa trên giá trị token.

Ưu điểm:

- Hỗ trợ quá trình refresh Access Token.

Nhược điểm:

- Chỉ tìm được token.
- Không xác định được token thuộc thiết bị nào.

---

### verifyExpiration()

Chức năng:

- Kiểm tra Refresh Token còn hiệu lực hay không.

Nếu token hết hạn:

- Xóa token khỏi database.
- Ném exception.

Ưu điểm:

- Đảm bảo token hết hạn không được sử dụng.

Nhược điểm:

- Chỉ hoạt động khi người dùng thực hiện refresh token.
- Token hết hạn nhưng không được sử dụng vẫn tồn tại trong database.

---

### deleteByToken()

Chức năng:

- Xóa một Refresh Token cụ thể.

Ưu điểm:

- Hỗ trợ chức năng logout cơ bản.

Nhược điểm:

- Chỉ xóa được một token.
- Không hỗ trợ logout nhiều thiết bị.
- Không hỗ trợ logout toàn bộ phiên đăng nhập.

---

## 2.2 RefreshTokenRepository hiện tại

Thông thường Repository sẽ bao gồm:

```java
findByToken()

deleteByToken()
```

Repository chỉ hỗ trợ thao tác với một token riêng lẻ.

Hệ thống chưa có khả năng:

- Xóa token theo user.
- Xóa token theo thiết bị.
- Tìm token theo thiết bị.
- Dọn dẹp token hết hạn tự động.

Đây là hạn chế lớn khi số lượng người dùng tăng cao.

---

# 3. Đánh giá hiệu quả cơ chế thu hồi token hiện tại

Hiện tại hệ thống chỉ thu hồi Refresh Token của phiên đăng nhập hiện tại.

Ví dụ:

Người dùng đăng nhập trên:

| Thiết bị | Refresh Token |
|-----------|-----------|
| Android | Token A |
| Laptop | Token B |
| iPad | Token C |

Khi người dùng logout trên Android:

```text
Token A -> Bị xóa
Token B -> Vẫn hoạt động
Token C -> Vẫn hoạt động
```

Như vậy:

- Chỉ một phiên bị đăng xuất.
- Các phiên khác vẫn tiếp tục tồn tại.

Đối với hệ thống thông thường, cơ chế này có thể chấp nhận được.

Tuy nhiên đối với hệ thống thanh toán điện tử, đây là một điểm yếu bảo mật nghiêm trọng.

Ví dụ:

- Người dùng làm mất điện thoại.
- Người dùng bị lộ Refresh Token.
- Người dùng nghi ngờ tài khoản bị truy cập trái phép.

Trong các trường hợp trên, người dùng cần thu hồi toàn bộ các phiên đăng nhập để bảo vệ tài khoản.

Hệ thống hiện tại không đáp ứng được yêu cầu này.

---

# 4. Các hạn chế hiện tại của hệ thống

## 4.1 Không quản lý Refresh Token theo thiết bị

Refresh Token hiện tại không chứa bất kỳ thông tin nào về thiết bị.

Ví dụ:

```text
Token A
Token B
Token C
```

Hệ thống không biết:

- Token nào thuộc Android.
- Token nào thuộc Laptop.
- Token nào thuộc iPhone.

Hậu quả:

- Không thể logout từng thiết bị.
- Không thể quản lý phiên đăng nhập.
- Không thể hiển thị danh sách thiết bị đang hoạt động.

---

## 4.2 Không hỗ trợ Logout All Devices

Trong các hệ thống hiện đại, người dùng thường yêu cầu:

- Đăng xuất tất cả thiết bị.
- Thu hồi toàn bộ phiên làm việc.
- Bảo vệ tài khoản khi phát hiện bất thường.

Ví dụ:

Người dùng đổi mật khẩu.

Theo yêu cầu bảo mật, toàn bộ Refresh Token cũ phải bị vô hiệu hóa.

Hệ thống hiện tại không hỗ trợ.

---

## 4.3 Không tự động dọn dẹp token hết hạn

Refresh Token sau khi hết hạn vẫn tồn tại trong database.

Ví dụ:

```text
Token A hết hạn -> Vẫn tồn tại
Token B hết hạn -> Vẫn tồn tại
Token C hết hạn -> Vẫn tồn tại
```

Theo thời gian:

- Database ngày càng lớn.
- Tốn tài nguyên lưu trữ.
- Tăng thời gian truy vấn.
- Tăng rủi ro bảo mật.

---

## 4.4 Khó mở rộng trong tương lai

Do không lưu thông tin thiết bị nên hệ thống khó triển khai các tính năng:

- Quản lý thiết bị đăng nhập.
- Hiển thị lịch sử đăng nhập.
- Cảnh báo đăng nhập bất thường.
- Thu hồi phiên theo thiết bị.

---

# 5. Đề xuất phương án cải tiến

## 5.1 Bổ sung deviceId vào Refresh Token

Mỗi Refresh Token cần được gắn với một thiết bị hoặc một phiên đăng nhập duy nhất.

Entity RefreshToken được bổ sung:

```java
private String deviceId;
```

Ví dụ:

| Thiết bị | DeviceId |
|-----------|-----------|
| Android | UUID-111 |
| iPhone | UUID-222 |
| Laptop | UUID-333 |

Thông tin lưu trữ:

```text
id
token
expiryDate
deviceId
userId
```

Nhờ đó hệ thống có thể xác định chính xác token thuộc thiết bị nào.

---

## 5.2 Cập nhật createRefreshToken()

Khi người dùng đăng nhập:

Frontend gửi:

```json
{
  "username": "admin",
  "password": "123456",
  "deviceId": "UUID-111"
}
```

Backend:

```java
createRefreshToken(userId, deviceId);
```

Token mới sẽ được lưu cùng deviceId.

Ví dụ:

```text
User A
├── Android -> Token A
├── Laptop -> Token B
└── iPhone -> Token C
```

---

## 5.3 Logout thiết bị hiện tại

Bổ sung endpoint:

```http
POST /api/auth/logout
```

Request:

```json
{
  "userId": 1,
  "deviceId": "UUID-111"
}
```

Server thực hiện:

```java
deleteByUserIdAndDeviceId(
    userId,
    deviceId
);
```

Kết quả:

```text
Android -> Logout
Laptop -> Vẫn hoạt động
iPhone -> Vẫn hoạt động
```

---

## 5.4 Logout tất cả thiết bị

Bổ sung endpoint:

```http
POST /api/auth/logoutAllDevices
```

Request:

```json
{
  "userId": 1
}
```

Server thực hiện:

```java
deleteByUserId(userId);
```

Ví dụ SQL:

```sql
DELETE FROM refresh_tokens
WHERE user_id = ?;
```

Kết quả:

```text
Android -> Logout
Laptop -> Logout
iPhone -> Logout
```

Toàn bộ phiên đăng nhập bị vô hiệu hóa.

---

# 6. Thiết kế cơ chế tự động dọn dẹp token hết hạn

Để tránh tích tụ dữ liệu không cần thiết trong database, cần xây dựng cơ chế tự động dọn dẹp Refresh Token hết hạn.

Tạo phương thức:

```java
cleanupExpiredTokens()
```

Quy trình:

### Bước 1

Tìm tất cả token hết hạn.

```java
findByExpiryDateBefore(
    Instant.now()
);
```

### Bước 2

Lấy danh sách token hết hạn.

### Bước 3

Xóa toàn bộ token đó.

```java
deleteAll(expiredTokens);
```

### Bước 4

Scheduler thực hiện định kỳ.

Ví dụ:

```java
@Scheduled(cron = "0 0 * * * *")
```

Ý nghĩa:

- Chạy mỗi giờ một lần.
- Tự động dọn dẹp dữ liệu cũ.

Lợi ích:

- Giảm kích thước database.
- Tăng hiệu năng hệ thống.
- Giảm rủi ro bảo mật.

---

# 7. Các phương thức cần bổ sung

## RefreshTokenRepository

```java
Optional<RefreshToken> findByUserIdAndDeviceId(
        Long userId,
        String deviceId
);

void deleteByUserId(
        Long userId
);

void deleteByUserIdAndDeviceId(
        Long userId,
        String deviceId
);

List<RefreshToken> findByExpiryDateBefore(
        Instant now
);
```

## RefreshTokenService

```java
logoutCurrentDevice()

logoutAllDevices()

cleanupExpiredTokens()
```

---

# 8. Tầm quan trọng của deviceId

deviceId là thành phần cốt lõi của giải pháp cải tiến.

Vai trò:

- Định danh duy nhất từng thiết bị.
- Liên kết Refresh Token với thiết bị cụ thể.
- Hỗ trợ quản lý nhiều phiên đăng nhập.
- Hỗ trợ logout từng thiết bị.
- Hỗ trợ hiển thị danh sách thiết bị đang hoạt động.
- Tăng cường bảo mật hệ thống.

Nếu không có deviceId, hệ thống chỉ biết token thuộc người dùng nào nhưng không biết token đó thuộc thiết bị nào.

---

# 9. Kết luận

Giải pháp bổ sung deviceId vào Refresh Token kết hợp với cơ chế logout theo thiết bị, logout toàn bộ thiết bị và tự động dọn dẹp token hết hạn giúp giải quyết triệt để các hạn chế của hệ thống hiện tại.

Giải pháp này mang lại nhiều lợi ích:

- Tăng cường bảo mật tài khoản.
- Hỗ trợ quản lý đa thiết bị.
- Cho phép thu hồi phiên linh hoạt.
- Giảm dữ liệu dư thừa trong database.
- Tối ưu hiệu năng hệ thống.
- Nâng cao trải nghiệm người dùng.

Đây là hướng triển khai phù hợp cho các hệ thống yêu cầu mức độ bảo mật cao như ví điện tử, ngân hàng số, hệ thống thanh toán trực tuyến và các nền tảng tài chính hiện đại.