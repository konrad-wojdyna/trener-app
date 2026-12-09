# 5. Strategia gałęzi i ciągła integracja (CI)

- **Status:** Zaakceptowana
- **Data:** 2026-12-09
- **Powiązane:** ADR-0001 (zapisywanie decyzji), ADR-0002 (stos technologiczny), [wymagania](../wymagania.md) (N-12, N-13, N-14, N-15)

## Kontekst

- Przed pierwszą linijką kodu trzeba ustalić, jak zmiany trafiają do gałęzi głównej i co sprawdza je automatycznie.
- N-13 wymaga, żeby każda zmiana w gałęzi głównej przechodziła automatyczny build i testy. N-15 wymaga testów automatycznych dla reguł dostępu, a N-12 wersjonowanych migracji bazy.
- Projekt rozwija na razie jedna osoba. Nie ma drugiego recenzenta, więc to automatyczne kontrole muszą pilnować, żeby gałąź główna nie przestała działać.
- Stos z ADR-0002: Java 25, Spring Boot 4.x, Maven, PostgreSQL. Schemat bazy korzysta z funkcji specyficznych dla PostgreSQL 18 (m.in. `uuidv7()`).
- Repozytorium jest publiczne i hostowane na GitHubie. Zadania prowadzimy jako GitHub Issues.
- Budowanie obrazu kontenera, środowiska (staging, produkcja) i wdrażanie są przedmiotem osobnej decyzji o hostingu i wdrożeniu.

## Czynniki decyzyjne

- **Gałąź główna zawsze działa** i w każdej chwili nadaje się do wdrożenia.
- **Prostota** procesu przy jednej osobie w zespole.
- **Czytelna historia:** łatwo ustalić, która zmiana coś zepsuła, i łatwo ją cofnąć.
- **Testy w warunkach zbliżonych do produkcji**, zwłaszcza na tej samej bazie danych.
- **Brak kosztów i brak własnej infrastruktury** do utrzymania.
- **Bezpieczeństwo zależności:** znane luki w bibliotekach są wykrywane bez ręcznego sprawdzania.

## Rozważane opcje

**Model gałęzi**
1. GitHub Flow: jedna gałąź główna i krótko żyjące gałęzie zadań scalane przez Pull Request.
2. Git Flow: gałęzie `develop`, `release/*` i `hotfix/*` obok gałęzi głównej.
3. Praca bezpośrednio na gałęzi głównej (trunk-based bez Pull Requestów).

**Sposób scalania Pull Requestów**
1. Squash: jeden commit na Pull Request.
2. Merge commit: wszystkie commity z gałęzi i commit scalenia.
3. Rebase: wszystkie commity z gałęzi przepisane liniowo.

**Narzędzie CI**
1. GitHub Actions
2. GitLab CI
3. Jenkins

**Baza danych w testach**
1. PostgreSQL w wersji produkcyjnej uruchamiany przez Testcontainers.
2. H2 w pamięci.

## Decyzja

### Model gałęzi

- **GitHub Flow.** Gałąź `main` jest zawsze gotowa do wdrożenia. Każda zmiana powstaje na krótko żyjącej gałęzi i trafia do `main` wyłącznie przez Pull Request.
- **Środowiska nie są gałęziami.** Artefakt budowany jest raz, z `main`, i ten sam przechodzi przez kolejne środowiska (*build once, deploy many*). Szczegóły określi ADR o hostingu i wdrożeniu.

### Nazwy gałęzi

- Format: `typ/<numer-issue>-krotki-opis`, małymi literami, po angielsku, słowa oddzielone myślnikami. Przykłady: `feat/6-login`, `docs/22-adr-branching-ci`.
- Typy są te same co w wiadomościach commitów: `feat`, `fix`, `docs`, `refactor`, `test`, `ci`, `chore`.
- Drobne poprawki bez osobnego Issue (np. literówka) pomijają numer: `docs/fix-readme-typo`.

### Pull Requesty i scalanie

- **Wyłącznie squash.** Wiadomością commita w `main` jest tytuł Pull Requesta, więc tytuł ma format `typ: opis` po angielsku. GitHub dopisuje do niej numer PR, np. `feat: user login (#38)`.
- Opis Pull Requesta zamyka powiązane zadanie słowem kluczowym `Closes #N`.
- Gałąź jest usuwana automatycznie po scaleniu.
- Przez Pull Request przechodzi każda zmiana, także dokumentacja i drobne poprawki.

### Ochrona gałęzi `main`

Reguły ustawione jako ruleset GitHuba:

- wymagany Pull Request przed scaleniem, z liczbą wymaganych zatwierdzeń równą 0 (GitHub nie pozwala autorowi zatwierdzić własnego PR; recenzją jest przejrzenie zmian w PR przed scaleniem),
- wymagana liniowa historia,
- zakaz wymuszonego nadpisania historii (force push) i usunięcia gałęzi,
- **wymagany zielony status joba `build`**, włączany po pierwszym uruchomieniu workflow CI (GitHub pozwala wskazać tylko status, który już raz został zgłoszony),
- **brak wyjątków**, także dla właściciela repozytorium.

