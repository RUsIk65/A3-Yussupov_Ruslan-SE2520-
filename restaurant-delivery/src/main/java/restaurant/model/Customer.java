package restaurant.model;

import restaurant.model.interfaces.Validatable;

public class Customer extends BaseEntity implements Validatable {
    private String phone;
    private String address;

    public Customer() {}

    public Customer(int id, String name, String phone, String address) {
        super(id, name);
        this.phone = phone;
        this.address = address;
    }

    @Override
    public String entityType() {
        return "Customer";
    }

    @Override
    public String describe() {
        return shortLabel() + " | phone=" + phone + (address != null ? " | address=" + address : "");
    }

    @Override
    public void validate() {
        if (getName() == null || getName().isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Customer phone must not be blank");
        }
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone == null ? null : phone.trim(); }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address == null ? null : address.trim(); }
}
