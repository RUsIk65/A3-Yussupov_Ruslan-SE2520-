package restaurant.service;

import restaurant.exceptions.DuplicateResourceException;
import restaurant.exceptions.InvalidInputException;
import restaurant.exceptions.ResourceNotFoundException;
import restaurant.model.Customer;
import restaurant.repository.CustomerRepository;
import restaurant.util.Validators;

import java.util.List;

public class CustomerService {
    private final CustomerRepository repo = new CustomerRepository();

    public Customer create(Customer customer) {
        if (customer == null) throw new InvalidInputException("Customer is null");
        Validators.requireNonBlank(customer.getName(), "Customer name is required");
        Validators.requireNonBlank(customer.getPhone(), "Customer phone is required");

        if (repo.existsByPhone(customer.getPhone())) {
            throw new DuplicateResourceException("Customer with phone already exists: " + customer.getPhone());
        }
        return repo.create(customer);
    }

    public List<Customer> getAll() {
        return repo.getAll();
    }

    public Customer getById(int id) {
        Validators.requirePositiveInt(id, "Customer id must be > 0");
        return repo.getById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found: id=" + id));
    }

    public void update(int id, Customer updated) {
        Validators.requirePositiveInt(id, "Customer id must be > 0");
        if (updated == null) throw new InvalidInputException("Updated customer is null");
        Validators.requireNonBlank(updated.getName(), "Customer name is required");
        Validators.requireNonBlank(updated.getPhone(), "Customer phone is required");

        Customer existing = getById(id);
        if (!existing.getPhone().equals(updated.getPhone()) && repo.existsByPhone(updated.getPhone())) {
            throw new DuplicateResourceException("Customer with phone already exists: " + updated.getPhone());
        }
        repo.update(id, updated);
    }

    public void delete(int id) {
        Validators.requirePositiveInt(id, "Customer id must be > 0");
        getById(id);
        repo.delete(id);
    }
}
