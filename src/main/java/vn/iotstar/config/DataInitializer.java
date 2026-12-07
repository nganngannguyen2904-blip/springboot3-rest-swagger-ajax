package vn.iotstar.config;

import java.sql.Timestamp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedSampleData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                Category c1 = categoryRepository.save(new Category(null, "Điện thoại", "https://cdn-icons-png.flaticon.com/512/644/644458.png", null));
                Category c2 = categoryRepository.save(new Category(null, "Laptop", "https://cdn-icons-png.flaticon.com/512/428/428001.png", null));
                Category c3 = categoryRepository.save(new Category(null, "Thời trang Nam", "https://cdn-icons-png.flaticon.com/512/892/892458.png", null));
                Category c4 = categoryRepository.save(new Category(null, "Phụ kiện Công nghệ", "https://cdn-icons-png.flaticon.com/512/2991/2991148.png", null));

                Timestamp now = new Timestamp(System.currentTimeMillis());

                productRepository.save(new Product(null, "iPhone 15 Pro Max", 25, 29990000,
                        "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400",
                        "Chip A17 Pro, khung Titan cao cấp, camera 48MP.", 5.0, now, (short) 1, c1));
                productRepository.save(new Product(null, "Samsung Galaxy S24 Ultra", 18, 26490000,
                        "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=400",
                        "Tích hợp Galaxy AI, bút S-Pen, camera zoom 100x.", 10.0, now, (short) 1, c1));
                productRepository.save(new Product(null, "MacBook Air M3 13 inch", 12, 27990000,
                        "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400",
                        "Siêu mỏng nhẹ, chip Apple M3, thời lượng pin 18 giờ.", 3.0, now, (short) 1, c2));
                productRepository.save(new Product(null, "Laptop ASUS ROG Strix G16", 8, 34500000,
                        "https://images.unsplash.com/photo-1603302576837-37561b2e2302?w=400",
                        "Core i7 Gen 13, RTX 4060, màn hình 165Hz chuyên game.", 7.5, now, (short) 1, c2));
                productRepository.save(new Product(null, "Áo Polo Cotton Cao Cấp", 100, 350000,
                        "https://images.unsplash.com/photo-1586363104862-3a5e2ab60d99?w=400",
                        "Chất liệu cotton thoáng mát, form regular fit.", 15.0, now, (short) 1, c3));
                productRepository.save(new Product(null, "Tai nghe Sony WH-1000XM5", 30, 7990000,
                        "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=400",
                        "Chống ồn chủ động hàng đầu, âm thanh Hi-Res Audio.", 12.0, now, (short) 1, c4));
            }
        };
    }
}
