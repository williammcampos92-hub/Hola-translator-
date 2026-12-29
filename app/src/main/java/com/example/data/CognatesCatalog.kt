package com.example.data

data class CognateEntry(
    val id: String,
    val englishWord: String,
    val spanishWord: String,
    val rootHintEn: String,
    val rootHintEs: String,
    val exampleEn: String
) {
    fun rootHint(isSpanish: Boolean): String = if (isSpanish) rootHintEs else rootHintEn
}

data class FalseFriendEntry(
    val id: String,
    val englishWord: String,
    val actualMeaningEn: String,
    val actualMeaningEs: String,
    val spanishTrapWord: String,
    val spanishMeaningEn: String,
    val spanishMeaningEs: String,
    val trueSpanishMatch: String,
    val tipEn: String,
    val tipEs: String
) {
    fun actualMeaning(isSpanish: Boolean): String = if (isSpanish) actualMeaningEs else actualMeaningEn
    fun spanishMeaning(isSpanish: Boolean): String = if (isSpanish) spanishMeaningEs else spanishMeaningEn
    fun tip(isSpanish: Boolean): String = if (isSpanish) tipEs else tipEn
}

object CognatesCatalog {
    val cognates: List<CognateEntry> = listOf(
        CognateEntry("cg_evap", "evaporation", "evaporación", "-tion ↔ -ción", "-tion ↔ -ción", "Warm sunlight speeds up evaporation."),
        CognateEntry("cg_conifer", "conifer", "conífera", "Shared Latin root", "Raíz latina común", "Pine trees are a common type of conifer."),
        CognateEntry("cg_edu", "education", "educación", "-tion ↔ -ción", "-tion ↔ -ción", "Good education opens many doors."),
        CognateEntry("cg_curious", "curiosity", "curiosidad", "-ity ↔ -idad", "-ity ↔ -idad", "Her curiosity helped her learn fast."),
        CognateEntry("cg_poss", "possibility", "posibilidad", "-ity ↔ -idad", "-ity ↔ -idad", "There is a real possibility of rain."),
        CognateEntry("cg_transp", "transparent", "transparente", "-ent ↔ -ente", "-ent ↔ -ente", "Keep the pricing clear and transparent."),
        CognateEntry("cg_nat", "natural", "natural", "Same spelling, shifted stress", "Igual escritura, distinto acento", "Speak at a relaxed, natural pace."),
        CognateEntry("cg_att", "attention", "atención", "-tion ↔ -ción (double t)", "-tion ↔ -ción (doble t)", "Pay attention to the stressed syllable.")
    )

    val falseFriends: List<FalseFriendEntry> = listOf(
        FalseFriendEntry(
            id = "ff_actually",
            englishWord = "actually",
            actualMeaningEn = "really / in fact",
            actualMeaningEs = "en realidad / de hecho",
            spanishTrapWord = "actualmente",
            spanishMeaningEn = "currently / right now",
            spanishMeaningEs = "en este momento (currently)",
            trueSpanishMatch = "en realidad",
            tipEn = "Use 'currently' for 'actualmente', not 'actually'.",
            tipEs = "Usa 'currently' para decir 'actualmente', no 'actually'."
        ),
        FalseFriendEntry(
            id = "ff_embarrassed",
            englishWord = "embarrassed",
            actualMeaningEn = "shy / ashamed",
            actualMeaningEs = "avergonzado/a",
            spanishTrapWord = "embarazada",
            spanishMeaningEn = "pregnant",
            spanishMeaningEs = "gestando (pregnant)",
            trueSpanishMatch = "avergonzado/a",
            tipEn = "To say 'embarazada', use 'pregnant' — never 'embarrassed'.",
            tipEs = "Para decir 'embarazada', usa 'pregnant' — nunca 'embarrassed'."
        ),
        FalseFriendEntry(
            id = "ff_library",
            englishWord = "library",
            actualMeaningEn = "place to borrow books",
            actualMeaningEs = "biblioteca (prestar libros)",
            spanishTrapWord = "librería",
            spanishMeaningEn = "bookstore (buy books)",
            spanishMeaningEs = "tienda de libros (bookstore)",
            trueSpanishMatch = "biblioteca",
            tipEn = "Buy books at a 'bookstore'; borrow them at a 'library'.",
            tipEs = "Compras libros en una 'bookstore'; los prestas en una 'library'."
        ),
        FalseFriendEntry(
            id = "ff_sensible",
            englishWord = "sensible",
            actualMeaningEn = "practical / reasonable",
            actualMeaningEs = "sensato/a / práctico/a",
            spanishTrapWord = "sensible",
            spanishMeaningEn = "sensitive / emotional",
            spanishMeaningEs = "emocional (sensitive)",
            trueSpanishMatch = "sensato/a",
            tipEn = "Say 'sensitive' for emotions; 'sensible' means smart/practical.",
            tipEs = "Di 'sensitive' para emociones; 'sensible' significa sensato/práctico."
        ),
        FalseFriendEntry(
            id = "ff_exit",
            englishWord = "exit",
            actualMeaningEn = "way out / leave",
            actualMeaningEs = "salida",
            spanishTrapWord = "éxito",
            spanishMeaningEn = "success",
            spanishMeaningEs = "triunfo (success)",
            trueSpanishMatch = "salida",
            tipEn = "'Success' means 'éxito'; 'exit' is always the door out.",
            tipEs = "'Success' significa 'éxito'; 'exit' siempre es la salida."
        ),
        FalseFriendEntry(
            id = "ff_pretend",
            englishWord = "pretend",
            actualMeaningEn = "make believe / act",
            actualMeaningEs = "fingir / aparentar",
            spanishTrapWord = "pretender",
            spanishMeaningEn = "intend / aim to",
            spanishMeaningEs = "tener la intención (intend)",
            trueSpanishMatch = "fingir",
            tipEn = "Use 'intend' or 'plan to' for Spanish 'pretender'.",
            tipEs = "Usa 'intend' o 'plan to' para decir 'pretender'."
        ),
        FalseFriendEntry(
            id = "ff_realize",
            englishWord = "realize",
            actualMeaningEn = "suddenly understand",
            actualMeaningEs = "darse cuenta",
            spanishTrapWord = "realizar",
            spanishMeaningEn = "carry out / accomplish",
            spanishMeaningEs = "llevar a cabo (complete)",
            trueSpanishMatch = "darse cuenta",
            tipEn = "Say 'complete' or 'carry out' for 'realizar'.",
            tipEs = "Di 'complete' o 'carry out' para decir 'realizar'."
        ),
        FalseFriendEntry(
            id = "ff_record",
            englishWord = "record",
            actualMeaningEn = "capture audio / log",
            actualMeaningEs = "grabar / registro",
            spanishTrapWord = "recordar",
            spanishMeaningEn = "remember / remind",
            spanishMeaningEs = "traer a la mente (remember)",
            trueSpanishMatch = "grabar",
            tipEn = "Use 'remember' for 'recordar'; 'record' is for audio or data.",
            tipEs = "Usa 'remember' para 'recordar'; 'record' es para grabar audio o datos."
        )
    )
}
