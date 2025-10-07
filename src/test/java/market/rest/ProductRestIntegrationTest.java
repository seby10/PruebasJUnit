package market.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import market.model.Product;
import market.service.ProductService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public class ProductRestIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductService productService;

    @BeforeEach
    void setUp() {
        Product p1 = create("TestProduct1");
        Product p2 = create("TestProduct2");
        productService.saveProduct(p1);
        productService.saveProduct(p2);
    }

//    @AfterEach
//    void tearDown() {
//        List<Product> productList = productService.findAllProduct();
//        for (Product p : productList) {
//            productService.deleteProduct(p);
//        }
//    }

    public Product create(String name) {
        Product prod = new Product();
        prod.setName(name);
        prod.setDescription(name + " Description");
        prod.setPrice(10);
        prod.setStock(5);
        return prod;
    }


    @Test
    void findAllProducts() throws Exception {
        mockMvc.perform(get("/product/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void findProductById() throws Exception {
        mockMvc.perform(get("/product/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TestProduct1"));
    }

    @Test
    void saveProduct() throws Exception {
        Product p = new Product();
        p.setName("ProductTest1");
        mockMvc.perform(post("/product/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(p)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("ProductTest1"));
    }

    @Test
    void deleteProductById() throws Exception {
        mockMvc.perform(delete("/product/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto eliminado exitosamente"));

    }

    @Test
    void updateProduct() throws Exception {
        Product p = create("Changed");
        mockMvc.perform(put("/product/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(p)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Changed"));
    }

    @Test
    void updateProductWrong() throws Exception {
        Product p = create("Changed");
        mockMvc.perform(put("/product/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(p)))
                .andExpect(status().isNotFound());
    }

}
