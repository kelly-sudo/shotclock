# CLAUDE.md – Inteligentny budzik (projekt „Aplikacje Mobilne”)

## O projekcie

Aplikacja na Androida: budzik, który przestaje dzwonić dopiero wtedy, gdy użytkownik zrobi zdjęcie wskazanego przedmiotu (szczoteczki do zębów lub kubka). Przedmiot rozpoznaje model AI (`EfficientNetV2-B0`) działający lokalnie na telefonie (offline).

Podział pracy:
- **Aplikacja (ten kod):** jedna osoba buduje całą aplikację z UI/UX.
- **Model AI:** reszta zespołu zbiera zdjęcia i trenuje model (`model.tflite` + `labels.txt` + `threshold.txt` w `app/src/main/assets/`).
- Domyślnie aplikacja działa na prawdziwym `TfliteObjectClassifier` (`testMode = false`), a w ustawieniach można przełączyć na udawany `FakeObjectClassifier`.

Zakres uzgodniony z prowadzącym: **2 przedmioty**.

## Wymagania z kursu (obowiązkowe)

- Kotlin, Android Studio, **minimum API 26**
- Architektura **MVVM**
- Komponent hardware: **kamera** (dodatkowo wibracje i głośnik przy alarmie)
- Trwałe dane: **SQLite** (przez Room)
- Funkcja AI/ML: rozpoznawanie przedmiotu na zdjęciu, lokalnie
- Testy, które można pokazać w dokumentacji
- Demo na fizycznym urządzeniu

## Urządzenia testowe

- Na co dzień: **emulator** Android Studio (kamera emulatora ustawiona na Webcam0, czyli kamerę laptopa).
- Testy na fizycznym urządzeniu: **starszy Samsung** i jeden nowszy Android. Pamiętaj o ograniczeniach starszych telefonów (słabsza wydajność, często wąski ekran 360 dp, agresywne oszczędzanie baterii w One UI).

## Stos technologiczny

- Kotlin, Jetpack Compose, Material 3 (jako baza, z własnym ciemnym stylem)
- Navigation Compose
- ViewModel + StateFlow, Kotlin Coroutines
- Room (SQLite), KSP
- DataStore (ustawienia użytkownika)
- CameraX (podgląd, analiza klatek, zdjęcie)
- TensorFlow Lite / LiteRT (klasyfikacja obrazu)
- AlarmManager (`setAlarmClock`) + powiadomienie z full-screen intent + foreground service do dzwonienia
- Proste ręczne wstrzykiwanie zależności (klasa `AppContainer`), **bez Hilta**
- Czcionka Manrope w `res/font` (licencja OFL w `licenses/`), animacje tylko w Compose, bez dodatkowych bibliotek

Zanim dodasz nową bibliotekę, zapytaj i wyjaśnij, po co jest potrzebna.

## Struktura pakietów

```
pl.shotclock.budzik
├── ui/
│   ├── theme/        kolory, typografia, kształty, powierzchnie, animacje
│   ├── components/   AppCard, AppButton, AppToggle, TimeDisplay, ...
│   ├── onboarding/   powitanie + uprawnienia
│   ├── alarms/       lista alarmów
│   ├── edit/         dodawanie/edycja alarmu
│   ├── ring/         ekran dzwonienia
│   ├── camera/       ekran kamery z rozpoznawaniem
│   ├── objects/      przedmioty do rozpoznawania
│   ├── history/      historia i statystyki pobudek
│   └── settings/     ustawienia
├── viewmodel/        jeden ViewModel na ekran
├── data/             Room (encje, DAO, baza), DataStore, repozytoria
├── alarm/            planowanie, receiver, serwis dzwonienia, boot receiver
├── camera/           obsługa CameraX
└── ml/               ObjectClassifier, TfliteObjectClassifier, ScoreScale, FakeObjectClassifier, ModelInfo
```

## Design: ciemny, mocny kontrast

