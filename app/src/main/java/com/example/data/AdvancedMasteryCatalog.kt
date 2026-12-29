package com.example.data

data class PowerUpgradeItem(
    val id: String,
    val categoryEn: String,
    val categoryEs: String,
    val casualPhrase: String,
    val executivePhrase: String,
    val whyItLandsEn: String,
    val whyItLandsEs: String
)

data class SubtextNuanceItem(
    val id: String,
    val phrase: String,
    val realMeaningEn: String,
    val realMeaningEs: String,
    val registerNoteEn: String,
    val registerNoteEs: String
)

object AdvancedMasteryCatalog {

    val powerUpgrades: List<PowerUpgradeItem> = listOf(
        PowerUpgradeItem(
            id = "up_pushback",
            categoryEn = "Diplomatic Pushback",
            categoryEs = "Desacuerdo Diplomático",
            casualPhrase = "I think this plan has some problems we need to check.",
            executivePhrase = "I see the upside here, though I would be remiss not to flag the execution risk.",
            whyItLandsEn = "Validates intent first, then introduces scrutiny with senior poise — never sounds defensive.",
            whyItLandsEs = "Valida la idea primero y luego marca el riesgo con serenidad ejecutiva."
        ),
        PowerUpgradeItem(
            id = "up_depends",
            categoryEn = "Strategic Framing",
            categoryEs = "Encuadre Estratégico",
            casualPhrase = "It really depends on whether we can go fast and still do good work.",
            executivePhrase = "The proposal hinges on whether we can reconcile speed with durability.",
            whyItLandsEn = "'Hinges on' and 'reconcile' replace vague verbs with crisp, boardroom-ready precision.",
            whyItLandsEs = "'Hinges on' y 'reconcile' sustituyen verbos vagos por precisión estratégica."
        ),
        PowerUpgradeItem(
            id = "up_blocker",
            categoryEn = "Root Cause",
            categoryEs = "Causa Raíz",
            casualPhrase = "The real problem is that people are not agreeing, not that we are busy.",
            executivePhrase = "To put a finer point on it, the bottleneck is alignment, not bandwidth.",
            whyItLandsEn = "The 'X, not Y' contrastive frame cuts straight to the diagnosis with calm authority.",
            whyItLandsEs = "El contraste 'X, not Y' va directo al diagnóstico con claridad y autoridad."
        ),
        PowerUpgradeItem(
            id = "up_assumption",
            categoryEn = "Critical Thinking",
            categoryEs = "Pensamiento Crítico",
            casualPhrase = "Instead of arguing about the idea, let us check if the numbers make sense.",
            executivePhrase = "Rather than debating the premise, let us stress-test the assumptions behind it.",
            whyItLandsEn = "Moves a tense debate from ego to shared evidence using 'stress-test'.",
            whyItLandsEs = "Lleva la discusión del ego a la evidencia usando 'stress-test'."
        ),
        PowerUpgradeItem(
            id = "up_reflection",
            categoryEn = "Executive Storytelling",
            categoryEs = "Narrativa Ejecutiva",
            casualPhrase = "It seemed bad at the time, but looking back it was super helpful.",
            executivePhrase = "What looked like a setback in hindsight proved to be an invaluable inflection point.",
            whyItLandsEn = "Replaces flat words ('bad', 'super helpful') with memorable rhetorical rhythm.",
            whyItLandsEs = "Cambia palabras planas por un giro narrativo memorable."
        )
    )

    val subtextItems: List<SubtextNuanceItem> = listOf(
        SubtextNuanceItem(
            id = "sub_eventful",
            phrase = "Let us just say the rollout was a bit more eventful than we anticipated.",
            realMeaningEn = "Things went sideways or got chaotic behind the scenes.",
            realMeaningEs = "Las cosas se complicaron o se volvieron caóticas.",
            registerNoteEn = "Understated irony — deadpan calm hits harder than exaggerating.",
            registerNoteEs = "Ironía sutil: decirlo con calma impacta más que exagerar."
        ),
        SubtextNuanceItem(
            id = "sub_timeline",
            phrase = "That feels like an ambitious timeline given the current scope.",
            realMeaningEn = "There is almost no chance we hit that deadline without cutting scope.",
            realMeaningEs = "Es casi imposible cumplir esa fecha sin recortar alcance.",
            registerNoteEn = "Polite warning shot in US corporate culture.",
            registerNoteEs = "Advertencia diplomática clásica en entornos corporativos."
        ),
        SubtextNuanceItem(
            id = "sub_quarter",
            phrase = "I am hesitant to read too much into a single quarter, compelling as it looks.",
            realMeaningEn = "One good win is nice, but let us not celebrate too early.",
            realMeaningEs = "Un buen resultado no basta; no hay que confiarse todavía.",
            registerNoteEn = "Inverted concession ('compelling as it looks') gives C2 elegance.",
            registerNoteEs = "La inversión 'compelling as it looks' aporta elegancia nivel C2."
        ),
        SubtextNuanceItem(
            id = "sub_needle",
            phrase = "All things considered, we managed to thread the needle on both scope and timing.",
            realMeaningEn = "We barely pulled off a delicate balancing act with zero margin for error.",
            realMeaningEs = "Logramos un equilibrio dificilísimo casi sin margen de error.",
            registerNoteEn = "Natural American idiom for high-precision execution.",
            registerNoteEs = "Modismo natural para una ejecución precisa."
        ),
        SubtextNuanceItem(
            id = "sub_dust",
            phrase = "Let us revisit this once the dust settles so we are reacting to signal, not noise.",
            realMeaningEn = "Wait until the drama cools down before making a permanent call.",
            realMeaningEs = "Esperemos a que baje la tensión antes de decidir en firme.",
            registerNoteEn = "'Signal, not noise' pairs idiom with crisp analytical framing.",
            registerNoteEs = "'Signal, not noise' combina modismo con enfoque analítico."
        )
    )
}
