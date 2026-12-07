package vn.iotstar;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class RestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSwaggerUiAndOpenApiDocsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/category']").exists())
                .andExpect(jsonPath("$.paths['/api/product']").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void testCategoryAndProductCrudLifecycle() throws Exception {
        // 1. List seeded categories
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body", hasSize(greaterThanOrEqualTo(4))));

        // 2. Add new category with multipart file
        MockMultipartFile iconFile = new MockMultipartFile("icon", "test.png", "image/png", "dummy-img".getBytes());
        String addCatResponse = mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Đồ gia dụng Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.categoryName", is("Đồ gia dụng Test")))
                .andReturn().getResponse().getContentAsString();

        JsonNode catNode = objectMapper.readTree(addCatResponse).get("body");
        long categoryId = catNode.get("categoryId").asLong();

        // 3. Update category
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/category/updateCategory")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("categoryName", "Đồ gia dụng Updated"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryName", is("Đồ gia dụng Updated")));

        // 4. Add product in that category
        MockMultipartFile prodImg = new MockMultipartFile("imageFile", "prod.jpg", "image/jpeg", "dummy-prod".getBytes());
        String addProdResponse = mockMvc.perform(multipart("/api/product/addProduct")
                        .file(prodImg)
                        .param("productName", "Nồi chiên không dầu Test")
                        .param("unitPrice", "1990000")
                        .param("discount", "10")
                        .param("description", "Dung tích 6L")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("quantity", "15")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.productName", is("Nồi chiên không dầu Test")))
                .andReturn().getResponse().getContentAsString();

        long productId = objectMapper.readTree(addProdResponse).get("body").get("productId").asLong();

        // 5. Update product
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/product/updateProduct")
                        .param("productId", String.valueOf(productId))
                        .param("productName", "Nồi chiên Updated")
                        .param("unitPrice", "1790000")
                        .param("discount", "15")
                        .param("description", "Dung tích 8L")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("quantity", "20")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productName", is("Nồi chiên Updated")));

        // 6. Delete product & category
        mockMvc.perform(delete("/api/product/deleteProduct").param("productId", String.valueOf(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)));

        mockMvc.perform(delete("/api/category/deleteCategory").param("categoryId", String.valueOf(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)));
    }

    @Test
    void testAjaxThymeleafPagesRender() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/products")).andExpect(status().isOk());
    }
}
