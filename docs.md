# dcQuests — dokumentacja

Serwerowe zadania na serwerze Paper 26.3+. Zadania są podzielone na **kategorie** (Górnik, Rolnik, Drwal,
Rybak, Łowca). Każde zadanie ma **poziomy** (np. `GÓRNIK | ZIEMIA #1`, `#2`, ...) — kolejny poziom
odblokowuje się dopiero po wykonaniu poprzedniego. Po wykonaniu poziomu gracz dostaje nagrody, a poziom
przechodzi w **odnowę** (np. 120h), po której można go powtórzyć.

## Wymagania

| Plugin | Wymagany | Do czego |
|---|---|---|
| Vault + plugin ekonomii (np. EssentialsX) | nie | Nagrody pieniężne (`money` w poziomie zadania) |
| PlaceholderAPI (2.12.3) | nie | Placeholdery `%...%` w wiadomościach i menu, własne `%dcquests_...%` |
| Nexo | nie | Przedmioty Nexo jako ikony w menu i przedmioty / bloki / meble Nexo w filtrach zadań (`nexo:<id>`) |

Bez Vault plugin działa, ale nagrody `money` nie są wypłacane (ostrzeżenie w konsoli).

## Komendy

| Komenda | Opis | Uprawnienie |
|---|---|---|
| `/zadania` | Menu główne zadań | `dcquests.use` |
| `/zadania help` | Lista komend | `dcquests.use` |
| `/zadania rozpoczete` | Twoje rozpoczęte zadania | `dcquests.use` |
| `/zadania kategoria <id>` | Otwiera kategorię (id = nazwa folderu w `quests/`) | `dcquests.use` |
| `/zadania admin reset <gracz>` | Usuwa cały postęp zadań gracza (online) | `dcquests.admin` |
| `/zadania admin complete <gracz> <zadanie>` | Kończy zadanie z nagrodą, np. `gornik:ziemia:1` | `dcquests.admin` |
| `/zadania reload` | Przeładowanie konfiguracji, menu i zadań | `dcquests.reload` |

Aliasy komendy: `/quests`, `/quest`, `/zadanie`. Nazwy, aliasy i opisy komend i podkomend zmienia się
w `command-settings.yml` (wymaga restartu serwera).

## Uprawnienia

| Uprawnienie | Domyślnie | Opis |
|---|---|---|
| `dcquests.use` | wszyscy | Menu zadań: rozpoczynanie, śledzenie, anulowanie |
| `dcquests.limit.<ranga>` | nikt | Większy limit rozpoczętych zadań z `limits.ranks` w `config.yml` (najwyższy wygrywa) |
| `dcquests.admin` | OP | `/zadania admin reset` i `/zadania admin complete` |
| `dcquests.reload` | OP | `/zadania reload` |

## Jak to działa

- **Menu główne** (`menus/main.yml`): przyciski kategorii (z liczbą zadań i twoich wykonanych), topka
  wykonanych zadań i przycisk „Rozpoczęte zadania”.
- **Menu kategorii** (`menus/category.yml`): każde zadanie zajmuje jedną grupę slotów z `chain-slots`,
  a jego poziomy idą po kolei od lewej. Gdy poziomów jest więcej niż slotów w grupie, widać poziomy od
  pierwszego niewykonanego. Więcej zadań niż grup = kolejne strony.
- **Stany poziomu**:
  - *dostępny* — ikona zadania, **lewy klik** rozpoczyna,
  - *rozpoczęty* — postęp w lore, **scroll** albo **Shift + lewy** włącza/wyłącza śledzenie, **prawy klik** anuluje (postęp przepada),
  - *zablokowany* — najpierw trzeba wykonać poprzedni poziom (lore mówi który),
  - *odnowa* — wykonany, lore pokazuje pozostały czas,
  - *wykonany* — zadanie jednorazowe (`cooldown: -1`).
