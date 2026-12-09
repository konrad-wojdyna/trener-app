# Wymagania MVP: aplikacja dla trenera personalnego

- **Wersja:** 1.0
- **Data:** 2026-12-09
- **Status:** Zatwierdzony. Otwarte pytania rozstrzygnięte założeniami zespołu, bez konsultacji z klientem (sekcja 8)
- **Powiązane:** makiety ekranów (`docs/mockups/`), [model domeny](model-domeny.md) (v1.0), [kontrakt API](api.md) (v0.3), decyzje architektoniczne (`docs/adr/`)

## 1. Cel produktu

Trener personalny układa plany treningowe na kartce, w SMS-ach i PDF-ach. Nie ma jednego miejsca, w którym widzi, czy podopieczni trenują, jakie ciężary robią i jak zmienia się ich sylwetka. Podopieczny nie ma pod ręką planu ani historii swoich wyników.

MVP ma zastąpić kartkę i SMS-y jedną aplikacją mobilną: trener układa i przypisuje plany, podopieczny wykonuje je i zapisuje wyniki, a obie strony widzą postępy.

**Miary sukcesu MVP** (do potwierdzenia z klientem):
- trener prowadzi w aplikacji wszystkich aktywnych podopiecznych zamiast w SMS-ach i PDF-ach,
- podopieczni zapisują w aplikacji większość wykonanych treningów.

## 2. Użytkownicy i role

| Rola | Kto to | Jak dostaje konto |
|---|---|---|
| **Trener** | Właścicielka siłowni prowadząca podopiecznych. W MVP jest jeden trener. | Konto zakładane przy wdrożeniu |
| **Podopieczny** | Osoba trenująca według planu od trenera | Zaproszenie mailem od trenera (W-06) |

## 3. Zakres

**W zakresie MVP:** 9 ekranów z makiet: logowanie, lista podopiecznych, profil podopiecznego, kreator planu, biblioteka ćwiczeń, zaproszenie podopiecznego, „Dziś”, trening w trakcie, postępy.

**Poza zakresem MVP:**
- wielu trenerów w jednej siłowni i rola właściciela,
- wersja przeglądarkowa (komputer),
- zdjęcia sylwetki,
- dieta, czat, płatności, kalendarz i rezerwacje sesji, powiadomienia push.

## 4. Słownik pojęć

| Pojęcie | Znaczenie |
|---|---|
| **Plan** | Program treningowy dla jednego podopiecznego na określoną liczbę tygodni |
| **Dzień treningowy** | Część planu (np. „Dzień A: dół + core”). Dni planu wykonuje się po kolei, w pętli (A → B → C → A…), a nie w sztywno przypisane dni tygodnia |
| **Sugerowane dni tygodnia** | Wskazówka od trenera, kiedy najlepiej trenować (np. pon/śr/pt). Nie blokuje treningu w inny dzień |
| **Następny trening** | Dzień treningowy, który jest następny w kolejce po ostatnio wykonanym (na początku planu: pierwszy dzień) |
| **Ćwiczenie** | Pozycja z biblioteki (np. „Przysiad ze sztangą”) |
| **Seria planowana** | Cel ustalony przez trenera: liczba powtórzeń lub czas, ciężar, RIR, przerwa |
| **RIR** | „Reps in reserve”, czyli ile powtórzeń zostaje „w zapasie” do upadku mięśniowego |
| **Trening** | Jedno wykonanie dnia treningowego przez podopiecznego, z faktycznie wykonanymi seriami |
| **Ostatni ciężar** | Ciężar z ostatniego wykonania danego ćwiczenia przez podopiecznego. Podpowiedź przy progresji, nie rekord |
| **Pomiar** | Wpis z wagą ciała i obwodami z określonej daty |
| **Rekord osobisty (1RM)** | Największy ciężar podniesiony w danym ćwiczeniu na jedno powtórzenie. Wpisywany ręcznie przez podopiecznego |
| **Oczekiwane treningi** | Liczba treningów, które podopieczny powinien wykonać w danym okresie: liczba dni treningowych aktywnego planu × liczba dni okresu / 7, zaokrąglona w dół. Dni okresu to dni kalendarzowe, łącznie z dzisiejszym. Liczy się obecna liczba dni treningowych planu |
| **Frekwencja** | Odsetek oczekiwanych treningów, które zostały wykonane w danym okresie, najwyżej 100%. Liczona wyłącznie w obrębie aktywnego planu: okres zaczyna się nie wcześniej niż data rozpoczęcia planu. Wykonane treningi to treningi zapisane w okresie, pełne i częściowe. Dla okresu krótszego niż 7 dni frekwencji nie wyliczamy |

