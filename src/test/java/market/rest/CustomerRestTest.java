package market.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import market.model.Customer;
import market.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerRest.class)
class CustomerRestTest {

    @MockBean
    private CustomerService customerService;

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    private Customer createCustomer() {
        Customer c = new Customer();
        c.setId("1801");
        c.setName("Test");
        c.setLastName("Subject");
        c.setWeight(69.5);
        c.setBirthDate(LocalDate.parse("1999-01-10"));
        return c;
    }

    @Test
    void findCustomerById() throws Exception {
        Customer c = createCustomer();
        when(customerService.findCustomerById("1801")).thenReturn(Optional.of(c));

        mockMvc.perform(get("/customer/1801"))
                .andExpect(status().isOk())     
                .andExpect(jsonPath("$.id").value("1801"))
                .andExpect(jsonPath("$.name").value("Test"))
                .andExpect(jsonPath("$.lastName").value("Subject"));
    }

    @Test
    void saveCustomer() throws Exception {
        Customer c = createCustomer();
        when(customerService.saveCustomer(any(Customer.class))).thenReturn(c);

        mockMvc.perform(post("/customer/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(c)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1801"));
    }
}
