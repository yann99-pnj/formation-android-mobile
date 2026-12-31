// Projet 2, la partie sans écran : ce que le carnet sait faire. Elle se teste sans téléphone.
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class Intervention(val id: Long = 0, val robot: String, val jour: String, val texte: String, val minutes: Int)

interface Depot {                                                                    // la vraie version parle à Room, celle des tests à une liste
    fun toutes(): Flow<List<Intervention>>
    suspend fun ajouter(i: Intervention)
    suspend fun effacer(id: Long)
}

sealed interface Saisie { data class Bonne(val i: Intervention) : Saisie; data class Mauvaise(val champ: String, val raison: String) : Saisie }

fun valider(robot: String, texte: String, minutes: String, jour: String): Saisie {
    val m = minutes.trim().toIntOrNull()
    return when {
        robot.isBlank() -> Saisie.Mauvaise("robot", "Quel robot ?")
        texte.isBlank() -> Saisie.Mauvaise("texte", "Qu'as-tu fait ?")
        m == null || m !in 1..1440 -> Saisie.Mauvaise("minutes", "Un nombre entre 1 et 1440")
        else -> Saisie.Bonne(Intervention(robot = robot.trim(), jour = jour, texte = texte.trim(), minutes = m))
    }
}

data class CarnetEtat(val lignes: List<Intervention> = emptyList(), val filtre: String = "", val total: Int = 0)

fun etatDuCarnet(d: Depot, filtre: Flow<String>): Flow<CarnetEtat> =                  // dès que la base OU le filtre change, l'état est recalculé
    combine(d.toutes(), filtre) { l, f -> val v = l.filter { f.isBlank() || it.robot.contains(f, true) || it.texte.contains(f, true) }.sortedByDescending { it.jour }; CarnetEtat(v, f, v.sumOf { it.minutes }) }

class DepotMemoire : Depot {
    private val l = MutableStateFlow(emptyList<Intervention>()); private var n = 0L
    override fun toutes(): Flow<List<Intervention>> = l
    override suspend fun ajouter(i: Intervention) { l.update { it + i.copy(id = ++n) } }
    override suspend fun effacer(id: Long) { l.update { it.filterNot { i -> i.id == id } } }
}

fun main() = runBlocking {
    val d = DepotMemoire(); val filtre = MutableStateFlow("")
    val ecran = launch { etatDuCarnet(d, filtre).collect { println("  écran : ${it.lignes.size} ligne(s), ${it.total} min" + (if (it.filtre.isBlank()) "" else ", filtre « ${it.filtre} »") + it.lignes.joinToString("") { i -> "\n      ${i.jour}  ${i.robot} : ${i.texte}" }) } }
    suspend fun saisir(r: String, t: String, m: String, j: String) { delay(20); when (val s = valider(r, t, m, j)) { is Saisie.Bonne -> { println("ajout"); d.ajouter(s.i) }; is Saisie.Mauvaise -> println("refus, champ ${s.champ} : ${s.raison}") } }
    saisir("Atlas", "courroie", "45", "2026-12-01"); saisir("Cobot 1", "graissage", "vingt", "2026-12-10"); saisir("Cobot 1", "graissage", " 20 ", "2026-12-10")
    delay(20); println("on tape « cob »"); filtre.value = "cob"; delay(20); println("on efface la ligne 2"); d.effacer(2); delay(20); ecran.cancel()
}
