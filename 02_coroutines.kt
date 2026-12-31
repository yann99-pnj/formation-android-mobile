// Les coroutines : attendre sans bloquer, et s'arrêter proprement.
import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

suspend fun lire(capteur: String, ms: Long): Double { delay(ms); return ms / 100.0 }     // suspend : cette fonction peut attendre
fun arrondi(t: Long) = "environ ${(t + 50) / 100 * 100} ms"

fun main() = runBlocking {
    println("l'une après l'autre : " + arrondi(measureTimeMillis { lire("batterie", 300); lire("moteur", 200) }))
    println("en même temps       : " + arrondi(measureTimeMillis { val a = async { lire("batterie", 300) }; val b = async { lire("moteur", 200) }; a.await() + b.await() }))
    println("100 000 attentes de 200 ms : " + if (measureTimeMillis { coroutineScope { repeat(100_000) { launch { delay(200) } } } } < 3000) "moins de 3 s, sur un seul fil" else "trop long")

    println("robot trop lent     : " + (withTimeoutOrNull(100) { lire("lidar", 500) } ?: "abandon après 100 ms"))

    val ecran = launch {                                                              // la portée de l'écran
        try { while (true) { println("  mesure"); delay(100) } } finally { println("  écran fermé : la boucle s'arrête, la connexion est rendue") }
    }
    delay(250); ecran.cancelAndJoin()                                                 // ce que viewModelScope fait tout seul
}
