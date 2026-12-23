package com.example.clashcoach

data class Advice(val title: String, val card: String, val placement: String, val reason: String, val reserve: String)

object CoachEngine {
    fun recommend(threat: String, availableElixir: Int, deckNames: Set<String>): Advice {
        val options = CardCatalog.cards.filter { it.name in deckNames && it.cost <= availableElixir }
        if (options.isEmpty()) return Advice("Patiente", "Aucune carte disponible", "Ne dépense rien pour le moment", "Ton élixir est insuffisant pour les cartes de ton deck sélectionné.", "Conserve ton élixir.")
        val threatKey = threat.lowercase()
        val preferredTags = when {
            "ballon" in threatKey || "gargouille" in threatKey || "dragon" in threatKey -> setOf("air","support","building")
            "géant" in threatKey || "golem" in threatKey || "pekka" in threatKey || "méga" in threatKey || "cochon" in threatKey -> setOf("tank-killer","building","defense")
            "armée" in threatKey || "barbare" in threatKey -> setOf("splash","spell","swarm")
            else -> setOf("defense","support","splash")
        }
        val chosen = options.maxByOrNull { c ->
            val match = c.tags.count { it in preferredTags }
            match * 10 - c.cost
        } ?: options.minBy { it.cost }
        val placement = when {
            "air" in chosen.tags -> "Sur ton côté, derrière ta tour princesse, avec de l'espace."
            "building" in chosen.tags -> "Au centre de ton côté, à égale distance des deux voies."
            "tank-killer" in chosen.tags -> "Au centre de ton côté, légèrement décalé vers la voie attaquée."
            "spell" in chosen.tags -> "Sur le groupe d'unités adverses, en vérifiant la zone d'effet."
            "splash" in chosen.tags -> "Au milieu des unités au sol, sans l'exposer seul."
            else -> "Sur ton côté, près de la voie attaquée et derrière la ligne de front."
        }
        val reserve = if (availableElixir - chosen.cost >= 3) "Après ce coup, tu garderas assez d'élixir pour une réponse légère." else "Attention : cette action consomme presque tout ton élixir."
        return Advice("Réponse suggérée", chosen.name, placement, "${chosen.hint} Contre $threat, ce choix correspond aux rôles disponibles dans ton deck.", reserve)
    }
}
