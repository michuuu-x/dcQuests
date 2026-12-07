package pl.dcplugins.model;

/**
 * Rodzaj celu zadania (nazwy jak wbudowane triggery z dokumentacji Artillex).
 * {@link FilterKind} mówi, czym jest wpis listy {@code filter} w pliku zadań.
 */
public enum ObjectiveType {

    BREAK(FilterKind.MATERIAL),          // zniszczenie bloku
    PLACE(FilterKind.MATERIAL),          // postawienie bloku
    HARVEST_CROP(FilterKind.MATERIAL),   // zebranie dojrzałej uprawy (zniszczenie lub PPM na krzaczek)
    KILL(FilterKind.ENTITY),             // zabicie moba / gracza
    BREED_ENTITY(FilterKind.ENTITY),     // rozmnożenie zwierząt
    TAME_ENTITY(FilterKind.ENTITY),      // oswojenie zwierzęcia
    SHEAR(FilterKind.ENTITY),            // ostrzyżenie
    MILK(FilterKind.ENTITY),             // wydojenie (krowa, koza, muuuchomor)
    INTERACT_ENTITY(FilterKind.ENTITY),  // PPM na moba
    DEAL_DAMAGE(FilterKind.ENTITY),      // zadane obrażenia (postęp = obrażenia)
    FISH_CAUGHT(FilterKind.MATERIAL),    // złowienie przedmiotu wędką (filtr = złowiony przedmiot)
    CRAFT(FilterKind.MATERIAL),          // wytworzenie (postęp = liczba sztuk)
    SMELT(FilterKind.MATERIAL),          // wyjęcie przetopionych przedmiotów z pieca (postęp = liczba sztuk)
    ENCHANT_ITEM(FilterKind.MATERIAL),   // zaklęcie przedmiotu w stole
    CONSUME(FilterKind.MATERIAL),        // zjedzenie / wypicie
    PICKUP_ITEM(FilterKind.MATERIAL),    // podniesienie przedmiotu (postęp = liczba sztuk)
    BUCKET_USE(FilterKind.MATERIAL),     // napełnienie / wylanie wiadra (filtr = wiadro po użyciu, np. WATER_BUCKET)
    SHOOT_BOW(FilterKind.MATERIAL),      // strzał z łuku / kuszy
    BREAK_ITEM(FilterKind.MATERIAL),     // zniszczenie (zużycie) przedmiotu
    ITEM_MEND(FilterKind.MATERIAL),      // naprawa przez Mending (postęp = naprawione punkty)
    TRADE(FilterKind.MATERIAL),          // handel z wieśniakiem (filtr = kupiony przedmiot)
    ADVANCEMENT_COMPLETED(FilterKind.TEXT), // osiągnięcie (filtr = klucz, np. minecraft:story/mine_stone)
    LEVEL_CHANGE(FilterKind.NONE),       // zdobyte poziomy doświadczenia
    JUMP(FilterKind.NONE),               // skok
    DEATH(FilterKind.NONE),              // śmierć gracza
    DAMAGE_ITEM(FilterKind.MATERIAL),    // uszkodzenie przedmiotu (postęp = utracona wytrzymałość)
    EGG_THROW(FilterKind.MATERIAL),      // rzut jajkiem (filtr = jajko: EGG, BLUE_EGG, BROWN_EGG)
    RIPTIDE_USE(FilterKind.MATERIAL),    // użycie trójzębu z Riptide
    MOUNT_ENTITY(FilterKind.ENTITY),     // dosiadanie moba / pojazdu
    TAKE_DAMAGE(FilterKind.ENTITY),      // obrażenia od moba (filtr = atakujący mob, postęp = obrażenia)
    RESURRECT_PLAYER(FilterKind.NONE),   // ocalenie totemem nieśmiertelności
    WALK(FilterKind.NONE),               // chodzenie (postęp = bloki)
    SPRINT(FilterKind.NONE),             // bieganie (postęp = bloki)
    SNEAK(FilterKind.NONE),              // skradanie się (postęp = bloki)
    SWIM(FilterKind.NONE),               // pływanie (postęp = bloki)
    AVIATE(FilterKind.NONE),             // lot na elytrze (postęp = bloki)
    RIDE_MOB(FilterKind.ENTITY),         // jazda na mobie: koń, świnia, wielbłąd... (postęp = bloki)
    RIDE_VEHICLE(FilterKind.ENTITY);     // jazda łódką / wagonikiem (filtr = typ pojazdu, postęp = bloki)

    public enum FilterKind { MATERIAL, ENTITY, TEXT, NONE }

    private final FilterKind filterKind;

    ObjectiveType(FilterKind filterKind) {
        this.filterKind = filterKind;
    }

    public FilterKind filterKind() {
        return filterKind;
    }
}
