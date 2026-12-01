# Complete JPA Entity Model - testlab2_testing Schema

## Overview

This document describes the complete JPA entity model covering all major tables in the `testlab2_testing` PostgreSQL database schema. The model consists of 25+ entity classes and their corresponding Spring Data JPA repositories.

## Entity Categories

### 1. Core Test Entities

#### Testregel (Test Rule)
- **Table**: `testregel`
- **Purpose**: Represents accessibility test rules/requirements
- **Key Fields**: id, kravId, referanseAct, kravTilSamsvar, type
- **Repository**: `TestregelRepository`

#### Steg (Step)
- **Table**: `steg`
- **Purpose**: Represents questions/steps within a test procedure
- **Key Fields**: id, spm, hjelpetekst, type, kilde, testregelId
- **Relationships**: Many rutingar (Ruting)
- **Repository**: `StegRepository`

#### Ruting (Routing/Branching)
- **Table**: `ruting`
- **Purpose**: Represents branching logic based on step answers
- **Key Fields**: id, svar, type, stegId, rutingSteg
- **Repository**: `RutingRepository`

#### Test (Legacy Test Result)
- **Table**: `test`
- **Purpose**: Legacy test result storage for individual elements
- **Key Fields**: id, testresultat, side, elementbeskrivelse, testregelId
- **Repository**: `TestRepository`

---

### 2. Measurement/Test Run Entities

#### Maaling (Measurement)
- **Table**: `maalingv1`
- **Purpose**: Represents a measurement/test campaign
- **Key Fields**: id, namn, loeysingId, sakId, datoStart, datoSlutt
- **Relationships**: Many Testkoeyring (test runs)
- **Repository**: `MaalingRepository`

#### Testkoeyring (Test Run)
- **Table**: `testkoeyring`
- **Purpose**: Represents execution of a test for a solution
- **Key Fields**: id, maalingId, loeysingId, status, statusUrl, sistOppdatert
- **Repository**: `TestkoeyringRepository`

#### Testgrunnlag (Test Foundation)
- **Table**: `testgrunnlag`
- **Purpose**: Represents the foundation/basis for a test with UUID tracking
- **Key Fields**: id, uuid, maalingId, loeysingId
- **Relationships**: Many TestresultatIk results
- **Repository**: `TestgrunnlagRepository`

---

### 3. Test Result Entities

#### TestresultatIk (Test Result)
- **Table**: `testresultat_ik`
- **Purpose**: Stores test results for accessibility criteria
- **Key Fields**: id, testgrunnlagId, testregelId, testresultat, tal_element_* (counts)
- **Relationships**: 
  - Many TestresultatSvar (answers)
  - Many TestresultatBilde (images)
- **Repository**: `TestresultatIkRepository`

#### TestresultatSvar (Test Result Answer)
- **Table**: `testresultat_ik_svar`
- **Purpose**: Stores answers/responses for test results
- **Key Fields**: id, testresultatId, svar
- **Repository**: `TestresultatSvarRepository`

#### TestresultatBilde (Test Result Image)
- **Table**: `testresultat_bilde`
- **Purpose**: Stores screenshots/images from test results
- **Key Fields**: id, testresultatId, bilde (BYTEA)
- **Repository**: `TestresultatBildeRepository`

---

### 4. Solution/Vendor Entities

#### Loeysing (Solution/Vendor)
- **Table**: `loeysing`
- **Purpose**: Represents a solution/product being tested
- **Key Fields**: id, namn, url, orgnummer
- **Relationships**: Many-to-Many with Utval via utval_loeysing
- **Repository**: `LoeysingRepository`

#### Utval (Selection/Collection)
- **Table**: `utval`
- **Purpose**: Represents a collection of solutions
- **Key Fields**: id, namn
- **Relationships**: Many-to-Many with Loeysing
- **Repository**: `UtvalRepository`

#### CrawlResultat (Crawl Result)
- **Table**: `crawlresultat`
- **Purpose**: Stores web crawling results for a solution
- **Key Fields**: id, loeysingId, status, nettstader
- **Relationships**: Many Nettside (websites)
- **Repository**: `CrawlResultatRepository`

#### Nettside (Website)
- **Table**: `nettside`
- **Purpose**: Represents a website/page being tested
- **Key Fields**: id, crawlresultatId, url
- **Repository**: `NettsideRepository`

---

### 5. Rule Set Entities

