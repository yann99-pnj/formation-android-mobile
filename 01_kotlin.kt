// De Java à Kotlin : les six différences qui comptent.
data class Robot(val nom: String, val batterie: Int, val poste: String? = null)      // constructeur, equals, copy, toString : offerts

sealed interface Etat {                                                             // une liste fermée de possibilités
    data object Arret : Etat
    data class Marche(val vitesse: Double) : Etat
    data class Panne(val code: Int) : Etat
}

fun decrire(e: Etat) = when (e) {                                                    // oublier un cas : le programme ne compile pas
    Etat.Arret -> "à l'arrêt"
    is Etat.Marche -> "roule à ${e.vitesse} m/s"
    is Etat.Panne -> "panne ${e.code}"
}

fun Int.enPourcent() = "$this %"                                                    // on ajoute une fonction à un type existant

fun main() {
    val r = Robot("Atlas", 82); val s = r.copy(batterie = 15, poste = "quai 3")     // val : ne change pas ; on copie
    println(r); println(s)
    println("poste de ${r.nom} : ${r.poste?.uppercase() ?: "inconnu"}, de ${s.nom} : ${s.poste?.uppercase() ?: "inconnu"}")   // null est prévu, ou refusé par le compilateur
    val flotte = listOf(r, s, Robot("Cobot 1", 47), Robot("Drone B", 9))
    println("à recharger : " + flotte.filter { it.batterie < 20 }.sortedBy { it.batterie }.joinToString { "${it.nom} (${it.batterie.enPourcent()})" })
    listOf(Etat.Arret, Etat.Marche(0.4), Etat.Panne(12)).forEach { println("  " + decrire(it)) }
}
