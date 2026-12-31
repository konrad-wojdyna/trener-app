# Trener App

Backend aplikacji mobilnej dla trenera personalnego i jego podopiecznych: plany treningowe, zapis treningów i postępy.

**Status:** projektowanie (MVP).

## Dokumentacja

- [Wymagania MVP](docs/wymagania.md)
- [Decyzje architektoniczne (ADR)](docs/adr/README.md)
- [Makiety ekranów](docs/mockups/)


## Uruchomienie lokalne

Wymagania: Java 25, Docker (np. Docker Desktop).

Przed pierwszym uruchomieniem skopiuj `.env.example` do `.env` i wpisz e-mail oraz hasło trenera. Konto trenera powstaje przy pierwszym starcie aplikacji. Plik `.env` nie trafia do gita.

- **Aplikacja:** uruchom `TrenerApplication` w IDE albo `./mvnw spring-boot:run`. Spring Boot sam uruchomi PostgreSQL z `compose.yaml` (port 5433, dostępny tylko z tego komputera).
- **Testy:** `./mvnw verify`. Testy uruchamiają własny PostgreSQL przez Testcontainers.