- **Limit** rozpoczętych naraz zadań: `limits.default` albo wyższy z rangi (`dcquests.limit.<ranga>`).
- **Śledzenie**: śledzone zadanie pokazuje postęp na actionbarze (wiadomość `tracking.progress`) przy każdym
  postępie i co `tracking.refresh-ticks`. Przy `quests.auto-track: true` rozpoczęte zadanie jest od razu
  śledzone, a po wykonaniu śledzenie przechodzi na następne rozpoczęte.
- **Ochrona przed farmieniem** (`progress.count-placed-blocks: false`): zniszczenie bloku postawionego przez
  gracza nie liczy się do `BREAK`, `CRAFT` pomija receptury odwracalne, `PICKUP_ITEM` wyrzucone przedmioty,
  `BUCKET_USE` wylany płyn i moby wypuszczone z wiadra (szczegóły w „Domyślne zadania”), `HARVEST_CROP` liczy tylko dojrzałe uprawy, gracze w trybie
  kreatywnym nie nabijają postępu, można wyłączyć światy (`progress.disabled-worlds`).
- **Topka** liczy wszystkie wykonania poziomów (powtórzenia też) i odświeża się co `top.refresh-seconds`.

## Pliki

| Plik | Zawartość |
|---|---|
| `config.yml` | Baza, logi, zadania (odnowa, śledzenie, anulowanie), limity, naliczanie postępu, topka, liczby, czas, dźwięki |
| `messages.yml` | Wszystkie wiadomości (MiniMessage + hex), format nazwy zadania `quest-name` |
| `command-settings.yml` | Nazwy, aliasy i opisy komend |
| `menus/global.yml` | Wspólne ustawienia menu (wypełnienie pustych slotów — domyślnie czarne szyby, flagi) |
| `menus/main.yml` | Menu główne: topka, rozpoczęte zadania (opcjonalna sekcja `decorations`) |
| `menus/category.yml` | Menu kategorii i wygląd poziomów we wszystkich stanach |
| `menus/active.yml` | Menu rozpoczętych zadań |
| `quests/<kategoria>/category.yml` | Ustawienia kategorii: nazwa, tytuł menu, odnowa, przycisk w menu głównym |
| `quests/<kategoria>/<zadanie>.yml` | Jedno zadanie z poziomami |

Wszystkie pliki mają klucz `version` i same dopisują nowe klucze po aktualizacji. Domyślne kategorie i zadania
zapisują się raz: przy pierwszym uruchomieniu i gdy aktualizacja pluginu doda nowe domyślne zadanie. Lista już
zapisanych plików jest w `quests/.defaults` — usunięte przez ciebie pliki (i całe kategorie) nie wracają.
Żeby odzyskać usunięty domyślny plik, usuń jego linię z `quests/.defaults` i zrestartuj serwer.

## Domyślne zadania

400 zadań (po 80 w każdej kategorii), każde po 4 poziomy (1600 poziomów). Zadania 1–40:

