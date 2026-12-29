package com.example.data

data class TrackCopyEs(val title: String, val description: String)
data class LessonCopyEs(val title: String, val subtitle: String, val level: String)
data class PhraseCopyEs(val focusSound: String, val mouthTip: String)

object LessonSpanishOverlay {
    private val tracksEs: Map<String, TrackCopyEs> = mapOf(
        "mastery" to TrackCopyEs("Dominio Avanzado (C1–C2)", "Persuasión ejecutiva, matices finos, autoridad vocal y precisión"),
        "en_native" to TrackCopyEs("Inglés Profundo (Nativos)", "Precisión léxica, trampas de uso, concisión y retórica"),
        "everyday" to TrackCopyEs("Fluidez Diaria", "Suena cálido, natural y seguro en conversaciones reales"),
        "sounds" to TrackCopyEs("Sonidos Difíciles", "Domina TH, R vs L, letras mudas y el ritmo del inglés"),
        "career" to TrackCopyEs("Trabajo y Entrevistas", "Practica respuestas claras y profesionales"),
        "travel" to TrackCopyEs("Viajes y Restaurantes", "Muévete en aeropuertos, hoteles y cafés con soltura"),
        "slang" to TrackCopyEs("Jerga y Modismos", "Habla como local con expresiones cotidianas y naturales"),
        "vowels" to TrackCopyEs("Puente de Vocales EN ↔ ES", "Conecta las 12+ vocales del inglés con A, E, I, O, U"),
        "launchpad" to TrackCopyEs("Impulso Español → Inglés", "Pares mínimos, falsos amigos, preposiciones y grupos con S")
    )

    private val lessonsEs: Map<String, LessonCopyEs> = mapOf(
        "adv_executive" to LessonCopyEs("Firmeza Ejecutiva", "Defiende tu postura con diplomacia", "C1–C2"),
        "adv_nuance" to LessonCopyEs("Subtexto, Ironía y Matiz", "Domina lo que se insinúa sin decirlo", "C1–C2"),
        "adv_precision" to LessonCopyEs("Vocabulario de Precisión", "Cambia frases vagas por prosa aguda", "C2"),
        "adv_prosody" to LessonCopyEs("Autoridad Vocal y Prosodia", "Pausas estratégicas y firmeza tonal", "C1–C2"),
        "enn_usage" to LessonCopyEs("Precisión y Trampas de Uso", "Fewer/less, imply/infer y affect/effect", "Nativo+"),
        "enn_concise" to LessonCopyEs("Concisión y Estilo Claro", "Elimina relleno y redundancias", "Estilo"),
        "ev_greetings" to LessonCopyEs("Charla Natural", "Más allá de los saludos de libro", "Inicial"),
        "ev_comfort" to LessonCopyEs("Dar Opiniones", "Desacuerdos amables y matices", "Intermedio"),
        "sn_th" to LessonCopyEs("Dominar el Sonido TH", "TH suave /θ/ y vibrante /ð/", "Enfoque"),
        "sn_rl" to LessonCopyEs("Precisión R vs L", "Evita intercambiar sonidos comunes", "Enfoque"),
        "wk_interview" to LessonCopyEs("Apertura de Entrevista", "Primeras impresiones con confianza", "Diálogo"),
        "wk_meetings" to LessonCopyEs("Liderar Reuniones", "Claridad sin titubeos", "Intermedio"),
        "tr_airport" to LessonCopyEs("Registro en Aeropuerto", "Inglés amable y ágil para viajar", "Diálogo"),
        "sl_everyday" to LessonCopyEs("Jerga Cotidiana", "Frases informales de uso diario", "Jerga"),
        "sl_idioms" to LessonCopyEs("Modismos Esenciales", "Entiende lo que realmente dicen", "Modismos"),
        "vw_ae" to LessonCopyEs("A y E: Cat, Cake y Bed", "Más allá de la 'a' y 'e' planas", "Vocales"),
        "vw_i" to LessonCopyEs("Ship vs. Sheep (I y EE)", "La 'i' española vs. /ɪ/ relajada", "Vocales"),
        "vw_ou" to LessonCopyEs("Pull vs. Pool (O y U)", "O deslizada, UH corta y doble OO", "Vocales"),
        "vw_silent_e" to LessonCopyEs("E Muda Mágica y Diptongos", "Cómo la E final cambia la vocal", "Vocales"),
        "lp_pairs" to LessonCopyEs("Pares Mínimos Rápidos", "ship/sheep, book/boot y bat/bet/bit/but", "Práctica"),
        "lp_false_friends" to LessonCopyEs("Rescate de Falsos Amigos", "Evita trampas como actually y library", "Vocabulario"),
        "lp_grammar" to LessonCopyEs("Preposiciones y Verbos Compuestos", "In/on/at, depend on, make vs. do", "Gramática"),
        "lp_clusters" to LessonCopyEs("Grupos con S, SH y Final -ED", "Evita añadir una 'e' antes de S", "Pronunciación")
    )

