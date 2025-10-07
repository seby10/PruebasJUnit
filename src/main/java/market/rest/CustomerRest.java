package market.rest;

import market.model.Customer;
import market.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/customer/")
public class CustomerRest {

    @Autowired
    CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<Customer>> findAllCustomers() {
        return ResponseEntity.ok(customerService.findAllCustomers());
    }

    @GetMapping("{id}")
    public ResponseEntity<Customer> findCustomerById(@PathVariable String id) {
        Optional<Customer> c = customerService.findCustomerById(id);
        return c.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Customer> saveCustomer(@RequestBody Customer c) {
        Customer customer = customerService.saveCustomer(c);
        try {
            return ResponseEntity.created(new URI("/customer/" + customer.getId())).body(customer);
        } catch (URISyntaxException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable String id, @RequestBody Customer c) {
        Optional<Customer> existingCustomer = customerService.findCustomerById(id);
        if (existingCustomer.isEmpty()) {
            return ResponseEntity.notFound().build();
        } else {
            existingCustomer.get().setName(c.getName());
            existingCustomer.get().setLastName(c.getLastName());
            existingCustomer.get().setWeight(c.getWeight());
            existingCustomer.get().setBirthDate(c.getBirthDate());
            return ResponseEntity.ok(customerService.saveCustomer(existingCustomer.get()));
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        customerService.deleteCustomerById(id);
        Optional<Customer> c = customerService.findCustomerById(id);
        if (c.isEmpty()) {
            return ResponseEntity.ok().body("Customer deleted successfully");
        } else {
            return ResponseEntity.badRequest().body("Problems eliminating the customer");
        }

    }
}