## 5. Wymagania funkcjonalne

Format: historyjka użytkownika + kryteria akceptacji. Kryteria opisują, **co** ma się dziać, a nie **jak** to zbudować. Każde kryterium musi dać się sprawdzić testem.

### 5.1 Konto i dostęp

#### W-01 Logowanie *(ekran 1)*
Jako trener lub podopieczny chcę zalogować się e-mailem i hasłem, żeby mieć dostęp do swoich danych.

- Poprawny e-mail i hasło → użytkownik jest zalogowany i trafia na swój ekran startowy (trener: lista podopiecznych, podopieczny: „Dziś”).
- Błędny e-mail lub błędne hasło → ten sam komunikat w obu przypadkach. Nie zdradzamy, czy konto istnieje.
- Konto zablokowane lub zarchiwizowane → logowanie odrzucone.
- Wielkość liter w e-mailu nie ma znaczenia.
- Użytkownik pozostaje zalogowany między uruchomieniami aplikacji, dopóki się nie wyloguje.

#### W-02 Reset hasła *(ekran 1, „Nie pamiętam hasła”)*
Jako użytkownik, który zapomniał hasła, chcę ustawić nowe, żeby odzyskać dostęp.

- Po podaniu e-maila system wysyła link do ustawienia nowego hasła, jeśli konto istnieje.
- Komunikat po wysłaniu formularza jest taki sam niezależnie od tego, czy konto istnieje.
- Link jest jednorazowy i ważny 1 godzinę.
- Po ustawieniu nowego hasła wszystkie dotychczasowe sesje użytkownika wygasają.

#### W-03 Wylogowanie *(zakładka „Konto”)*
Jako użytkownik chcę się wylogować, żeby nikt inny na moim telefonie nie miał dostępu do moich danych.

- Po wylogowaniu aplikacja wraca do ekranu logowania.
- Po wylogowaniu sesji z tego urządzenia nie da się już odnowić.

### 5.2 Podopieczni (trener)

#### W-04 Lista podopiecznych *(ekran 2)*
Jako trener chcę widzieć listę swoich podopiecznych ze statusem, żeby szybko zauważyć, kto wymaga uwagi.

- Lista obejmuje podopiecznych z aktywnym kontem. Zaproszeni, którzy nie ustawili jeszcze hasła, są na liście oczekujących zaproszeń (W-06).
- Lista pokazuje imię, informację o planie i status każdego podopiecznego.
- Każdy podopieczny ma dokładnie jeden status. Gdy pasuje kilka, obowiązuje pierwszy z listy:
  1. **Bez planu:** nie ma aktywnego planu,
  2. **Koniec planu:** planowana data końca aktywnego planu przypada w ciągu najbliższych 3 dni albo już minęła (plan nie wygasa sam, kończy go dopiero nowy plan),
  3. **Brak treningu:** od późniejszej z dwóch dat, ostatniego zapisanego treningu albo rozpoczęcia aktywnego planu, minęło co najmniej 7 dni,
  4. **W planie:** ma aktywny plan i nie pasuje do żadnego z powyższych statusów.
- Filtry: **Aktywni** (domyślny), **Wymaga uwagi** (statusy „Brak treningu” i „Koniec planu”), **Zarchiwizowani**. Przy filtrze widać liczbę podopiecznych.
- Wyszukiwanie po imieniu, nazwisku lub e-mailu, bez rozróżniania wielkości liter.
- Lista jest stronicowana po 20 pozycji i domyślnie posortowana alfabetycznie po imieniu.

#### W-05 Profil podopiecznego *(ekran 3)*
Jako trener chcę zobaczyć w jednym miejscu plan, postępy i ostatnie treningi podopiecznego, żeby przygotować się do rozmowy z nim.

