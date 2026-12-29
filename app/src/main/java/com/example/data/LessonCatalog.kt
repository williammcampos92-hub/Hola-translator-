package com.example.data

import com.example.model.LessonItem
import com.example.model.LessonPhrase
import com.example.model.LessonTrack

enum class LessonLevelTier {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED
}

object LessonCatalog {

    val tracks: List<LessonTrack> = listOf(
        LessonTrack(
            id = "mastery",
            title = "Advanced Mastery (C1–C2)",
            description = "Executive persuasion, sharp nuance, vocal authority & near-native polish",
            iconKey = "mastery",
            accentHex = 0xFFB794FF,
            lessons = listOf(
                LessonItem(
                    id = "adv_executive",
                    trackId = "mastery",
                    title = "Executive Pushback & Framing",
                    subtitle = "Assert your view diplomatically under pressure",
                    level = "C1–C2",
                    phrases = listOf(
                        LessonPhrase(
                            id = "adv_e1",
                            text = "I see the upside here, though I would be remiss not to flag the execution risk.",
                            stressDisplay = "I see the UP-side here, though I'd be re-MISS not to FLAG the ex-e-CU-tion risk.",
                            phoneticGuide = "eye see thuh UP-syde heer, thoh eyed bee ree-MIS naht too FLAG thee ek-suh-KYOO-shun risk",
                            mouthTip = "Land a calm downward pitch on 'risk' and pause half a beat after 'here'. 'Be remiss not to' signals senior judgment without sounding confrontational.",
                            focusSound = "Diplomatic Assertiveness"
                        ),
                        LessonPhrase(
                            id = "adv_e2",
                            text = "Rather than debating the premise, let us stress-test the assumptions behind it.",
                            stressDisplay = "RA-ther than de-BAT-ing the PRE-mise, let's STRESS-test the as-SUMP-tions be-HIND it.",
                            phoneticGuide = "RATH-ur than dee-BAY-ting thuh PREM-is, lets STRES-test thee uh-SUMP-shunz bee-HYND it",
                            mouthTip = "Keep the first clause crisp and slightly faster, then slow down deliberately on 'stress-test the assumptions' to command the room.",
                            focusSound = "Executive Pacing"
                        ),
                        LessonPhrase(
                            id = "adv_e3",
                            text = "To put a finer point on it, the bottleneck is alignment, not bandwidth.",
                            stressDisplay = "To put a FI-ner point on it, the BOT-tle-neck is a-LIGN-ment, not BAND-width.",
                            phoneticGuide = "too put uh FY-nur poynt ahn it, thuh BAH-tul-nek iz uh-LYNE-munt, naht BAND-width",
                            mouthTip = "Use contrastive stress on 'alignment' vs. 'bandwidth' with a crisp pause at the comma — this 'X, not Y' frame sounds effortlessly authoritative.",
                            focusSound = "Contrastive Framing"
                        )
                    )
                ),
                LessonItem(
                    id = "adv_nuance",
                    trackId = "mastery",
                    title = "Subtext, Understatement & Wit",
                    subtitle = "Master what native speakers imply without saying",
                    level = "C1–C2",
                    phrases = listOf(
                        LessonPhrase(
                            id = "adv_n1",
                            text = "Let us just say the rollout was a bit more eventful than we anticipated.",
                            stressDisplay = "Let's just say the ROLL-out was a bit more e-VENT-ful than we an-TI-ci-pat-ed.",
                            phoneticGuide = "lets just say thuh ROHL-owt wuz uh bit mor ee-VENT-ful than wee an-TIS-uh-pay-tid",
                            mouthTip = "Deliver 'a bit more eventful' deadpan with a subtle lift — classic understated American irony for saying things got chaotic.",
                            focusSound = "Understated Irony"
                        ),
                        LessonPhrase(
                            id = "adv_n2",
                            text = "I am hesitant to read too much into a single quarter, compelling as it looks.",
                            stressDisplay = "I'm HE-si-tant to read too much IN-to a SIN-gle QUAR-ter, com-PEL-ling as it looks.",
                            phoneticGuide = "eyem HEZ-uh-tunt too reed too much IN-too uh SING-gul KWOR-tur, kum-PEL-ing az it luks",
                            mouthTip = "Notice the inverted concessive clause 'compelling as it looks' — a sleek C2 register upgrade over 'even though it looks compelling'.",
                            focusSound = "Register Shifting"
                        ),
                        LessonPhrase(
                            id = "adv_n3",
                            text = "All things considered, we managed to thread the needle on both scope and timing.",
                            stressDisplay = "All things con-SI-dered, we MA-naged to THREAD the NEE-dle on both SCOPE and TI-ming.",
                            phoneticGuide = "awl thingz kun-SID-urd, wee MAN-ijd too THRED thuh NEE-dul ahn bohth SKOHP and TY-ming",
                            mouthTip = "'Thread the needle' means succeeding within tight constraints. Keep the 'th' clean and avoid dropping the '-d' in 'managed'.",
                            focusSound = "Idiomatic Precision"
                        )
                    )
                ),
                LessonItem(
                    id = "adv_precision",
                    trackId = "mastery",
                    title = "Precision Vocabulary & Rhetoric",
                    subtitle = "Swap vague phrasing for razor-sharp prose",
                    level = "C2",
                    phrases = listOf(
                        LessonPhrase(
                            id = "adv_p1",
                            text = "The proposal hinges on whether we can reconcile speed with durability.",
                            stressDisplay = "The pro-PO-sal HIN-ges on WHE-ther we can RE-con-cile SPEED with du-ra-BI-li-ty.",
                            phoneticGuide = "thuh pruh-POH-zul HIN-jiz ahn WEH-thur wee kan REK-un-syl SPEED with dur-uh-BIL-uh-tee",
                            mouthTip = "'Hinges on' beats 'depends on' in strategic talks; 'reconcile' elevates 'balance'. Keep both words in 'speed with durability' evenly weighted.",
                            focusSound = "Elevated Collocations"
                        ),
                        LessonPhrase(
                            id = "adv_p2",
                            text = "What looked like a setback in hindsight proved to be an invaluable inflection point.",
                            stressDisplay = "What looked like a SET-back in HIND-sight proved to be an in-VAL-u-a-ble in-FLEC-tion point.",
                            phoneticGuide = "wut lukt lyke uh SET-bak in HYND-syte proovd too bee an in-VAL-yoo-uh-bul in-FLEK-shun poynt",
                            mouthTip = "Anchor 'invaluable' on VAL (meaning priceless, not valueless) and land gently downward on 'point' for storytelling gravity.",
                            focusSound = "Rhetorical Arc"
                        ),
                        LessonPhrase(
                            id = "adv_p3",
                            text = "We need clarity over consensus, momentum over perfection, and candor over comfort.",
                            stressDisplay = "We need CLA-ri-ty over con-SEN-sus, mo-MEN-tum over per-FEC-tion, and CAN-dor over COM-fort.",
                            phoneticGuide = "wee need KLAIR-uh-tee oh-vur kun-SEN-sus, moh-MEN-tum oh-vur pur-FEK-shun, and KAN-dur oh-vur KUM-furt",
                            mouthTip = "Use rhythmic tricolon (rule of three): drop your pitch slightly lower on each final beat ('comfort') so the closing lands with punch.",
                            focusSound = "Tricolon Cadence"
                        )
                    )
                ),
                LessonItem(
                    id = "adv_prosody",
                    trackId = "mastery",
                    title = "Vocal Authority & Micro-Prosody",
                    subtitle = "Drop uptalk, sharpen pauses & shift emphasis",
                    level = "C1–C2",
                    phrases = listOf(
                        LessonPhrase(
                            id = "adv_pr1",
                            text = "I never said we missed the target — I said we missed the underlying trend.",
                            stressDisplay = "I NE-ver said we missed the TAR-get — I said we missed the UN-der-ly-ing TREND.",
                            phoneticGuide = "eye NEV-ur sed wee mist thuh TAR-git — eye sed wee mist thee UN-dur-ly-ing TREND",
                            mouthTip = "Hold a full half-second silent pause at the dash instead of saying 'uh' or 'um', then drop your tone decisively on 'trend'.",
                            focusSound = "Strategic Pausing"
                        ),
                        LessonPhrase(
                            id = "adv_pr2",
                            text = "Here is the trade-off we are actually navigating right now.",
                            stressDisplay = "HERE'S the TRADE-off we're AC-tu-al-ly NA-vi-gat-ing right NOW.",
                            phoneticGuide = "heerz thuh TRAYD-awf weer AK-choo-uh-lee NAV-uh-gay-ting ryte NOW",
                            mouthTip = "Resist ending with rising uptalk ('now?'). Seal the sentence with a firm downward pitch glide to project certainty.",
                            focusSound = "Eliminating Uptalk"
                        ),
                        LessonPhrase(
                            id = "adv_pr3",
                            text = "Ambiguity slows teams down far more than an imperfect decision ever will.",
                            stressDisplay = "Am-bi-GU-i-ty slows teams DOWN far MORE than an im-PER-fect de-CI-sion EV-er will.",
                            phoneticGuide = "am-buh-GYOO-uh-tee slohz teemz DOWN far MOR than an im-PUR-fikt dee-SIZH-un EV-ur wil",
                            mouthTip = "Pronounce 'ambiguity' cleanly across 5 beats (am-bi-GYOO-uh-tee) and let 'far more' swell in volume, not pitch.",
                            focusSound = "Resonant Authority"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "en_native",
            title = "Deeper English (For English Speakers)",
            description = "Sharpen vocabulary precision, classic usage traps, concision & rhetorical craft",
            iconKey = "mastery",
            accentHex = 0xFF7CE8FF,
            lessons = listOf(
                LessonItem(
                    id = "enn_usage",
                    trackId = "en_native",
                    title = "Precision & Usage Traps",
                    subtitle = "Fewer/less, imply/infer, affect/effect & more",
                    level = "Native+",
                    phrases = listOf(
                        LessonPhrase(
                            id = "enn_u1",
                            text = "Your presentation implied a delay, though I inferred we still have fewer blockers.",
                            stressDisplay = "Your presentation im-PLIED a de-LAY, though I in-FERRED we still have FEW-er blockers.",
                            phoneticGuide = "yur prez-un-TAY-shun im-PLYDE uh dee-LAY, thoh eye in-FURD wee stil hav FYOO-ur BLAH-kurz",
                            mouthTip = "Speakers 'imply' (hint); listeners 'infer' (deduce). Use 'fewer' for countable items (blockers) and 'less' for uncountable amounts (time).",
                            focusSound = "Imply vs. Infer"
                        ),
                        LessonPhrase(
                            id = "enn_u2",
                            text = "The policy change had an immediate effect, though it did not adversely affect morale.",
                            stressDisplay = "The PO-li-cy change had an im-ME-di-ate ef-FECT, though it didn't af-FECT mo-RALE.",
                            phoneticGuide = "thuh PAH-luh-see chaynj had an ih-MEE-dee-it ih-FEKT, thoh it did naht uh-FEKT muh-RAL",
                            mouthTip = "Usually 'effect' is a noun (the result) and 'affect' is a verb (to influence). Notice the clean stress shift on 'mo-RALE'.",
                            focusSound = "Affect vs. Effect"
                        ),
                        LessonPhrase(
                            id = "enn_u3",
                            text = "I am bemused by the sheer enormity of the oversight, not merely amused by it.",
                            stressDisplay = "I'm be-MUSED by the sheer e-NOR-mi-ty of the O-ver-sight, not just a-MUSED by it.",
                            phoneticGuide = "eyem bee-MYOOZD by thuh sheer ih-NOR-muh-tee uv thee OH-vur-syte, naht just uh-MYOOZD",
                            mouthTip = "'Bemused' means bewildered/confused (not amused). Traditionally 'enormity' means a grave wrong or outrageousness — crisp precision for formal prose.",
                            focusSound = "Exact Meaning"
                        )
                    )
                ),
                LessonItem(
                    id = "enn_concise",
                    trackId = "en_native",
                    title = "Cut Redundancy & Tighten Prose",
                    subtitle = "Replace bloated habits with razor-sharp phrasing",
                    level = "Style",
                    phrases = listOf(
                        LessonPhrase(
                            id = "enn_c1",
                            text = "We should collaborate on the essentials rather than repeat past mistakes.",
                            stressDisplay = "We should col-LA-bo-rate on the es-SEN-tials ra-ther than re-PEAT past mis-TAKES.",
                            phoneticGuide = "wee shud kuh-LAB-uh-rayt ahn thee ih-SEN-shulz RATH-ur than ree-PEET past mis-TAYKS",
                            mouthTip = "Trim redundancies: say 'collaborate' (not 'collaborate together'), 'essentials' (not 'essential basics'), and 'past' only when needed.",
                            focusSound = "Tight Concision"
                        ),
                        LessonPhrase(
                            id = "enn_c2",
                            text = "Every decision carries risk, so I will reply by noon with our final plan.",
                            stressDisplay = "EV-ery de-CI-sion CAR-ries risk, so I'll re-PLY by NOON with our FI-nal plan.",
                            phoneticGuide = "EV-ree dee-SIZH-un KAIR-eez risk, soh eyel ree-PLY by NOON with owr FY-nul plan",
                            mouthTip = "Swap 'each and every' for 'every', 'revert back' for 'reply', and 'final outcome' for 'plan'. Tight phrasing sounds instantly senior.",
                            focusSound = "Active Clarity"
                        ),
                        LessonPhrase(
                            id = "enn_c3",
                            text = "Regardless of the pushback, let us stay focused on measurable outcomes.",
                            stressDisplay = "Re-GARD-less of the PUSH-back, let's stay FO-cused on MEA-su-ra-ble OUT-comes.",
                            phoneticGuide = "ree-GARD-lis uv thuh PUSH-bak, lets stay FOH-kust ahn MEZH-ur-uh-bul OWT-kumz",
                            mouthTip = "Always use 'regardless' (never 'irregardless'). Pause right at the comma to let your closing phrase carry weight.",
                            focusSound = "Editorial Polish"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "everyday",
            title = "Everyday Fluency",
            description = "Sound warm, natural, and effortless in daily conversations",
            iconKey = "chat",
            accentHex = 0xFF38E8FF,
            lessons = listOf(
                LessonItem(
                    id = "ev_greetings",
                    trackId = "everyday",
                    title = "Natural Small Talk",
                    subtitle = "Beyond textbook greetings",
                    level = "Starter",
                    phrases = listOf(
                        LessonPhrase(
                            id = "ev_g1",
                            text = "It is great to finally catch up with you.",
                            stressDisplay = "It's GREAT to FI-nal-ly catch UP with you.",
                            phoneticGuide = "its GRAYT tuh FY-nuh-lee katch UP with yoo",
                            mouthTip = "Link 'catch up' smoothly as one rhythm: 'katch-UP'. Let the 'you' stay soft and relaxed.",
                            focusSound = "Connected Speech"
                        ),
                        LessonPhrase(
                            id = "ev_g2",
                            text = "How has your week been treating you so far?",
                            stressDisplay = "How's your WEEK been TREAT-ing you so FAR?",
                            phoneticGuide = "howz yur WEEK bin TREE-ting yoo soh FAR",
                            mouthTip = "Keep the double 'ee' in 'week' and 'treating' bright with a slight horizontal smile.",
                            focusSound = "Long /i:/ Vowel"
                        ),
                        LessonPhrase(
                            id = "ev_g3",
                            text = "I appreciate you taking the time to explain that.",
                            stressDisplay = "I ap-PRE-ci-ate you TAK-ing the TIME to ex-PLAIN that.",
                            phoneticGuide = "eye uh-PREE-shee-ayt yoo TAY-king thuh TYME too ik-SPLAYN that",
                            mouthTip = "Glide 'c' in 'appreciate' into a soft 'sh' sound, and lift the pitch gently on 'time'.",
                            focusSound = "Word Stress"
                        )
                    )
                ),
                LessonItem(
                    id = "ev_comfort",
                    trackId = "everyday",
                    title = "Expressing Opinions",
                    subtitle = "Polite disagreement & nuance",
                    level = "Intermediate",
                    phrases = listOf(
                        LessonPhrase(
                            id = "ev_c1",
                            text = "That makes a lot of sense from your perspective.",
                            stressDisplay = "That makes a LOT of SENSE from your per-SPEC-tive.",
                            phoneticGuide = "that mayks uh LOT uv SENS frum yur per-SPEK-tiv",
                            mouthTip = "Connect 'a lot of' cleanly as 'uh-LOT-uv' with a quick soft flap 't'.",
                            focusSound = "Flap T /ɾ/"
                        ),
                        LessonPhrase(
                            id = "ev_c2",
                            text = "I would love to get comfortable speaking English fluently.",
                            stressDisplay = "I'd LOVE to get COMF-ter-bul SPEAK-ing ENG-lish FLU-ent-ly.",
                            phoneticGuide = "eyed LUV tuh get KUMF-ter-bul SPEE-king ING-glish FLOO-unt-lee",
                            mouthTip = "Drop the middle syllable in 'comfortable' — say three smooth beats: KUMF-ter-bul.",
                            focusSound = "Silent Syllable"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "sounds",
            title = "Tricky English Sounds",
            description = "Master TH, R vs L, silent letters, and clear syllable rhythm",
            iconKey = "wave",
            accentHex = 0xFF00F5D4,
            lessons = listOf(
                LessonItem(
                    id = "sn_th",
                    trackId = "sounds",
                    title = "Mastering the TH Sound",
                    subtitle = "Soft /θ/ and voiced /ð/",
                    level = "Focus Drill",
                    phrases = listOf(
                        LessonPhrase(
                            id = "sn_th1",
                            text = "I think this Thursday is the best day to start.",
                            stressDisplay = "I THINK this THURS-day is the BEST day to START.",
                            phoneticGuide = "eye THINK this THURZ-day iz thuh BEST day tuh START",
                            mouthTip = "Rest the tip of your tongue lightly between your teeth and blow steady air — never press into a hard 't' or 'd'.",
                            focusSound = "TH /θ/ & /ð/"
                        ),
                        LessonPhrase(
                            id = "sn_th2",
                            text = "Thank you for thinking through both options together.",
                            stressDisplay = "THANK you for THINK-ing through BOTH OP-tions to-GETH-er.",
                            phoneticGuide = "THANK yoo fur THING-king throo BOHTH OP-shunz tuh-GEH-thur",
                            mouthTip = "Keep air flowing for 'think/both' and add gentle vocal cord hum inside 'together'.",
                            focusSound = "TH /θ/ & /ð/"
                        ),
                        LessonPhrase(
                            id = "sn_th3",
                            text = "Breathe deeply and keep the rhythm smooth.",
                            stressDisplay = "BREATHE DEEP-ly and keep the RHY-thm SMOOTH.",
                            phoneticGuide = "BREETH DEEP-lee and keep thuh RITH-um SMOOTH",
                            mouthTip = "Feel a gentle buzz on your tongue for 'breathe' and 'smooth'.",
                            focusSound = "Voiced TH /ð/"
                        )
                    )
                ),
                LessonItem(
                    id = "sn_rl",
                    trackId = "sounds",
                    title = "Clear R vs L Precision",
                    subtitle = "Eliminate common sound swaps",
                    level = "Focus Drill",
                    phrases = listOf(
                        LessonPhrase(
                            id = "sn_rl1",
                            text = "The red light reflects cleanly on the calm river.",
                            stressDisplay = "The RED LIGHT re-FLECTS CLEAN-ly on the CALM RI-ver.",
                            phoneticGuide = "thuh RED LYTE ree-FLEKTS KLEEN-lee on thuh KAHM RI-vur",
                            mouthTip = "For R, curl the tongue slightly back without touching the roof. For L, tap the tip lightly behind your upper teeth.",
                            focusSound = "R vs L"
                        ),
                        LessonPhrase(
                            id = "sn_rl2",
                            text = "Really lovely results arrive from regular practice.",
                            stressDisplay = "REAL-ly LOVE-ly re-SULTS a-RIVE from REG-u-lar PRAC-tice.",
                            phoneticGuide = "REE-uh-lee LUV-lee ree-ZULTS uh-RYVE frum REG-yuh-lur PRAK-tis",
                            mouthTip = "Round your lips gently before R sounds so they never blend into L.",
                            focusSound = "R vs L"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "career",
            title = "Work & Interviews",
            description = "Roleplay crisp, persuasive answers with executive poise",
            iconKey = "work",
            accentHex = 0xFF8B8CFF,
            lessons = listOf(
                LessonItem(
                    id = "wk_interview",
                    trackId = "career",
                    title = "Job Interview Opener",
                    subtitle = "Confident first impressions",
                    level = "Roleplay",
                    phrases = listOf(
                        LessonPhrase(
                            id = "wk_i1",
                            text = "I thrive when collaborating with cross-functional teams to solve tough problems.",
                            stressDisplay = "I THRIVE when col-LAB-o-rat-ing with cross-FUNC-tion-al teams.",
                            phoneticGuide = "eye THRYVE wen kuh-LAB-uh-ray-ting with kros-FUNK-shuh-nul teemz",
                            mouthTip = "Pause briefly after 'teams' before finishing the sentence — calm pacing signals mastery.",
                            focusSound = "Pacing & Stress"
                        ),
                        LessonPhrase(
                            id = "wk_i2",
                            text = "Could you share what success looks like in the first ninety days?",
                            stressDisplay = "Could you SHARE what suc-CESS looks like in the first NINE-ty days?",
                            phoneticGuide = "kood yoo SHAIR wut suk-SES looks lyke in thuh furst NINE-tee dayz",
                            mouthTip = "Use a warm rising intonation at the end to sound genuinely engaged.",
                            focusSound = "Question Intonation"
                        )
                    )
                ),
                LessonItem(
                    id = "wk_meetings",
                    trackId = "career",
                    title = "Leading Meetings",
                    subtitle = "Clarity without hesitation",
                    level = "Intermediate",
                    phrases = listOf(
                        LessonPhrase(
                            id = "wk_m1",
                            text = "Let us schedule a quick follow-up once everyone has reviewed the schedule.",
                            stressDisplay = "Let's SKED-jool a quick FOL-low-up once EV-ery-one re-VIEWED it.",
                            phoneticGuide = "lets SKED-jool uh kwik FOL-oh-up wuns EV-ree-wun ree-VYOOD it",
                            mouthTip = "In US English say 'SKED-jool'; in UK English say 'SHED-yool'. Both are crystal clear!",
                            focusSound = "Accent Variation"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "travel",
            title = "Travel & Dining",
            description = "Navigate airports, hotels, and restaurants with ease",
            iconKey = "travel",
            accentHex = 0xFFFFD873,
            lessons = listOf(
                LessonItem(
                    id = "tr_airport",
                    trackId = "travel",
                    title = "Airport Check-In",
                    subtitle = "Fast, polite traveler English",
                    level = "Roleplay",
                    phrases = listOf(
                        LessonPhrase(
                            id = "tr_a1",
                            text = "Excuse me, could I request a window seat near the front if available?",
                            stressDisplay = "Ex-CUSE me, could I re-QUEST a WIN-dow seat near the FRONT?",
                            phoneticGuide = "ik-SKYOOZ mee, kood eye ree-KWEST uh WIN-doh seet neer thuh FRUNT",
                            mouthTip = "Keep 'window' and 'front' clear and drop your voice gently on polite requests.",
                            focusSound = "Polite Intonation"
                        ),
                        LessonPhrase(
                            id = "tr_a2",
                            text = "What time does boarding begin at gate twelve?",
                            stressDisplay = "What TIME does BOARD-ing be-GIN at gate TWELVE?",
                            phoneticGuide = "wut TYME duz BOR-ding bee-GIN at gayt TWELV",
                            mouthTip = "Round your lips softly for 'tw' in 'twelve' and end cleanly on the 'v' buzz.",
                            focusSound = "Consonant Clusters"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "slang",
            title = "Real-World Slang & Idioms",
            description = "Sound relaxed and native with everyday slang, idioms, and casual phrasing",
            iconKey = "slang",
            accentHex = 0xFFFF9F68,
            lessons = listOf(
                LessonItem(
                    id = "sl_everyday",
                    trackId = "slang",
                    title = "Everyday Slang",
                    subtitle = "Casual phrases locals use daily",
                    level = "Slang",
                    phrases = listOf(
                        LessonPhrase(
                            id = "sl_e1",
                            text = "No worries, hit me up whenever you are free.",
                            stressDisplay = "No WOR-ries, HIT me UP when-EV-er you're FREE.",
                            phoneticGuide = "noh WUR-eez, HIT mee UP wen-EV-ur yoor FREE",
                            mouthTip = "'Hit me up' means message or call me. Blend 'hit me up' lightly as one smooth beat.",
                            focusSound = "Slang & Linking"
                        ),
                        LessonPhrase(
                            id = "sl_e2",
                            text = "I am totally down to grab a quick bite later.",
                            stressDisplay = "I'm TO-tal-ly DOWN to GRAB a quick BITE LA-ter.",
                            phoneticGuide = "eyem TOH-tuh-lee DOWN tuh GRAB uh kwik BYTE LAY-tur",
                            mouthTip = "'Down to' means happy/ready to do something; 'grab a bite' means get casual food.",
                            focusSound = "Casual Rhythm"
                        ),
                        LessonPhrase(
                            id = "sl_e3",
                            text = "That movie was low-key awesome, I did not expect it.",
                            stressDisplay = "That MOO-vie was LOW-key AWE-some, I didn't ex-PECT it.",
                            phoneticGuide = "that MOO-vee wuz LOH-kee AW-sum, eye DID-unt ik-SPEK tit",
                            mouthTip = "'Low-key' means subtly or unexpectedly. Soften the 't' in 'didn't' for natural speech.",
                            focusSound = "Modern Slang"
                        )
                    )
                ),
                LessonItem(
                    id = "sl_idioms",
                    trackId = "slang",
                    title = "Must-Know Idioms",
                    subtitle = "Understand what people really mean",
                    level = "Idioms",
                    phrases = listOf(
                        LessonPhrase(
                            id = "sl_i1",
                            text = "Let us play it by ear and see how the weather holds up.",
                            stressDisplay = "Let's PLAY it by EAR and see how the WEA-ther HOLDS up.",
                            phoneticGuide = "lets PLAY it by EER and see how thuh WEH-thur HOLDZ up",
                            mouthTip = "'Play it by ear' means decide as you go instead of planning strictly ahead.",
                            focusSound = "Idiom Flow"
                        ),
                        LessonPhrase(
                            id = "sl_i2",
                            text = "Honestly, that presentation was a piece of cake for you.",
                            stressDisplay = "HON-est-ly, that was a PIECE of CAKE for you.",
                            phoneticGuide = "AHN-ist-lee, that wuz uh PEECE uv KAYK fur yoo",
                            mouthTip = "'Piece of cake' means very easy. Keep the 'h' in 'honestly' completely silent!",
                            focusSound = "Silent H"
                        ),
                        LessonPhrase(
                            id = "sl_i3",
                            text = "I am feeling a bit under the weather today.",
                            stressDisplay = "I'm FEEL-ing a bit UN-der the WEA-ther to-DAY.",
                            phoneticGuide = "eyem FEE-ling uh bit UN-dur thuh WEH-thur tuh-DAY",
                            mouthTip = "'Under the weather' means feeling slightly sick or low energy. Buzz the 'th' in 'weather'.",
                            focusSound = "Voiced TH /ð/"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "vowels",
            title = "English ↔ Spanish Vowel Bridge",
            description = "Map English's 12+ vowel sounds onto Spanish's 5 pure vowels (A, E, I, O, U)",
            iconKey = "vowels",
            accentHex = 0xFF56F0FF,
            lessons = listOf(
                LessonItem(
                    id = "vw_ae",
                    trackId = "vowels",
                    title = "A & E: Cat, Cake & Bed",
                    subtitle = "Break free from flat 'ah' and 'eh'",
                    level = "Vowels",
                    phrases = listOf(
                        LessonPhrase(
                            id = "vw_ae1",
                            text = "The black cat sat near the calm father.",
                            stressDisplay = "The BLACK CAT sat near the CALM FA-ther.",
                            phoneticGuide = "thuh BLAK KAT sat neer thuh KAHM FAH-thur",
                            mouthTip = "'Cat' (/æ/) opens wider and brighter than Spanish 'a' in 'casa'; 'calm/father' (/ɑː/) matches pure Spanish 'a'.",
                            focusSound = "Short /æ/ vs /ɑː/"
                        ),
                        LessonPhrase(
                            id = "vw_ae2",
                            text = "Ten red beds sit about a sofa.",
                            stressDisplay = "Ten RED BEDS sit a-BOUT a SO-fa.",
                            phoneticGuide = "ten RED BEDZ sit uh-BOWT uh SOH-fuh",
                            mouthTip = "'Bed' (/ɛ/) is close to Spanish 'e' in 'mesa'. The unstressed 'a' in 'about' and 'sofa' relaxes into a tiny weak 'uh' (/ə/).",
                            focusSound = "Short /ɛ/ & Schwa /ə/"
                        ),
                        LessonPhrase(
                            id = "vw_ae3",
                            text = "That bad habit can actually change fast.",
                            stressDisplay = "That BAD HAB-it can AC-tu-al-ly CHANGE fast.",
                            phoneticGuide = "that BAD HAB-it kan AK-choo-uh-lee CHAYNJ fast",
                            mouthTip = "Smile corners slightly back for 'bad/habit/actually' so they don't blend into Spanish 'ah'.",
                            focusSound = "Short A /æ/"
                        )
                    )
                ),
                LessonItem(
                    id = "vw_i",
                    trackId = "vowels",
                    title = "Ship vs. Sheep (I & EE)",
                    subtitle = "Spanish 'i' vs. relaxed English /ɪ/",
                    level = "Vowels",
                    phrases = listOf(
                        LessonPhrase(
                            id = "vw_i1",
                            text = "Please leave this big green ship at the pier.",
                            stressDisplay = "Please LEAVE this BIG GREEN SHIP at the pier.",
                            phoneticGuide = "pleez LEEV this BIG GREEN SHIP at thuh peer",
                            mouthTip = "'Leave/green' match Spanish 'i' in 'sí' (smile & hold). 'This/big/ship' drop relaxed toward Spanish 'e' (no smile!).",
                            focusSound = "Tense /iː/ vs /ɪ/"
                        ),
                        LessonPhrase(
                            id = "vw_i2",
                            text = "Sit in this seat and feel the breeze.",
                            stressDisplay = "SIT in this SEAT and FEEL the BREEZE.",
                            phoneticGuide = "SIT in this SEET and FEEL thuh BREEZ",
                            mouthTip = "Contrast short quick 'sit' (/ɪ/) with longer smiling 'seat' (/iː/) so listeners never mix them up.",
                            focusSound = "Minimal Pairs"
                        ),
                        LessonPhrase(
                            id = "vw_i3",
                            text = "Six sheep sleep peacefully in the city.",
                            stressDisplay = "SIX SHEEP SLEEP PEACE-ful-ly in the CI-ty.",
                            phoneticGuide = "SIKS SHEEP SLEEP PEES-ful-lee in thuh SI-tee",
                            mouthTip = "Keep 'six' and 'city' short and lazy; keep 'sheep/sleep/peace' bright like Spanish 'sí'.",
                            focusSound = "I Contrast"
                        )
                    )
                ),
                LessonItem(
                    id = "vw_ou",
                    trackId = "vowels",
                    title = "Pull vs. Pool (O & U)",
                    subtitle = "Glide O, short UH, and tense vs. soft OO",
                    level = "Vowels",
                    phrases = listOf(
                        LessonPhrase(
                            id = "vw_ou1",
                            text = "Look at that good book near the cool pool.",
                            stressDisplay = "LOOK at that GOOD BOOK near the COOL POOL.",
                            phoneticGuide = "LUK at that GUD BUK neer thuh KOOL POOL",
                            mouthTip = "'Cool/pool' match Spanish 'u' in 'tú' (tight round lips). 'Look/good/book' loosen your lips into a shorter /ʊ/.",
                            focusSound = "Tense /uː/ vs /ʊ/"
                        ),
                        LessonPhrase(
                            id = "vw_ou2",
                            text = "Go home slowly on the open road.",
                            stressDisplay = "GO HOME SLOW-ly on the O-pen ROAD.",
                            phoneticGuide = "goh hohm SLOH-lee on thuh OH-pen rohd",
                            mouthTip = "Unlike static Spanish 'o' (solo), gently round your lips at the end of each English 'o' so it glides into 'ou'.",
                            focusSound = "Gliding O /oʊ/"
                        ),
                        LessonPhrase(
                            id = "vw_ou3",
                            text = "My sunny cup of coffee is hot, not cold.",
                            stressDisplay = "My SUN-ny CUP of COF-fee is HOT, not COLD.",
                            phoneticGuide = "my SUN-ee KUP uv KAW-fee iz HAHT, naht KOHLD",
                            mouthTip = "'Sunny/cup' use the quick relaxed center 'uh' (/ʌ/). In US English 'hot/not' drop open toward Spanish 'a'.",
                            focusSound = "Short /ʌ/ & /ɑː/"
                        )
                    )
                ),
                LessonItem(
                    id = "vw_silent_e",
                    trackId = "vowels",
                    title = "Magic Silent E & Diphthongs",
                    subtitle = "How ending E changes the vowel sound",
                    level = "Vowels",
                    phrases = listOf(
                        LessonPhrase(
                            id = "vw_s1",
                            text = "Wear a cap before you bake a cake.",
                            stressDisplay = "Wear a CAP be-fore you BAKE a CAKE.",
                            phoneticGuide = "wair uh KAP bee-FOR yoo BAYK uh KAYK",
                            mouthTip = "Silent 'e' turns 'cap' (/æ/) into 'cake' (/eɪ/ like Spanish 'ei' in 'reina'). Never say the final 'e' aloud.",
                            focusSound = "Cap → Cape"
                        ),
                        LessonPhrase(
                            id = "vw_s2",
                            text = "Take a tiny bit, then a bigger bite.",
                            stressDisplay = "Take a TI-ny BIT, then a BIG-ger BITE.",
                            phoneticGuide = "tayk uh TY-nee BIT, then uh BIG-ur BYTE",
                            mouthTip = "'Bit' is relaxed /ɪ/, while silent 'e' makes 'bite' slide like Spanish 'ai' in 'aire'.",
                            focusSound = "Bit → Bite"
                        ),
                        LessonPhrase(
                            id = "vw_s3",
                            text = "I hope you can play smooth music on this tube.",
                            stressDisplay = "I HOPE you can play smooth MU-sic on this TUBE.",
                            phoneticGuide = "eye HOHP yoo kan play smooth MYOO-zik on this TOOB",
                            mouthTip = "Keep 'hope' gliding ('ou') and start 'music' with a clear 'y' like Spanish 'iu' in 'ciudad'.",
                            focusSound = "Hop → Hope"
                        )
                    )
                )
            )
        ),
        LessonTrack(
            id = "launchpad",
            title = "Spanish → English Launchpad",
            description = "Minimal pairs, false friends, prepositions, phrasal verbs & consonant clusters",
            iconKey = "launchpad",
            accentHex = 0xFFFFD873,
            lessons = listOf(
                LessonItem(
                    id = "lp_pairs",
                    trackId = "launchpad",
                    title = "Minimal Pairs Sprint",
                    subtitle = "ship/sheep, book/boot & bat/bet/bit/but",
                    level = "Drills",
                    phrases = listOf(
                        LessonPhrase(
                            id = "lp_p1",
                            text = "This big ship carries three green sheep.",
                            stressDisplay = "This BIG SHIP car-ries THREE GREEN SHEEP.",
                            phoneticGuide = "this BIG SHIP KAIR-eez three GREEN SHEEP",
                            mouthTip = "Keep 'this/big/ship' relaxed & quick (/ɪ/), and smile slightly on 'three/green/sheep' (/iː/ like Spanish 'sí').",
                            focusSound = "Ship vs. Sheep"
                        ),
                        LessonPhrase(
                            id = "lp_p2",
                            text = "Put that good book next to your blue boot.",
                            stressDisplay = "Put that GOOD BOOK next to your BLUE BOOT.",
                            phoneticGuide = "put that GUD BUK nekst too yur BLOO BOOT",
                            mouthTip = "Loosen lips on 'put/good/book' (/ʊ/). Round lips forward tightly on 'blue/boot' (/uː/ like Spanish 'tú').",
                            focusSound = "Book vs. Boot"
                        ),
                        LessonPhrase(
                            id = "lp_p3",
                            text = "I bet the bat bit a bug, not what you bought.",
                            stressDisplay = "I BET the BAT BIT a BUG, not what you BOUGHT.",
                            phoneticGuide = "eye BET thuh BAT BIT uh BUG, naht wut yoo BAWT",
                            mouthTip = "Step your jaw through 5 English vowels: bet (/ɛ/) → bat (/æ/) → bit (/ɪ/) → bug (/ʌ/) → bought (/ɔː/).",
                            focusSound = "5-Vowel Contrast"
                        )
                    )
                ),
                LessonItem(
                    id = "lp_false_friends",
                    trackId = "launchpad",
                    title = "False Friends Rescue",
                    subtitle = "Dodge actually, library & embarrassed traps",
                    level = "Vocab",
                    phrases = listOf(
                        LessonPhrase(
                            id = "lp_f1",
                            text = "Actually, I am currently studying at the library.",
                            stressDisplay = "AC-tu-al-ly, I'm CUR-rent-ly STU-dy-ing at the LI-bra-ry.",
                            phoneticGuide = "AK-choo-uh-lee, eyem KUR-unt-lee STU-dee-ing at thuh LY-brair-ee",
                            mouthTip = "'Actually' = in fact (en realidad); 'currently' = right now (actualmente); 'library' = biblioteca, NOT librería!",
                            focusSound = "False Friends"
                        ),
                        LessonPhrase(
                            id = "lp_f2",
                            text = "That sensible plan really helped us find the exit.",
                            stressDisplay = "That SEN-si-ble plan REAL-ly helped us find the EX-it.",
                            phoneticGuide = "that SEN-suh-bul plan REE-uh-lee helpt us fynd thuh EK-sit",
                            mouthTip = "'Sensible' = practical (sensato), NOT sensitive (emocional). 'Exit' = salida, NOT éxito (success)!",
                            focusSound = "False Friends"
                        ),
                        LessonPhrase(
                            id = "lp_f3",
                            text = "I realized I was too embarrassed to pretend I knew.",
                            stressDisplay = "I RE-al-ized I was too em-BAR-rassed to pre-TEND I knew.",
                            phoneticGuide = "eye REE-uh-lyzd eye wuz too im-BAIR-ust too pree-TEND eye noo",
                            mouthTip = "'Embarrassed' = avergonzado (NOT embarazada). 'Realize' = darse cuenta. 'Pretend' = fingir.",
                            focusSound = "False Friends"
                        )
                    )
                ),
                LessonItem(
                    id = "lp_grammar",
                    trackId = "launchpad",
                    title = "Prepositions & Phrasal Verbs",
                    subtitle = "In/on/at, depend on, make vs. do",
                    level = "Grammar",
                    phrases = listOf(
                        LessonPhrase(
                            id = "lp_g1",
                            text = "It depends on the weather, so I will listen to the forecast.",
                            stressDisplay = "It de-PENDS ON the WEA-ther, so I'll LIS-ten TO the FORE-cast.",
                            phoneticGuide = "it dee-PENDZ AHN thuh WEH-thur, soh eyel LIS-un TOO thuh FOR-kast",
                            mouthTip = "English uses 'depend ON' (not 'of') and 'listen TO' (always include 'to' before an object). Silent 't' in 'listen'!",
                            focusSound = "Prepositions"
                        ),
                        LessonPhrase(
                            id = "lp_g2",
                            text = "I need to make a decision and do my homework on Monday.",
                            stressDisplay = "I need to MAKE a de-CI-sion and DO my HOME-work on MON-day.",
                            phoneticGuide = "eye need too MAYK uh dee-SIZH-un and DOO my HOHM-wurk on MUN-day",
                            mouthTip = "Spanish 'hacer' splits into 'make' (create/decide) and 'do' (tasks/work). Use 'ON' for days of the week.",
                            focusSound = "Make vs. Do"
                        ),
                        LessonPhrase(
                            id = "lp_g3",
                            text = "Please turn off the lights at night and pick up your bag.",
                            stressDisplay = "Please TURN OFF the lights at NIGHT and PICK UP your bag.",
                            phoneticGuide = "pleez TURN AWF thuh lyts at NYTE and PIK UP yur bag",
                            mouthTip = "Link phrasal verbs smoothly like one word: 'turn-OFF' and 'pick-UP'. Use 'AT night', 'IN the morning'.",
                            focusSound = "Phrasal Verbs"
                        )
                    )
                ),
                LessonItem(
                    id = "lp_clusters",
                    trackId = "launchpad",
                    title = "Clusters, SH & Silent Endings",
                    subtitle = "Drop the extra 'e' before S-clusters",
                    level = "Clusters",
                    phrases = listOf(
                        LessonPhrase(
                            id = "lp_c1",
                            text = "We speak English at school and stop at the station.",
                            stressDisplay = "We SPEAK ENG-lish at SCHOOL and STOP at the STA-tion.",
                            phoneticGuide = "wee SPEEK ING-glish at SKOOL and STAHP at thuh STAY-shun",
                            mouthTip = "Hold a crisp hiss 'ssss-' before p/k/t — avoid adding an extra Spanish 'e' (say 'school', not 'es-chool').",
                            focusSound = "S-Clusters"
                        ),
                        LessonPhrase(
                            id = "lp_c2",
                            text = "She washed her fresh shirt and checked her watch.",
                            stressDisplay = "She WASHED her FRESH shirt and CHECKED her WATCH.",
                            phoneticGuide = "shee WAHSHT hur FRESH shurt and CHEKT hur WAHCH",
                            mouthTip = "Keep 'sh' smooth air (she/washed/fresh) vs. 'ch' sharp pop (checked/watch). Both '-ed' endings sound like a crisp 't'!",
                            focusSound = "SH vs. CH & -ED"
                        ),
                        LessonPhrase(
                            id = "lp_c3",
                            text = "I actually wanted to work, but my friend called late.",
                            stressDisplay = "I AC-tu-al-ly WAN-ted to work, but my friend CALLED late.",
                            phoneticGuide = "eye AK-choo-uh-lee WAHN-tid too wurk, but my frend KAWLD layt",
                            mouthTip = "Only add an extra syllable '-id' when '-ed' follows T or D ('wanted'). In 'called', glide right into a soft 'd' (no extra beat!).",
                            focusSound = "Silent -ED"
                        )
                    )
                )
            )
        )
    )

    val allLessons: List<LessonItem> = tracks.flatMap { it.lessons }

    fun findLesson(lessonId: String): LessonItem? = allLessons.firstOrNull { it.id == lessonId }
}
