package market.service;

import market.model.Customer;
import market.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.configuration.IMockitoConfiguration;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomerServiceTest {
    private CustomerService service;
    private CustomerRepository repository;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(CustomerRepository.class);
        service = new CustomerService();
        service.customerRepository = repository;
    }

    public Customer createCustomer() {
        Customer customer = new Customer();
        customer.setId("1801");
        customer.setName("Test");
        customer.setLastName("Subject");
        customer.setWeight(69.5);
        return customer;
    }

    @Test
    void findCustomerById() {
        Customer customer = createCustomer();
        when(repository.findById(1801L)).thenReturn(Optional.of(customer));

        Optional<Customer> result = service.findCustomerById("1801");

        assertTrue(result.isPresent());
        assertEquals("1801", result.get().getId());
        verify(repository).findById(1801L);
    }

    @Test
    void findAllCustomers() {
        Customer c1 = createCustomer();
        Customer c2 = new Customer();
        c2.setId("1802");
        c2.setName("John");
        c2.setLastName("Doe");
        c2.setWeight(60.0);

        when(repository.findAll()).thenReturn(List.of(c1, c2));

        List<Customer> all = service.findAllCustomers();

        assertNotNull(all);
        assertEquals(2, all.size());
        assertEquals("1801", all.get(0).getId());
        assertEquals("1802", all.get(1).getId());
        verify(repository).findAll();
    }

    @Test
    void saveCustomer() {
        Customer customer = createCustomer();
        when(repository.save(any(Customer.class))).thenReturn(customer);
        Customer savedCustomer = service.saveCustomer(customer);
        verify(repository).save(any(Customer.class));
        assertNotNull(savedCustomer);
        assertEquals(savedCustomer.getId(), customer.getId());
        assertEquals(savedCustomer.getName(), customer.getName());
        assertEquals(savedCustomer.getLastName(), customer.getLastName());
        assertEquals(savedCustomer.getWeight(), customer.getWeight());
        assertEquals(savedCustomer.getBirthDate(), customer.getBirthDate());

    }

    @Test
    void updateCustomer() {
        Customer existing = createCustomer();
        existing.setName("Updated");

        when(repository.save(any(Customer.class))).thenReturn(existing);

        Customer updated = service.updaCustomer(existing);

        assertNotNull(updated);
        assertEquals("Updated", updated.getName());
        verify(repository).save(existing);
    }

    @Test
    void deleteCustomer() {
        Customer customer = createCustomer();

        service.deleteCustomer(customer);

        verify(repository).delete(customer);
    }

    @Test
    void deleteCustomerById() {
        Long id = 1801L;

        service.deleteCustomerById(String.valueOf(id));

        verify(repository).deleteById(id);
    }
}