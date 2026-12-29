package com.example.data

enum class VowelMatchType(val labelEn: String, val labelEs: String) {
    EXACT("Close Match", "Muy Parecida"),
    SLIDE("Glide / Pair", "Desliz / Par"),
    NEW_SOUND("New Sound", "Sonido Nuevo");

    fun label(isSpanish: Boolean): String = if (isSpanish) labelEs else labelEn
}

data class VowelSoundEntry(
    val id: String,
    val soundLabelEn: String,
    val soundLabelEs: String,
    val ipa: String,
    val englishWord: String,
    val englishHint: String,
    val spanishWord: String,
    val spanishComparisonEn: String,
    val spanishComparisonEs: String,
    val mouthTipEn: String,
    val mouthTipEs: String,
    val matchType: VowelMatchType,
    val drillLessonId: String
) {
    fun soundLabel(isSpanish: Boolean): String = if (isSpanish) soundLabelEs else soundLabelEn
    fun spanishComparison(isSpanish: Boolean): String = if (isSpanish) spanishComparisonEs else spanishComparisonEn
    fun mouthTip(isSpanish: Boolean): String = if (isSpanish) mouthTipEs else mouthTipEn
}

data class VowelGroup(
    val letter: String,
    val spanishBaseSound: String,
    val spanishBaseExample: String,
    val summaryEn: String,
    val summaryEs: String,
    val entries: List<VowelSoundEntry>
) {
    fun summary(isSpanish: Boolean): String = if (isSpanish) summaryEs else summaryEn
}

