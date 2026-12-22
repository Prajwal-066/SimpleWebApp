# SimpleWebApp Notes

These notes collect the explanations and examples found in the application's Java source comments.

## Application structure and startup

- `@SpringBootApplication` marks the main class as a Spring Boot application and enables component scanning, auto-configuration, and related features.
- The `main()` method is the application entry point. Running it with `SpringApplication.run()` starts the application and its embedded Tomcat server. The app can then be opened at `http://localhost:8080/`.
- The application uses an MVC-style separation:
  - **Controllers** handle HTTP requests, process input, call services, and return responses.
  - **Services** contain business logic and operate on data for controllers.
  - **Models** represent the data structures used by services and controllers.
- Together, these layers receive requests, process data, and return results to clients. This separation helps keep code modular, testable, and maintainable.
- The application packages are `controllers`, `model`, and `services`.
- Spring Boot APIs use controllers to handle HTTP requests and return responses, services for business logic, and models to represent data.

## Controllers and request handling

- Spring MVC's `DispatcherServlet` is the Front Controller: it receives web requests and uses registered mappings such as `@RequestMapping` to find the appropriate handler method.
- `@RestController` marks a REST controller whose methods return response data directly rather than resolving a page template.
- Alternatively, `@Controller` marks a web controller; use `@ResponseBody` on methods when their return values should be sent directly to the client instead of being treated as view names.
- In `homeController`, `@RequestMapping("/")` connects the root URL to `greet()`. `@RestController` already supplies `@ResponseBody` behavior, so an explicit `@ResponseBody` is unnecessary.
- The `/about` route is also mapped in `homeController`.
- In `loginController`, `@RequestMapping("/login")` maps `/login` requests to `login()`.
- `productController` handles product requests and delegates product operations to `productService`.
- `@GetMapping` and `@PostMapping` map HTTP GET and POST requests to controller methods. `@PathVariable` extracts a value such as a product ID from the URL; `@RequestBody` reads product data from the request body.

### MVC request flow in this application

MVC stands for **Model–View–Controller**:

- **Model:** the application data. Here, `product` represents a product and its fields.
- **View:** the representation returned to the client. The product API returns JSON, which Spring/Jackson serializes from Java objects; it does not need a server-rendered HTML template for these REST endpoints.
- **Controller:** receives and routes HTTP requests. `productController` maps the `/products` endpoints and passes work to the service.

The service and repository are supporting layers, not replacements for MVC. The service handles
application operations, while the repository handles database access. With H2 persistence, a
product request travels through the layers like this:

```text
Client
  -> Spring MVC DispatcherServlet
  -> productController
  -> productService
  -> ProductRepo
  -> JPA/Hibernate
  -> H2 database
```

For a `GET /products` request, the controller calls the service, the service asks the repository
for all products, and the result travels back through the controller to the client as JSON.
For a `POST /products` request, Spring/Jackson converts the JSON request body into a `product`
object; the controller passes it to the service, which asks the repository to save it. The
response then travels back to the client. The repository and H2 database provide persistence
underneath the MVC request/response flow.

## Product model and Lombok

- The product model represents a product's data, including its ID, name, price, and quantity. Services use the model to create and return products to controllers.
- Lombok generates common code during compilation, reducing boilerplate.
- `@Data` generates getters and setters for fields, along with `equals()`, `hashCode()`, and `toString()`.
- `@AllArgsConstructor` generates a constructor with all fields as parameters; for the product model, that constructor takes all product fields.
- `@NoArgsConstructor` is also present on the model.
- The model is part of the MVC architecture: it represents product data used by the service and controller layers.

## Product service

- `@Service` marks `productService` as a service provider. It is a specialization of `@Component`, allowing Spring to detect and register the class as a bean in the application context.
- Business logic belongs in a separate service rather than in a controller. The controller calls the service to perform operations and return results.
- `productService` currently keeps a hardcoded list of products and provides methods to retrieve the list, find a product by ID, and add a product.
- The service works with the product model and returns operation results to the controller, which sends them to the client.

## Product API and client examples

- The product controller exposes routes to retrieve all products, retrieve a product by ID, and add a product.
- To add a product with Postman, choose **POST**, use `http://localhost:8080/products`, select **raw** JSON in the request body, enter the product data, and send the request. The server processes it and returns a response.
- Jackson converts JSON data to Java objects when a request is received and Java objects to JSON when a response is sent. It is included through the Spring web dependency.
- To retrieve products with Postman, choose **GET** and send a request to `http://localhost:8080/products` or `http://localhost:8080/products/{prodId}`.
- Earlier commented-out examples show using `@RequestMapping("/products")` for the list endpoint and `@RequestMapping("/products/{prodId}")` for the ID endpoint. The active implementations use `@GetMapping`.
- A commented `service.getProducts()` line is also present in `productController` as an example/reminder.

