# Copilot Pattern 3 — Unit Test Generation

## The Pattern
Write a comment describing what to test. Copilot generates the full test method.

## Example

```java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @InjectMocks private ProductService productService;

    // Test: createProduct should save the entity and return a ProductResponse
    // Mock: productRepository.save() returns a Product with id=1
    @Test
    void createProduct_Success() {
        // Copilot generates: given/when/then with all mocks and assertions
    }

    // Test: getProductById should throw RuntimeException when product not found
    // Use assertThatThrownBy
    @Test
    void getProductById_NotFound_ThrowsException() {
        // Copilot generates the full mock setup and assertion
    }

    // Test: getAllProducts should return a paginated response
    // Mock: productRepository.findAll(Pageable) returns a Page with 3 products
    @Test
    void getAllProducts_ReturnsPaginatedResponse() {
        // Copilot generates Page mock and assertions
    }
}
```

## Tips
- Describe the scenario (happy path, error case, edge case)
- Mention the mock return value
- Mention the assertion style (assertThat, assertThatThrownBy, verify)
- Copilot generates realistic test data — review it for domain accuracy
