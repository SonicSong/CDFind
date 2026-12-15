# CDFind

Aplikacja na Androida do prowadzenia własnej **kolekcji muzycznej** i **listy życzeń** (albumy, które chcę kupić). Dane o albumach (okładka, tracklista, rok, wydawca) są pobierane z otwartych API muzycznych i zapisywane lokalnie, dzięki czemu kolekcja działa także offline.

Projekt na zajęcia z programowania aplikacji mobilnych (Android, Kotlin).

## Dla kogo / po co

Dla osób, które zbierają muzykę (płyty CD, winyle, kasety, pliki cyfrowe) i chcą:

- mieć w jednym miejscu listę tego, co już mają,
- zapisywać albumy, które chcą kupić, razem z notatką i orientacyjną ceną,
- szybko dodawać nowe pozycje bez ręcznego wpisywania (wyszukiwarka, skan kodu kreskowego),
- zobaczyć proste statystyki kolekcji.

Pomysł wziął się z własnej potrzeby: kupując płytę, często nie pamiętam, czy już ją mam.

## Funkcje

### MVP

- [x] Wyszukiwanie albumów w MusicBrainz (tytuł, artysta)
- [x] Wyszukiwanie wydań po numerze katalogowym i kodzie kreskowym
- [x] Skanowanie kodu kreskowego aparatem w osobnej karcie wyszukiwania
- [x] Szczegóły albumu: okładka, rok, wydawca, tracklista
- [x] Kolekcja i wishlista (osobne listy, ten sam model albumu)
- [x] Przeniesienie albumu z wishlisty do kolekcji ("kupione")
- [x] Lokalna baza (Room), działanie offline po zapisaniu albumu
- [x] Edycja wpisu: format nośnika, stan, ocena, notatka

### Planowane

- [x] Skan kodu kreskowego (Google Code Scanner) i wyszukiwanie po kodzie
- [ ] Synchronizacja i logowanie przez Firebase (Authentication + Firestore)
- [X] Statystyki: liczba albumów, podział na formaty, artyści, dekady
- [X] Sortowanie, filtrowanie i wyszukiwanie w kolekcji
- [X] Eksport / import kolekcji (CSV lub JSON)
- [ ] Widżet "losowy album z kolekcji"

### Opcjonalnie

- [ ] Discogs: wyszukiwanie po numerze katalogowym, orientacyjne ceny i oferty
- [ ] Powiadomienie o nowym wydaniu albumu z wishlisty
- [ ] Lokalny LLM: krótki opis albumu lub podsumowanie kolekcji

## Technologie

| Obszar | Wybór |
| --- | --- |
| Język | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architektura | MVVM, repozytoria, Kotlin Coroutines + Flow |
| Baza lokalna | Room |
| Sieć | Retrofit lub Ktor + kotlinx.serialization |
| Obrazy | Coil |
| DI | Hilt (opcjonalnie Koin) |
| Kamera / skan | Google Code Scanner |
| Zadania w tle | WorkManager |
| Chmura | Firebase Authentication, Cloud Firestore |

## Źródła danych (API)

| API | Do czego | Uwagi |
| --- | --- | --- |
| [MusicBrainz](https://musicbrainz.org/doc/MusicBrainz_API) | Metadane: artyści, albumy, wydania, tracklisty | Bez klucza. Wymagany opisowy `User-Agent` z kontaktem, limit ok. 1 zapytania na sekundę |
| [Cover Art Archive](https://coverartarchive.org/) | Okładki po MBID wydania | Bez klucza |
| [Discogs](https://www.discogs.com/developers) (opcjonalnie) | Kody kreskowe, numery katalogowe, ceny | Osobisty token, limit ok. 60 zapytań na minutę. Zakres dostępnych pól cen sprawdzić w dokumentacji |

Zasady korzystania z API:

- zapytania do MusicBrainz są ograniczane (throttling) do ok. 1 na sekundę,
- wyniki są cache'owane lokalnie po MBID, bo dane rzadko się zmieniają,
- aplikacja zawiera informację o źródle danych (MusicBrainz) w ekranie "O aplikacji".

## Architektura

```
ui/            ekrany Compose + ViewModele (kolekcja, wishlista, szczegóły, dodawanie, statystyki)
domain/        modele i logika (bez zależności od Androida tam, gdzie się da)
data/
  local/       Room: encje, DAO, baza
  remote/      klienci API (MusicBrainz, Cover Art Archive), DTO
  repository/  łączy źródła lokalne i zdalne, jedno źródło prawdy: Room
  sync/        synchronizacja z Firebase, WorkManager
```

Zasada: **Room jest źródłem prawdy dla UI**. Dane z API trafiają do bazy, a ekrany obserwują bazę przez `Flow`.

## Model danych (Room)

- `Album`: `mbid`, `title`, `artist`, `year`, `coverUrl`, `label`, `barcode`
- `Track`: `albumId`, `number`, `title`, `lengthMs`
- `CollectionEntry`: `albumId`, `format` (CD / winyl / kaseta / cyfrowy), `condition`, `rating`, `notes`, `addedAt`
- `WishlistEntry`: `albumId`, `priority`, `targetPrice`, `notes`, `addedAt`

Jeden album, dwa niezależne rodzaje wpisów: ten sam album może być najpierw na wishliście, a potem w kolekcji.

## Uruchomienie

1. Sklonuj repozytorium i otwórz w Android Studio.
2. Uzupełnij `local.properties` (plik nie trafia do repozytorium):

   ```properties
   MB_USER_AGENT=MusicShelf/0.1 (mail@example.com)
   DISCOGS_TOKEN=...        # opcjonalnie
   ```

3. Jeśli używasz Firebase: dodaj własny `google-services.json` do katalogu `app/` (plik w `.gitignore`).
4. Uruchom na urządzeniu lub emulatorze (min. SDK: do ustalenia).

## Plan prac

1. Klient MusicBrainz (User-Agent, throttling, parser) i wyszukiwanie albumów
2. Room: modele, ekran kolekcji i wishlisty, przenoszenie wishlista → kolekcja
3. Szczegóły albumu z okładką
4. Skan kodu kreskowego
5. Firebase (logowanie, synchronizacja) i statystyki
6. Dodatki: eksport, widżet, Discogs
7. Unit testy + DAO +ViewModel + integracyjne (UI, repozytorium)

## Założenia i ograniczenia

- Dane z publicznych baz bywają niepełne lub różnią się między wydaniami; aplikacja pozwala edytować wpis ręcznie.
- Ceny (jeśli zostaną dodane) są orientacyjne i nie stanowią oferty zakupu.
- Aplikacja nie jest powiązana z MusicBrainz, Discogs ani Firebase.

## Podziękowania

Metadane: [MusicBrainz](https://musicbrainz.org/) (dane głównie na licencji CC0). Okładki: [Cover Art Archive](https://coverartarchive.org/).

## Licencja

Do wyboru (np. MIT).