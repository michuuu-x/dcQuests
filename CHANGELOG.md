# Changelog

## [Unreleased]
Ukończone zadania od ostatniej wersji: 1/3

### feat
- Integracja z Nexo (opcjonalna): przedmioty Nexo jako ikony w menu, kategoriach, zadaniach i poziomach
  (`material: 'nexo:<id>'`) oraz id Nexo w filtrach celów z przedmiotem (`CRAFT`, `CONSUME`, `PICKUP_ITEM`,
  `FISH_CAUGHT`, `ENCHANT_ITEM`, `TRADE`, `DAMAGE_ITEM`...) i z blokiem (`BREAK`, `PLACE` — bloki i meble Nexo,
  z ochroną przed niszczeniem własnoręcznie postawionych). Przedmiot Nexo liczy się tylko do `nexo:<id>`, nie
  do materiału bazowego. W konsoli `Detected: Nexo (<wersja>)`.
- 13 nowych rodzajów celów (nazwy jak triggery Artillex): `DAMAGE_ITEM` (utrata wytrzymałości), `EGG_THROW`,
  `RIPTIDE_USE`, `TAKE_DAMAGE` (obrażenia od moba, filtr = atakujący), `RESURRECT_PLAYER` (totem),
  `MOUNT_ENTITY`, cele ruchu liczone w blokach: `WALK`, `SPRINT`, `SNEAK`, `SWIM`, `AVIATE` (elytra),
  `RIDE_MOB`, `RIDE_VEHICLE`. `BUCKET_USE` liczy też łapanie mobów do wiadra (ryby, aksolotle, kijanki).
- 200 nowych domyślnych zadań — po 40 w każdej kategorii (razem 400, po 80 na kategorię, 10 stron menu):
  - Górnik: wypalanie i wytwarzanie bloków (cegły, piece, kowadła, szyny, wagoniki, leje, żelazne wyroby,
    ozdobna miedź), lawa, oświetlenie kopalni, tępe kilofy i łopaty, geody, nacieki, starożytne miasto,
    miasto Kresu, forteca, netheryt, skamieniałości, spawnery,
  - Rolnik: rzucanie i zbieranie jajek, jazda na koniu i świni, nawadnianie, siew, pszczelarstwo, potrawy,
    dojenie kóz, rozmnażanie muuuchomorów, koni, wielbłądów, pand, pancerników i węszycieli, handel, motyki,
  - Drwal: tępe i naprawiane siekiery, egzotyczne sadzonki, netherowe grzyby, deski i drewniane wyroby,
    budowanie (cieśla, chaty, ogrodzenia, drzwi, schody), olbrzymie grzyby, skrzypiące serca, drzewa Kresu,
  - Rybak: pływanie, żegluga łódką, Riptide, łapanie ryb, aksolotli i kijanek do wiadra, trójząb, korale,
    gąbki, monumenty, obrażenia od mobów morskich, rzadkie połowy, podwodne budowanie, żółwi hełm,
  - Łowca: otrzymane obrażenia, totem, sprint, skradanie, zużywanie broni i zbroi, nowe moby (posuchy, tułacze,
    bagienne szkielety, brutale, przywoływacze, bestie, grabieżcy...), łowca głów, bossowie, płatnerz,
    łupy z mobów, lot na elytrze.

### fix
- Ochrona przed farmieniem (`progress.count-placed-blocks: false`) obejmuje też: `CRAFT` (receptury odwracalne,
  np. pszenica ↔ siano, sztabki ↔ blok, się nie liczą), `PICKUP_ITEM` (przedmioty wyrzucone przez graczy się
  nie liczą), `BUCKET_USE` (wylewanie i wypuszczanie się nie liczy, zaczerpnięcie własnoręcznie wylanego płynu
  i ponowne złapanie wypuszczonego moba też nie).

- Zadania na moby mają w menu głowę danego moba: nowy klucz `head` w plikach zadań (hash / link tekstury,
  base64 albo nick gracza). Ustawione dla 50 domyślnych zadań (zabijanie, rozmnażanie, oswajanie, strzyżenie):
  głowy z gry dla zombie, szkieletu, creepera, witherowego szkieletu, piglina i smoka, tekstury z bazy
  Minecraft-Heads dla pozostałych mobów.
