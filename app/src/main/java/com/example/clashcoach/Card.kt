package com.example.clashcoach

data class CardInfo(
    val name: String,
    val cost: Int,
    val role: String,
    val tags: Set<String>,
    val hint: String
)

object CardCatalog {
    val cards = listOf(
        CardInfo("Chevalier", 3, "Solide et polyvalent", setOf("ground","tank","defense"), "Défense polyvalente, puis contre-attaque."),
        CardInfo("Archères", 3, "Soutien à distance", setOf("air","support","defense"), "Place-les derrière une unité résistante."),
        CardInfo("Géant", 5, "Tank offensif", setOf("tank","wincon","ground"), "Lance-le derrière ta tour du roi si tu prépares une poussée."),
        CardInfo("Boule de feu", 4, "Sort de zone", setOf("spell","splash"), "Garde-la pour toucher plusieurs unités ou une unité de soutien."),
        CardInfo("Mini P.E.K.K.A", 4, "Anti-tank", setOf("tank-killer","ground","defense"), "Place-le au contact du tank, au centre de ton côté."),
        CardInfo("Squelettes", 1, "Cycle / distraction", setOf("cycle","swarm","ground"), "Utilise-les pour distraire et faire perdre du temps."),
        CardInfo("Mousquetaire", 4, "Soutien anti-air", setOf("air","support","defense"), "Place-la derrière ta tour ou ton tank, à distance."),
        CardInfo("Valkyrie", 4, "Dégâts de zone au sol", setOf("splash","swarm","ground","defense"), "Place-la au milieu des troupes au sol."),
        CardInfo("Bébé dragon", 4, "Dégâts de zone / air", setOf("splash","air","support"), "Place-le derrière une unité résistante."),
        CardInfo("Tesla", 4, "Bâtiment défensif", setOf("building","defense","ground","air"), "Place-la au centre pour attirer les unités."),
        CardInfo("Zap", 2, "Petit sort", setOf("spell","reset","swarm"), "Réserve-le pour réinitialiser ou éliminer de petites unités."),
        CardInfo("Bûche", 2, "Sort au sol", setOf("spell","swarm","ground"), "Lance-la sur les unités groupées au sol.")
    )
    val threats = listOf(
        "Géant", "Golem", "Méga chevalier", "Ballon", "Cochon", "Horde de gargouilles",
        "Barbares", "Sorcier", "Princesse", "Dragon de l'enfer", "Armée de squelettes", "P.E.K.K.A"
    )
}
