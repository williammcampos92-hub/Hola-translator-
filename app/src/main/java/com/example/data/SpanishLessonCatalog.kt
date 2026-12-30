package com.example.data

import com.example.model.LessonItem
import com.example.model.LessonPhrase
import com.example.model.LessonTrack

object SpanishLessonCatalog {

    val tracks: List<LessonTrack> = listOf(
        LessonTrack(
            id = "es_beginner",
            title = "Español Básico (Inicial)",
            description = "Claridad en las 5 vocales puras, saludos cálidos y frases esenciales",
            iconKey = "chat",
            accentHex = 0xFF56F0FF,
            lessons = listOf(
                LessonItem(
                    id = "es_b_vowels",
                    trackId = "es_beginner",
                    title = "Vocales Puras y Saludos",
                    subtitle = "A-E-I-O-U claras y sin diptongo",
                    level = "Inicial",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "es_bv1",
                            text = "Hola, mucho gusto en conocerte hoy.",
                            stressDisplay = "OH-la, MOO-cho GOO-sto en co-no-CER-te hoy.",
                            phoneticGuide = "OH-lah, MOO-choh GOO-stoh en koh-noh-SEHR-teh oy",
                            mouthTip = "Mantén cada vocal corta, firme y pura — no deslices la 'o' hacia 'ou'.",
                            focusSound = "Vocales Puras"
                        ),
                        LessonPhrase(
                            id = "es_bv2",
                            text = "Me gustaría un café con leche, por favor.",
                            stressDisplay = "Me gus-ta-RÍ-a un ca-FÉ con LE-che, por fa-VOR.",
                            phoneticGuide = "meh goo-stah-REE-ah oon kah-FEH kohn LEH-cheh, por fah-VOR",
                            mouthTip = "Toca suavemente el paladar una sola vez para la 'r' simple en 'por' y 'favor'.",
                            focusSound = "R Simple"
                        ),
                        LessonPhrase(
                            id = "es_bv3",
                            text = "¿Dónde está la estación de tren más cercana?",
                            stressDisplay = "¿DÓN-de es-TÁ la es-ta-CIÓN de tren más cer-CA-na?",
                            phoneticGuide = "DOHN-deh ehs-TAH lah ehs-tah-SYOHN deh trehn mahs sehr-KAH-nah",
                            mouthTip = "Sube ligeramente el tono al principio y al final de la pregunta para sonar natural y amable.",
                            focusSound = "Ritmo de Pregunta"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "es_mid",
            title = "Español Diario (Intermedio)",
            description = "Ser vs. estar, por vs. para y conectores conversacionales naturales",
            iconKey = "wave",
            accentHex = 0xFF00F5D4,
            lessons = listOf(
                LessonItem(
                    id = "es_m_flow",
                    trackId = "es_mid",
                    title = "Fluidez con Ser/Estar y Por/Para",
                    subtitle = "Suena natural sin traducir palabra por palabra",
                    level = "Intermedio",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "es_mf1",
                            text = "Estoy listo para salir, pero gracias por esperarme.",
                            stressDisplay = "Es-TOY LIS-to pa-ra sa-LIR, pe-ro GRA-cias por es-pe-RAR-me.",
                            phoneticGuide = "ehs-TOY LEE-stoh pah-rah sah-LEER, PEH-roh GRAH-syahs por ehs-peh-RAHR-meh",
                            mouthTip = "'Estar' expresa estado actual; 'para' indica meta o destino; 'por' señala motivo o intercambio.",
                            focusSound = "Por vs. Para"
                        ),
                        LessonPhrase(
                            id = "es_mf2",
                            text = "O sea, la verdad es que me encanta cómo quedó.",
                            stressDisplay = "O SE-a, la ver-DAD es que me en-CAN-ta CÓ-mo que-DÓ.",
                            phoneticGuide = "oh SEH-ah, lah vehr-DAHD ehs keh meh ehn-KAHN-tah KOH-moh keh-DOH",
                            mouthTip = "Usa 'o sea' y 'la verdad es que' como puentes fluidos en conversación cotidiana.",
                            focusSound = "Conectores Naturales"
                        ),
                        LessonPhrase(
                            id = "es_mf3",
                            text = "Voy a tratar de llegar temprano para que platiquemos.",
                            stressDisplay = "Voy a tra-TAR de lle-GAR tem-PRA-no pa-ra que pla-ti-QUE-mos.",
                            phoneticGuide = "boy ah trah-TAHR deh yeh-GAHR tehm-PRAH-noh pah-rah keh plah-tee-KEH-mohs",
                            mouthTip = "Enlaza 'para que' directo con el subjuntivo 'platiquemos' sin hacer pausa intermedia.",
                            focusSound = "Subjuntivo Inicial"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "es_advanced",
            title = "Español Avanzado (C1–C2)",
            description = "Matices de subjuntivo, diplomacia ejecutiva y expresión elevada",
            iconKey = "mastery",
            accentHex = 0xFFB794FF,
            lessons = listOf(
                LessonItem(
                    id = "es_a_exec",
                    trackId = "es_advanced",
                    title = "Retórica Diplomática y Subjuntivo",
                    subtitle = "Matiz de alto registro para liderazgo y ensayos",
                    level = "C1–C2",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "es_ae1",
                            text = "Agradezco el enfoque, aunque convendría evaluar los riesgos antes de avanzar.",
                            stressDisplay = "A-gra-DEZ-co el en-FO-que, aun-que con-ven-DRÍ-a e-va-LUAR los RIES-gos.",
                            phoneticGuide = "ah-grah-DEHS-koh ehl ehn-FOH-keh, ah-oon-keh kohn-vehn-DREE-ah eh-vah-LWAHR lohs RYEHS-gohs",
                            mouthTip = "Usa el condicional 'convendría' para suavizar objeciones con elegancia y autoridad.",
                            focusSound = "Registro Diplomático"
                        ),
                        LessonPhrase(
                            id = "es_ae2",
                            text = "Por más prometedor que parezca, conviene contrastar los datos primero.",
                            stressDisplay = "Por MÁS pro-me-te-DOR que pa-REZ-ca, con-VIE-ne con-tras-TAR los DA-tos.",
                            phoneticGuide = "por mahs proh-meh-teh-DOR keh pah-REHS-kah, kohn-VYEH-neh kohn-trahs-TAHR lohs DAH-tohs",
                            mouthTip = "'Por más... que' + subjuntivo ('parezca') expresa concesión elegante de nivel C2 sin sonar indeciso.",
                            focusSound = "Subjuntivo C2"
                        ),
                        LessonPhrase(
                            id = "es_ae3",
                            text = "En el fondo, el reto no es la falta de recursos, sino de alineación.",
                            stressDisplay = "En el FON-do, el RE-to no es la FAL-ta de re-CUR-sos, SI-no de a-li-nea-CIÓN.",
                            phoneticGuide = "ehn ehl FOHN-doh, ehl REH-toh noh ehs lah FAHL-tah deh reh-KOOR-sohs, SEE-noh deh ah-lee-neh-ah-SYOHN",
                            mouthTip = "Haz una pausa limpia antes de 'sino' y baja el tono en 'alineación' para dar claridad persuasiva.",
                            focusSound = "Sino Contrastivo"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "es_native",
            title = "Más Español (Para Hispanohablantes)",
            description = "Precisión léxica, queísmo/dequeísmo, errores frecuentes y oratoria culta",
            iconKey = "mastery",
            accentHex = 0xFFFFD873,
            lessons = listOf(
                LessonItem(
                    id = "esn_precision",
                    trackId = "es_native",
                    title = "Precisión y Errores Frecuentes",
                    subtitle = "Hubo, con base en, sino/si no y dequeísmo",
                    level = "Nativo+",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "esn_p1",
                            text = "Hubo varios cambios importantes, pero pienso que el plan sigue firme.",
                            stressDisplay = "HU-bo VA-rios CAM-bios, pe-ro PIEN-so que el plan SI-gue fir-me.",
                            phoneticGuide = "OO-boh VAH-ryohs KAHM-byohs, PEH-roh PYEHN-soh keh ehl plahn SEE-geh FEER-meh",
                            mouthTip = "Usa siempre 'hubo' en singular (nunca 'hubieron' para existencia). Evita el dequeísmo: es 'pienso que', no 'pienso de que'.",
                            focusSound = "Hubo y Dequeísmo"
                        ),
                        LessonPhrase(
                            id = "esn_p2",
                            text = "Con base en los resultados, me acuerdo de que ya habíamos previsto esto.",
                            stressDisplay = "Con BA-se en los re-sul-TA-dos, me a-CUER-do DE que ya lo pre-VI-mos.",
                            phoneticGuide = "kohn BAH-seh ehn lohs reh-sool-TAH-dohs, meh ah-KWEHR-doh deh keh yah loh preh-VEE-mohs",
                            mouthTip = "Prefiere 'con base en' sobre 'en base a'. Evita el queísmo: 'acordarse DE algo' siempre lleva 'de'.",
                            focusSound = "Queísmo Correcto"
                        ),
                        LessonPhrase(
                            id = "esn_p3",
                            text = "No se trata de hablar más rápido, sino de elegir la palabra exacta.",
                            stressDisplay = "No se TRA-ta de ha-BLAR más RÁ-pi-do, SI-no de e-le-GIR la pa-LA-bra e-XAC-ta.",
                            phoneticGuide = "noh seh TRAH-tah deh ah-BLAHR mahs RAH-pee-doh, SEE-noh deh eh-leh-HEER lah pah-LAH-brah ehk-SAHK-tah",
                            mouthTip = "'Sino' (junto) contrasta ideas; 'si no' (separado) es condición. Pronuncia clara la 'x' suave de 'exacta'.",
                            focusSound = "Sino vs. Si no"
                        )
                    )
                ),
                LessonItem(
                    id = "esn_rhetoric",
                    trackId = "es_native",
                    title = "Estilo Culto y Riqueza Léxica",
                    subtitle = "Sustituye comodines por verbos precisos y cadencia",
                    level = "Oratoria",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "esn_r1",
                            text = "Conviene puntualizar el alcance antes de asumir compromisos innecesarios.",
                            stressDisplay = "Con-VIE-ne pun-tua-li-ZAR el al-CAN-ce AN-tes de a-su-MIR com-pro-MI-sos.",
                            phoneticGuide = "kohn-VYEH-neh poon-twah-lee-SAHR ehl ahl-KAHN-seh AHN-tehs deh ah-soo-MEER kohm-proh-MEE-sohs",
                            mouthTip = "Reemplaza verbos comodín ('hacer', 'poner', 'cosa') por 'puntualizar', 'asumir' y 'alcance' para elevar tu registro profesional.",
                            focusSound = "Léxico Preciso"
                        ),
                        LessonPhrase(
                            id = "esn_r2",
                            text = "Lejos de debilitar la propuesta, este matiz la vuelve aún más convincente.",
                            stressDisplay = "LE-jos de de-bi-li-TAR la pro-PUES-ta, es-te ma-TIZ la vuel-ve con-vin-CEN-te.",
                            phoneticGuide = "LEH-hohs deh deh-bee-lee-TAHR lah proh-PWEHS-tah, ehs-teh mah-TEES lah BWEHL-veh kohn-veen-SEHN-teh",
                            mouthTip = "'Lejos de + infinitivo' es un conector elegante y persuasivo; marca una pausa breve tras 'propuesta'.",
                            focusSound = "Cadencia Formal"
                        ),
                        LessonPhrase(
                            id = "esn_r3",
                            text = "En definitiva, la claridad persuade más que cualquier exceso de retórica.",
                            stressDisplay = "En de-fi-ni-TI-va, la cla-ri-DAD per-SUA-de más que el ex-CE-so.",
                            phoneticGuide = "ehn deh-fee-nee-TEE-vah, lah klah-ree-DAHD pehr-SWAH-deh mahs keh ehl ehk-SEH-soh",
                            mouthTip = "Sustituye muletillas ('o sea', 'este', 'básicamente') por una pausa silenciosa de medio segundo antes de concluir.",
                            focusSound = "Oratoria Limpia"
                        )
                    )
                )
            )
        )
    )

    val allLessons: List<LessonItem> = tracks.flatMap { it.lessons }
}