| Kategoria | Zadania |
|---|---|
| Górnik | Ziemia, Kamień, Węgiel, Żelazo, Złoto, Diament, Miedź, Redstone, Lapis, Szmaragd, Kwarc, Netheryt, Piasek, Netherrack, Obsydian, Ametyst, Granit, Dioryt, Andezyt, Tuf, Kalcyt, Żwir, Glina, Lód, Jasnogłaz, Bazalt, Czernit, Piasek dusz, Kamień Kresu, Terakota, Huta żelaza / złota / miedzi (piec), Szklarz (piec), Zaklęty kilof, Zużyte kilofy, Pochodnie, Piaskowiec, Magma, Materiały wybuchowe (TNT) |
| Rolnik | Borowik, Pszenica, Marchew, Ziemniaki, Krowy (rozmnażanie), Mleko, Buraki, Arbuz, Dynia, Trzcina, Owce (strzyżenie), Kurczaki (rozmnażanie), Kakao, Netherowe brodawki, Słodkie jagody, Świnie (rozmnażanie), Kaktus, Muchomor, Piekarz (chleb), Cukiernik (ciasto), Ciastka, Placek dyniowy, Cukrownia, Lisy, Zupa grzybowa, Złota marchew, Lampiony, Pieczone ziemniaki, Steki, Pieczona wieprzowina, Pieczony kurczak, Lamy, Złote jabłka, Stado owiec, Króliki, Kozy, Pszczoły, Ujeżdżanie (oswajanie koni), Łakomczuch (jedzenie), Handlarz (sprzedaż wieśniakom) |
| Drwal | Dębowe, Brzozowe, Świerkowe pnie, Ciemny dąb, Sadzonki (sadzenie), Dżungla, Akacja, Wiśnia, Namorzyn, Netherowe trzony, Stolarz (deski), Blady dąb, Bambus, Węgiel drzewny (piec), Skrzynie, Liście, Pulpity, Patyki, Płoty, Furtki, Drzwi, Klapy, Schody, Półpłyty, Stoły rzemieślnicze, Szkutnik (łódki), Biblioteka (regały), Drabiny, Tabliczki, Kompostowniki, Warsztaty, Miski, Łuczarz, Zaklęta siekiera, Zużyte siekiery, Płyty naciskowe, Netherowe korony, Pnącza, Korzenie namorzynu, Przyciski |
| Rybak | Łączny połów, Dorsz, Łosoś, Wędka (zaklinanie), Ryba tropikalna, Rozdymka, Skarby, Pieczona ryba (piec), Smakosz (jedzenie), Sprzątanie wód (śmieci z łowienia), Kałamarnice, Strażnik, Żółwie (rozmnażanie), Wodorosty, Trawa morska, Ogórki morskie, Rafa koralowa, Pryzmaryn, Suszone wodorosty (piec), Morskie latarnie, Wytwórca wędek, Zużyte wędki, Naprawa wędki (Naprawa), Sushi (jedzenie), Aksolotle, Żaby, Topielce, Podwodny łowca, Zaklęty trójząb, Świecące kałamarnice, Wodorostowy przysmak, Żółwia skorupa, Pryzmarynowe cegły, Zatopione księgi / siodła / znaczniki, Muszle łodzika, Tropikalny przysmak, Przewodnik, Prastary strażnik |
| Łowca | Świnia, Zombie, Szkielet, Pająk, Creeper, Enderman, Szlam, Czarownica, Płomyk, Witherowy szkielet, Fantom, Łucznik (strzały), Piglin, Ghast, Rozbójnik (patrole i najazdy), Shulker, Rybiki, Dręczyciele, Hoglin, Bryza, Strażnik głębin (warden), Wither, Smok Kresu, Skrzypiel, Rzeźnik, Baranina, Drób, Królicze łowy, Wataha (oswajanie wilków), Koty, Papugi, Wojownik (zadane obrażenia), Zaklęty miecz, Zużyte miecze, Strzały, Nocny patrol, Zaklęty łuk, Naprawa broni, Doświadczenie (poziomy), Pogromca potworów |

Zadania 41–80 (korzystają też z nowych celów: ruch, jazda, obrażenia od mobów, zużywanie przedmiotów):

