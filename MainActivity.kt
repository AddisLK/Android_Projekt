package com.example.a277659projekt1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val nav = rememberNavController()

                NavHost(navController = nav, startDestination = "screen1") {

                    composable("screen1") {
                        Scaffold { padding ->
                            var showText by remember { mutableStateOf(false) } //obserwowanie zmiany

                            Column(
                                modifier = Modifier
                                    .padding(padding)   // zapobiega nachodzeniu
                                    .padding(20.dp)
                            ) {

                                Button(onClick = { showText = true }) {
                                    Text("Pokaż wiadomość")
                                }

                                if (showText) Text("Hello World!")

                                Button(onClick = { nav.navigate("screen2") }) {
                                    Text("Idź do ekranu 2")
                                }
                            }
                        }
                    }

                    composable("screen2") {
                        Scaffold { padding ->
                        var showImage by remember { mutableStateOf(false) }

                        Column(
                            modifier = Modifier
                                .padding(padding)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        )   {

                            Button(onClick = { showImage = true }) {
                                Text("Pokaż obrazek")
                                }

                            if (showImage) {
                                Image(
                                    painter = painterResource(id = R.drawable.droid),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                }

                            Button(onClick = { nav.navigate("screen3") }) {
                                Text("Idź do ekranu 3")
                                }
                            }
                        }
                    }

                    composable("screen3") {
                        Scaffold { padding ->
                            var sliderValue by remember { mutableStateOf(0f) }

                            Column(
                                modifier = Modifier
                                    .padding(padding)
                                    .padding(20.dp)
                            ) {

                                Text(text = "Wartość suwaka: ${sliderValue.toInt()}")

                                Slider(
                                    value = sliderValue,
                                    onValueChange = { sliderValue = it },

                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.secondary,
                                        activeTrackColor = MaterialTheme.colorScheme.secondary,
                                        inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer,),

                                    valueRange = 0f..100f
                                )

                                Button(onClick = { nav.navigate("screen1") }) {
                                    Text("Wróć do ekranu 1")
                                }
                            }


                        }
                    }
                }
            }
        }
    }
}
