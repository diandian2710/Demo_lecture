**Presentation Title:** Building an Online Order System with Spring Boot & Kotlin: A Learning Journey

**Audience:** Students (mentees)

**Purpose:** To mentor students by showcasing a real-world project, highlighting key development concepts, common challenges, and problem-solving approaches encountered during its creation.

---

**Slide 1: Title Slide**
*   **Title:** Building an Online Order System with Spring Boot & Kotlin
*   **Subtitle:** A Learning Journey
*   **Presenter:** [Your Name/Mentor's Name]
*   **Date:** [Current Date]
*   **Image:** A minimalist graphic representing software development or a Spring/Kotlin logo.

---

**Slide 2: Agenda - What We'll Cover**
*   **Bullet Points:**
    *   Project Overview: What are we building?
    *   Core Technologies: Our Toolkit
    *   Development Milestones: From Idea to API
    *   **"The Bumps in the Road": Challenges & Learnings**
        *   Dependency Management Nightmares (Gradle)
        *   Database Schema Management (Liquibase)
        *   Entity Relationships & JSON Serialization
        *   Testing & Debugging Strategies
    *   Q&A / Discussion
*   **Key takeaway for students:** "Learning isn't just about writing code; it's about solving problems."

---

**Slide 3: Project Overview: Online Order System**
*   **What it is:** A simple RESTful API for managing customer orders.
*   **Key Features (planned from `GEMINI.md`):**
    *   Create, Retrieve, Update, Delete Orders
    *   Customer & Order details
    *   Shipping address management
*   **High-Level Architecture (from `GEMINI.md`):**
    *   REST Controller (API layer)
    *   Service Layer (Business Logic)
    *   Repository Layer (Data Access)
    *   JPA Entities (Data Model)
*   **Image:** A simple block diagram of the layered architecture.

---

**Slide 4: Our Toolkit: Core Technologies**
*   **Bullet Points:**
    *   **Language:** Kotlin (Modern, concise, interoperable with Java)
    *   **Framework:** Spring Boot (Rapid application development, convention over configuration)
    *   **Build Tool:** Gradle (Dependency management, build automation)
    *   **Database:** PostgreSQL (Robust, relational database)
    *   **Schema Management:** Liquibase (Database version control)
    *   **Data Access:** Spring Data JPA (Simplified database interactions)
    *   **Testing:** JUnit 5, MockMvc, H2 Database (In-memory for tests)
*   **Mentoring Point:** "Choosing the right tools is crucial, but understanding their interaction is even more vital."

---

**Slide 5: Development Milestone 1: Initial Setup & Liquibase (The Plan)**
*   **Goal:** Get the basic Spring Boot application running and ensure database schema is managed.
*   **Steps taken (from `GEMINI.md` and initial context):**
    *   Basic Spring Boot project structure.
    *   Configured `application.properties` for PostgreSQL.
    *   Integrated Liquibase with master and initial changelog XMLs.
*   **Expected outcome:** Database tables (`address`, `orders`) automatically created on startup.
*   **Mentoring Point:** "Good planning and understanding prerequisites (like `docker-compose.yml` for PostgreSQL) save time."

---

**Slide 6: Challenge 1: The Build System Strikes Back! (Gradle & Dependencies)**
*   **Problem:** Initial `gradlew build` failed due to `Could not find org.springframework.boot:spring-boot-starter-webmvc:.`
*   **Diagnosis Process:**
    *   Checked `application.properties` for Liquibase/DB config (looked okay).
    *   Checked Liquibase changelogs (looked okay).
    *   **Inspected `build.gradle.kts`**: Discovered incorrect/unreleased Spring Boot (4.0.0) and Kotlin plugin versions (2.2.21).
*   **Solution:** Downgraded Spring Boot to 3.2.5 and Kotlin to 1.9.23.
*   **Key Learning:** "Always verify framework/language versions against official documentation and compatibility matrices. A 'new' version isn't always stable or compatible."

---

**Slide 7: Challenge 2: Gradle & Plugin Incompatibilities**
*   **Problem:** After version fixes, `gradlew build` failed with `'java.lang.Integer org.gradle.api.file.CopyProcessingSpec.getDirMode()'`
*   **Diagnosis Process:**
    *   Identified the error as a deprecated Gradle API method used by the Spring Boot plugin.
    *   Used Google search to confirm the issue was related to Gradle 9.x and older Spring Boot plugin versions.
*   **Solution:** Downgraded Gradle wrapper to 8.5 (compatible with Spring Boot 3.2.5).
*   **Key Learning:** "Even with 'compatible' versions, subtle API changes in build tools can break things. Debugging verbose logs (`--debug` flag) and web searches are your friends!"

---

**Slide 8: Challenge 3: Test Dependencies and H2 Driver Woes**
*   **Problem:** After build fixes, tests failed with `Cannot load driver class: org.h2.Driver`.
*   **Diagnosis Process:**
    *   Recognized the `ClassNotFoundException` was for the H2 database driver.
    *   Recalled accidentally removing the H2 test dependency during earlier `build.gradle.kts` modifications.
*   **Solution:** Re-added `testImplementation("com.h2database:h2")`.
*   **Key Learning:** "Be mindful of 'invisible' dependencies (like test-only ones). Refactoring build files requires careful attention to *all* impacted parts."

---

**Slide 9: Feature Implementation: Orders API - Design & Initial Code**
*   **Goal:** Implement CRUD operations for orders.
*   **Components Created:**
    *   `Address.kt` & `Order.kt` (Entities)
    *   `OrderRepository.kt` (Spring Data JPA)
    *   `OrderService.kt` (Business Logic)
    *   `OrderController.kt` (REST Endpoints)
*   **Mentoring Point:** "Follow layered architecture principles. Separate concerns (data, business, presentation) for maintainability and scalability."

---

**Slide 10: Challenge 4: Entity Relationships & JSON Serialization**
*   **Problem:** User requested changing `Address`-`Order` from 1:1 to 1:M. This introduced `org.hibernate.TransientPropertyValueException` and potential JSON infinite recursion.
*   **Diagnosis Process:**
    *   Changed `@OneToOne` to `@ManyToOne` (Order) and `@OneToMany` (Address).
    *   Identified `TransientPropertyValueException`: `Address` was not being saved when `Order` was persisted.
    *   Anticipated JSON serialization issues (infinite loop between `Order` and `Address`).
*   **Solution:**
    *   Added `cascade = [CascadeType.ALL]` to `@ManyToOne` in `Order` entity.
    *   Used Jackson annotations: `@JsonBackReference` on `Order.shippingAddress` and `@JsonManagedReference` on `Address.orders`.
*   **Key Learning:** "JPA relationships need careful configuration, especially cascading operations. Bi-directional relationships require explicit handling for JSON serialization to avoid common pitfalls."

---

**Slide 11: Integration Testing: Ensuring Quality**
*   **Purpose:** Verify API endpoints and business logic interact correctly.
*   **Tools:**
    *   `@SpringBootTest`: Loads the full Spring application context.
    *   `@AutoConfigureMockMvc`: Configures `MockMvc` for simulating HTTP requests.
    *   H2 Database: Fast, in-memory database for isolated testing.
*   **Test Cases (examples from our `OrderControllerIntegrationTest.kt`):**
    *   `testCreateOrder()`: POST request, verify 201 Created and database state.
    *   `testGetOrderById()`: GET request, verify 200 OK or 404 Not Found.
    *   `testUpdateOrder()`: PUT request, verify changes and database.
    *   `testDeleteOrder()`: DELETE request, verify 204 No Content and database state.
*   **Mentoring Point:** "Automated tests are crucial! They catch bugs early, ensure refactoring safety, and serve as living documentation."

---

**Slide 12: Key Takeaways for Your Journey**
*   **Problem-Solving is Key:** Software development is 80% problem-solving, 20% coding. Embrace debugging!
*   **Read the Docs:** Official documentation for frameworks (Spring, Gradle, Kotlin) is your best friend.
*   **Community & Web Search:** Don't get stuck alone. Stack Overflow, GitHub issues, and blogs are invaluable.
*   **Version Management:** Pay close attention to version compatibility (frameworks, plugins, build tools).
*   **Testing is Essential:** Write tests to confirm functionality and prevent regressions.
*   **Ask Questions:** No question is too basic. We all started somewhere!

---

**Slide 13: Q&A / Discussion**
*   **Text:** Your questions, our discussion.
*   **Encouragement:** "What challenges do you anticipate in your projects? How can we apply these learnings?"
