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
        )
    )

    val allLessons: List<LessonItem> = tracks.flatMap { it.lessons }
}