- Profil pokazuje: imię i nazwisko, cel, datę rozpoczęcia współpracy.
- Sekcja **aktywnego planu**: nazwa, bieżący tydzień z liczby tygodni, liczba wykonanych treningów z oczekiwanych od rozpoczęcia planu do dziś (słownik: „Oczekiwane treningi”).
- Kafelki: **waga** i **obwód pasa** (ostatni pomiar i zmiana od pierwszego), **frekwencja** z ostatnich 28 dni (słownik: „Frekwencja”).
- **Ostatnie treningi:** 3 najnowsze, z datą i liczbą wykonanych ćwiczeń z zaplanowanych. Możliwość przejścia do pełnej historii.
- **Notatka trenera:** tekst do 2000 znaków, widoczny wyłącznie dla trenera.
- Brak pomiarów, treningów, aktywnego planu albo plan aktywny krócej niż 7 dni (frekwencja) → czytelny stan pusty zamiast zer.

#### W-06 Zaproszenie podopiecznego *(ekran 6)*
Jako trener chcę zaprosić podopiecznego mailem, żeby sam założył sobie konto.

- Formularz: imię (wymagane), nazwisko (wymagane), e-mail (wymagany), cel (opcjonalny: redukcja, masa, siła, zdrowie/sprawność).
- Po wysłaniu podopieczny dostaje e-mail z linkiem do ustawienia hasła.
- Link jest jednorazowy i ważny 7 dni.
- Lista **oczekujących zaproszeń** pokazuje datę wysłania i czas do wygaśnięcia. Wygasłe zaproszenia zostają na liście, oznaczone jako wygasłe, dopóki trener nie wyśle zaproszenia ponownie albo nie usunie podopiecznego (W-07).
- **Wyślij ponownie** generuje nowy link, a poprzedni przestaje działać.
- E-mail należący już do podopiecznego (aktywnego, zarchiwizowanego lub zaproszonego) albo do konta trenera → błąd z czytelnym komunikatem.
- Po ustawieniu hasła konto podopiecznego jest aktywne, a zaproszenie znika z listy oczekujących. Dzień aktywacji konta jest datą rozpoczęcia współpracy.

#### W-07 Archiwizacja podopiecznego
Jako trener chcę zarchiwizować podopiecznego, który zakończył współpracę, żeby nie zaśmiecał listy, ale żeby jego historia została.

- Zarchiwizowany podopieczny nie może się zalogować.
- Widać go tylko w filtrze **Zarchiwizowani**, z pełną historią.
- Trener może przywrócić podopiecznego z archiwum.
- Archiwizować można tylko podopiecznego z aktywnym kontem. Trwale usunąć dane (N-08) można podopiecznego zarchiwizowanego albo zaproszonego, który nie aktywował konta.

### 5.3 Biblioteka ćwiczeń (trener)

#### W-08 Przeglądanie biblioteki *(ekran 5)*
Jako trener chcę szybko znaleźć ćwiczenie, żeby dodać je do planu.

- Biblioteka zawiera ćwiczenia **wspólne** (dostarczone z aplikacją) i **własne** trenera.
- Każde ćwiczenie ma nazwę, partię mięśniową, sprzęt i opcjonalny link do filmu z techniką.
- Wyszukiwanie po nazwie, bez rozróżniania wielkości liter.
- Filtry po partii mięśniowej oraz **Tylko moje**.
- Lista jest stronicowana.

#### W-09 Własne ćwiczenie
Jako trener chcę dodać własne ćwiczenie, żeby używać w planach ruchów, których nie ma w bibliotece.

- Wymagane: nazwa i partia mięśniowa. Opcjonalne: sprzęt, link do filmu, opis.
- Nazwa własnego ćwiczenia jest unikalna wśród wszystkich ćwiczeń widocznych w bibliotece (wspólnych i własnych), bez rozróżniania wielkości liter.
- Trener może edytować tylko własne ćwiczenia. Ćwiczeń wspólnych nie może zmieniać.
- Ćwiczenia użytego w jakimkolwiek planie, treningu lub rekordzie nie można usunąć, tylko ukryć z biblioteki. Istniejące plany i historia pozostają bez zmian.

### 5.4 Plany treningowe (trener)

#### W-10 Tworzenie planu *(ekran 4)*
Jako trener chcę ułożyć plan z dni treningowych, ćwiczeń i serii, żeby podopieczny wiedział dokładnie, co ma robić.

