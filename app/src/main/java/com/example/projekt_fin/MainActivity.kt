package com.example.projekt_fin

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    // Zmienne do obsługi sensorów
    private lateinit var sensorManager: SensorManager
    private lateinit var shakeDetector: ShakeDetector
    private var isShaking by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicjalizacja ViewModel i sensorów
        val viewModel = NoteViewModel()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        shakeDetector = ShakeDetector {
            isShaking = true
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // ekran startowy
                    var showStartScreen by rememberSaveable { mutableStateOf(true) }

                    if (showStartScreen) {
                        StartScreen(onEnterClick = { showStartScreen = false })
                    } else {
                        // Główna nawigacja z 3 ekranami
                        MainScreenWithNavigation(
                            viewModel = viewModel,
                            shakeSignal = isShaking,
                            onShakeHandled = { isShaking = false }
                        )
                    }
                }
            }
        }
    }

    // Rejestracja sensora przy wznowieniu aplikacji
    override fun onResume() {
        super.onResume()
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.also { accelerometer ->
            sensorManager.registerListener(
                shakeDetector,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    // Wyłączenie sensora przy pauzie (oszczędzanie baterii)
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(shakeDetector)
    }
}

// Funkcja pomocnicza do formatowania daty
fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

// Główny kontener z dolnym paskiem nawigacji
@Composable
fun MainScreenWithNavigation(
    viewModel: NoteViewModel,
    shakeSignal: Boolean,
    onShakeHandled: () -> Unit
) {
    // Stan wybranego ekranu: 0=Lista, 1=Dodaj, 2=Profil
    var selectedScreen by remember { mutableIntStateOf(0) }

    // Pobranie listy notatek z ViewModel
    val notes by viewModel.notes.collectAsState()

    Scaffold(
        bottomBar = {
            // Dolny pasek nawigacji
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Lista") },
                    selected = selectedScreen == 0,
                    onClick = { selectedScreen = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("Dodaj") },
                    selected = selectedScreen == 1,
                    onClick = { selectedScreen = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profil") },
                    selected = selectedScreen == 2,
                    onClick = { selectedScreen = 2 }
                )
            }
        }
    ) { innerPadding ->
        // Przejście do wybranego ekranu
        Column(modifier = Modifier.padding(innerPadding)) {
            when (selectedScreen) {
                0 -> ScreenList(notes, viewModel) // EKRAN 1: LISTA
                1 -> ScreenAdd(viewModel, shakeSignal, onShakeHandled) { selectedScreen = 0 } // EKRAN 2: DODAJ
                2 -> ScreenProfile(notes) // EKRAN 3: PROFIL
            }
        }
    }
}

// Ekran: Lista notatek
@Composable
fun ScreenList(notes: List<Note>, viewModel: NoteViewModel) {
    // Zmienne do obsługi edycji
    var noteToEdit by remember { mutableStateOf<Note?>(null) }
    var textInEditDialog by remember { mutableStateOf("") }

    // Kontekst do f. udostepnienia
    val context = LocalContext.current

    // Okno dialogowe edycji notatki
    if (noteToEdit != null) {
        AlertDialog(
            onDismissRequest = { noteToEdit = null },
            title = { Text("Edytuj notatkę") },
            text = {
                OutlinedTextField(
                    value = textInEditDialog,
                    onValueChange = { textInEditDialog = it },
                    label = { Text("Treść") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    noteToEdit?.let { viewModel.updateNote(it.id, textInEditDialog) }
                    noteToEdit = null
                }) { Text("Zapisz") }
            },
            dismissButton = {
                TextButton(onClick = { noteToEdit = null }) { Text("Anuluj") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Nagłówek listy
        Text("Twoje notatki", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text("Liczba notatek: ${notes.size}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        // Sprawdzenie czy lista jest pusta
        if (notes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Brak notatek. Przejdź do zakładki 'Dodaj'!", color = Color.Gray)
            }
        } else {
            // Wyświetlanie listy notatek
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes) { note ->
                    // Pojedyncza karta notatki
                    Card(
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.clickable {
                            textInEditDialog = note.text
                            noteToEdit = note
                        }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = note.text, style = MaterialTheme.typography.bodyLarge)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Data utworzenia i edycji
                                Column {
                                    Text("Utworzono: " + formatDate(note.timestamp), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    if (note.editedTimestamp != null) {
                                        Text("Edytowano: " + formatDate(note.editedTimestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row {
                                    // Przycisk udostępniania
                                    IconButton(onClick = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, note.text)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Udostępnij"))
                                    }) {
                                        Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.secondary)
                                    }

                                    // Przycisk usuwania
                                    IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Usuń", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Ekran: Dodawanie notatki
@Composable
fun ScreenAdd(
    viewModel: NoteViewModel,
    shakeSignal: Boolean,
    onShakeHandled: () -> Unit,
    onNoteAdded: () -> Unit // Callback do ekranu listy
) {
    var currentText by rememberSaveable { mutableStateOf("") }

    // Obsługa potrząśnięcia telefonem (wyzerowanie tekstu)
    LaunchedEffect(shakeSignal) {
        if (shakeSignal) {
            currentText = ""
            onShakeHandled()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Nowa Notatka", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        // Pole do wpisywania treści
        OutlinedTextField(
            value = currentText,
            onValueChange = { currentText = it },
            label = { Text("Wpisz treść...") },
            placeholder = { Text("Potrząśnij, aby wyczyścić") },
            modifier = Modifier.fillMaxWidth().height(200.dp),
            shape = MaterialTheme.shapes.medium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Przycisk zapisu
        Button(
            onClick = {
                if (currentText.isNotBlank()) {
                    viewModel.addNote(currentText)
                    currentText = ""
                    onNoteAdded() // Powrot do listy
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("ZAPISZ I WRÓĆ", fontSize = 16.sp)
        }
    }
}

// Ekran: Profil i Statystyki
@Composable
fun ScreenProfile(notes: List<Note>) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        // Awatar użytkownika
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(MaterialTheme.colorScheme.primary, shape = androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("AL", fontSize = 40.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Adam Lewandowski", style = MaterialTheme.typography.headlineSmall)
        Text("Student (277659)", color = Color.Gray)

        Spacer(modifier = Modifier.height(32.dp))

        // Karta ze statystykami
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Statystyki Twojej chmury:", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Liczba notatek:")
                    Text("${notes.size}", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Ostatnia aktywność:")
                    // Jeśli są notatki, pokaż datę ostatniej
                    val lastDate = if (notes.isNotEmpty()) formatDate(notes.last().timestamp) else "-"
                    Text(lastDate, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Ekran startowy aplikacji
@Composable
fun StartScreen(onEnterClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        Text("E-notatnik", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Adam Lewandowski", style = MaterialTheme.typography.headlineSmall)
        Text("Nr indeksu: 277659", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(48.dp))

        // Przycisk wejścia
        Button(
            onClick = onEnterClick,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("JustNote", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}