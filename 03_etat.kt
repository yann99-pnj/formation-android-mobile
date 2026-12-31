// Un écran = une fonction de l'état. L'état change par des événements, à un seul endroit.
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class UiEtat(val connecte: Boolean = false, val vitesse: Int = 0, val message: String? = null) { val peutRouler get() = connecte }
sealed interface Geste { data object Connecter : Geste; data class Curseur(val v: Int) : Geste; data object Perte : Geste }

fun reduire(e: UiEtat, g: Geste): UiEtat = when (g) {                                // pure : même entrée, même sortie. Facile à tester.
    Geste.Connecter -> e.copy(connecte = true, message = null)
    is Geste.Curseur -> if (e.connecte) e.copy(vitesse = g.v.coerceIn(0, 100)) else e.copy(message = "Connecte-toi d'abord")
    Geste.Perte -> UiEtat(message = "Liaison perdue, robot arrêté")
}

class PiloteVM {                                                                      // sur Android : class PiloteVM : ViewModel()
    private val _etat = MutableStateFlow(UiEtat()); val etat = _etat.asStateFlow()     // l'écran peut lire, pas écrire
    fun geste(g: Geste) = _etat.update { reduire(it, g) }
}

fun main() = runBlocking {
    val vm = PiloteVM(); val ecran = launch { vm.etat.collect { println("  écran : ${if (it.connecte) "connecté" else "hors ligne"}, vitesse ${it.vitesse}, bouton ${if (it.peutRouler) "actif" else "gris"}${it.message?.let { m -> ", « $m »" } ?: ""}") } }
    for (g in listOf(Geste.Curseur(40), Geste.Connecter, Geste.Curseur(140), Geste.Curseur(100), Geste.Perte)) { delay(20); println(g); vm.geste(g) }
    delay(20); ecran.cancel()
    // Les tests : aucune image, aucun téléphone
    check(reduire(UiEtat(), Geste.Curseur(50)).vitesse == 0) { "un robot non connecté ne doit pas rouler" }
    check(reduire(UiEtat(true, 80), Geste.Perte).vitesse == 0) { "une perte de liaison doit arrêter" }
    println("2 tests réussis")
}
