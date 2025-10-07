package market.service;

import market.model.Product;
import market.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    ProductService productService;
    ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        //simulate with mocks the product Repository which is a layer under the service
        productRepository = mock(ProductRepository.class);
        productService = new ProductService();
        productService.productRepository = productRepository;
    }

    @Test
    void saveProduct() {
        Product prod = new Product();
        prod.setId(1L);
        prod.setName("Testing");
        prod.setDescription("Description testing");
        prod.setPrice(10);
        prod.setStock(5);
        when(productRepository.save(any(Product.class))).thenReturn(prod);
        Product prodSaved = productService.saveProduct(prod);
        assertNotNull(prodSaved);
        assertEquals(prod.getDescription(), prodSaved.getDescription());
        assertEquals(prod.getPrice(), prodSaved.getPrice());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateProduct() {
        Product prod = new Product();
        prod.setId(10);
        prod.setName("Testing Edit");
        when(productRepository.save(any())).thenReturn(prod);
        Product res = productService.updateProduct(prod);
        assertEquals(prod.getName(), res.getName());
        assertNotNull(res);
        verify(productRepository).save(prod);
    }

    @Test
    void deleteProduct() {
        Product prod = new Product();
        doNothing().when(productRepository).delete(prod);
        productService.deleteProduct(prod);
        verify(productRepository, times(1)).delete(prod);
    }

    @Test
    void deleteProductById() {
        Product p = new Product();
        doNothing().when(productRepository).deleteById(1L);
        productService.deleteProductById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void findProductById() {
        Product prod = new Product();
        prod.setId(1);
        prod.setName("Simulation");
        when(productRepository.findById(1L)).thenReturn(Optional.of(prod));
        Optional<Product> respProd = productService.findProductById(1L);
        assertEquals(respProd.get().getId(), prod.getId());
        assertNotNull(respProd);
        verify(productRepository).findById(1L);
    }

    @Test
    void findAllProduct() {
        Product prod1 = new Product();
        Product prod2 = new Product();
        prod1.setName("Testing1");
        prod2.setName("Testing2");
        when(productRepository.findAll()).thenReturn(List.of(prod1, prod2));
        List<Product> list = productService.findAllProduct();
        assertEquals(list.get(0).getName(), prod1.getName());
    }
}