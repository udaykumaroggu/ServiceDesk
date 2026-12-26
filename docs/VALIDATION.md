# Validation Notes

## Verified while preparing this project

- Parsed Java source and test syntax using the OpenJDK compiler API with source level 17.
- Compiled the three independent enum classes with source/target level 17 using the available OpenJDK 21 compiler module.
- Executed all 16 valid/invalid combinations of TicketStatus transitions.
- Parsed the Maven POM as XML and application.yml as YAML.
- Parsed the Postman collection and all embedded JSON request bodies.
- Checked the ZIP archive for integrity.

## Verify on your system

Run `mvn test` to execute the included domain and Spring Boot MockMvc integration tests. Run `mvn clean package` to build an executable JAR, then `java -jar target/servicedesk.jar` to start the backend.

Maven and the Spring/H2 dependencies were not installed in the preparation environment, and the environment could not download arbitrary external dependencies. Therefore the complete Maven build, Spring context startup, JPA database integration and HTTP test execution were not verified there. No prebuilt JAR is included.

The tests use an isolated in-memory H2 database and disable demo seeding. The local application uses a persistent H2 file database.
