# 7. Kierunek zależności między modułami `clients` i `auth`

- **Status:** Zaakceptowana
- **Data:** 2026-12-15
- **Powiązane:** [ADR-0004](0004-refresh-tokeny.md) (refresh tokeny), [ADR-0006](0006-struktura-kodu-i-granice-modulow.md) (struktura kodu i granice modułów), [wymagania](../wymagania.md) (W-01, W-06, W-07, N-04, N-08), [model domeny](../model-domeny.md) (R-01, R-04, R-18)

## Kontekst

- ADR-0006 zakazuje cykli między modułami. Jako przykład podaje zależność `auth` → `clients` (logowanie sprawdza archiwizację) i zdarzenie w drugą stronę (archiwizacja unieważnia refresh tokeny).
- Przy projektowaniu logowania okazało się, że `clients` potrzebuje `auth` nie tylko przy archiwizacji:
  - przy zaproszeniu sprawdza, czy e-mail nie należy do konta trenera (W-06, R-01), i potrzebuje odpowiedzi od razu, więc zdarzenie tu nie wystarcza,
  - przy przyjęciu zaproszenia tworzy konto podopiecznego (W-06),
  - przy trwałym usunięciu podopiecznego usuwa jego konto (N-08).
- Zależność `auth` → `clients` z ADR-0006 tworzyłaby więc cykl.
- Konto ma w modelu domeny oznaczenie „czy zablokowane”, a podopieczny „czy zarchiwizowany”. Logowanie i odnowienie tokenu odrzucają oba przypadki (W-01, ADR-0004).

## Rozważane opcje

1. `auth` → `clients`: `auth` pyta `clients` o archiwizację przy logowaniu i odnowieniu.
2. `clients` → `auth`: `clients` zleca `auth` operacje na koncie, w tym blokadę przy archiwizacji.

## Decyzja

Wybieramy **opcję 2**. `clients` zależy od `auth`, a `auth` nie zna podopiecznych.

- `auth` zarządza kontami i sesjami. Przy logowaniu i odnowieniu sprawdza wyłącznie, czy konto jest zablokowane.
- `clients` korzysta z publicznego API modułu `auth`: sprawdzenie, czy e-mail jest zajęty, utworzenie konta, zablokowanie i odblokowanie konta, usunięcie konta.
- **Archiwizacja** (W-07) w jednej transakcji oznacza podopiecznego jako zarchiwizowanego, blokuje jego konto i usuwa wszystkie jego sesje. **Przywrócenie** odblokowuje konto.
- **Zaproszenia** należą do `clients`, więc obsługuje je ten moduł, także endpoint `POST /api/auth/accept-invitation`. Adres endpointu opisuje kontrakt API, a nie podział kodu na moduły, i się nie zmienia.

Zasady z ADR-0006 pozostają bez zmian. Ta decyzja zastępuje tylko podany tam przykład kierunku zależności i komunikacji przez zdarzenie między `clients` i `auth`.

**Dlaczego nie opcja 1:** sprawdzenie e-maila i utworzenie konta wymagają odpowiedzi w drugą stronę, co daje cykl. Obejście go wymagałoby dodatkowego kodu, a logowanie zależałoby od modułu, którego konto trenera w ogóle nie dotyczy.

## Konsekwencje

**Łatwiejsze:**
- Między `clients` i `auth` nie ma cyklu.
- Archiwizacja, blokada konta i usunięcie sesji udają się razem albo wcale. Nie potrzeba do tego zdarzenia.
- Moduł `auth` powstaje i jest testowany bez modułu `clients`.

**Trudniejsze:**
- Archiwizacja zmienia stan w dwóch miejscach (podopieczny i konto), które muszą pozostać zgodne. Pilnują tego wspólna transakcja i testy w W-07.
- Blokada nie przechowuje powodu. Przywrócenie z archiwum odblokuje także konto zablokowane wcześniej ręcznie. Gdy pojawi się osobna funkcja blokowania kont, trzeba będzie rozróżnić powody blokady.
