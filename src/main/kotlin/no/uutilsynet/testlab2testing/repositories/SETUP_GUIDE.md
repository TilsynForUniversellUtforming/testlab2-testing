# JPA Repository Setup Guide

This guide explains how to fully set up and use JPA entities with the testlab2_testing datasource.

## Step 1: Update pom.xml

Add the following dependency (if not already present):

```xml
<!-- Inside the <dependencies> section -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
```

Your project already has:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jdbc</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-hibernate</artifactId>
</dependency>
```

Both are compatible and can work alongside JPA.

## Step 2: Update application.yml

Add JPA configuration to `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    hikari:
      schema: testlab2_testing
    password:
    url: jdbc:postgresql://localhost:5432/postgres?currentSchema=testlab2_testing
    username:
  
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    hibernate:
      ddl-auto: validate  # Important: Flyway manages schema, not Hibernate
    properties:
      hibernate:
        format_sql: true
        show_sql: false  # Set to true for debugging
        dialect: org.hibernate.dialect.PostgreSQLDialect
        jdbc:
          batch_size: 20
          fetch_size: 50
  
  flyway:
    schemas: testlab2_testing
    baseline-on-migrate: false
```

**Important**: Set `ddl-auto: validate` because Flyway is managing your database schema, not Hibernate.

## Step 3: Create JPA Configuration Class (Optional but Recommended)

Create a configuration class to ensure proper scanning of entities:

```kotlin
package no.uutilsynet.testlab2testing.config

import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.transaction.annotation.EnableTransactionManagement

@Configuration
@EnableJpaRepositories(
    basePackages = ["no.uutilsynet.testlab2testing.repositories"]
)
@EnableTransactionManagement
class JpaConfiguration
```

Save this in: `src/main/kotlin/no/uutilsynet/testlab2testing/config/JpaConfiguration.kt`

## Step 4: Verify Entity Scanning

Ensure your main application class has the proper component scanning:

```kotlin
package no.uutilsynet.testlab2testing

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(
    scanBasePackages = ["no.uutilsynet.testlab2testing"]
)
class Testlab2TestingApplication

fun main(args: Array<String>) {
    runApplication<Testlab2TestingApplication>(*args)
}
```

## Step 5: Usage Examples

### Using KontrollRepository

#### In a Service Class:

```kotlin
package no.uutilsynet.testlab2testing.kontroll

import no.uutilsynet.testlab2testing.repositories.KontrollRepository
import no.uutilsynet.testlab2testing.repositories.entity.Kontroll
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class KontrollService(
    private val kontrollRepository: KontrollRepository
) {

    // Get all kontroller
    fun getAllKontroller(): List<Kontroll> {
        return kontrollRepository.findAll()
    }

    // Get kontroll by ID
    fun getKontrollById(id: Int): Kontroll? {
        return kontrollRepository.findById(id).orElse(null)
    }

    // Find kontroller by saksbehandler
    fun getKontrollerBySaksbehandler(saksbehandler: String): List<Kontroll> {
        return kontrollRepository.findBySaksbehandler(saksbehandler)
    }

    // Create new kontroll
    @Transactional
    fun createKontroll(
        tittel: String,
        saksbehandler: String,
        sakstype: String?,
        arkivreferanse: String?
    ): Kontroll {
        val kontroll = Kontroll(
            tittel = tittel,
            saksbehandler = saksbehandler,
            sakstype = sakstype,
            arkivreferanse = arkivreferanse
        )
        return kontrollRepository.save(kontroll)
    }

    // Update kontroll
    @Transactional
    fun updateKontroll(id: Int, tittel: String, saksbehandler: String): Kontroll? {
        val kontroll = kontrollRepository.findById(id).orElse(null) ?: return null
        val updated = kontroll.copy(
            tittel = tittel,
            saksbehandler = saksbehandler
        )
        return kontrollRepository.save(updated)
    }

    // Delete kontroll
    @Transactional
    fun deleteKontroll(id: Int) {
        kontrollRepository.deleteById(id)
    }
}
```

#### In a REST Controller:

```kotlin
package no.uutilsynet.testlab2testing.kontroll