- Plan ma: nazwę, przypisanego podopiecznego i liczbę tygodni (1–52).
- Plan składa się z 1–7 dni treningowych w ustalonej kolejności. Każdy dzień ma nazwę.
- Dzień treningowy może mieć opcjonalny szacowany czas trwania w minutach (10–240), pokazywany podopiecznemu na ekranie „Dziś”.
- Trener może podać sugerowane dni tygodnia dla planu (np. pon/śr/pt). Są one tylko wskazówką i nie blokują treningu w inny dzień.
- Dzień treningowy zawiera 1–20 ćwiczeń z biblioteki w ustalonej kolejności.
- Każde ćwiczenie ma 1–10 serii planowanych. Seria to liczba powtórzeń **albo** czas w sekundach, opcjonalnie ciężar i RIR, oraz przerwa po serii.
- Plan nie zapisze się bez nazwy, podopiecznego i co najmniej jednego dnia, a każdy dzień musi mieć co najmniej jedno ćwiczenie. Błędy są pokazane przy właściwych polach.
- Plan można przypisać tylko podopiecznemu z aktywnym kontem.
- Zapisany plan od razu staje się aktywny, a dzień zapisania jest jego datą rozpoczęcia. Podopieczny ma najwyżej jeden aktywny plan: aktywowanie nowego planu kończy poprzedni.

#### W-11 Edycja planu w trakcie
Jako trener chcę zmienić plan w trakcie jego trwania, żeby dopasować go do postępów podopiecznego.

- Zmiany dotyczą tylko przyszłych treningów.
- Wykonane treningi pokazują dokładnie to, co było zaplanowane i wykonane w dniu ich wykonania. Edycja planu nie zmienia historii.

### 5.5 Trening (podopieczny)

#### W-12 Ekran „Dziś” *(ekran 7)*
Jako podopieczny chcę po otwarciu aplikacji zobaczyć, jaki trening mam zrobić jako następny, żeby nie szukać planu w SMS-ach.

- Ekran pokazuje dzisiejszą datę i pasek bieżącego tygodnia. Na pasku widać dni z wykonanym treningiem, dzień dzisiejszy oraz sugerowane dni tygodnia z planu.
- Jeśli podopieczny ma aktywny plan, ekran pokazuje **następny trening** z kolejki: nazwę dnia, szacowany czas trwania (jeśli trener go podał), listę ćwiczeń z seriami i powtórzeniami oraz przycisk **Zacznij trening**.
- Następny trening można zacząć w dowolny dzień, także poza sugerowanymi dniami tygodnia.
- Jeśli podopieczny wykonał już dziś trening, ekran to pokazuje, a następny trening z kolejki pozostaje dostępny.
- Jeśli podopieczny nie ma aktywnego planu: informacja, że trener jeszcze go nie przypisał.
- Przypomnienie o pomiarze, jeśli ostatni pomiar jest starszy niż 7 dni albo podopieczny nie ma jeszcze żadnego pomiaru.

#### W-13 Zapisywanie treningu *(ekran 8)*
Jako podopieczny chcę zapisywać wykonane serie w trakcie treningu, żeby trener widział moje wyniki.

- Dla każdego ćwiczenia widać: film z techniką (jeśli jest), cel z planu oraz pola na ciężar i liczbę powtórzeń każdej serii.
- W polu ciężaru jest podpowiedź: **ostatni ciężar** z poprzedniego wykonania tego ćwiczenia (np. „ostatnio 50 kg”), żeby podopieczny mógł zdecydować o progresji.
- Serię można oznaczyć jako wykonaną, a ćwiczenie można pominąć.
- Podopieczny może dodać uwagę dla trenera do każdego ćwiczenia (do 500 znaków). Trener widzi ją w historii treningu.
- Zakończenie zapisuje cały trening naraz: albo wszystkie serie, albo nic.
- **Przerwij** pozwala zapisać trening jako częściowo wykonany albo go odrzucić.
- Zapisany trening (pełny lub częściowy) przesuwa kolejkę: następnym treningiem staje się kolejny dzień planu. Odrzucony trening kolejki nie przesuwa.
- Krótkie zerwanie połączenia w trakcie treningu nie powoduje utraty wpisanych danych.
- Zamknięcie aplikacji lub jej awaria w trakcie treningu nie powoduje utraty wpisanych danych.
- Ponowne wysłanie tego samego treningu (np. po zerwaniu połączenia w chwili zapisu) nie tworzy drugiego treningu.

### 5.6 Postępy (podopieczny i trener)

#### W-14 Pomiary *(ekran 9, „Dodaj pomiar”)*
Jako podopieczny chcę zapisywać wagę i obwody, żeby widzieć zmiany sylwetki.

