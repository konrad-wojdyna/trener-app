# 6. Struktura kodu i granice modułów

- **Status:** Zaakceptowana
- **Data:** 2026-12-12
- **Powiązane:** ADR-0002 (stos technologiczny i styl architektury), ADR-0005 (strategia gałęzi i CI), [wymagania](../wymagania.md) (N-09, N-13), [model domeny](../model-domeny.md)

## Kontekst

- ADR-0002 przyjął monolit modułowy: jedna aplikacja i jedna baza, kod podzielony na moduły według obszarów domeny (`auth`, `clients`, `exercises`, `plans`, `workouts`, `progress`). Nie określił, jak zbudowany jest kod wewnątrz modułu ani jak moduły się ze sobą komunikują.
- ADR-0002 zapisał też koszt: granic między modułami nie wymusza infrastruktura, więc trzeba ich pilnować. Projekt rozwija jedna osoba bez drugiego recenzenta (ADR-0005), więc samo code review nie wystarczy.
- Encje są powiązane także między obszarami: trening wskazuje dzień treningowy z planu, plan i rekord osobisty wskazują ćwiczenie z biblioteki.
- Część ekranów czyta dane z kilku obszarów naraz. Lista podopiecznych (W-04) wylicza status z danych podopiecznego, aktywnego planu i ostatniego treningu, a N-09 wymaga, żeby taka lista nie generowała zapytań N+1.
- Część kodu nie należy do żadnego obszaru domeny: obsługa błędów (Problem Details), konfiguracja bezpieczeństwa, zegar i strefa czasowa, wspólny kształt odpowiedzi z listą.
- Decyzja musi zapaść przed pierwszym kodem, bo od niej zależy, gdzie trafia każda klasa.

## Czynniki decyzyjne

- **Granice sprawdzane automatycznie:** naruszenie granicy zatrzymuje build w CI, a nie czeka na code review.
- **Prostota:** jak najmniej kodu, który istnieje tylko po to, żeby spełnić strukturę.
- **Spójność danych:** reguły modułu (np. R-07, R-08, R-16) nie dają się ominąć z innego modułu.
- **Wydajność odczytu:** widoki łączące dane kilku modułów spełniają N-09.
- **Możliwość rozwoju:** moduł da się w przyszłości przebudować albo wydzielić bez przepisywania pozostałych.

## Rozważane opcje

**Układ kodu wewnątrz modułu**
1. Warstwy: `web`, `service`, `persistence`.
2. Porty i adaptery (architektura heksagonalna): domena bez zależności od frameworka, porty jako interfejsy, adaptery dla HTTP i bazy.

**Pilnowanie granic między modułami**
1. Wyłącznie code review.
2. Testy architektury pisane samodzielnie w ArchUnit.
3. Spring Modulith.

**Odwołania między modułami**
1. Relacje JPA także między encjami różnych modułów.
2. Między modułami wyłącznie identyfikatory (UUID); relacje JPA tylko wewnątrz modułu.

**Kod wspólny**
1. Osobny moduł `shared` z kodem technicznym.
2. Kod techniczny rozłożony po modułach domeny (np. konfiguracja bezpieczeństwa w `auth`).

## Decyzja

### Moduły i warstwy

Najwyższy poziom pakietów to moduły. Wewnątrz modułu kod jest podzielony na trzy warstwy:

```
trenerapp/
  TrenerApplication.java
  shared/
  auth/
  clients/
  exercises/
  plans/
    PlanApi.java        ← publiczne API modułu (interfejs)
    PlanDayView.java    ← typy zwracane przez API modułu
    web/                ← kontrolery, DTO żądań i odpowiedzi
    service/            ← logika i reguły biznesowe, transakcje
    persistence/        ← encje JPA, repozytoria, zapytania
  workouts/
  progress/
```

- **`web`** przyjmuje żądania HTTP, sprawdza kształt danych (Bean Validation na DTO) i mapuje DTO. Nie zawiera reguł biznesowych.
- **`service`** zawiera reguły biznesowe i granice transakcji. Reguły, które potrzebują danych z bazy (np. „ćwiczenie nie jest ukryte”, „podopieczny ma aktywne konto”), sprawdza wyłącznie ta warstwa. Złożone obliczenia (np. kolejka dni R-09, status podopiecznego, frekwencja) są wydzielone do zwykłych klas bez zależności od Springa i testowane jednostkowo.
- **`persistence`** zawiera encje JPA, repozytoria i zapytania. Encje JPA są modelem domeny; nie utrzymujemy osobnego modelu domeny z mapowaniem.
- Zależności między warstwami biegną w jedną stronę: `web` → `service` → `persistence`.

### Granice modułów (Spring Modulith)

- Granic pilnuje **Spring Modulith**. Każdy pakiet bezpośrednio pod pakietem głównym aplikacji jest modułem.
- **Publiczne API modułu** to typy w jego pakiecie głównym (np. `plans.PlanApi`). Podpakiety `web`, `service` i `persistence` są wewnętrzne: inny moduł nie może z nich korzystać.
- Publiczne API zwraca własne, proste typy (np. rekordy Javy). **Nigdy nie zwraca encji JPA**, bo udostępniłoby to wnętrze modułu.
- **Zależności między modułami nie tworzą cykli.** Gdy moduł musi zareagować na zmianę w module, który już od niego zależy (np. archiwizacja podopiecznego w `clients` unieważnia refresh tokeny w `auth`), komunikacja odbywa się przez **zdarzenie aplikacji**: moduł publikuje zdarzenie, a drugi moduł je obsługuje. Zdarzenia działają wewnątrz aplikacji (Spring Modulith z rejestrem publikacji zdarzeń w bazie), bez zewnętrznego brokera wiadomości.
- Test weryfikujący strukturę modułów (`ApplicationModules.of(TrenerApplication.class).verify()`) jest częścią `./mvnw verify`, więc naruszenie granicy albo cykl zatrzymuje build w CI (ADR-0005).

