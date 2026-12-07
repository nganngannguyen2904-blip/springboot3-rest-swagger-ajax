package vn.iotstar.controller.api;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/product")
@Tag(name = "Product API", description = "CRUD RESTful API cho bảng Products kèm upload hình ảnh")
public class ProductAPIController {

    @Autowired
    private IProductService productService;

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IStorageService storageService;

    @GetMapping
    @Operation(summary = "Lấy danh sách tất cả Product")
    public ResponseEntity<Response> getAllProduct() {
        return new ResponseEntity<>(new Response(true, "Thành công", productService.findAll()), HttpStatus.OK);
    }

    @GetMapping(path = "/{id}")
    @Operation(summary = "Lấy chi tiết Product theo ID (GET)")
    public ResponseEntity<Response> getProductById(@PathVariable("id") Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", product.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/getProduct")
    @Operation(summary = "Lấy chi tiết Product theo ID (POST)")
    public ResponseEntity<Response> getProduct(@Validated @RequestParam("id") Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", product.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Thêm mới Product (hỗ trợ upload hình ảnh)")
    public ResponseEntity<Response> addProduct(
            @Validated @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile productImages,
            @Validated @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @Validated @RequestParam("description") String description,
            @Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {

        Optional<Product> optProduct = productService.findByProductName(productName);
        if (optProduct.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Sản phẩm này đã tồn tại trong hệ thống", optProduct.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category với ID: " + categoryId, null),
                    HttpStatus.BAD_REQUEST);
        }

        Product product = new Product();
        product.setProductName(productName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount != null ? discount : 0.0);
        product.setDescription(description);
        product.setQuantity(quantity);
        product.setStatus(status != null ? status : (short) 1);
        product.setCategory(optCategory.get());
        product.setCreateDate(new Timestamp(System.currentTimeMillis()));

        if (productImages != null && !productImages.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            String filename = storageService.getStorageFilename(productImages, uuString);
            product.setImages(filename);
            storageService.store(productImages, filename);
        }

        Product saved = productService.save(product);
        return new ResponseEntity<>(new Response(true, "Thêm sản phẩm thành công", saved), HttpStatus.OK);
    }

    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật Product theo ID (hỗ trợ upload hình ảnh mới)")
    public ResponseEntity<Response> updateProduct(
            @Validated @RequestParam("productId") Long productId,
            @Validated @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile productImages,
            @Validated @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @Validated @RequestParam("description") String description,
            @Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {

        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category với ID: " + categoryId, null),
                    HttpStatus.BAD_REQUEST);
        }

        Product existing = optProduct.get();
        existing.setProductName(productName);
        existing.setUnitPrice(unitPrice);
        existing.setDiscount(discount != null ? discount : 0.0);
        existing.setDescription(description);
        existing.setQuantity(quantity);
        existing.setStatus(status != null ? status : (short) 1);
        existing.setCategory(optCategory.get());

        if (productImages != null && !productImages.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            String filename = storageService.getStorageFilename(productImages, uuString);
            existing.setImages(filename);
            storageService.store(productImages, filename);
        }

        Product updated = productService.save(existing);
        return new ResponseEntity<>(new Response(true, "Cập nhật sản phẩm thành công", updated), HttpStatus.OK);
    }

    @DeleteMapping(path = "/deleteProduct")
    @Operation(summary = "Xóa Product theo ID")
    public ResponseEntity<Response> deleteProduct(@Validated @RequestParam("productId") Long productId) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.BAD_REQUEST);
        }
        Product deleted = optProduct.get();
        productService.delete(deleted);
        return new ResponseEntity<>(new Response(true, "Xóa sản phẩm thành công", deleted), HttpStatus.OK);
    }
}
