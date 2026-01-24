package restaurant.service;

import restaurant.exceptions.DuplicateResourceException;
import restaurant.exceptions.InvalidInputException;
import restaurant.exceptions.ResourceNotFoundException;
import restaurant.model.MenuItem;
import restaurant.repository.MenuItemRepository;
import restaurant.util.Validators;

import java.util.List;

public class MenuItemService {
    private final MenuItemRepository repo = new MenuItemRepository();

    public MenuItem create(MenuItem item) {
        if (item == null) throw new InvalidInputException("MenuItem is null");
        Validators.requireNonBlank(item.getName(), "MenuItem name is required");
        Validators.requirePositiveMoney(item.getPrice(), "MenuItem price must be > 0");

        if (repo.existsByName(item.getName())) {
            throw new DuplicateResourceException("MenuItem with name already exists: " + item.getName());
        }
        return repo.create(item);
    }

    public List<MenuItem> getAll() {
        return repo.getAll();
    }

    public MenuItem getById(int id) {
        Validators.requirePositiveInt(id, "MenuItem id must be > 0");
        return repo.getById(id).orElseThrow(() -> new ResourceNotFoundException("MenuItem not found: id=" + id));
    }

    public void update(int id, MenuItem updated) {
        Validators.requirePositiveInt(id, "MenuItem id must be > 0");
        if (updated == null) throw new InvalidInputException("Updated MenuItem is null");
        Validators.requireNonBlank(updated.getName(), "MenuItem name is required");
        Validators.requirePositiveMoney(updated.getPrice(), "MenuItem price must be > 0");

        MenuItem existing = getById(id);
        if (!existing.getName().equalsIgnoreCase(updated.getName()) && repo.existsByName(updated.getName())) {
            throw new DuplicateResourceException("MenuItem with name already exists: " + updated.getName());
        }
        repo.update(id, updated);
    }

    public void delete(int id) {
        Validators.requirePositiveInt(id, "MenuItem id must be > 0");
        getById(id);
        repo.delete(id);
    }
}