## Repository layer

The repository layer is the persistence boundary between the application and the database.
It provides methods for reading and writing entity data so that the service layer does not
have to write SQL or manage JDBC connections directly.

In a typical Spring application, the request flow is:

```text
Client -> Controller -> Service -> Repository -> Database
Database -> Repository -> Service -> Controller -> Client
```

- **Controller:** receives HTTP requests and sends HTTP responses.
- **Service:** implements application rules and coordinates operations.
- **Repository:** performs database operations and maps database rows to Java objects.
- **Database:** stores data permanently or temporarily.

In the current application, `productService` uses an in-memory Java `List<product>`.
This means there is not yet a repository layer or database persistence. All products are
lost when the application stops. The list should later be replaced with a repository interface
and JPA entities.

### Spring Data JPA repository

Spring Data JPA can create repository implementations automatically. A repository is declared
as an interface and is detected by Spring:

```java
public interface ProductRepository extends JpaRepository<product, Integer> {
}
```

`JpaRepository` provides common operations without writing implementation code, including:

- `save(entity)` - inserts or updates an entity
- `findAll()` - retrieves all entities
- `findById(id)` - retrieves one entity as an `Optional`
- `deleteById(id)` - deletes an entity by primary key
- `existsById(id)` - checks whether an entity exists

Spring Data JPA can also generate queries from descriptive method names. For example:

```java
List<product> findByName(String name);
```

Spring generates a query similar to `where name = ?` from this method declaration.

The repository belongs below the service layer. The service should call the repository,
while the controller should call the service instead of talking to the repository directly.
This separation keeps HTTP concerns out of persistence code and database concerns out of controllers.

### Repository example for a future product implementation

```java
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<product, Integer> {
    // Spring Data JPA can implement common methods automatically.
}
```

The service can then use dependency injection:

```java
@Service
public class productService {
    private final ProductRepository repository;

    public productService(ProductRepository repository) {
        this.repository = repository;
    }
}
```

Constructor injection is generally preferred because it makes dependencies explicit and
allows the service to be tested with a mock repository.

## Database connection

A database connection is a communication link from the Java application to a database.
JDBC is the Java API used to open and manage these connections. A database operation
generally follows this flow:

```text
Application -> DataSource -> JDBC Connection -> SQL Statement -> Database
```

The application normally does not create JDBC connections manually. Spring Boot creates
a `DataSource`, a pool of reusable connections, from properties in `application.properties`.
HikariCP is commonly used as the connection pool.

### Connection properties in this project

The current database configuration is:

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
```

- `spring.datasource.url` identifies the database location.
- `spring.datasource.driverClassName` identifies the JDBC driver class.
- `spring.datasource.username` and `spring.datasource.password` are the database credentials.
- `spring.h2.console.enabled=true` enables the browser-based H2 console.

Spring Boot's default convention is to name JDBC properties with hyphen-separated keys:

```properties
spring.datasource.driver-class-name=org.h2.Driver
```

The camel-case form `driverClassName` is often accepted through relaxed binding, but the
hyphenated form is clearer and should be preferred.

### H2 connection URL

`jdbc:h2:mem:testdb` has these parts:

- `jdbc:h2` selects the H2 JDBC database.
- `mem` means in-memory storage.
- `testdb` is the database name.

With an in-memory database, tables and data exist only while the JVM is running.
Restarting the application or stopping the JVM removes the data.

For persistent file storage, an H2 URL could use a form such as:

```properties
spring.datasource.url=jdbc:h2:file:./data/testdb
```

The file name and location can vary with application requirements. H2 is useful for
development and testing because it is lightweight and can run embedded inside the JVM.

### H2 console

After the application starts, the H2 console can be opened at:

```text
http://localhost:8080/h2-console
```

Use the JDBC URL shown in the application logs or configure the login with:

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: leave blank

The H2 console is a development tool. It should not be publicly exposed in production.

## JPA

JPA, or Java Persistence API, is the Java specification for object-relational mapping.
It describes how Java objects are mapped to database tables.

### ORM and entities

Object-relational mapping (ORM) bridges object-oriented Java code and relational tables:

```text
Java object -> JPA provider -> SQL -> Database table
Database table -> SQL -> JPA provider -> Java object
```

Hibernate is the JPA implementation commonly used by Spring Boot. JPA is the specification;
Hibernate is one implementation of that specification.

A JPA entity is a Java class mapped to a database table. It will normally be annotated with:

- `@Entity` - marks the class as a JPA entity
- `@Table` - optionally selects a table name
- `@Id` - marks the primary key field
- `@GeneratedValue` - configures primary-key generation

A future JPA version of the product model might look like this:

```java
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer prodId;

    private String name;
    private double price;
    private int quantity;
}
```

This example maps to a `products` table. The `prodId` field is the primary key and may be
generated by the database.

### Entity lifecycle

A JPA entity can be in one of these states:

- **Transient:** created with `new`, but not associated with the persistence context.
- **Managed/Persistent:** associated with an active persistence context.
- **Detached:** was managed previously, but is no longer associated with the persistence context.
- **Removed:** scheduled for deletion.

JPA tracks managed entities. After changes are made to them, the persistence context can
produce SQL updates automatically. This is called dirty checking.

### EntityManager

`EntityManager` is JPA's low-level API for managing entity persistence. It can:

- persist and remove entities
- find entities by primary key
- run JPQL queries
- manage transactions and the persistence context

Most simple Spring Data JPA applications do not use `EntityManager` directly because
`JpaRepository` provides the common operations.

### JPQL

JPQL is JPA's object-oriented query language. It works with entity names and fields,
not with physical database table and column names.

For example:

```java
@Query("SELECT p FROM product p WHERE p.price > :price")
List<product> findExpensiveProducts(@Param("price") double price);
```

Native SQL queries use database table and column names instead and are less portable.

## H2 database

H2 is an embedded relational database written in Java. It can be run:

- in memory
- in a local file
- in server mode

This project uses the in-memory mode, so H2 is suitable for learning, development,
and automated tests. It is not used as the application's permanent repository unless
the database is intentionally configured for persistent file or server storage.

### Maven dependencies used for persistence

The project includes:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-h2console</artifactId>
</dependency>
```

