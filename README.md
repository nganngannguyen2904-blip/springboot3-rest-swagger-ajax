# Spring Boot 3 - CRUD RESTful API, Swagger 3 & AJAX (Category & Product)

Dự án thực hành môn **Lập trình Web (WEBPR330479 - HCMUTE)** gồm:
- **Mục 2**: CRUD RESTful API cho bảng `Categories` & `Products` trên Spring Boot 3 kèm Upload File (`IStorageService`).
- **Mục 3**: Cấu hình **Swagger 3 (SpringDoc OpenAPI 3)**.
- **Mục 4**: Render dữ liệu và thực hiện CRUD trên bảng `Categories` và `Products` bằng **jQuery AJAX + Bootstrap 5 Modal + Thymeleaf**.

## Yêu cầu môi trường
- JDK 21 (hoặc JDK 17+)
- Apache Maven 3.8+
- SQL Server (tuỳ chọn, mặc định chạy profile `h2` để chạy thử & chấm bài ngay lập tức)

## Cấu hình Database
Trong [application.properties](src/main/resources/application.properties):
- **Mặc định (`spring.profiles.active=h2`)**: Dùng H2 In-Memory ở chế độ `MODE=MSSQLServer`, tự động seed dữ liệu mẫu. H2 Console tại `http://localhost:8082/h2-console`.
- **Dùng SQL Server (`spring.profiles.active=sqlserver`)**: Đổi `spring.profiles.active=sqlserver` và cập nhật `username`/`password`/`databaseName` trong [application-sqlserver.properties](src/main/resources/application-sqlserver.properties).

## Cách chạy ứng dụng
```bash
mvn spring-boot:run
```

## Các đường dẫn chính
| Chức năng | Đường dẫn |
|---|---|
| Trang chủ | http://localhost:8082/ |
| Quản lý Category (AJAX) | http://localhost:8082/admin/categories |
| Quản lý Product (AJAX) | http://localhost:8082/admin/products |
| Swagger 3 UI | http://localhost:8082/swagger-ui/index.html |
| OpenAPI 3 JSON | http://localhost:8082/v3/api-docs |
| H2 Console (khi dùng profile `h2`) | http://localhost:8082/h2-console |

## Danh sách REST API Endpoints
### Category (`/api/category`)
- `GET /api/category` — Lấy tất cả Category
- `GET /api/category/{id}` / `POST /api/category/getCategory?id=...` — Lấy Category theo ID
- `POST /api/category/addCategory` (`multipart/form-data`: `categoryName`, `icon`) — Thêm Category
- `PUT /api/category/updateCategory` (`multipart/form-data`: `categoryId`, `categoryName`, `icon`) — Cập nhật Category
- `DELETE /api/category/deleteCategory?categoryId=...` — Xóa Category

### Product (`/api/product`)
- `GET /api/product` — Lấy tất cả Product
- `GET /api/product/{id}` / `POST /api/product/getProduct?id=...` — Lấy Product theo ID
- `POST /api/product/addProduct` (`multipart/form-data`: `productName`, `unitPrice`, `discount`, `description`, `categoryId`, `quantity`, `status`, `imageFile`) — Thêm Product
- `PUT /api/product/updateProduct` (`multipart/form-data`: `productId`, ...) — Cập nhật Product
- `DELETE /api/product/deleteProduct?productId=...` — Xóa Product