- Pomiar ma datę (domyślnie dzisiejszą, nie z przyszłości), wagę w kg i opcjonalne obwody w cm: pas, biodra, klatka, ramię, udo.
- Waga musi mieścić się w zakresie 30–300 kg, a obwody w 10–250 cm. Wartości spoza zakresu są odrzucane z komunikatem.
- Jednego dnia może być najwyżej jeden pomiar. Ponowny zapis tego samego dnia nadpisuje poprzedni.

#### W-15 Wykresy i rekordy *(ekran 9)*
Jako podopieczny chcę zobaczyć wykres wagi i swoje rekordy, żeby widzieć, że idę do przodu.

- Zakładka **Waga**: wykres z ostatnich 8 tygodni.
- Zakładka **Obwody**: wykres wybranego obwodu z ostatnich 8 tygodni.
- Zakładka **Rekordy**: aktualny rekord osobisty (1RM) dla każdego ćwiczenia, w którym podopieczny go wpisał, z datą.
- Podopieczny dodaje rekord ręcznie: ćwiczenie (z ćwiczeń ze swoich planów), ciężar w kg (1–500) i datę (domyślnie dzisiejszą, nie z przyszłości).
- Przy ćwiczeniu widać historię wpisanych rekordów. Aktualny rekord to największy wpisany ciężar.
- Podopieczny może usunąć błędnie wpisany rekord.
- Te same dane trener widzi w profilu podopiecznego (W-05).

## 6. Reguły dostępu

| Dane | Trener | Podopieczny |
|---|---|---|
| Lista i profile podopiecznych | swoich podopiecznych | — |
| Notatka trenera | odczyt i zapis | brak dostępu |
| Plany | tworzenie i edycja dla swoich podopiecznych | odczyt następnego treningu z **własnego** aktywnego planu (nazwa planu, bieżący tydzień, następny dzień treningowy) |
| Treningi | odczyt treningów swoich podopiecznych | zapis **własnych**; odczyt tylko w zakresie ekranów „Dziś” i „Trening w trakcie” (pełna historia poza MVP) |
| Pomiary i rekordy | odczyt u swoich podopiecznych | zapis, odczyt i usuwanie **własnych** |
| Biblioteka ćwiczeń | wspólne: odczyt; własne: pełna edycja | odczyt ćwiczeń ze wszystkich **własnych** planów (aktywnego i zakończonych) |

**Każda próba dostępu do cudzych danych** (np. podopieczny A pobiera trening podopiecznego B przez API) **kończy się odmową**, a odpowiedź nie zdradza, czy te dane istnieją.

## 7. Wymagania niefunkcjonalne

### Bezpieczeństwo
- **N-01** Hasła są przechowywane wyłącznie jako skróty algorytmem zalecanym przez OWASP Password Storage Cheat Sheet.
- **N-02** Minimalna długość hasła to 8 znaków, a maksymalna co najmniej 64. Bez wymogów składu znaków; hasła z list wycieków są odrzucane (OWASP).
- **N-03** Cała komunikacja z API odbywa się przez HTTPS.
- **N-04** Zablokowanie lub zarchiwizowanie konta odcina dostęp najpóźniej po 15 minutach.
- **N-05** Po 5 nieudanych próbach logowania na jedno konto w ciągu 15 minut kolejne próby są czasowo spowalniane albo blokowane.
- **N-06** Logi aplikacji nie zawierają haseł, tokenów ani danych pomiarowych.

### Prywatność (RODO)
- **N-07** Dane osobowe i pomiary ciała są przetwarzane i przechowywane na serwerach w UE.
- **N-08** Na żądanie podopiecznego trener może trwale usunąć jego konto i wszystkie powiązane dane.

### Wydajność i dostępność
- **N-09** 95% żądań do API obsługiwanych jest w czasie poniżej 500 ms przy 100 podopiecznych z rocznym okresem historii.
- **N-10** Docelowa dostępność usługi: 99,5% w skali miesiąca.
- **N-11** Kopia zapasowa bazy danych wykonywana jest codziennie i przechowywana przez co najmniej 7 dni. Odtworzenie kopii jest sprawdzone przed startem produkcyjnym.

