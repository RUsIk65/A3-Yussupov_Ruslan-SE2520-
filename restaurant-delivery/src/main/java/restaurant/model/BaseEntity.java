package restaurant.model;

public abstract class BaseEntity {
    private int id;
    private String name;

    protected BaseEntity() {}

    protected BaseEntity(int id, String name) {
        this.id = id;
        setName(name);
    }

    public abstract String entityType();
    public abstract String describe();

    public String shortLabel() {
        return "[" + entityType() + "] #" + id + " " + name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }
}
