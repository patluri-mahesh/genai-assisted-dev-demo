# Copilot Pattern 5 — SQL Query Generation

## The Pattern
Write a comment describing the query in plain English. Copilot writes the SQL.

## Example

```java
// Query: Find top 10 best-selling products in the last 30 days
// Tables: orders (id, created_at), order_items (order_id, product_id, quantity)
// Group by product_id, sum quantity, order by total_sold desc, limit 10
@Query(value = "...", nativeQuery = true)
List<Object[]> findTopSellingProducts();
// Copilot generates the native SQL

// Query: Find customers who placed more than 5 orders in the current month
// with total spend > $500, sorted by total spend descending
@Query("SELECT ...")
List<CustomerSummary> findHighValueMonthlyCustomers();
// Copilot generates the JPQL
```

## Tips
- Describe joins, filters, and aggregations in plain English
- Mention whether JPQL or native SQL is preferred
- Mention the return type (entity, projection, List<Object[]>)
- Always review generated SQL for correctness — test with EXPLAIN ANALYZE