| Kategoria | Zadania |
|---|---|
| Górnik | Murarz, Piece, Kamieniarz, Cegielnia, Netherowe cegły, Żelazne wyroby, Kolejarz, Wagoniki, Kowadła, Latarnie, Lawa (wiadro), Oświetlenie kopalni, Tępy kilof, Naprawa kilofa, Zużyte łopaty, Zaklęta łopata, Tępa łopata, Zapasy węgla, Geody, Nacieki, Bujne jaskinie, Starożytne miasto, Miasto Kresu, Złocony czernit, Netherowa forteca, Śnieg, Błoto, Darń, Nylium, Saper, Bloki miedzi, Leje, Kowal kilofów, Kowal łopat, Recykling, Odłamki netherytu, Sztabki netherytu, Żyły rud, Skamieniałości, Spawnery |
| Rolnik | Rzut jajkiem, Zbieranie jajek, Jeździec, Świński jeździec, Dosiadanie, Nawadnianie, Siew pszenicy, Sadzenie marchwi / ziemniaków, Siew buraków, Kawałki arbuza, Tajemnicza zupa, Pradawne rośliny, Zielarz, Miód, Pszczelarz, Złota uczta, Barszcz, Potrawka z królika, Pieczona baranina, Pieczony królik, Nawóz, Papiernia, Kozie mleko, Muuuchomory, Stadnina, Wielbłądy, Pandy, Pancerniki, Węszyciele, Targ rolny, Chleb powszedni, Sadownik, Świecące jagody, Zapas nasion, Mięsożerca, Marchewka na patyku, Wielkie żniwa, Tępa motyka, Zaklęta motyka |
| Drwal | Tępa siekiera, Naprawa siekiery, Kowal siekier, Egzotyczne sadzonki, Netherowe grzyby, Okorowane pnie, Bambusowe / netherowe deski, Deski bladego dębu, Drewno, Łódki ze skrzynią, Wiszące tabliczki, Rzeźbione regały, Lutnik, Tarcze, Cieśla, Budowniczy chat, Ogniska, Łóżka, Obrazy i ramki, Stojaki na zbroje, Drewniane narzędzia, Olbrzymie grzyby, Blady mech, Skrzypiące serca, Dzikie ule, Zbieracz sadzonek, Mistrz drwali, Rusztowania, Ogrodzenia, Nożyce ogrodnika, Drzewa Kresu, Netherowe pnącza, Azalie, Montaż drzwi / schodów, Zbieracz patyków, Wiśniowe płatki, Magazyny, Skrzynie-pułapki |
| Rybak | Pływak, Żeglarz, Fala pływowa (Riptide), Akwarysta, Opiekun aksolotli, Kijanki, Zmęczona wędka, Wysłużony trójząb, Naprawa trójzębu, Morski wojownik, Atrament, Sadzenie korali, Koralowe ogrody, Gąbki, Suszenie gąbek, Odważny smakosz, Morskie rany, Odłamki pryzmarynu, Skorupy żółwi, Wiadra, Mistrz połowu, Zatopione łuki / wędki, Stare buty, Lilie wodne, Kości z dna, Ogród wodny, Targ rybny, Żabie światła, Zbieracz wodorostów, Oświetlenie / Oblężenie monumentu, Splątane żyłki, Butelki w wodzie, Świecące ramki, Podwodna plantacja, Podwodne oświetlenie, Budowniczy Atlantydy, Żółwi hełm, Zaklęta skorupa |
| Łowca | Twardziel, Nieśmiertelny (totem), Pościg (sprint), Skradanie, Zahartowane ostrze, Napięta cięciwa, Pancerny, Tarczownik, Kusznik, Posuchy, Tułacze, Bagienne szkielety, Jaskiniowe pająki, Kostki magmy, Brutale, Zombifikowane pigliny, Przywoływacze, Bestie, Obrońcy, Grabieżcy, Niedźwiedzie polarne, Łowca głów (gracze), Pogromca bossów, Gladiator, Wybuchowy temperament, Pod ostrzałem, Zatrute groty, Płatnerz, Zbrojmistrz, Zaklęta zbroja, Naprawa zbroi, Zniszczona zbroja, Przetrwanie, Proch, Perły Kresu, Różdżki płomyka, Łzy ghasta, Czaszki withera, Totemy, Podniebny łowca (elytra) |

Menu kategorii mieści 8 zadań na stronę, więc każda kategoria ma 10 stron.

Przy `progress.count-placed-blocks: false` (domyślnie) działa ochrona przed farmieniem: `CRAFT` nie liczy
receptur odwracalnych (wynik da się przerobić z powrotem na składnik: pszenica ↔ siano, sztabki ↔ blok),
`PICKUP_ITEM` nie liczy przedmiotów wyrzuconych przez graczy, `BUCKET_USE` liczy tylko czerpanie płynu, którego gracz sam nie wylał,
i łapanie mobów, które nie zostały wcześniej wypuszczone z wiadra (wylewanie i wypuszczanie się nie liczy).
`PLACE` nie ma takiej ochrony (postawiony blok można zniszczyć i postawić znowu) — domyślne zadania na stawianie
mają duże progi; jeśli to problem, usuń je albo zwiększ `amount`. Woda z nieskończonego źródła jest łatwa do
czerpania — zadanie Nawadnianie traktuj jako lekkie.