### Utrzymanie i wdrażanie
- **N-12** Zmiany schematu bazy danych są wprowadzane wyłącznie przez wersjonowane migracje.
- **N-13** Każda zmiana w gałęzi głównej przechodzi automatyczny build i testy (CI).
- **N-14** Aplikacja jest uruchamiana jako kontener. Środowisko lokalne da się postawić jednym poleceniem.
- **N-15** Reguły dostępu z sekcji 6 są pokryte testami automatycznymi.
- **N-16** API jest opisane w specyfikacji OpenAPI, generowanej z kodu.

### Zgodność
- **N-17** Zmiany API są wstecznie zgodne z wersjami aplikacji mobilnej opublikowanymi w ostatnich 3 miesiącach.
- **N-18** Daty i czasy są przechowywane w UTC i wyświetlane w strefie czasowej Europe/Warsaw.
- **N-19** Interfejs i komunikaty błędów są w języku polskim. Jednostki: kilogramy i centymetry.

## 8. Pytania do klienta i rozstrzygnięcia

| Nr | Pytanie | Dotyczy | Status |
|---|---|---|---|
| P-01 | Po ilu dniach bez treningu podopieczny „wymaga uwagi”? | W-04 | Założenie: 7 dni |
| P-02 | Ile dni przed końcem planu ma się pokazywać ostrzeżenie? | W-04 | Założenie: 3 dni |
| P-03 | Jakie obwody mierzysz u podopiecznych? | W-14 | Założenie: pas, biodra, klatka, ramię, udo |
| P-04 | Co jest „rekordem” w ćwiczeniu? | W-13, W-15 | **Rozstrzygnięte (2026-11-07):** rekord = 1RM wpisywany ręcznie przez podopiecznego. Ostatni ciężar z historii to osobna podpowiedź przy treningu (W-13) |
| P-05 | Czy dni treningowe są przypięte do dni tygodnia, czy podopieczny robi „kolejny dzień” wtedy, kiedy może? | W-10, W-12 | **Rozstrzygnięte (2026-11-07):** dni wykonywane po kolei, w pętli; trener podaje tylko sugerowane dni tygodnia |
| P-06 | Czy używasz RIR, czy wolisz inną skalę intensywności (np. RPE) albo żadnej? | W-10 | Założenie: RIR, opcjonalny |
| P-07 | Skąd mają pochodzić filmy z techniką: Twoje nagrania czy linki do istniejących filmów? | W-08, W-13 | Założenie: linki do istniejących filmów |
| P-08 | Czy podopieczni trenują czasem bez zasięgu (np. siłownia w piwnicy)? | W-13 | Założenie: krótkie zerwania połączenia (W-13); pełny tryb offline poza MVP |

## Historia zmian

| Wersja | Data | Zmiany |
|---|---|---|
| 0.1 | 2026-11-02 | Pierwszy szkic |
| 0.2 | 2026-11-07 | Rozstrzygnięte P-04 i P-05: kolejka dni treningowych z sugerowanymi dniami tygodnia (W-10, W-12, W-13, słownik), rekord osobisty jako ręcznie wpisywane 1RM (W-15, reguły dostępu). Pozostałe pytania oznaczone jako założenia |
| 0.3 | 2026-11-12 | Doprecyzowania z kontraktu API: lista podopiecznych tylko z aktywnym kontem i „Koniec planu” także po planowanej dacie końca (W-04); imię i nazwisko jako dwa pola, zajęty e-mail (W-06); warunki archiwizacji i trwałego usunięcia (W-07); unikalność nazwy ćwiczenia wśród wszystkich widocznych (W-09); szacowany czas dnia, 1–20 ćwiczeń w dniu, aktywacja planu przy zapisie (W-10, W-12); ochrona przed utratą i podwójnym zapisem treningu (W-13); data pomiaru nie z przyszłości (W-14); reguły dostępu podopiecznego do planów, treningów i ćwiczeń (sekcja 6) |
| 1.0 | 2026-12-09 | Zatwierdzenie przed startem implementacji. Jeden status podopiecznego z pierwszeństwem, sprawdzalna definicja „W planie”, 7 dni „Brak treningu” liczone także od rozpoczęcia aktywnego planu (W-04); nowe pojęcie „Oczekiwane treningi” i sposób liczenia frekwencji w obrębie aktywnego planu (słownik, W-05); przypomnienie o pierwszym pomiarze (W-12); wygasłe zaproszenia na liście oczekujących (W-06) |
