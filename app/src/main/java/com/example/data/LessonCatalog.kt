package com.example.data

import com.example.model.LessonItem
import com.example.model.LessonPhrase
import com.example.model.LessonTrack

object LessonCatalog {

    val tracks: List<LessonTrack> = listOf(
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
        )
    )

    val allLessons: List<LessonItem> = tracks.flatMap { it.lessons }

    fun findLesson(lessonId: String): LessonItem? = allLessons.firstOrNull { it.id == lessonId }
}