### Ciągła integracja (GitHub Actions)

- Jeden workflow `.github/workflows/ci.yml` z jednym jobem `build`. Nazwa joba jest stała, bo wskazuje ją reguła ochrony `main`.
- Uruchamia się przy Pull Requeście do `main` i przy pushu do `main`.
- Kroki: pobranie kodu, instalacja Javy 25 (dystrybucja Temurin) z pamięcią podręczną zależności Mavena, `./mvnw -B verify` (kompilacja i wszystkie testy). Wersję Mavena przypina Maven Wrapper, więc lokalnie i w CI jest ta sama.
- **Testy integracyjne korzystają z PostgreSQL w wersji produkcyjnej uruchamianego przez Testcontainers.** Nie używamy bazy H2.
- CI uruchamia się przy każdym Pull Requeście, bez filtrowania po zmienionych plikach. Wymagany status, który się nie uruchomił, blokowałby scalenie na stałe.
- Nowy push do tej samej gałęzi przerywa poprzedni, nieaktualny przebieg (`concurrency` z `cancel-in-progress`).
- Workflow ma minimalne uprawnienia: tylko odczyt zawartości repozytorium (`permissions: contents: read`).
- Gotowe akcje (np. `actions/checkout`) przypinamy do numeru wersji głównej (`@vN`). Ich aktualizacje dostarcza Dependabot.

### Zależności (Dependabot)

- Włączone alerty i automatyczne aktualizacje bezpieczeństwa.
- Aktualizacje wersji raz w tygodniu, dla Mavena i dla GitHub Actions, konfigurowane w `.github/dependabot.yml` razem z pierwszym kodem.
- Aktualizacje drobne i poprawkowe (minor, patch) są grupowane w jeden Pull Request. Aktualizacje wersji głównych przychodzą osobno i wymagają świadomej decyzji (dla Javy i Spring Boot to planowana migracja, ADR-0002).
- Pull Requesty Dependabota przechodzą przez to samo CI co pozostałe zmiany.

### Dlaczego nie pozostałe opcje

- **Git Flow** służy do wydań planowanych z wyprzedzeniem i kilku wersji utrzymywanych równolegle. Przy ciągłym dostarczaniu i jednej osobie dokłada gałęzie i scalenia bez korzyści. Gałęzie przypisane do środowisk z czasem się rozjeżdżają, więc na produkcję trafia co innego niż to, co sprawdzono na środowisku testowym.
- **Praca bezpośrednio na `main`** pomija kontrolę przed scaleniem: zepsuty kod trafia do gałęzi głównej, zanim CI zdąży go zatrzymać.
- **Merge commit** zostawia w historii commity robocze i commity scalenia. **Rebase** daje liniową historię, ale również z commitami roboczymi. Przy obu trudniej cofnąć całą zmianę jednym poleceniem.
- **Jenkins** wymaga własnego serwera i jego utrzymania. **GitLab CI** wymagałby przeniesienia albo lustrzanej kopii repozytorium.
- **H2** ma inny dialekt SQL i nie obsługuje funkcji specyficznych dla PostgreSQL (np. `uuidv7()`). Testy mogłyby przechodzić, a migracje i zapytania zawodzić na produkcji. Dostosowanie migracji pod H2 oznaczałoby testowanie innego SQL niż produkcyjny.

## Konsekwencje

**Łatwiejsze:**
- `main` zawiera wyłącznie zmiany, które przeszły build i testy (N-13).
- Jeden commit w `main` odpowiada jednemu Pull Requestowi i zwykle jednemu zadaniu, więc zmianę łatwo znaleźć i cofnąć (`git revert`).
- Testy sprawdzają migracje i zapytania na tej samej bazie co produkcja.
- Znane luki w zależnościach są zgłaszane automatycznie, a poprawki przychodzą jako zwykłe Pull Requesty sprawdzane przez CI.
- Brak kosztów: standardowe runnery GitHub Actions są bezpłatne dla repozytoriów publicznych.

**Trudniejsze:**
- Każda zmiana, nawet literówka, wymaga gałęzi, Pull Requesta i kilku minut oczekiwania na CI.
- Bez drugiego recenzenta jakość recenzji zależy od samodyscypliny. Częściowo kompensują to testy i CI, ale nie zastępują przeglądu kodu przez inną osobę.
- Uruchomienie testów lokalnie wymaga Dockera. Testy z Testcontainers są wolniejsze niż na bazie w pamięci.
- Commity robocze z gałęzi nie trafiają do `main`. Pozostają widoczne w Pull Requeście na GitHubie.
- Tytuł Pull Requesta trzeba pisać starannie, bo staje się wiadomością commita w `main`.
- Pull Requesty Dependabota wymagają regularnej uwagi. Aktualizacje wersji głównych mogą wymagać zmian w kodzie i osobnego zadania.