object VowelBridgeCatalog {
    val groups: List<VowelGroup> = listOf(
        VowelGroup(
            letter = "A",
            spanishBaseSound = "ah",
            spanishBaseExample = "casa",
            summaryEn = "Spanish 'A' is always pure 'ah' (casa). English 'A' splits into 4 distinct sounds.",
            summaryEs = "La 'A' en español siempre suena pura 'a' (casa). En inglés la 'A' se divide en 4 sonidos distintos.",
            entries = listOf(
                VowelSoundEntry(
                    id = "a_short",
                    soundLabelEn = "Short A",
                    soundLabelEs = "A Corta",
                    ipa = "/æ/",
                    englishWord = "cat",
                    englishHint = "cat • map • bad • hand",
                    spanishWord = "casa",
                    spanishComparisonEn = "Between Spanish 'a' (casa) and 'e' (mesa) — does not exist in Spanish.",
                    spanishComparisonEs = "Entre la 'a' (casa) y la 'e' (mesa) del español — no existe en español.",
                    mouthTipEn = "Open your jaw wider than Spanish 'a', spread lip corners back slightly, keep tongue low and forward.",
                    mouthTipEs = "Abre la mandíbula más que la 'a' en español, estira un poco las comisuras hacia atrás y deja la lengua baja y al frente.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_ae"
                ),
                VowelSoundEntry(
                    id = "a_long",
                    soundLabelEn = "Long A",
                    soundLabelEs = "A Larga",
                    ipa = "/eɪ/",
                    englishWord = "cake",
                    englishHint = "cake • name • day • rain",
                    spanishWord = "reina",
                    spanishComparisonEn = "Almost identical to the 'ei' glide in Spanish 'reina' or 'seis'.",
                    spanishComparisonEs = "Casi idéntica al diptongo 'ei' de 'reina' o 'seis' en español.",
                    mouthTipEn = "Start near Spanish 'e' and glide smoothly up into a tiny soft 'i' at the end.",
                    mouthTipEs = "Empieza cerca de la 'e' en español y desliza suavemente hacia una 'i' corta al final.",
                    matchType = VowelMatchType.SLIDE,
                    drillLessonId = "vw_silent_e"
                ),
                VowelSoundEntry(
                    id = "a_ah",
                    soundLabelEn = "Broad A",
                    soundLabelEs = "A Abierta",
                    ipa = "/ɑː/",
                    englishWord = "father",
                    englishHint = "father • car • calm • water",
                    spanishWord = "papá",
                    spanishComparisonEn = "Very close to the pure Spanish 'a' in 'papá' or 'casa'.",
                    spanishComparisonEs = "Muy parecida a la 'a' pura de 'papá' o 'casa' en español.",
                    mouthTipEn = "Relax your jaw comfortably open and keep the tongue low and flat in the back.",
                    mouthTipEs = "Relaja la mandíbula abierta cómodamente y mantén la lengua baja y plana atrás.",
                    matchType = VowelMatchType.EXACT,
                    drillLessonId = "vw_ae"
                ),
                VowelSoundEntry(
                    id = "a_schwa",
                    soundLabelEn = "Schwa",
                    soundLabelEs = "Schwa (neutra)",
                    ipa = "/ə/",
                    englishWord = "about",
                    englishHint = "about • banana • sofa • ago",
                    spanishWord = "mesa",
                    spanishComparisonEn = "Softer and shorter than any Spanish vowel — almost a relaxed 'uh'.",
                    spanishComparisonEs = "Más suave y corta que cualquier vocal española — casi un 'uh' relajado.",
                    mouthTipEn = "Keep lips, jaw, and tongue totally lazy and neutral for a quick weak beat.",
                    mouthTipEs = "Mantén labios, mandíbula y lengua totalmente relajados y neutros para un golpe rápido y suave.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_ae"
                )
            )
        ),
        VowelGroup(
            letter = "E",
            spanishBaseSound = "eh",
            spanishBaseExample = "mesa",
            summaryEn = "Spanish 'E' is always crisp (mesa). English 'E' can be relaxed 'eh', bright 'ee', or silent.",
            summaryEs = "La 'E' en español siempre es firme (mesa). En inglés puede sonar 'e' abierta, 'i' larga o ser muda.",
            entries = listOf(
                VowelSoundEntry(
                    id = "e_short",
                    soundLabelEn = "Short E",
                    soundLabelEs = "E Corta",
                    ipa = "/ɛ/",
                    englishWord = "bed",
                    englishHint = "bed • red • pen • friend",
                    spanishWord = "mesa",
                    spanishComparisonEn = "Slightly more open and relaxed than Spanish 'e' in 'mesa' or 'tres'.",
                    spanishComparisonEs = "Un poco más abierta y relajada que la 'e' de 'mesa' o 'tres'.",
                    mouthTipEn = "Drop your jaw just a notch lower than Spanish 'e' and keep the sound short.",
                    mouthTipEs = "Baja la mandíbula un poquito más que en la 'e' española y haz el sonido corto.",
                    matchType = VowelMatchType.EXACT,
                    drillLessonId = "vw_ae"
                ),
                VowelSoundEntry(
                    id = "e_long",
                    soundLabelEn = "Long E",
                    soundLabelEs = "E Larga",
                    ipa = "/iː/",
                    englishWord = "see",
                    englishHint = "see • week • seat • these",
                    spanishWord = "sí",
                    spanishComparisonEn = "Matches Spanish 'i' in 'sí' or 'piso' — just held slightly longer.",
                    spanishComparisonEs = "Equivale a la 'i' de 'sí' o 'piso' en español — solo mantenla un poco más.",
                    mouthTipEn = "Pull your lips into a gentle horizontal smile and keep your tongue high.",
                    mouthTipEs = "Estira los labios en una sonrisa suave horizontal y mantén la lengua alta.",
                    matchType = VowelMatchType.EXACT,
                    drillLessonId = "vw_i"
                ),
                VowelSoundEntry(
                    id = "e_silent",
                    soundLabelEn = "Magic Silent E",
                    soundLabelEs = "E Muda Mágica",
                    ipa = "∅",
                    englishWord = "name",
                    englishHint = "name • make • bike • home",
                    spanishWord = "café",
                    spanishComparisonEn = "Unlike Spanish, a final 'E' is silent and forces the earlier vowel to say its name.",
                    spanishComparisonEs = "A diferencia del español, la 'E' final no suena y hace que la vocal anterior diga su nombre.",
                    mouthTipEn = "Never pronounce the ending 'e' — use it only as a cue to glide the vowel before it.",
                    mouthTipEs = "Nunca pronuncies la 'e' final — úsala solo como señal para alargar la vocal anterior.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_silent_e"
                )
            )
        ),
        VowelGroup(
            letter = "I",
            spanishBaseSound = "ee",
            spanishBaseExample = "sí",
            summaryEn = "The #1 English/Spanish swap: English separates tense 'ee' (sheep) from relaxed 'ɪ' (ship).",
            summaryEs = "La confusión #1: el inglés separa la 'i' tensa (sheep) de la 'ɪ' relajada (ship).",
            entries = listOf(
                VowelSoundEntry(
                    id = "i_tense",
                    soundLabelEn = "Long EE",
                    soundLabelEs = "I Tensa Larga",
                    ipa = "/iː/",
                    englishWord = "sheep",
                    englishHint = "sheep • seat • leave • green",
                    spanishWord = "sí",
                    spanishComparisonEn = "Direct match with Spanish 'i' in 'sí' or 'fino'.",
                    spanishComparisonEs = "Coincide directamente con la 'i' de 'sí' o 'fino' en español.",
                    mouthTipEn = "Bright, tense, slight smile. Hold the vowel a hair longer than in Spanish.",
                    mouthTipEs = "Sonido brillante y firme con ligera sonrisa. Mantenla un poco más que en español.",
                    matchType = VowelMatchType.EXACT,
                    drillLessonId = "vw_i"
                ),
                VowelSoundEntry(
                    id = "i_short",
                    soundLabelEn = "Relaxed Short I",
                    soundLabelEs = "I Corta Relajada",
                    ipa = "/ɪ/",
                    englishWord = "ship",
                    englishHint = "ship • sit • live • big",
                    spanishWord = "mesa",
                    spanishComparisonEn = "Halfway between Spanish 'i' (sí) and 'e' (mesa) — totally new for Spanish ears.",
                    spanishComparisonEs = "A mitad de camino entre la 'i' (sí) y la 'e' (mesa) — un sonido nuevo para el español.",
                    mouthTipEn = "Loosen your lips completely (no smile!), drop your tongue slightly toward 'eh', and cut it quick.",
                    mouthTipEs = "Afloja los labios por completo (¡sin sonreír!), baja un poco la lengua hacia 'e' y córtala rápido.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_i"
                ),
                VowelSoundEntry(
                    id = "i_long",
                    soundLabelEn = "Long I",
                    soundLabelEs = "I Larga (ai)",
                    ipa = "/aɪ/",
                    englishWord = "time",
                    englishHint = "time • bite • five • night",
                    spanishWord = "aire",
                    spanishComparisonEn = "Very close to the Spanish 'ai' glide in 'aire' or 'hay'.",
                    spanishComparisonEs = "Muy parecida al diptongo 'ai' de 'aire' o 'hay' en español.",
                    mouthTipEn = "Start open on 'ah' and glide smoothly up to a soft 'ee'.",
                    mouthTipEs = "Empieza abierto con 'a' y desliza suavemente hacia una 'i' suave.",
                    matchType = VowelMatchType.SLIDE,
                    drillLessonId = "vw_silent_e"
                )
            )
        ),
        VowelGroup(
            letter = "O",
            spanishBaseSound = "oh",
            spanishBaseExample = "solo",
            summaryEn = "Spanish 'O' stays still (solo). English 'O' often adds a tiny lip round or drops into 'ah'.",
            summaryEs = "La 'O' en español es fija (solo). En inglés suele cerrarse hacia 'u' o abrirse como una 'a'.",
            entries = listOf(
                VowelSoundEntry(
                    id = "o_long",
                    soundLabelEn = "Long O",
                    soundLabelEs = "O Larga (ou)",
                    ipa = "/oʊ/",
                    englishWord = "go",
                    englishHint = "go • home • phone • road",
                    spanishWord = "solo",
                    spanishComparisonEn = "Starts like Spanish 'o' (solo), then adds a soft 'u' glide like 'ou'.",
                    spanishComparisonEs = "Empieza como la 'o' española (solo) y termina con una 'u' suave ('ou').",
                    mouthTipEn = "Round your lips tighter at the very end so it sounds like 'oh-oo', not a flat 'o'.",
                    mouthTipEs = "Redondea más los labios al final para que suene 'ou', no una 'o' plana.",
                    matchType = VowelMatchType.SLIDE,
                    drillLessonId = "vw_ou"
                ),
                VowelSoundEntry(
                    id = "o_short",
                    soundLabelEn = "Short O",
                    soundLabelEs = "O Corta (a abierta)",
                    ipa = "/ɑː/",
                    englishWord = "hot",
                    englishHint = "hot • job • stop • clock",
                    spanishWord = "sol",
                    spanishComparisonEn = "In US English this sounds closer to Spanish 'a' in 'casa' than 'o' in 'sol'.",
                    spanishComparisonEs = "En inglés americano suena más cerca de la 'a' (casa) que de la 'o' (sol).",
                    mouthTipEn = "Drop your jaw wide and do not round your lips tightly.",
                    mouthTipEs = "Abre bien la mandíbula y no redondees demasiado los labios.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_ou"
                ),
                VowelSoundEntry(
                    id = "o_aw",
                    soundLabelEn = "AW Sound",
                    soundLabelEs = "Sonido AW",
                    ipa = "/ɔː/",
                    englishWord = "talk",
                    englishHint = "talk • law • call • dog",
                    spanishWord = "boca",
                    spanishComparisonEn = "More open than Spanish 'o' in 'boca', almost between 'a' and 'o'.",
                    spanishComparisonEs = "Más abierta que la 'o' de 'boca', casi entre 'a' y 'o'.",
                    mouthTipEn = "Drop your jaw down while rounding your lips softly into an oval shape.",
                    mouthTipEs = "Baja la mandíbula mientras redondeas suavemente los labios en forma de óvalo.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_ou"
                )
            )
        ),
        VowelGroup(
            letter = "U",
            spanishBaseSound = "oo",
            spanishBaseExample = "tú",
            summaryEn = "Spanish 'U' is always tight 'oo' (tú). English 'U' also splits into relaxed 'ʊ' and short 'uh'.",
            summaryEs = "La 'U' en español siempre es cerrada (tú). En inglés también se divide en 'ʊ' relajada y 'uh' corta.",
            entries = listOf(
                VowelSoundEntry(
                    id = "u_tense",
                    soundLabelEn = "Long OO",
                    soundLabelEs = "U Tensa Larga",
                    ipa = "/uː/",
                    englishWord = "pool",
                    englishHint = "pool • food • cool • moon",
                    spanishWord = "tú",
                    spanishComparisonEn = "Close to Spanish 'u' in 'tú' or 'luna', slightly longer.",
                    spanishComparisonEs = "Muy parecida a la 'u' de 'tú' o 'luna', un poco más larga.",
                    mouthTipEn = "Round your lips firmly forward and keep the sound steady.",
                    mouthTipEs = "Redondea firmemente los labios hacia adelante y mantén el sonido estable.",
                    matchType = VowelMatchType.EXACT,
                    drillLessonId = "vw_ou"
                ),
                VowelSoundEntry(
                    id = "u_relaxed",
                    soundLabelEn = "Relaxed OO",
                    soundLabelEs = "U Corta Relajada",
                    ipa = "/ʊ/",
                    englishWord = "pull",
                    englishHint = "pull • book • good • look",
                    spanishWord = "tú",
                    spanishComparisonEn = "Softer and looser than Spanish 'u' — between 'u' and 'o'.",
                    spanishComparisonEs = "Más suave y suelta que la 'u' española — entre 'u' y 'o'.",
                    mouthTipEn = "Relax your lips instead of pushing them forward, and keep the beat quick.",
                    mouthTipEs = "Relaja los labios en vez de proyectarlos hacia adelante y haz el golpe rápido.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_ou"
                ),
                VowelSoundEntry(
                    id = "u_short",
                    soundLabelEn = "Short U",
                    soundLabelEs = "U Corta (uh)",
                    ipa = "/ʌ/",
                    englishWord = "cup",
                    englishHint = "cup • bus • sun • love",
                    spanishWord = "casa",
                    spanishComparisonEn = "A quick, punchy, neutral 'uh' — shorter than Spanish 'a' in 'casa'.",
                    spanishComparisonEs = "Un golpe corto y neutro 'uh' — más breve que la 'a' de 'casa'.",
                    mouthTipEn = "Keep your mouth half-open and completely relaxed, pushing a brief clear beat from the center.",
                    mouthTipEs = "Mantén la boca semiabierta y relajada, soltando un golpe breve desde el centro.",
                    matchType = VowelMatchType.NEW_SOUND,
                    drillLessonId = "vw_ou"
                ),
                VowelSoundEntry(
                    id = "u_you",
                    soundLabelEn = "Long U",
                    soundLabelEs = "U Larga (yu)",
                    ipa = "/juː/",
                    englishWord = "music",
                    englishHint = "music • use • cute • tube",
                    spanishWord = "lluvia",
                    spanishComparisonEn = "Sounds like Spanish 'iu' in 'ciudad' or 'lluvia' with a clear 'y' start.",
                    spanishComparisonEs = "Suena como 'iu' en 'ciudad' o 'lluvia', iniciando con una 'y' clara.",
                    mouthTipEn = "Say a crisp 'y' first, then glide smoothly into rounded 'oo'.",
                    mouthTipEs = "Di primero una 'y' suave y desliza hacia una 'u' redondeada.",
                    matchType = VowelMatchType.SLIDE,
                    drillLessonId = "vw_silent_e"
                )
            )
        )
    )
}