#### Regelsett (Rule Set)
- **Table**: `regelsett`
- **Purpose**: Collections of test rules (e.g., WCAG 2.1 rules)
- **Key Fields**: id, namn
- **Relationships**: Many-to-Many with Testregel via regelsett_testregel
- **Repository**: `RegelsettRepository`

---

### 6. Case/Matter Entities

#### Sak (Case)
- **Table**: `sak`
- **Purpose**: Represents a case/matter being tracked
- **Key Fields**: id, virksomhet (org number), namn
- **Repository**: `SakRepository`

#### Brukar (User)
- **Table**: `brukar`
- **Purpose**: Represents a system user
- **Key Fields**: id, brukarnamn, rollar
- **Repository**: `BrukarRepository`

---

### 7. Governance/Enforcement Entities

#### Styringsdata (Governance Data)
- **Table**: `styringsdata`
- **Purpose**: Main entity for enforcement/governance tracking
- **Key Fields**: id, kontrollId, loeysingId, ansvarleg, frist, reaksjon
- **Relationships**: 
  - References StyringsdataPaalegg (enforcement notice)
  - References StyringsdataKlage (complaints)
  - References StyringsdataBot (penalties)
- **Repository**: `StyringsdataRepository`

#### StyringsdataPaalegg (Enforcement Notice)
- **Table**: `styringsdata_paalegg`
- **Purpose**: Represents enforcement/compliance notices
- **Key Fields**: id, vedtakDato, frist
- **Repository**: `StyringsdataPaaleggRepository`

#### SyringsdataKlage (Complaint)
- **Table**: `styringsdata_klage`
- **Purpose**: Represents complaints against enforcement actions
- **Key Fields**: id, klageType, klageMottattDato, klageAvgjortDato
- **Repository**: `StyringsdataKlageRepository`

#### SyringsdataBot (Penalty/Fine)
- **Table**: `styringsdata_bot`
- **Purpose**: Represents financial penalties
- **Key Fields**: id, beloepDag, oekingEtterDager, vedtakDato, startDato
- **Repository**: `StyringsdataBotRepository`

---

### 8. Report Entities

#### Rapport (Report)
- **Table**: `rapport`
- **Purpose**: Stores generated test reports
- **Key Fields**: id, navn, opprettaDato, rapportData (BYTEA)
- **Repository**: `RapportRepository`

---

### 9. Metadata Entities

#### Tema (Theme/Topic)
- **Table**: `tema`
- **Purpose**: Represents testing themes or topics
- **Key Fields**: id, namn
- **Repository**: `TemaRepository`

#### SideutvalType (Element Type)
- **Table**: `sideutval_type`
- **Purpose**: Represents types of side elements/selections
- **Key Fields**: id, type
- **Repository**: `SideutvalTypeRepository`

#### InnhaltypeTeesting (Content Type)
- **Table**: `innhaldstype_testing`
- **Purpose**: Represents content types for testing
- **Key Fields**: id, testregelId, innhaldstype
- **Repository**: `InhhaltypeTeestingRepository`

#### Testobjekt (Test Object)
- **Table**: `testobjekt`
- **Purpose**: Represents objects/elements being tested
- **Key Fields**: id, namn
- **Repository**: `TestobjektRepository`

---

### 10. Aggregation Entities

#### AggregeringTestregel (Aggregated Test Rule Results)
- **Table**: `aggregering_testregel`
- **Purpose**: Stores aggregated test results at rule level
- **Key Fields**: id, maalingId, loeysingId, testregelId, tal_element_*, tal_sider_*
- **Repository**: `AggregeringTestregelRepository`

#### AggregiaringSide (Aggregated Page Results)
- **Table**: `aggregering_side`
- **Purpose**: Stores aggregated results at page level
- **Key Fields**: id, maalingId, loeysingId, side, gjennomsnittlig_brudd_prosent_tr
- **Repository**: `AggregiaringSideRepository`

#### AggregiaringSuksesskriterium (Aggregated Success Criteria Results)
- **Table**: `aggregering_suksesskriterium`
- **Purpose**: Stores aggregated results at success criteria level
- **Key Fields**: id, maalingId, loeysingId, suksesskriteriumId
- **Repository**: `AggregiaringSuksesskriteriumRepository`

---

## Entity Relationships Summary

### Many-to-Many Relationships
- `Loeysing` ←→ `Utval` (via `utval_loeysing`)
- `Testregel` ←→ `Regelsett` (via `regelsett_testregel`)
- `Testregel` ←→ `Kontroll` (via `kontroll_testreglar`)
- `Loeysing` ←→ `Kontroll` (via `kontroll_loeysing`)