    private val phrasesEs: Map<String, PhraseCopyEs> = mapOf(
        "adv_e1" to PhraseCopyEs("Firmeza Diplomática", "Cierra 'risk' con tono descendente y haz una breve pausa tras 'here'. 'Be remiss not to' suena ejecutivo sin chocar."),
        "adv_e2" to PhraseCopyEs("Ritmo Ejecutivo", "Mantén ágil la primera cláusula y baja la velocidad en 'stress-test the assumptions' para liderar la sala."),
        "adv_e3" to PhraseCopyEs("Encuadre por Contraste", "Marca el contraste entre 'alignment' y 'bandwidth' con pausa en la coma; la fórmula 'X, not Y' da mucha claridad."),
        "adv_n1" to PhraseCopyEs("Ironía Sutil", "Di 'a bit more eventful' con tono sereno y neutro: ironía clásica para decir que algo salió caótico."),
        "adv_n2" to PhraseCopyEs("Cambio de Registro", "Nota la estructura 'compelling as it looks', una forma elegante de nivel C2 frente a 'even though'."),
        "adv_n3" to PhraseCopyEs("Precisión Idiomática", "'Thread the needle' significa acertar con muy poco margen. Pronuncia limpia la 'th' y la 'd' final de 'managed'."),
        "adv_p1" to PhraseCopyEs("Colocaciones Elevadas", "'Hinges on' supera a 'depends on' en estrategia y 'reconcile' eleva a 'balance'. Equilibra 'speed' y 'durability'."),
        "adv_p2" to PhraseCopyEs("Arco Retórico", "Acentúa VAL en 'invaluable' (invaluable, no sin valor) y aterriza 'point' con calma y peso narrativo."),
        "adv_p3" to PhraseCopyEs("Cadencia en Tres", "Regla de tres (tricolon): baja ligeramente el tono al final de cada par para rematar en 'comfort' con fuerza."),
        "adv_pr1" to PhraseCopyEs("Pausa Estratégica", "Sostén medio segundo de silencio en el guion en lugar de muletillas, y baja el tono firme en 'trend'."),
        "adv_pr2" to PhraseCopyEs("Sin Entonación Dudosa", "Evita terminar 'now' subiendo la voz como pregunta; sella la frase hacia abajo para proyectar seguridad."),
        "adv_pr3" to PhraseCopyEs("Autoridad Resonante", "Marca las 5 sílabas de 'ambiguity' y usa volumen — no tono agudo — para enfatizar 'far more'."),
        "enn_u1" to PhraseCopyEs("Imply vs. Infer", "Quien habla 'implies' (insinúa); quien escucha 'infers' (deduce). Usa 'fewer' con cosas contables."),
        "enn_u2" to PhraseCopyEs("Affect vs. Effect", "'Effect' suele ser sustantivo (resultado) y 'affect' verbo (influir). Acentúa firme 'mo-RALE'."),
        "enn_u3" to PhraseCopyEs("Significado Exacto", "'Bemused' significa confundido (no divertido). 'Enormity' señala una falta grave o desmesura."),
        "enn_c1" to PhraseCopyEs("Concisión", "Evita redundancias como 'collaborate together' o 'essential basics'. Di la palabra exacta y ya."),
        "enn_c2" to PhraseCopyEs("Claridad Activa", "Cambia 'revert back' por 'reply' y 'each and every' por 'every'. Frases breves suenan más seguras."),
        "enn_c3" to PhraseCopyEs("Pulido Editorial", "Usa siempre 'regardless' (nunca 'irregardless') y haz una breve pausa tras la coma."),
        "ev_g1" to PhraseCopyEs("Habla Conectada", "Une 'catch up' como un solo ritmo: 'katch-UP'. Deja 'you' suave y relajado."),
        "ev_g2" to PhraseCopyEs("Vocal Larga /i:/", "Mantén la doble 'ee' en 'week' y 'treating' brillante con una sonrisa leve."),
        "ev_g3" to PhraseCopyEs("Acento de Palabra", "Suaviza la 'c' de 'appreciate' como 'sh' y sube el tono en 'time'."),
        "ev_c1" to PhraseCopyEs("T Suave /ɾ/", "Une 'a lot of' como 'uh-LOT-uv' con una 't' rápida y suave."),
        "ev_c2" to PhraseCopyEs("Sílaba Muda", "Salta la sílaba media de 'comfortable': di tres golpes KUMF-ter-bul."),
        "sn_th1" to PhraseCopyEs("TH /θ/ y /ð/", "Coloca la punta de la lengua suavemente entre los dientes y sopla aire — no digas 't' ni 'd'."),
        "sn_th2" to PhraseCopyEs("TH /θ/ y /ð/", "Deja fluir el aire en 'think/both' y añade ligera vibración en 'together'."),
        "sn_th3" to PhraseCopyEs("TH Sonora /ð/", "Siente un leve zumbido en la lengua al decir 'breathe' y 'smooth'."),
        "sn_rl1" to PhraseCopyEs("R vs L", "Para la R curva la lengua atrás sin tocar el paladar. Para la L apoya la punta detrás de los dientes."),
        "sn_rl2" to PhraseCopyEs("R vs L", "Redondea suavemente los labios antes de la R para no mezclarla con la L."),
        "wk_i1" to PhraseCopyEs("Ritmo y Énfasis", "Haz una pausa breve tras 'teams' antes de cerrar la oración."),
        "wk_i2" to PhraseCopyEs("Entonación de Pregunta", "Sube suavemente el tono al final para sonar genuinamente interesado."),
        "wk_m1" to PhraseCopyEs("Variación de Acento", "En inglés americano se dice 'SKED-jool'; en británico 'SHED-yool'. ¡Ambas son claras!"),
        "tr_a1" to PhraseCopyEs("Entonación Cortés", "Baja suavemente el tono al final para sonar educado y tranquilo."),
        "tr_a2" to PhraseCopyEs("Grupos Consonánticos", "Redondea labios para 'tw' en 'twelve' y termina en un suave zumbido 'v'."),
        "sl_e1" to PhraseCopyEs("Jerga y Enlace", "'Hit me up' significa escríbeme o llámame. Únelo como un solo pulso."),
        "sl_e2" to PhraseCopyEs("Ritmo Casual", "'Down to' = con ganas de; 'grab a bite' = comer algo rápido."),
        "sl_e3" to PhraseCopyEs("Jerga Moderna", "'Low-key' significa discretamente o más de lo esperado. Suaviza la 't' de 'didn't'."),
        "sl_i1" to PhraseCopyEs("Flujo de Modismo", "'Play it by ear' significa decidir sobre la marcha sin plan estricto."),
        "sl_i2" to PhraseCopyEs("H Muda", "'Piece of cake' = facilísimo. ¡La 'h' de 'honestly' no suena nada!"),
        "sl_i3" to PhraseCopyEs("TH Sonora /ð/", "'Under the weather' = sentirse un poco mal o cansado. Vibra la 'th' en 'weather'."),
        "vw_ae1" to PhraseCopyEs("/æ/ vs /ɑː/", "'Cat' (/æ/) abre más ancho y brillante que la 'a' española; 'calm/father' coinciden con nuestra 'a'."),
        "vw_ae2" to PhraseCopyEs("/ɛ/ y Schwa /ə/", "'Bed' suena casi como 'e' en 'mesa'. La 'a' débil en 'about' y 'sofa' se relaja en 'uh'."),
        "vw_ae3" to PhraseCopyEs("A Corta /æ/", "Lleva las comisuras atrás en 'bad/habit/actually' para no sonar como 'a' española."),
        "vw_i1" to PhraseCopyEs("/iː/ Tensa vs /ɪ/", "'Leave/green' = 'i' de 'sí' (sonríe). 'This/big/ship' = relajada hacia 'e' (sin sonreír)."),
        "vw_i2" to PhraseCopyEs("Pares Mínimos", "Contrasta 'sit' corta (/ɪ/) con 'seat' larga y sonriente (/iː/)."),
        "vw_i3" to PhraseCopyEs("Contraste de I", "Haz 'six' y 'city' cortas y relajadas; 'sheep/sleep/peace' firmes como 'sí'."),
        "vw_ou1" to PhraseCopyEs("/uː/ vs /ʊ/", "'Cool/pool' = 'u' de 'tú' (labios firmes). 'Look/good/book' = labios flojos y corta (/ʊ/)."),
        "vw_ou2" to PhraseCopyEs("O Deslizada /oʊ/", "Redondea los labios al final de cada 'o' para que deslice hacia 'ou', no plana como 'solo'."),
        "vw_ou3" to PhraseCopyEs("/ʌ/ Corta y /ɑː/", "'Sunny/cup' usan el golpe central 'uh'. En EE. UU. 'hot/not' abren casi como 'a'."),
        "vw_s1" to PhraseCopyEs("Cap → Cape", "La 'e' muda convierte 'cap' (/æ/) en 'cake' (/eɪ/, como 'ei' en 'reina'). Nunca la digas."),
        "vw_s2" to PhraseCopyEs("Bit → Bite", "'Bit' es /ɪ/ relajada; la 'e' muda hace que 'bite' deslice como 'ai' en 'aire'."),
        "vw_s3" to PhraseCopyEs("Hop → Hope", "Mantén el desliz 'ou' en 'hope' y empieza 'music' con 'y' como 'iu' en 'ciudad'."),
        "lp_p1" to PhraseCopyEs("Ship vs. Sheep", "Haz 'this/big/ship' rápidas y sueltas (/ɪ/) y sonríe en 'three/green/sheep' (/iː/)."),
        "lp_p2" to PhraseCopyEs("Book vs. Boot", "Afloja los labios en 'put/good/book' (/ʊ/) y redondéalos firme en 'blue/boot' (/uː/)."),
        "lp_p3" to PhraseCopyEs("Contraste 5 Vocales", "Recorre 5 vocales distintas: bet (/ɛ/) → bat (/æ/) → bit (/ɪ/) → bug (/ʌ/) → bought (/ɔː/)."),
        "lp_f1" to PhraseCopyEs("Falsos Amigos", "'Actually' = en realidad; 'currently' = actualmente; 'library' = biblioteca, ¡NO librería!"),
        "lp_f2" to PhraseCopyEs("Falsos Amigos", "'Sensible' = sensato/práctico, NO emocional. 'Exit' = salida, ¡NO éxito!"),
        "lp_f3" to PhraseCopyEs("Falsos Amigos", "'Embarrassed' = avergonzado (NO embarazada). 'Realize' = darse cuenta. 'Pretend' = fingir."),
        "lp_g1" to PhraseCopyEs("Preposiciones", "En inglés es 'depend ON' (no 'of') y 'listen TO'. ¡La 't' de 'listen' es muda!"),
        "lp_g2" to PhraseCopyEs("Make vs. Do", "Nuestro 'hacer' se divide en 'make' (crear/decidir) y 'do' (tareas). Usa 'ON' para días."),
        "lp_g3" to PhraseCopyEs("Verbos Compuestos", "Únelos como una sola palabra: 'turn-OFF' y 'pick-UP'. Usa 'AT night', 'IN the morning'."),
        "lp_c1" to PhraseCopyEs("Grupos con S", "Haz un siseo 'ssss-' antes de p/k/t sin meter 'e' extra ('school', no 'es-chool')."),
        "lp_c2" to PhraseCopyEs("SH vs. CH y -ED", "'Sh' fluye suave (she/washed/fresh), 'ch' corta seco (checked/watch). Ambos '-ed' suenan 't'."),
        "lp_c3" to PhraseCopyEs("Terminación -ED", "Solo agrega sílaba '-id' tras T o D ('wanted'). En 'called' desliza directo a la 'd'.")
    )

    fun trackTitle(id: String, fallback: String, isSpanish: Boolean): String =
        if (isSpanish) tracksEs[id]?.title ?: fallback else fallback

    fun trackDescription(id: String, fallback: String, isSpanish: Boolean): String =
        if (isSpanish) tracksEs[id]?.description ?: fallback else fallback

    fun lessonTitle(id: String, fallback: String, isSpanish: Boolean): String =
        if (isSpanish) lessonsEs[id]?.title ?: fallback else fallback

    fun lessonSubtitle(id: String, fallback: String, isSpanish: Boolean): String =
        if (isSpanish) lessonsEs[id]?.subtitle ?: fallback else fallback

    fun lessonLevel(id: String, fallback: String, isSpanish: Boolean): String =
        if (isSpanish) lessonsEs[id]?.level ?: fallback else fallback

    fun phraseFocusSound(id: String, fallback: String, isSpanish: Boolean): String =
        if (isSpanish) phrasesEs[id]?.focusSound ?: fallback else fallback

    fun phraseMouthTip(id: String, fallback: String, isSpanish: Boolean): String =
        if (isSpanish) phrasesEs[id]?.mouthTip ?: fallback else fallback
}