### Odwołania między modułami

- **Encja wskazuje encję innego modułu wyłącznie identyfikatorem (UUID)**, np. `Workout` ma pole `trainingDayId`, a nie relację do `TrainingDay`. Dane z innego modułu pobiera się przez jego publiczne API.
- **Relacje JPA są dozwolone wewnątrz modułu**, np. plan → dni treningowe → ćwiczenia w dniu → serie planowane w module `plans`.
- **Klucze obce w bazie zostają**, także między tabelami różnych modułów. Spójność danych pilnuje baza niezależnie od struktury kodu. Przykład: ćwiczenia użytego w planie, treningu lub rekordzie nie da się usunąć, bo klucz obcy odrzuci operację (R-06); API zwraca wtedy 409.
- **Zapis** danych modułu odbywa się wyłącznie przez jego publiczne API, żeby reguły modułu nie dały się ominąć.
- **Wyjątek dla odczytu:** widok, który łączy dane kilku modułów (np. lista podopiecznych W-04, podsumowanie profilu W-05), może być realizowany jednym zapytaniem SQL czytającym tabele kilku modułów. Zapytanie leży w module, do którego należy widok, i tylko odczytuje dane. Wyjątek istnieje, żeby spełnić N-09 bez zapytań N+1.

### Kod wspólny (`shared`)

- Kod techniczny, używany przez wiele modułów, trafia do modułu `shared`: obsługa błędów (Problem Details), konfiguracja bezpieczeństwa (weryfikacja tokenu w każdym żądaniu), zegar i strefa czasowa, wspólne typy odpowiedzi (np. strona listy).
- **`shared` nie zawiera logiki biznesowej.** Klasa, która zna pojęcia domeny (podopieczny, plan, trening, ćwiczenie, pomiar), należy do modułu tego obszaru, nawet jeśli używa jej kilka modułów.
- Każdy moduł może korzystać z `shared`. **`shared` nie zależy od żadnego innego modułu.**
- W Spring Modulith `shared` jest oznaczony jako moduł współdzielony. Dokładną konfigurację ustalamy przy zakładaniu projektu, według dokumentacji wersji zgodnej ze Spring Boot 4.

### Dlaczego nie pozostałe opcje

- **Porty i adaptery** wymagają osobnego modelu domeny i mapowania go na encje JPA w obie strony, w każdym module. Zysk (logika niezależna od frameworka, wymienna infrastruktura) jest istotny przy złożonej logice i zmiennej infrastrukturze. Tutaj większość modułów zapisuje i odczytuje dane z walidacją, baza jest ustalona (ADR-0002), a nieliczne złożone obliczenia wydzielamy do zwykłych klas także przy warstwach. Moduł, którego logika urośnie, może przejść na porty i adaptery osobnym ADR-em, bez zmian w pozostałych.
- **Samo code review** nie wykrywa naruszeń niezawodnie, gdy autor recenzuje własny kod.
- **ArchUnit** wymagałby napisania i utrzymywania własnych reguł dla tego, co Spring Modulith dostarcza gotowe: wykrywania modułów, ich publicznego API, cykli i zdarzeń między modułami.
- **Relacje JPA między modułami** wymagają dostępu do encji z wewnętrznego pakietu innego modułu, czyli łamią granice, których pilnuje Spring Modulith. Wiążą też moduły przez leniwe ładowanie i wspólne transakcje.
- **Kod techniczny w modułach domeny** tworzy zależności, których nie da się uniknąć: gdyby konfiguracja bezpieczeństwa była w `auth`, każdy moduł zależałby od `auth`, a `auth` zależy od `clients` (logowanie sprawdza archiwizację), co prowadzi do cyklu.

## Konsekwencje

**Łatwiejsze:**
- Naruszenie granicy między modułami albo cykl zależności zatrzymuje build w CI, zamiast przedostać się do `main`.
- Każda klasa ma jedno oczywiste miejsce, a struktura pakietów pokazuje podział domeny.
- Reguły modułu nie dają się ominąć z zewnątrz, bo zapis przechodzi wyłącznie przez jego publiczne API.
- Widoki łączące dane kilku modułów spełniają N-09 jednym zapytaniem.
- Moduł można przebudować wewnętrznie (albo w przyszłości wydzielić) bez zmian w pozostałych, dopóki nie zmienia się jego publiczne API.

**Trudniejsze:**
- Każdy moduł używany przez inne potrzebuje publicznego API i własnych typów zwracanych, czyli dodatkowego kodu.
- Bez relacji JPA między modułami nie ma złączeń w zapytaniach JPQL między ich encjami. Odczyt danych innego modułu oznacza wywołanie jego API albo zapytanie SQL objęte wyjątkiem dla odczytu.
- Zapytania objęte wyjątkiem dla odczytu zależą od schematu tabel innych modułów. Zmianę tych tabel muszą wyłapać testy integracyjne na PostgreSQL (ADR-0005).
- Zakaz cykli wymusza zdarzenia tam, gdzie dwa moduły muszą reagować na siebie nawzajem. Obsługa zdarzenia może nastąpić po zatwierdzeniu transakcji, co trzeba uwzględnić w testach.
- Moduł `shared` ma tendencję do rozrastania się. Zasada „zero logiki biznesowej w `shared`” jest sprawdzana przy każdym przeglądzie zmian.
- Spring Modulith to dodatkowa zależność, której aktualizacje wersji głównych trzeba planować razem ze Spring Boot.
