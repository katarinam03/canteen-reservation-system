# Canteen Reservation System

## Korišćene tehnologije
- Java 17
- Spring Boot 3.x
- Spring Web
- Spring Data JPA
- H2 Database (in-memory)
- Maven

## Podešavanje okruženja
Potrebno je instalirati:
- Java 17 JDK
- Maven 3.x
- IntelliJ IDEA ili drugi Java IDE
- Postman (opciono, za testiranje API-ja)

Baza podataka nije potrebna da se posebno podešava. Projekat koristi H2 bazu u memoriji koja se automatski kreira pri pokretanju aplikacije.

## Build
Za pokretanje build-a u root direktorijumu projekta:
mvn clean install

## Pokretanje aplikacije
Pokretanje preko terminala:
mvn spring-boot:run

Ili pokretanjem glavne klase u IDE-u:
CanteenSystemApplication

Aplikacija će raditi na adresi:
http://localhost:8080

## Pokretanje unit testova
mvn test
