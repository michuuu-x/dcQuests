package pl.dcplugins.model;

/** Stan poziomu zadania dla konkretnego gracza. */
public enum QuestState {
    /** Poprzedni poziom nie został jeszcze wykonany. */
    LOCKED,
    /** Można rozpocząć. */
    AVAILABLE,
    /** Rozpoczęte, nalicza postęp. */
    ACTIVE,
    /** Wykonane, trwa odnowa. */
    COOLDOWN,
    /** Wykonane, zadanie jednorazowe. */
    COMPLETED
}
