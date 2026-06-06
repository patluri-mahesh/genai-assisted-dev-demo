# Copilot Pattern 4 — REST Controller Generation

## The Pattern
Write a comment listing the endpoints. Copilot generates the full controller.

## Example

```java
// REST Controller for Product management
// Endpoints:
//   GET    /api/products           - list all (paginated, query params: page, size, sortBy)
//   GET    /api/products/{id}      - get by id
//   GET    /api/products/search    - search by keyword (query param: keyword)
//   POST   /api/products           - create (ADMIN role only, @Valid body)
//   PUT    /api/products/{id}      - update (ADMIN role only)
//   DELETE /api/products/{id}      - delete (ADMIN role only)
// All responses wrapped in ApiResponse<T>
// Inject: ProductService
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    // Copilot generates all methods with proper annotations
}
```

## Tips
- List all endpoints in comments before the class
- Mention security requirements (which endpoints need auth/role)
- Mention response wrapper type (ApiResponse<T>, PageResponse<T>)
- Mention validation requirements (@Valid)
