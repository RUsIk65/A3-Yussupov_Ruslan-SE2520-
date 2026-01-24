# Restaurant Delivery (Java + JDBC + PostgreSQL) — Assignment 3

## Overview
This project is a console-based Restaurant/Delivery management system built with **Java + JDBC** and **PostgreSQL**.  
It demonstrates **OOP principles** (abstraction, inheritance, interfaces, composition/aggregation, polymorphism), a **layered architecture** (Controller → Service → Repository), **CRUD operations** for all entities, validation, and **custom exception hierarchy**.

### Main features
- Manage **Customers**
- Manage **Menu Items**
- Create **Orders** and add/remove/update **Order Items**
- View order details and calculate totals
- Update order status with basic business rules
- Handles invalid input, duplicates, missing resources, and database errors via custom exceptions

---

## Technologies
- Java (Console app)
- JDBC (PreparedStatement only)
- PostgreSQL
- Maven/Gradle (depending on your project setup)

---

## Project Structure
src/main/java/.../restaurant/
├─ Main.java
├─ controller/
│ ├─ ConsoleController.java
│ └─ MenuPrinter.java
├─ service/
│ ├─ CustomerService.java
│ ├─ MenuItemService.java
│ └─ OrderService.java
├─ repository/
│ ├─ CustomerRepository.java
│ ├─ MenuItemRepository.java
│ ├─ OrderRepository.java
│ └─ OrderItemRepository.java
├─ model/
│ ├─ BaseEntity.java
│ ├─ Customer.java
│ ├─ MenuItem.java
│ ├─ Order.java
│ ├─ OrderItem.java
│ ├─ OrderStatus.java
│ └─ interfaces/
│ ├─ Validatable.java
│ └─ Priced.java
├─ db/
│ └─ DatabaseConnection.java
└─ exceptions/
├─ InvalidInputException.java
├─ DuplicateResourceException.java
├─ ResourceNotFoundException.java
└─ DatabaseOperationException.java

markdown
Копировать код

---

## Database (PostgreSQL)

### Schema
The DB contains 4 tables with constraints and relations:
- `customers` (unique phone)
- `menu_items` (unique name, price > 0)
- `orders` (FK to customers)
- `order_items` (FK to orders and menu_items, qty > 0, unique(order_id, menu_item_id))

### ER / Relationships
- One **Customer** → many **Orders**
- One **Order** → many **OrderItems**
- One **MenuItem** → can appear in many **OrderItems**

### Setup SQL
All SQL scripts are in:
- `sql/schema.sql` (tables + constraints)
- `sql/seed.sql` (optional test data)

---

## Installation & Run

### 1) Create database
```sql
CREATE DATABASE restaurant;
2) Run schema (and seed)
Run in pgAdmin / psql:

sql/schema.sql

sql/seed.sql (optional)

3) Configure connection
Edit:
src/main/resources/application.properties

Example:

properties
Копировать код
db.url=jdbc:postgresql://localhost:5432/restaurant
db.user=postgres
db.password=YOUR_PASSWORD
4) Run project
If using Maven:

bash
Копировать код
mvn clean package
java -jar target/restaurant-delivery-1.0.0.jar
Or run Main.java from IDE.

CRUD Operations Implemented
Customers
Create customer

Get all customers

Get customer by id

Update customer

Delete customer

Menu Items
Create menu item

Get all menu items

Get menu item by id

Update menu item

Delete menu item

Orders
Create order (requires existing customer)

Get all orders

Get order by id

Update order status

Delete order

Order Items
Add item to order

List items by order

Update quantity

Remove item from order

Full CRUD is supported via repository methods

OOP Requirements (How this project satisfies them)
1) Abstract class (BaseEntity)
BaseEntity contains:

Fields: id, name

At least 2 abstract methods (example: entityType(), shortInfo() / or similar)

At least 1 concrete method (example: printBasicInfo() / toString() helper)

Encapsulation via getters/setters

2) Inheritance (2+ subclasses)
Customer extends BaseEntity

MenuItem extends BaseEntity
Both override abstract methods.

3) Interfaces (2+)
Validatable — void validate()

Priced — BigDecimal getPrice()
Implemented in models/services (example: MenuItem provides price, models validate their fields).

4) Composition / Aggregation
Aggregation: Order references Customer (customer exists independently)

Composition: Order contains list of OrderItem objects (items are part of an order)

5) Polymorphism
Project uses BaseEntity references (e.g. list of entities) and calls overridden methods from subclasses.

Validation & Business Rules
Validation examples
Name cannot be blank

price > 0

qty > 0

IDs must be positive

Customer phone is unique

Menu item name is unique

Foreign keys must exist (customer/menu item/order)

Business rules examples
Cannot create an order for a non-existing customer

Cannot add an order item for a non-existing menu item

Status change is validated (basic allowed statuses)

Exception Handling (Custom Exception Hierarchy)
All errors are handled through custom exceptions:

InvalidInputException — invalid values (empty name, qty <= 0, etc.)

DuplicateResourceException extends InvalidInputException — unique constraint-like issues (phone/name already exists)

ResourceNotFoundException — resource id not found (customer/order/item)

DatabaseOperationException — SQL/JDBC errors, connection failures, unexpected DB issues

UML Diagram (Simplified)
You can paste this into Mermaid renderer (Markdown supported in many editors):

mermaid
Копировать код
classDiagram
  class BaseEntity {
    -int id
    -String name
    +getId()
    +setId()
    +getName()
    +setName()
    +entityType()* 
    +shortInfo()*
    +printBasicInfo()
  }

  class Customer
  class MenuItem
  BaseEntity <|-- Customer
  BaseEntity <|-- MenuItem

  class Order {
    -int id
    -Customer customer
    -OrderStatus status
    -List~OrderItem~ items
    +getTotal()
  }

  class OrderItem {
    -int id
    -int orderId
    -MenuItem menuItem
    -int qty
    -BigDecimal unitPrice
    +lineTotal()
  }

  class Validatable {
    <<interface>>
    +validate()
  }

  class Priced {
    <<interface>>
    +getPrice()
  }

  Customer ..|> Validatable
  MenuItem ..|> Validatable
  MenuItem ..|> Priced
  OrderItem ..|> Priced

  Customer "1" --> "many" Order : places
  Order "1" --> "many" OrderItem : contains
  MenuItem "1" --> "many" OrderItem : used in