## Własne kategorie i zadania

Nowa kategoria = nowy folder w `quests/` z plikiem `category.yml`. Nowe zadanie = nowy plik `.yml` w folderze
kategorii (nazwa `category.yml` jest zarezerwowana). Po zmianach: `/zadania reload`.

`quests/gornik/category.yml`:

```yaml
version: 1
name: 'GÓRNIK'                          # Nazwa w nazwach zadań: GÓRNIK | ZIEMIA #1
title: '<black><bold>ZADANIA GÓRNIKA'   # Tytuł menu kategorii (pusty = z menus/category.yml)
cooldown: 120h                          # Odnowa zadań kategorii (bez klucza = quests.default-cooldown)
menu:                                   # Przycisk w menu głównym
  slot: 11
  material: STONE_PICKAXE               # albo head: <tekstura> albo 'nexo:<id>'
  name: '<color:#fcb138><bold>ZADANIA GÓRNIKA'
  lore:
    - '<dark_gray>•</dark_gray> <white>Łącznie zadań<dark_gray>:</dark_gray> <yellow><total>'
    - '<dark_gray>•</dark_gray> <white>Wykonanych zadań<dark_gray>:</dark_gray> <yellow><completed>'
```

`quests/gornik/ziemia.yml`:

```yaml
version: 1
name: 'ZIEMIA'                          # Nazwa zadania
order: 1                                # Kolejność w menu kategorii
material: DIRT                          # Ikona (materiał albo 'nexo:<id>')
# head: <hash>                          # (opcjonalnie) główka zamiast materiału
type: BREAK                             # Rodzaj celu (tabela niżej)
filter: [DIRT, COARSE_DIRT]             # Co się liczy; pusta lista = wszystko
description: 'Zniszcz <amount> bloków ziemi!'
cooldown: 120h                          # (opcjonalnie) własna odnowa zadania
levels:
  1:
    amount: 64                          # Wymagany postęp
    money: 250                          # Pieniądze z Vault (opcjonalnie)
    commands: ['crate key give <player> gornik 1']   # Komendy z konsoli: <player>, <uuid>
    rewards: ['1x Klucz Górnika', '250⛃']            # Linie nagród w lore
    # material: COARSE_DIRT             # (opcjonalnie) własna ikona poziomu
    # cooldown: 24h                     # (opcjonalnie) własna odnowa poziomu
  2:
    amount: 128
    ...
```

**Główka jako ikona** (`head`): hash albo link tekstury z textures.minecraft.net, tekstura base64 albo nick
gracza. Gdy `head` jest ustawione, ikoną jest zawsze główka (`material` jest pomijany); pusta wartość `head: ''`
wyłącza główkę. Domyślne zadania na moby (zabijanie, rozmnażanie, oswajanie, strzyżenie) mają głowę danego moba:
zombie, szkielet, creeper, witherowy szkielet, piglin i smok — zwykłe głowy z gry (`ZOMBIE_HEAD` itd.), reszta —
tekstury z bazy Minecraft-Heads. W domyślnych plikach, które już są na serwerze, brakujący klucz `head` dopisuje się
sam przy starcie.

**Odnowa** (`cooldown`): `120h`, `2d 12h`, `30m`, `0` (od razu można powtórzyć) albo `-1` (jednorazowe).
Kolejność ważności: poziom → zadanie → `category.yml` → `quests.default-cooldown`.

**Id zadania** to `<folder kategorii>:<nazwa pliku>:<numer poziomu>`, np. `gornik:ziemia:2`. Postęp graczy jest
zapisany pod tym id — zmiana nazwy pliku albo usunięcie poziomu ze środka przesuwa postęp.

Domyślne komendy nagród (`crate key give ...`) są przykładowe — dostosuj je do swojego pluginu skrzynek.

## Rodzaje celów (`type`)

Nazwy jak wbudowane triggery z dokumentacji Artillex. „Filtr” mówi, czym są wpisy listy `filter`.