- 124 nowe domyślne zadania — po 40 w każdej kategorii (razem 200, po 4 poziomy, 5 stron menu na kategorię):
  - Górnik (+24): skały (granit, dioryt, andezyt, tuf, kalcyt, piaskowiec, terakota), żwir, glina, lód,
    bloki Netheru i Kresu, przetapianie sztabek i szkła, zaklinanie i zużywanie kilofów, pochodnie, TNT,
  - Rolnik (+24): kaktus, muchomor, wypieki i pieczone mięso, złote jabłka i marchew, rozmnażanie lisów, lam,
    owiec, królików, kóz i pszczół, oswajanie koni, jedzenie, handel z wieśniakami,
  - Drwal (+25): liście, pnącza, korzenie namorzynu, netherowe korony, wytwarzanie drewnianych przedmiotów
    (płoty, furtki, drzwi, klapy, schody, półpłyty, łódki, tabliczki, regały i inne), zaklinanie i zużywanie
    siekier,
  - Rybak (+27): rośliny i bloki z oceanu, suszone wodorosty, morskie latarnie, wędki (wytwarzanie,
    zużywanie, naprawa), aksolotle, żaby, topielce, ryby, trójząb, skarby z wędki, przewodnik,
    prastary strażnik,
  - Łowca (+24): rybiki, dręczyciele, hogliny, bryzy, warden, wither, smok Kresu, skrzypiel, zwierzęta
    hodowlane, oswajanie wilków, kotów i papug, zadane obrażenia, miecze i łuki, strzały, doświadczenie,
    pogromca potworów.

### docs
- Liczba domyślnych zadań w `docs.md` i `CHANGELOG.md` poprawiona z 77 na 76.

- 20 nowych domyślnych zadań (razem 76, po 4 poziomy):
  - Górnik: Piasek, Netherrack, Obsydian, Ametyst,
  - Rolnik: Kakao, Netherowe brodawki, Słodkie jagody, Świnie,
  - Drwal: Blady dąb, Bambus, Węgiel drzewny, Skrzynie,
  - Rybak: Sprzątanie wód, Kałamarnice, Strażnik, Żółwie,
  - Łowca: Piglin, Ghast, Rozbójnik, Shulker.

### style
- Menu bez łańcuchów i dodatkowych dekoracji — puste sloty we wszystkich menu wypełniają tylko czarne szyby.
  Pliki `menus/*.yml` mają wersję 2: przy migracji szare wypełnienie zmienia się na czarne, a dekoracje
  z `IRON_CHAIN` są usuwane.

- 29 nowych domyślnych zadań (razem 57, po 4 poziomy):
  - Górnik: Miedź, Redstone, Lapis, Szmaragd, Kwarc, Netheryt,
  - Rolnik: Buraki, Arbuz, Dynia, Trzcina, Owce, Kurczaki,
  - Drwal: Dżungla, Akacja, Wiśnia, Namorzyn, Netherowe trzony, Stolarz,
  - Rybak: Ryba tropikalna, Rozdymka, Skarby, Pieczona ryba, Smakosz,
  - Łowca: Szlam, Czarownica, Płomyk, Witherowy szkielet, Fantom, Łucznik.
- Nowe domyślne zadania z aktualizacji pluginu same trafiają na serwer: `quests/.defaults` zapamiętuje już
  zapisane pliki, więc doinstalowują się tylko nowe, a usunięte przez właściciela pliki i kategorie nie wracają.

- Pierwsza wersja pluginu dcQuests — serwerowe zadania na wzór menu „SERWEROWE ZADANIA”:
  - menu główne z kategoriami (Górnik, Rolnik, Drwal, Rybak, Łowca), topką wykonanych zadań i rozpoczętymi
    zadaniami,
  - menu kategorii: każde zadanie to łańcuch poziomów (`#1`, `#2`, ...) w jednym rzędzie, kolejny poziom
    odblokowuje się po wykonaniu poprzedniego, strony przy wielu zadaniach,
  - stany poziomu: dostępny, rozpoczęty (postęp, śledzenie, anulowanie), zablokowany (z nazwą zadania do
    wykonania), odnowa (pozostały czas, np. `119h 59m`), wykonany (zadania jednorazowe),
  - śledzenie zadania z postępem na actionbarze, automatyczne śledzenie nowo rozpoczętego zadania,
  - limit rozpoczętych naraz zadań z rangami `dcquests.limit.<ranga>`,
  - 25 rodzajów celów na wzór triggerów Artillex (`BREAK`, `PLACE`, `HARVEST_CROP`, `KILL`, `FISH_CAUGHT`,
    `CRAFT`, `ENCHANT_ITEM`, `BREED_ENTITY`, `MILK` i inne) z filtrem materiałów / mobów,
  - nagrody: pieniądze przez Vault (opcjonalnie), komendy z konsoli i linie nagród w lore,
  - ochrona przed farmieniem: postawione przez gracza bloki nie liczą się do `BREAK`, tylko dojrzałe uprawy,
    bez postępu w trybie kreatywnym i w wyłączonych światach,
  - struktura plików `quests/<kategoria>/category.yml` + `quests/<kategoria>/<zadanie>.yml`,
  - komendy `/zadania`, `rozpoczete`, `kategoria <id>`, `admin reset`, `admin complete`, `reload`,
  - placeholdery PlaceholderAPI `%dcquests_...%` (wykonane, rozpoczęte, śledzone zadanie, topka),
  - jedna baza SQLite, zapis postępu w tle, automatyczna migracja plików konfiguracyjnych.

### build
- Wersja `0.1.0-b3`.
- Wersja `0.1.0-b2`.
- Wersja `0.1.0-b1`.