Nowoczesny, ciemny interfejs z wyraźną hierarchią: grube cyfry, duże ilustracje przedmiotów i karty w kolorze przedmiotu. Bez rozmycia i przezroczystości, więc aplikacja wygląda tak samo na każdej wersji Androida. Wzór wyglądu: [makieta UI](https://claude.ai/artifact/8jT83f83Ap4oo2RqtJR5Q4), rząd „Kierunek C” i pobudka.

**Zasady wizualne:**
- Tło: jednolite, prawie czarne. Karty: ciemnoszare z cienką krawędzią.
- Karta główna ekranu ma ciemny kolor przedmiotu (`MintTint`, `PeachTint`, `LilacTint`), żeby ekran nie był ponury.
- Duże zaokrąglenia (22–32 dp dla kart i kafelków, pełne zaokrąglenie dla przycisków), dużo przestrzeni.
- Typografia: Manrope. Bardzo duża, gruba cyfra godziny na liście i ekranie dzwonienia; reszta tekstów czytelna, średniej grubości.
- Kolor akcentu jeden (jasny turkus `#5EEAD4`), używany oszczędnie: aktywne przełączniki, główne przyciski, sukces rozpoznania.
- Dni tygodnia i aktywna zakładka są białe, żeby mocno odcinały się od tła.
- Ilustracje przedmiotów to pliki `ill_*.xml` w `res/drawable`. Nazwa, ilustracja i kolor przedmiotu są w jednym miejscu: `ui/objects/ObjectVisual.kt`.
- Szkło tylko na panelach kamery (Etap 4): półprzezroczysty ciemny panel nad podglądem, bez rozmycia.
- Animacje: krótkie przenikanie między ekranami (`ScreenTransitionMillis = 160`), brak kaskadowego wysuwania kart przy przełączaniu zwykłych zakładek (`rememberEntrance` ma domyślnie `animated = false` – nie włączaj z powrotem kaskadowego wjazdu na zakładkach, bo zespół celowo go uprościł!), kaskadowy wjazd (`animated = true`) zachowany wyłącznie jako celebracja na ekranie sukcesu (`SuccessScreen`), sprężyste reakcje przycisków, fale wokół przedmiotu na ekranie dzwonienia. Wspólne animacje są w `ui/theme/Motion.kt` i czytają wartości wewnątrz `graphicsLayer`, żeby nie spowalniać starszego Samsunga.
- Motyw ciemny jest domyślny; tryb jasny opcjonalnie później.

**Komponenty wielokrotnego użytku** (w `ui/components`, wszystkie ekrany z nich korzystają):
`AppBackground`, `AppCard`, `AppButton`, `AppIconButton`, `AppToggle`, `AppChip` (dni tygodnia), `PresetChip` (szybkie wybory), `ObjectTile` (wybór przedmiotu), `AppBottomBar`, `PulsingHalo` (ekran dzwonienia), `TimeDisplay`, `TimeWheel` (przewijany wybór godziny), `AppTextField` (pole tekstowe), `AppSnackbar` (komunikat z „Cofnij”), `OptionRow` (wiersz opcji w karcie), `ScreenContainer` (wspólny układ zwykłego ekranu, opcjonalnie z przyciskiem przypiętym na dole).
Elementy używane tylko na ekranie kamery (`Reticle` z linią skanowania i znaczkiem sukcesu, `ConfidenceBar`, `ShutterButton`) są w `ui/camera/CameraParts.kt`, a szkło to `glassSurface` w `ui/theme/Surfaces.kt`.

**Dostępność:** kontrast tekstu co najmniej 4.5:1 (tekst główny prawie biały), elementy dotykowe min. 48 dp, opisy `contentDescription` dla ikon.

## Ekrany i UX

1. **Onboarding (pierwsze uruchomienie):** 2–3 karty z wyjaśnieniem, jak działa budzik, potem prośby o uprawnienia z wyjaśnieniem, po co są (powiadomienia, dokładne alarmy, kamera, full-screen intent). Obsługa odmowy z przejściem do ustawień systemu.
2. **Lista alarmów (ekran główny):** karty z godziną, dniami tygodnia, etykietą, ikoną wymaganego przedmiotu i przełącznikiem. Na górze informacja „Następny alarm za 7 h 20 min”. Pływający przycisk dodawania. Pusty stan z ilustracją i zachętą do dodania pierwszego alarmu. Przesunięcie karty = usunięcie z możliwością cofnięcia.
3. **Edycja alarmu:** duży wybór godziny, szybkie wybory („Dni robocze”, „Weekend”, „Codziennie”), chipy dni tygodnia, etykieta, wybór przedmiotu (przedmiot 1 / przedmiot 2 / losowy), dźwięk, wibracje, stopniowe zwiększanie głośności. Zapis i usuwanie.
4. **Ekran dzwonienia (full screen, także na zablokowanym ekranie):** pulsująca poświata i fale wokół przedmiotu, ogromna godzina, komunikat „Zrób zdjęcie: szczoteczka do zębów” z ikoną przedmiotu, główny przycisk „Otwórz kamerę”. **Brak przycisku drzemki** (to cel aplikacji).
5. **Ekran kamery:** podgląd na pełnym ekranie, ramka-celownik z linią skanowania na środku, na dole półprzezroczysty panel z podpowiedzią. Rozpoznawanie na żywo (analiza klatek co ok. 300–500 ms) z paskiem pewności; gdy pewność przekroczy próg przez ok. 1 sekundę → alarm się wyłącza. Przycisk ręcznego zdjęcia jako alternatywa. Komunikaty: „Nie widzę przedmiotu”, „Przybliż”, „Jeszcze chwilę…”.
6. **Sukces:** animacja potwierdzenia, czas wstania („Czas wstania: 1 min 42 s”), seria dni z rzędu.
7. **Wyjście awaryjne:** po np. 10 nieudanych próbach lub 10 minutach dzwonienia pojawia się opcja „Nie mogę znaleźć przedmiotu” → wyłączenie przez zadanie matematyczne. Zapisywane w historii jako wyłączenie awaryjne.
8. **Przedmioty:** dwie karty przedmiotów, które rozpoznaje model (nazwa, ikona, przykładowe zdjęcie), informacja o wersji modelu.
9. **Historia i statystyki:** lista pobudek (data, czas wyłączenia, liczba prób, rozpoznany przedmiot, pewność), średni czas wstania, seria dni. Prosty wykres z ostatnich 7 dni.
10. **Ustawienia:** domyślny dźwięk, wibracje, **przełącznik trybu testowego** (`FakeObjectClassifier`, domyślnie wyłączony `testMode = false`), ukryty tryb deweloperski (próg pewności, wybór przedmiotu `previewObject` w podglądzie kamery, podgląd surowych wyników modelu pod paskiem na ekranie kamery, podgląd ekranów), informacje o aplikacji (wersja `0.0.6`, model `EfficientNetV2-B0 1.0` w kolorze `Accent`, lista 4 autorów).

Nawigacja: pływający dolny pasek z zakładkami Alarmy / Historia / Przedmioty / Ustawienia. Ekrany dzwonienia i kamery bez paska.

## Kontrakt z zespołem AI (integracja modelu – stan wdrożony w Etapie 8)

- **3 wymagane pliki w `app/src/main/assets/`** (sprawdzane razem przez `ModelInfo.read()` w `ml/ModelInfo.kt`):
  1. `model.tflite` – wytrenowany model `EfficientNetV2-B0` (fine-tuning z klasą `nieznane` w treningu, wyeksportowany z kwantyzacją dynamic-range, ok. 6,6 MB).
  2. `labels.txt` – dwie klasy docelowe (`przedmiot_1`, `przedmiot_2`), po jednej w linii.
  3. `threshold.txt` – próg modelu dobrany na zbiorze walidacyjnym (obecnie `0.885`).
- **Odrzucanie tła i obcych obiektów (`nieznane`):** podczas treningu w Google Colab sieć uczy się na 3 klasach (`przedmiot_1`, `przedmiot_2`, `nieznane` z `Softmax`), a warstwa eksportowa odcina 3. kolumnę, zostawiając wyjście `[1, 2]`. Dla tła i nieznanych rzeczy oba wyjścia są bliskie `0`, więc aplikacja pokazuje „Nie widzę przedmiotu”.
- **Kadrowanie i wejście (`TfliteObjectClassifier.kt`):** klatka z CameraX po obróceniu do pionu (`toUprightBitmap`) jest przycinana do środkowego kwadratu (`centerSquare`, zgodnie z celownikiem) i skalowana biliniowo do rozmiaru odczytanego dynamicznie z modelu (`224 × 224`), piksele RGB w zakresie `0–255` (`float32` lub `uint8`). Dokładnie takie samo kadrowanie `centerSquare` jest stosowane w skrypcie treningowym w Colabie.
- **Skalowanie progu (`ml/ScoreScale.kt`):** funkcja `similarityToConfidence` liniowo odwzorowuje próg modelu z `threshold.txt` na domyślny próg aplikacji `0.55` (`DefaultConfidenceThreshold`), dzięki czemu `ConfidenceBar` i `decideDismiss` działają bez zmian (test w `ScoreScaleTest`).
- **Przełączanie klasyfikatora:** `AppContainer.createClassifier(objectToFind, testMode)` zwraca `TfliteObjectClassifier` gdy `testMode == false` (domyślnie), lub `FakeObjectClassifier` gdy `testMode == true` albo brakuje któregoś z 3 plików. `CameraViewModel` tworzy klasyfikator leniwie w wątku w tle i reaguje na zmianę `testMode` oraz `previewObject`. Surowe wyniki wszystkich klas na `CameraScreen` wyświetlają się wyłącznie przy `developerMode == true`.
- Mapowanie etykiet na nazwy i ikony przedmiotów w jednym miejscu: `data/RequiredObject.kt` i `ui/objects/ObjectVisual.kt` (`FIRST` = szczoteczka do zębów, `SECOND` = kubek). Wersja modelu: `ModelFiles.VERSION = "EfficientNetV2-B0 1.0"`.

## Kluczowe decyzje techniczne

- **Interfejs `ObjectClassifier`:** reszta aplikacji zna tylko interfejs. `FakeObjectClassifier` (do czasu modelu i w trybie testowym) oraz `TfliteObjectClassifier`.
- **Decyzja o wyłączeniu alarmu** w osobnej, czystej funkcji (bez zależności od Androida), łatwej do przetestowania: wymagany przedmiot + próg + czas utrzymania wyniku.
- **Alarm:** `setAlarmClock` (najbardziej niezawodny), foreground service odtwarzający dźwięk i wibracje, full-screen intent otwierający ekran dzwonienia, ponowne ustawienie alarmów po restarcie (`BOOT_COMPLETED`) i zmianie strefy czasowej.
- **Uprawnienia:** CAMERA, POST_NOTIFICATIONS (13+), SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM, USE_FULL_SCREEN_INTENT (14+), RECEIVE_BOOT_COMPLETED, FOREGROUND_SERVICE (+ odpowiedni typ usługi), VIBRATE. Zawsze sprawdzaj wersję API i obsłuż odmowę.
- **Easter egg:** alarm na 21:37 gra `res/raw/easter_2137.mp3` zamiast wybranego dźwięku (reguła w `alarm/RingSound.kt`, test w `RingSoundTest`). Bez pliku gra zwykły dźwięk.
- **Samsung:** dodaj w onboardingu podpowiedź o wyłączeniu optymalizacji baterii dla aplikacji, jeśli alarmy nie działają.
- **Płynność:** płynność sprawdzamy na wersji release (R8, podpisana kluczem debug, `installRelease`), bo debug jest kilka razy wolniejszy. `app/src/main/baseline-prof.txt` kompiluje kod aplikacji z góry. Obliczenia stanu ekranu w ViewModelach przez `flowOn(Dispatchers.Default)`.
- Zdjęcia z kamery analizowane w pamięci, **nie zapisujemy ich na dysku** (prywatność).

## Model danych (Room)

- `Alarm`: id, godzina, minuta, dni tygodnia, włączony, etykieta, wymagany przedmiot (konkretny lub losowy), dźwięk, wibracje, stopniowa głośność
- `WakeEvent`: id, id alarmu, czas startu dzwonienia, czas wyłączenia, liczba prób, rozpoznany przedmiot, pewność, czy wyłączenie awaryjne

Ustawienia aplikacji w DataStore, nie w Room.

## Zasady pracy

- **Małe kroki.** Jedno zadanie = jedna funkcjonalność. Po każdym kroku aplikacja musi się kompilować i uruchamiać.
- **Najpierw plan.** Przy większym zadaniu najpierw opisz plan i pliki, które zmienisz, poczekaj na akceptację.
- **Wyjaśniaj.** Po napisaniu kodu krótko wyjaśnij po polsku, co robi i dlaczego tak. Zespół musi rozumieć każdy plik.
- **Komentarze** w kodzie po polsku, tylko tam, gdzie coś nie jest oczywiste. Nazwy klas, funkcji i zmiennych po angielsku.
- **Teksty w UI** po polsku, w `strings.xml`.
- Kolory, odstępy i kształty tylko z `ui/theme`, nigdy wpisane na sztywno w ekranie.
- Każdy komponent UI ma `@Preview`.
- Nie zmieniaj plików niezwiązanych z zadaniem.
- Przy błędach kompilacji pokaż przyczynę, zamiast zgadywać kolejne poprawki.
- Po zakończeniu zadania zaproponuj treść commita i zaktualizuj listę „Plan budowy”.

## Testy

- Testy jednostkowe (JUnit): obliczanie najbliższego terminu alarmu, decyzja o wyłączeniu alarmu, skalowanie progu modelu (`ScoreScaleTest`), losowanie przedmiotu, statystyki (średni czas, seria dni), ustawienia DataStore (`SettingsRepositoryTest`).
- Testy Room na bazie w pamięci (`AlarmDaoTest`, `WakeEventDaoTest`).
- Ręczne scenariusze testowe na fizycznych telefonach zespołu: rozpoznawanie obu przedmiotów i odrzucanie tła/innych obiektów, alarm przy zablokowanym ekranie, po restarcie, w trybie samolotowym, przy słabym świetle (zespół zrezygnował z dodawania osobnych zdjęć do `androidTest/assets` na rzecz testów na fizycznych smartfonach).

## Plan budowy

Realizuj etapami, w tej kolejności. Po każdym etapie zatrzymaj się i poczekaj na sprawdzenie na telefonie.

- [x] **Etap 1 – Fundament:** zależności, struktura pakietów, AppContainer, ciemny motyw i komponenty z podglądami, nawigacja z dolnym paskiem, ekrany na przykładowych danych
- [x] **Etap 2 – Alarmy w bazie:** Room, lista alarmów, edycja alarmu, testy DAO
- [x] **Etap 3 – Dzwonienie:** AlarmManager, foreground service, dźwięk z narastającą głośnością, wibracje, full-screen intent, ekran dzwonienia, boot receiver
- [x] **Etap 4 – Kamera:** uprawnienia, CameraX, celownik, analiza klatek z FakeObjectClassifier, decyzja o wyłączeniu + testy
- [x] **Etap 5 – Pełny scenariusz:** dzwonienie → kamera → sukces, zapis WakeEvent, wyjście awaryjne
- [x] **Etap 6 – Historia, przedmioty, ustawienia:** statystyki, wykres, DataStore, tryb testowy
- [x] **Etap 7 – Onboarding i dopracowanie:** uprawnienia z wyjaśnieniem, animacje, puste stany
- [x] **Etap 8 – Integracja modelu:** `TfliteObjectClassifier` + `ScoreScale`, wgranie wytrenowanego modelu `EfficientNetV2-B0` (`model.tflite`, `labels.txt`, `threshold.txt`), podłączenie przełącznika `testMode` (domyślnie `false`), ukrycie surowych wyników klas poza trybem deweloperskim, uproszczenie animacji zakładek, dodanie autorów i wersji `0.0.6`
- [ ] **Etap 9 – Stabilizacja:** testy pełnego scenariusza i rozpoznawania na fizycznych telefonach (w tym starszy Samsung), ewentualne poprawki wydajności/progu po testach terenowych, przygotowanie do demo i wydania `1.0`