- `spring-boot-starter-data-jpa` brings in JPA, Hibernate, Spring Data JPA, JDBC, and transaction support.
- `com.h2database:h2` provides the H2 database and JDBC driver at runtime.
- `spring-boot-h2console` enables Spring Boot's H2 console integration.

At startup, Spring Boot reads the datasource properties and automatically configures
the JDBC `DataSource`, JPA `EntityManagerFactory`, transaction management, and related beans
when the required dependencies are present.

## JPA configuration properties

Common JPA properties include:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

- `ddl-auto=create-drop` creates tables at startup and drops them at shutdown.
- `show-sql=true` prints generated SQL.
- `format_sql=true` makes printed SQL easier to read.

For in-memory learning and tests, `create-drop` can be useful. For a real application,
schema changes should normally be managed through migration tools such as Flyway or
Liquibase instead of letting Hibernate modify the production schema.

## How persistence will fit into this application

The product application can move from an in-memory list to JPA persistence in these steps:

1. Add `@Entity`, `@Id`, and key-generation annotations to `product`.
2. Create a `ProductRepository` interface that extends `JpaRepository`.
3. Inject `ProductRepository` into `productService`.
4. Replace list operations with repository operations.
5. Add an in-memory H2 datasource configuration.
6. Test the application and inspect the database in `/h2-console`.

The target request flow becomes:

```text
POST /products
  -> productController
  -> productService
  -> ProductRepository.save(entity)
  -> H2 database
```

This separation is easier to maintain because:

- controllers remain responsible for HTTP mapping,
- services contain application rules,
- repositories manage persistence,
- JPA maps entities to database tables,
- H2 provides a development database,
- Spring Boot auto-configures the connection and JPA infrastructure.

## Follow-up: adding a repository and H2 persistence

The earlier sections describe the original list-based implementation and the planned persistence
work. I have since completed the transition to a repository and H2:

1. Marked `product` with JPA's `@Entity` and `@Id` annotations. The `prodId` field is the primary key.
2. Created the `repository` package and `ProductRepo`, which extends `JpaRepository<product, Integer>`. Spring Data JPA generates its implementation and provides common CRUD methods.
3. Added Spring Data JPA, H2, and the H2 console dependencies to `pom.xml`.
4. Configured `jdbc:h2:mem:testdb`, enabled the H2 console, and enabled generated SQL logging in `application.properties`.
5. Injected `ProductRepo` into `productService`. The service now calls `findAll()`, `findById()`, `save()`, and `deleteById()` rather than relying on its old in-memory list.
6. Kept the existing controller-to-service flow; the service now delegates persistence to the repository.

The implemented request flow is:

```text
HTTP request
  -> productController
  -> productService
  -> ProductRepo (Spring Data JPA)
  -> Hibernate/JPA
  -> H2 database
```

The API uses `GET /products` and `GET /products/{prodId}` to read products, `POST /products`
to add one, `PUT /products` to save a product, and `DELETE /products/{prodId}` to delete one.
`save()` can insert a new product or save changes under an existing ID; the current update
service method does not first check that the product exists.

The H2 console is available at `http://localhost:8080/h2-console`. Connect with JDBC URL
`jdbc:h2:mem:testdb`, username `sa`, and a blank password. This is an in-memory database, so its
data is temporary and starts empty again after the application restarts.
