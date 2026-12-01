# Repository Package - JPA Implementation

This package contains Spring Data JPA entities and repositories for the `testlab2_testing` PostgreSQL schema.

## Overview

The repository pattern replaces the need for custom DAO (Data Access Object) classes by providing:
- Automatic CRUD operations
- Custom query methods with minimal boilerplate
- Type-safe database access
- Integration with Spring's transaction management
- Support for complex queries using `@Query` annotations

## Directory Structure

```
repositories/
├── entity/                          # JPA Entity classes
│   ├── Kontroll.kt                 # Main control entity
│   ├── Testregel.kt                # Test rule entity
│   ├── KontrollSideutval.kt        # Side element entity
│   ├── Maaling.kt                  # Measurement entity
│   ├── Sak.kt                      # Case entity
│   ├── Regelsett.kt                # Rule set entity
│   └── ...                          # Additional entities (to be created)
│
├── KontrollRepository.kt            # Repository for Kontroll
├── TestregelRepository.kt           # Repository for Testregel
├── KontrollSideutvalRepository.kt  # Repository for KontrollSideutval
├── MaalingRepository.kt             # Repository for Maaling (to be created)
├── SakRepository.kt                 # Repository for Sak (to be created)
├── RegelsettRepository.kt           # Repository for Regelsett (to be created)
│
├── SETUP_GUIDE.md                   # Complete setup and usage guide
└── README.md                         # This file
```

## Available Repositories

### KontrollRepository
Manages `Kontroll` entities - the main control/test entity.

**Key Methods**:
- `findBySaksbehandler(username)` - Find controls by user
- `findByTittel(title)` - Find controls by title
- `findByRegelsett(id)` - Find controls by rule set
- `findByUtval(id)` - Find controls by selection
- `findByTestregel(id)` - Find controls using specific test rules
- `findByLoeysing(id)` - Find controls for a specific solution

### TestregelRepository
Manages `Testregel` entities - test rule definitions.

**Key Methods**:
- `findByType(type)` - Find test rules by type
- `findByKravId(id)` - Find test rules for specific requirements
- `findByRegelsett(id)` - Find rules in a rule set
- `findByKontroll(id)` - Find rules used in a control

### KontrollSideutvalRepository
Manages `KontrollSideutval` entities - side elements/URLs in controls.

**Key Methods**:
- `findByKontrollId(id)` - Find all side elements for a control
- `findByLoeysingId(id)` - Find side elements for a solution
- `findByUrl(url)` - Find side elements by URL
- `deleteByKontrollId(id)` - Delete all side elements for a control

## Usage Examples

### Basic CRUD Operations

```kotlin
// Injecting repository
@Autowired
private lateinit var kontrollRepository: KontrollRepository

// Create
val kontroll = Kontroll(
    tittel = "New Control",
    saksbehandler = "user123",
    sakstype = "type1",
    arkivreferanse = "REF-001"
)
val saved = kontrollRepository.save(kontroll)

// Read
val retrieved = kontrollRepository.findById(1)

// Update
val updated = saved.copy(tittel = "Updated Title")
kontrollRepository.save(updated)

// Delete
kontrollRepository.deleteById(1)

// List all
val all = kontrollRepository.findAll()
```

### Custom Queries

```kotlin
// Find by specific field
val byUser = kontrollRepository.findBySaksbehandler("user123")

// Find with multiple conditions
val byUserAndType = kontrollRepository.findBySaksbehandlerAndSakstype("user123", "type1")

// Complex query with joins
val byRegelsett = kontrollRepository.findByRegelsett(5)

// Native SQL if needed (use @Query annotation)
@Query(nativeQuery = true, value = """
    SELECT * FROM testlab2_testing.kontroll 
    WHERE oppretta_dato > :startDate
""")
fun findByCreatedAfter(@Param("startDate") date: Instant): List<Kontroll>
```

## Entity Relationships

### Kontroll
- **One-to-Many**: Has many `KontrollSideutval` elements
- **Many-to-Many**: Associated with multiple `Testregel` rules
- **Many-to-Many**: Associated with multiple `Loeysing` solutions

### Testregel
- **Many-to-Many**: Associated with multiple `Kontroll` controls
- **Many-to-Many**: Part of multiple `Regelsett` rule sets

### KontrollSideutval
- **Many-to-One**: Belongs to one `Kontroll`

## Migration from DAO Pattern

### Before (Using KontrollDAO):
```kotlin
class KontrollService(private val kontrollDAO: KontrollDAO) {
    fun getKontroller(): Result<List<KontrollDB>> {
        return kontrollDAO.getKontroller()
    }
}
```

### After (Using KontrollRepository):
```kotlin
@Service
class KontrollService(private val kontrollRepository: KontrollRepository) {
    fun getKontroller(): List<Kontroll> {
        return kontrollRepository.findAll()
    }
}
```

## Important Notes

1. **Transactions**: Use `@Transactional` annotation on service methods that modify data
2. **Lazy Loading**: Related entities are loaded on demand (marked with `fetch = FetchType.LAZY`)
3. **Flyway Integration**: Flyway manages migrations; Hibernate is set to `validate` mode
4. **Null Safety**: Kotlin's null-safety is preserved with nullable columns marked as `?`
5. **Data Class Usage**: Entities are data classes for better Kotlin integration

## Configuration

Requires the following in `application.yml`:
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Important!
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

See `SETUP_GUIDE.md` for complete setup instructions.

## To Create Additional Entities

Follow the pattern used in `Kontroll.kt`:
1. Create entity class with `@Entity` and `@Table` annotations
2. Add columns with `@Column` annotations
3. Create repository interface extending `JpaRepository<Entity, IdType>`
4. Add custom query methods as needed

## Troubleshooting

See `SETUP_GUIDE.md` section "Troubleshooting" for common issues and solutions.

## Related Documentation

- [JPA_ENTITY_ANALYSIS.md](../../../JPA_ENTITY_ANALYSIS.md) - Comprehensive analysis
- [SETUP_GUIDE.md](./SETUP_GUIDE.md) - Complete setup and usage guide
- [Spring Data JPA Reference](https://spring.io/projects/spring-data-jpa)