| Typ | Co liczy | Filtr | Postęp |
|---|---|---|---|
| `BREAK` | Zniszczenie bloku | materiał bloku | 1 |
| `PLACE` | Postawienie bloku | materiał bloku | 1 |
| `HARVEST_CROP` | Zebranie dojrzałej uprawy (zniszczenie albo PPM na jagody) | blok uprawy (`WHEAT`, `CARROTS`, `POTATOES`, `BEETROOTS`, `NETHER_WART`, `SWEET_BERRY_BUSH`...) | 1 |
| `KILL` | Zabicie moba / gracza | mob (`PIG`, `ZOMBIE`, `PLAYER`...) | 1 |
| `BREED_ENTITY` | Rozmnożenie zwierząt | mob | 1 |
| `TAME_ENTITY` | Oswojenie | mob | 1 |
| `SHEAR` | Strzyżenie | mob | 1 |
| `MILK` | Dojenie (krowa, muuuchomor, koza) | mob | 1 |
| `INTERACT_ENTITY` | PPM na moba | mob | 1 |
| `DEAL_DAMAGE` | Zadane obrażenia (także z łuku) | mob | obrażenia |
| `FISH_CAUGHT` | Złowienie wędką | złowiony przedmiot (`COD`, `SALMON`...) | liczba sztuk |
| `CRAFT` | Wytworzenie | wytworzony przedmiot | liczba sztuk |
| `SMELT` | Wyjęcie przetopionych przedmiotów z pieca | przedmiot | liczba sztuk |
| `ENCHANT_ITEM` | Zaklęcie w stole zaklęć | zaklinany przedmiot | 1 |
| `CONSUME` | Zjedzenie / wypicie | przedmiot | 1 |
| `PICKUP_ITEM` | Podniesienie przedmiotu | przedmiot | liczba sztuk |
| `BUCKET_USE` | Napełnienie / wylanie wiadra, złapanie moba do wiadra | wiadro z zawartością (`WATER_BUCKET`, `LAVA_BUCKET`, `COD_BUCKET`, `AXOLOTL_BUCKET`...) | 1 |
| `SHOOT_BOW` | Strzał z łuku / kuszy | broń (`BOW`, `CROSSBOW`) | 1 |
| `BREAK_ITEM` | Zużycie przedmiotu | przedmiot | 1 |
| `DAMAGE_ITEM` | Utrata wytrzymałości przedmiotu (narzędzia, broni, zbroi) | przedmiot | utracone punkty |
| `EGG_THROW` | Rzut jajkiem | jajko (`EGG`, `BLUE_EGG`, `BROWN_EGG`) | 1 |
| `RIPTIDE_USE` | Wystrzelenie się trójzębem z Riptide | przedmiot (`TRIDENT`) | 1 |
| `ITEM_MEND` | Naprawa przez Mending | przedmiot | naprawione punkty |
| `TRADE` | Handel z wieśniakiem | kupiony przedmiot | 1 |
| `ADVANCEMENT_COMPLETED` | Osiągnięcie | klucz osiągnięcia, np. `minecraft:story/mine_stone` | 1 |
| `LEVEL_CHANGE` | Zdobyte poziomy doświadczenia | — | zdobyte poziomy |
| `JUMP` | Skok | — | 1 |
| `DEATH` | Śmierć gracza | — | 1 |
| `TAKE_DAMAGE` | Obrażenia otrzymane od moba / gracza (także strzały) | atakujący mob (`ZOMBIE`, `CREEPER`, `GUARDIAN`...) | obrażenia |
| `RESURRECT_PLAYER` | Uratowanie przez totem nieśmiertelności | — | 1 |
| `MOUNT_ENTITY` | Wsiadanie na moba / pojazd | mob / pojazd (`HORSE`, `PIG`, `MINECART`...) | 1 |
| `WALK` | Chodzenie | — | bloki |
| `SPRINT` | Bieg | — | bloki |
| `SNEAK` | Skradanie się | — | bloki |
| `SWIM` | Pływanie (pod wodą i na powierzchni) | — | bloki |
| `AVIATE` | Lot na elytrze | — | bloki |
| `RIDE_MOB` | Jazda na mobie | mob (`HORSE`, `PIG`, `CAMEL`, `STRIDER`...) | bloki |
| `RIDE_VEHICLE` | Jazda pojazdem | pojazd (`OAK_BOAT`, `MINECART`...) | bloki |

