package com.example.data

import com.example.model.LessonItem
import com.example.model.LessonPhrase
import com.example.model.LessonTrack

object SpanishLessonCatalog {

    val tracks: List<LessonTrack> = listOf(
        LessonTrack(
            id = "es_beginner",
            title = "Spanish Basics (Beginner)",
            description = "Pure 5-vowel clarity, warm greetings, and everyday essentials",
            iconKey = "chat",
            accentHex = 0xFF56F0FF,
            lessons = listOf(
                LessonItem(
                    id = "es_b_vowels",
                    trackId = "es_beginner",
                    title = "Pure Spanish Vowels & Greetings",
                    subtitle = "Crisp A-E-I-O-U with zero glide",
                    level = "Beginner",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "es_bv1",
                            text = "Hola, mucho gusto en conocerte hoy.",
                            stressDisplay = "OH-la, MOO-cho GOO-sto en co-no-CER-te hoy.",
                            phoneticGuide = "OH-lah, MOO-choh GOO-stoh en koh-noh-SEHR-teh oy",
                            mouthTip = "Keep every vowel short, steady, and pure — never glide 'o' into 'ou' like English 'go'.",
                            focusSound = "Pure Vowels"
                        ),
                        LessonPhrase(
                            id = "es_bv2",
                            text = "Me gustaría un café con leche, por favor.",
                            stressDisplay = "Me gus-ta-RÍ-a un ca-FÉ con LE-che, por fa-VOR.",
                            phoneticGuide = "meh goo-stah-REE-ah oon kah-FEH kohn LEH-cheh, por fah-VOR",
                            mouthTip = "Tap the single 'r' lightly once behind your upper teeth in 'por' and 'favor'.",
                            focusSound = "Single R Tap"
                        ),
                        LessonPhrase(
                            id = "es_bv3",
                            text = "¿Dónde está la estación de tren más cercana?",
                            stressDisplay = "¿DÓN-de es-TÁ la es-ta-CIÓN de tren más cer-CA-na?",
                            phoneticGuide = "DOHN-deh ehs-TAH lah ehs-tah-SYOHN deh trehn mahs sehr-KAH-nah",
                            mouthTip = "Raise your voice gently at the start and end of the question to sound naturally curious.",
                            focusSound = "Question Rhythm"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "es_mid",
            title = "Everyday Spanish (Mid)",
            description = "Ser vs. estar, por vs. para, and natural conversational connectors",
            iconKey = "wave",
            accentHex = 0xFF00F5D4,
            lessons = listOf(
                LessonItem(
                    id = "es_m_flow",
                    trackId = "es_mid",
                    title = "Ser/Estar & Por/Para Flow",
                    subtitle = "Sound fluid instead of translating word for word",
                    level = "Mid",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "es_mf1",
                            text = "Estoy listo para salir, pero gracias por esperarme.",
                            stressDisplay = "Es-TOY LIS-to pa-ra sa-LIR, pe-ro GRA-cias por es-pe-RAR-me.",
                            phoneticGuide = "ehs-TOY LEE-stoh pah-rah sah-LEER, PEH-roh GRAH-syahs por ehs-peh-RAHR-meh",
                            mouthTip = "'Estar' = current state/readiness; 'para' = goal/destination; 'por' = reason/exchange.",
                            focusSound = "Por vs. Para"
                        ),
                        LessonPhrase(
                            id = "es_mf2",
                            text = "O sea, la verdad es que me encanta cómo quedó.",
                            stressDisplay = "O SE-a, la ver-DAD es que me en-CAN-ta CÓ-mo que-DÓ.",
                            phoneticGuide = "oh SEH-ah, lah vehr-DAHD ehs keh meh ehn-KAHN-tah KOH-moh keh-DOH",
                            mouthTip = "Use 'o sea' and 'la verdad es que' as smooth conversational bridges instead of literal 'like/actually'.",
                            focusSound = "Natural Connectors"
                        ),
                        LessonPhrase(
                            id = "es_mf3",
                            text = "Voy a tratar de llegar temprano para que platiquemos.",
                            stressDisplay = "Voy a tra-TAR de lle-GAR tem-PRA-no pa-ra que pla-ti-QUE-mos.",
                            phoneticGuide = "boy ah trah-TAHR deh yeh-GAHR tehm-PRAH-noh pah-rah keh plah-tee-KEH-mohs",
                            mouthTip = "Glide 'para que' right into the subjunctive 'platiquemos' without pausing inside the clause.",
                            focusSound = "Subjunctive Intro"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "es_advanced",
            title = "Advanced Spanish (C1–C2)",
            description = "Subjunctive nuance, executive diplomacy, and elevated phrasing",
            iconKey = "mastery",
            accentHex = 0xFFB794FF,
            lessons = listOf(
                LessonItem(
                    id = "es_a_exec",
                    trackId = "es_advanced",
                    title = "Diplomatic Rhetoric & Subjunctive",
                    subtitle = "High-register nuance for leadership and essays",
                    level = "C1–C2",
                    targetLanguageCode = "es",
                    phrases = listOf(
                        LessonPhrase(
                            id = "es_ae1",
                            text = "Agradezco el enfoque, aunque convendría evaluar los riesgos antes de avanzar.",
                            stressDisplay = "A-gra-DEZ-co el en-FO-que, aun-que con-ven-DRÍ-a e-va-LUAR los RIES-gos.",
                            phoneticGuide = "ah-grah-DEHS-koh ehl ehn-FOH-keh, ah-oon-keh kohn-vehn-DREE-ah eh-vah-LWAHR lohs RYEHS-gohs",
                            mouthTip = "Use the conditional 'convendría' to soften pushback diplomatically while maintaining executive weight.",
                            focusSound = "Diplomatic Register"
                        ),
                        LessonPhrase(
                            id = "es_ae2",
                            text = "Por más prometedor que parezca, conviene contrastar los datos primero.",
                            stressDisplay = "Por MÁS pro-me-te-DOR que pa-REZ-ca, con-VIE-ne con-tras-TAR los DA-tos.",
                            phoneticGuide = "por mahs proh-meh-teh-DOR keh pah-REHS-kah, kohn-VYEH-neh kohn-trahs-TAHR lohs DAH-tohs",
                            mouthTip = "'Por más... que' + subjunctive ('parezca') delivers refined C2 concession without sounding hesitant.",
                            focusSound = "C2 Subjunctive"
                        ),
                        LessonPhrase(
                            id = "es_ae3",
                            text = "En el fondo, el reto no es la falta de recursos, sino de alineación.",
                            stressDisplay = "En el FON-do, el RE-to no es la FAL-ta de re-CUR-sos, SI-no de a-li-nea-CIÓN.",
                            phoneticGuide = "ehn ehl FOHN-doh, ehl REH-toh noh ehs lah FAHL-tah deh reh-KOOR-sohs, SEE-noh deh ah-lee-neh-ah-SYOHN",
                            mouthTip = "Pause cleanly before 'sino' and drop your tone on 'alineación' — crisp contrast equals persuasive clarity.",
                            focusSound = "Contrastive Sino"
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