import no.uutilsynet.testlab2testing.repositories.KontrollRepository
import no.uutilsynet.testlab2testing.repositories.entity.Kontroll
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/kontroller")
class KontrollController(
    private val kontrollService: KontrollService,
    private val kontrollRepository: KontrollRepository
) {

    @GetMapping
    fun getAllKontroller(): List<Kontroll> {
        return kontrollRepository.findAll()
    }

    @GetMapping("/{id}")
    fun getKontroll(@PathVariable id: Int): Kontroll? {
        return kontrollRepository.findById(id).orElse(null)
    }

    @GetMapping("/saksbehandler/{username}")
    fun getByUsername(@PathVariable username: String): List<Kontroll> {
        return kontrollRepository.findBySaksbehandler(username)
    }

    @PostMapping
    fun createKontroll(@RequestBody kontroll: Kontroll): Kontroll {
        return kontrollRepository.save(kontroll)
    }

    @PutMapping("/{id}")
    fun updateKontroll(@PathVariable id: Int, @RequestBody kontroll: Kontroll): Kontroll? {
        return if (kontrollRepository.existsById(id)) {
            kontrollRepository.save(kontroll.copy(id = id))
        } else {
            null
        }
    }

    @DeleteMapping("/{id}")
    fun deleteKontroll(@PathVariable id: Int) {
        kontrollRepository.deleteById(id)
    }
}
```

## Step 6: Migration Path from DAO to Repository

### Before (Using KontrollDAO):
```kotlin
val result = kontrollDAO.getKontroller(ids)
result.fold(
    onSuccess = { kontrollers -> /* use kontrollers */ },
    onFailure = { error -> /* handle error */ }
)
```

### After (Using KontrollRepository):
```kotlin
val kontrollers = kontrollRepository.findAllById(ids)
// or with a custom query:
val kontrollers = kontrollRepository.findByRegelsett(regelsettId)
```

## Step 7: Testing

### Example Test:

```kotlin
package no.uutilsynet.testlab2testing.repositories

import no.uutilsynet.testlab2testing.repositories.entity.Kontroll
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@DataJpaTest
class KontrollRepositoryTest {

    @Autowired
    private lateinit var kontrollRepository: KontrollRepository

    @Test
    fun `should save and retrieve kontroll`() {
        val kontroll = Kontroll(
            tittel = "Test Kontroll",
            saksbehandler = "testuser",
            sakstype = "type1",
            arkivreferanse = "ref123"
        )

        val saved = kontrollRepository.save(kontroll)
        assertNotNull(saved.id)

        val retrieved = kontrollRepository.findById(saved.id!!).orElse(null)
        assertNotNull(retrieved)
        assertEquals("Test Kontroll", retrieved?.tittel)
    }

    @Test
    fun `should find kontroller by saksbehandler`() {
        val kontroll1 = Kontroll(
            tittel = "Kontroll 1",
            saksbehandler = "user1",
            sakstype = "type1",
            arkivreferanse = "ref1"
        )
        val kontroll2 = Kontroll(
            tittel = "Kontroll 2",
            saksbehandler = "user2",
            sakstype = "type2",
            arkivreferanse = "ref2"
        )

        kontrollRepository.save(kontroll1)
        kontrollRepository.save(kontroll2)

        val result = kontrollRepository.findBySaksbehandler("user1")
        assertEquals(1, result.size)
        assertEquals("Kontroll 1", result[0].tittel)
    }
}
```

## Step 8: Troubleshooting

### Common Issues

**Issue**: `Could not find entity class for testlab2_testing.Kontroll`
- **Solution**: Ensure entities are in a package under the application's base package, or configure `@EntityScan`

**Issue**: `No property found for type`
- **Solution**: Ensure column names match the `@Column` annotation in your entity

**Issue**: `Multiple rows found` when using `findById()`
- **Solution**: Check that your ID column is a primary key and unique

**Issue**: `Flyway and Hibernate conflicts`
- **Solution**: Ensure `ddl-auto: validate` is set in application.yml

## Package Structure

```
testlab2-testing/src/main/kotlin/no/uutilsynet/testlab2testing/
├── repositories/
│   ├── entity/
│   │   ├── Kontroll.kt
│   │   ├── Testregel.kt
│   │   ├── KontrollSideutval.kt
│   │   ├── Maaling.kt
│   │   ├── Sak.kt
│   │   ├── Regelsett.kt
│   │   └── ...
│   ├── KontrollRepository.kt
│   ├── TestregelRepository.kt
│   ├── KontrollSideutvalRepository.kt
│   ├── MaalingRepository.kt
│   ├── SakRepository.kt
│   ├── RegelsettRepository.kt
│   └── README.md (this file)
├── config/
│   └── JpaConfiguration.kt
├── kontroll/
│   ├── KontrollService.kt
│   ├── KontrollController.kt
│   └── ...
└── ...
```

## Next Steps

1. Add the dependency to pom.xml
2. Create the JPA configuration class
3. Update application.yml
4. Run the application and verify no Hibernate errors
5. Create services that use the repositories
6. Update controllers to use repository-backed services
7. Gradually migrate from DAO pattern to Repository pattern

## Resources

- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [Hibernate Documentation](https://hibernate.org/)
- [Flyway with Hibernate](https://flywaydb.org/documentation/database/postgresql#hibernate)