Cele ruchu liczą przebyte pełne bloki (chodzenie, bieg i skradanie poziomo, pływanie i lot w 3D). Teleport i lot
w trybie latania się nie liczą, a jazda na mobie / pojeździe liczy się do `RIDE_MOB` / `RIDE_VEHICLE` zamiast
do chodzenia.

Błędna nazwa typu, materiału albo moba daje ostrzeżenie w konsoli przy starcie / reloadzie (zadanie
z błędnym typem jest pomijane).

## Nexo

Z pluginem Nexo każde miejsce, które przyjmuje materiał, przyjmuje też przedmiot Nexo w postaci `nexo:<id>`:

- **Ikony w menu** — `material: 'nexo:ruby'` w `menus/*.yml`, w przycisku kategorii (`category.yml`), jako ikona
  zadania i ikona poziomu. Przedmiot zachowuje model z paczki zasobów, nazwę i lore nadaje menu. Bez Nexo,
  zanim Nexo wczyta przedmioty albo przy błędnym id ikoną jest bariera.
- **Filtry celów z materiałem** — przedmioty: `CRAFT`, `ENCHANT_ITEM`, `CONSUME`, `PICKUP_ITEM`, `FISH_CAUGHT`,
  `SHOOT_BOW`, `BREAK_ITEM`, `DAMAGE_ITEM`, `ITEM_MEND`, `TRADE`, `EGG_THROW`, `RIPTIDE_USE`; bloki i meble Nexo:
  `BREAK`, `PLACE`. Przykład: `type: BREAK`, `filter: [nexo:ruby_ore, DIAMOND_ORE]`.

Przedmiot Nexo liczy się tylko do filtra `nexo:<id>` — nie do materiału, na którym jest zrobiony (np. rubin
na bazie `PAPER` nie nabija zadania z filtrem `PAPER`). Pusty filtr liczy wszystko, także Nexo. Bloki i meble
Nexo mają tę samą ochronę przed farmieniem co zwykłe bloki: zniszczenie własnoręcznie postawionego się nie
liczy. `SMELT`, `BUCKET_USE` i `HARVEST_CROP` liczą tylko zwykłe materiały. Id Nexo nie są sprawdzane przy
starcie (Nexo wczytuje przedmioty później), więc literówka w `nexo:<id>` nie daje ostrzeżenia.

## Placeholdery

**PlaceholderAPI** (`%dcquests_<klucz>%`):

| Klucz | Wartość |
|---|---|
| `completed` | Wykonane zadania gracza (wszystkie wykonania) |
| `active` | Liczba rozpoczętych zadań |
| `limit` | Limit rozpoczętych zadań |
| `tracked` | Nazwa śledzonego zadania |
| `tracked_progress` | Postęp śledzonego zadania |
| `tracked_required` | Wymagana ilość śledzonego zadania |
| `top_name_<n>` | Nick gracza na miejscu `n` topki |
| `top_total_<n>` | Wykonane zadania gracza na miejscu `n` |

**Wewnętrzne** (wiadomości o zadaniu i lore poziomu): `<quest>`, `<category>`, `<name>`, `<level>`,
`<description>`, `<amount>`, `<progress>`, `<required>`, `<percent>`. W lore poziomu dodatkowo
`<completion-status>`, `<rewards>`, `<track-lines>`, `<required-quest>` (zablokowany), `<time>` (odnowa).
Placeholdery PAPI działają w wiadomościach, tytułach menu, nazwach i lore.

## Baza danych

Jeden plik SQLite (`database.file`, domyślnie `dcquests.db`). Dane graczy online są w pamięci i zapisywane w tle
co `quests.save-interval-seconds`, przy wyjściu gracza i przy wyłączeniu serwera.
