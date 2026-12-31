package fr.yann.carnet

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.room.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

// 1. La base : Room lit ces annotations et écrit le SQL. Une faute dans une requête arrête la compilation.
@Entity(tableName = "intervention")
data class Ligne(@PrimaryKey(autoGenerate = true) val id: Long = 0, val robot: String, val jour: String, val texte: String, val minutes: Int)

@Dao
interface LigneDao {
    @Query("SELECT * FROM intervention ORDER BY jour DESC") fun toutes(): Flow<List<Ligne>>       // un Flow : l'écran suit la base tout seul
    @Insert suspend fun ajouter(l: Ligne)
    @Query("DELETE FROM intervention WHERE id = :id") suspend fun effacer(id: Long)
}

@Database(entities = [Ligne::class], version = 1)
abstract class Base : RoomDatabase() {
    abstract fun lignes(): LigneDao
    companion object {
        @Volatile private var base: Base? = null
        fun ouvrir(c: Context): Base = base ?: synchronized(this) { base ?: Room.databaseBuilder(c.applicationContext, Base::class.java, "carnet.db").build().also { base = it } }
    }
}

// 2. Le dépôt : il traduit entre la base et la logique de CarnetLogique.kt
class DepotRoom(private val dao: LigneDao) : Depot {
    override fun toutes() = dao.toutes().map { l -> l.map { Intervention(it.id, it.robot, it.jour, it.texte, it.minutes) } }
    override suspend fun ajouter(i: Intervention) = dao.ajouter(Ligne(0, i.robot, i.jour, i.texte, i.minutes))
    override suspend fun effacer(id: Long) = dao.effacer(id)
}

// 3. Le ViewModel : il survit à la rotation de l'écran
class CarnetVM(app: Application) : AndroidViewModel(app) {
    private val depot: Depot = DepotRoom(Base.ouvrir(app).lignes())
    private val filtre = MutableStateFlow("")
    val etat = etatDuCarnet(depot, filtre).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CarnetEtat())
    fun filtrer(f: String) { filtre.value = f }
    fun effacer(id: Long) { viewModelScope.launch { depot.effacer(id) } }
    fun ajouter(robot: String, texte: String, minutes: String): Saisie {
        val s = valider(robot, texte, minutes, LocalDate.now().toString())
        if (s is Saisie.Bonne) viewModelScope.launch { depot.ajouter(s.i) }
        return s
    }
}

// 4. L'écran : une fonction de l'état
class CarnetActivity : ComponentActivity() {
    private val vm: CarnetVM by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { MaterialTheme { Carnet(vm) } } }
}

@Composable
fun Carnet(vm: CarnetVM) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    var robot by rememberSaveable { mutableStateOf("") }
    var texte by rememberSaveable { mutableStateOf("") }
    var minutes by rememberSaveable { mutableStateOf("") }
    var erreur by remember { mutableStateOf<Saisie.Mauvaise?>(null) }
    Scaffold { marges ->
        LazyColumn(Modifier.padding(marges).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Champ("Robot", robot, erreur?.takeIf { it.champ == "robot" }?.raison) { robot = it }
                Champ("Travail fait", texte, erreur?.takeIf { it.champ == "texte" }?.raison) { texte = it }
                Champ("Minutes", minutes, erreur?.takeIf { it.champ == "minutes" }?.raison) { minutes = it }
                Button(onClick = { val s = vm.ajouter(robot, texte, minutes); erreur = s as? Saisie.Mauvaise; if (s is Saisie.Bonne) { texte = ""; minutes = "" } }) { Text("Ajouter") }
                OutlinedTextField(etat.filtre, vm::filtrer, label = { Text("Chercher") })
                Text("${etat.lignes.size} interventions, ${etat.total} minutes")
            }
            items(etat.lignes, key = { it.id }) { i ->
                Card { Row(Modifier.fillMaxWidth().padding(12.dp), Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) { Text(i.robot, style = MaterialTheme.typography.titleMedium); Text("${i.jour} · ${i.texte}, ${i.minutes} min") }
                    TextButton(onClick = { vm.effacer(i.id) }) { Text("Effacer") }
                } }
            }
        }
    }
}

@Composable
fun Champ(nom: String, valeur: String, erreur: String?, change: (String) -> Unit) =
    OutlinedTextField(valeur, change, Modifier.fillMaxWidth(), label = { Text(nom) }, isError = erreur != null, supportingText = erreur?.let { { Text(it) } })
