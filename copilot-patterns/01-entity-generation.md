# Copilot Pattern 1 — Entity Generation

## The Pattern
Write a detailed comment describing the entity. Copilot generates the full class.

## Example

```java
// JPA Entity for a Product with:
// - id (auto-generated Long)
// - name (not null, max 200 chars)
// - description (TEXT)
// - price (BigDecimal, not null, min 0.01)
// - stock (Integer, not null, min 0)
// - category (String)
// - createdAt / updatedAt (audit fields, auto-managed)
// Include: @Entity, @Table, Lombok @Getter @Setter @Builder, @PrePersist hook
@Entity
```

**What Copilot generates:** Complete entity with all annotations, validation, Lombok, audit fields.

## Tips
- Be specific about types (Long vs int, BigDecimal vs double)
- Mention constraints (not null, unique, min/max)
- Mention which Lombok annotations you want
- Mention JPA-specific things (@Enumerated, @OneToMany, cascade)

## Time saved: ~5-10 minutes per entity