### One-to-Many Relationships
- `Maaling` → `Testkoeyring` (test runs for a measurement)
- `CrawlResultat` → `Nettside` (pages found during crawl)
- `Steg` → `Ruting` (branching rules for a step)
- `Testgrunnlag` → `TestresultatIk` (test results for a foundation)
- `TestresultatIk` → `TestresultatSvar` (answers for a result)
- `TestresultatIk` → `TestresultatBilde` (images for a result)

---

## Repository Interfaces

All repositories extend `JpaRepository<Entity, Integer>` and include:
- Standard CRUD operations (save, delete, findById, findAll)
- Custom finder methods for common queries
- JPQL queries using `@Query` annotation for complex relationships

### Available Operations per Repository

**Standard (available on all)**:
- `save(entity)` - Create or update
- `delete(entity)` - Delete
- `findById(id)` - Get by ID
- `findAll()` - Get all records

**Custom per repository** - See respective repository interfaces

---

## Configuration Required

### 1. Add Dependency (pom.xml)
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
```

### 2. Update application.yml
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

### 3. Scan Repositories
Repositories are auto-discovered by Spring Boot due to `@Repository` annotations.

---

## Usage Examples

### Save a Measurement with Test Run
```kotlin
val maaling = Maaling(
    namn = "WCAG 2.1 Test",
    loeysingId = 1,
    datoStart = LocalDate.now(),
    datoSlutt = LocalDate.now().plusDays(7)
)
val saved = maalingRepository.save(maaling)

val testrun = Testkoeyring(
    maalingId = saved.id,
    loeysingId = 1,
    status = "RUNNING",
    statusUrl = "http://status.example.com"
)
testkoeyringRepository.save(testrun)
```

### Find Test Results for a Solution
```kotlin
val results = testresultatIkRepository.findByTestregelId(5)
val aggregated = agregeringTestregelRepository.findByLoeysingId(1)
```

### Track Enforcement Action
```kotlin
val styringsdata = Styringsdata(
    kontrollId = 10,
    loeysingId = 1,
    ansvarleg = "user@example.com",
    frist = Instant.now().plusSeconds(86400 * 30),
    reaksjon = "NOTICE"
)
styringsdataRepository.save(styringsdata)
```

---

## Files Created

### Entity Classes (25 files in `repositories/entity/`)
1. `Kontroll.kt` - Control/audit entity
2. `Testregel.kt` - Test rule
3. `KontrollSideutval.kt` - Side element selection
4. `Maaling.kt` - Measurement
5. `Loeysing.kt` - Solution/vendor
6. `Utval.kt` - Selection/collection
7. `Regelsett.kt` - Rule set
8. `Testkoeyring.kt` - Test run
9. `Nettside.kt` - Website/page
10. `CrawlResultat.kt` - Crawl result
11. `Steg.kt` - Test step/question
12. `Ruting.kt` - Branching rule
13. `Test.kt` - Legacy test result
14. `Brukar.kt` - User
15. `Sak.kt` - Case
16. `TestresultatIk.kt` - Test result
17. `TestresultatSvar.kt` - Answer
18. `TestresultatBilde.kt` - Screenshot
19. `Testgrunnlag.kt` - Test foundation
20. `Tema.kt` - Theme
21. `SideutvalType.kt` - Element type
22. `InnhaltypeTeesting.kt` - Content type
23. `Testobjekt.kt` - Test object
24. `Rapport.kt` - Report
25. `Styringsdata.kt` - Governance data
26. `StyringsdataTypes.kt` - Paalegg, Klage, Bot entities
27. `AggregeringEntities.kt` - Aggregation entities

### Repository Interfaces (2 files)
1. `EntityRepositories1.kt` - First set of repositories
2. `EntityRepositories2.kt` - Second set of repositories

---

## Notes

- All entities use `@Entity` and `@Table` annotations with schema qualification
- Kotlin `data class` and `constructor()` patterns are used throughout
- Relationships properly configured with `cascade` and `fetch` strategies
- Null safety with Kotlin's `?` for nullable columns
- Lazy loading prevents N+1 query problems
- Flyway manages migrations; Hibernate runs in `validate` mode

---

## Conclusion

This comprehensive entity model covers all 25+ major tables in the `testlab2_testing` schema, with proper JPA annotations, relationships, and repositories ready for production use.

