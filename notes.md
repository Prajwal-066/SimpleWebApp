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
