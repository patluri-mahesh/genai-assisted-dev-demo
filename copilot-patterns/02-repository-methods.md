# Copilot Pattern 2 — Repository Method Generation

## The Pattern
Write the method signature intent as a comment. Copilot derives the correct JPA method name.

## Example

```java
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find products by category, sorted by price ascending
    List<Product> findByCategoryOrderByPriceAsc(String category);

    // Find products where stock is less than the given threshold (for low stock alerts)
    List<Product> findByStockLessThan(int threshold);

    // Check if a product with this name already exists in the given category
    boolean existsByNameAndCategory(String name, String category);

    // Find products with price between min and max, paginated
    Page<Product> findByPriceBetween(BigDecimal min, BigDecimal max, Pageable pageable);

    // Custom JPQL: search by keyword in name or description
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%',:kw,'%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%',:kw,'%'))")
    Page<Product> searchByKeyword(@Param("kw") String keyword, Pageable pageable);
}
```

## Tips
- Spring Data derives queries from method names — use `find`, `count`, `exists`, `delete`
- For complex queries: use `@Query` with JPQL or native SQL
- Copilot knows the JPA naming convention well — trust it for simple cases
