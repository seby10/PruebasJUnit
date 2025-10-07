package market.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import market.model.Product;
import market.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductRest.class)
class ProductRestTest {
    @MockBean
    private ProductService productService;

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Product create() {
        Product prod = new Product();
        prod.setId(1);
        prod.setName("Testing Rest");
        prod.setDescription("Test Description");
        prod.setPrice(10);
        prod.setStock(5);
        return prod;
    }

    @Test
    void saveProduct() throws Exception {
        Product prod = create();
        when(productService.saveProduct(any(Product.class))).thenReturn(prod);
        mockMvc.perform(post("/product/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prod))
                ) //SIMULATE THE HTTP REQUEST: DELETE, POST, PUT, UPDATE
                .andExpect(status().isCreated()) //VERIFY THE RESPONSE - ONE OR MORE
                .andExpect(jsonPath("$.id").value(1));
    }

//    @Test
//    void saveProductWithURISyntaxException() throws Exception {
//        Product prod = create();
//        Product savedProduct = create();
//        savedProduct.setId(1L);
//
//        when(productService.saveProduct(any(Product.class))).thenReturn(savedProduct);
//
//        try (MockedConstruction<URI> mockedUri = mockConstruction(URI.class,
//                (mock, context) -> {
//                    // Cuando se llame al constructor URI, lanzar URISyntaxException
//                    when(mock.getPath()).thenThrow(new URISyntaxException("invalid", "Invalid URI"));
//                })) {
//
//            mockMvc.perform(post("/product/")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(objectMapper.writeValueAsString(prod)))
//                    .andExpect(status().isBadRequest());
//        }
//    }

    @Test
    void updateProduct() throws Exception {
        Product prod = create();
        when(productService.findProductById(anyLong())).thenReturn(Optional.of(prod));
        when(productService.saveProduct(any(Product.class))).thenReturn(prod);
        mockMvc.perform(put("/product/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prod)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Test Description"));
    }

    @Test
    void updateProductEmpty() throws Exception {
        Product prod = create();
        when(productService.findProductById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(put("/product/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prod)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteProductById() throws Exception {
        doNothing().when(productService).deleteProductById(anyLong());
        mockMvc.perform(delete("/product/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto eliminado exitosamente"));
    }

    @Test
    void deleteProductByIdIncorrect() throws Exception {
        doNothing().when(productService).deleteProductById(anyLong());
        when(productService.findProductById(anyLong())).thenReturn(Optional.of(create()));
        mockMvc.perform(delete("/product/4"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Problemas al eliminar"));
    }

    @Test
    void findAllProduct() throws Exception {
        when(productService.findAllProduct()).thenReturn(List.of(create(), create()));
        mockMvc.perform(get("/product/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(2))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void findProductById() throws Exception {
        Product p = create();
        when(productService.findProductById(p.getId())).thenReturn(Optional.of(p));
        mockMvc.perform(get("/product/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Testing Rest"));
    }
}