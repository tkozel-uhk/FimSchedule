package cz.uhk.fimschedule.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.uhk.fimschedule.R
import cz.uhk.fimschedule.data.ScheduleUiState
import cz.uhk.fimschedule.data.ScheduleViewModel
import cz.uhk.fimschedule.data.StagItem
import cz.uhk.fimschedule.data.StagValue
import cz.uhk.fimschedule.ui.theme.FimBlue
import cz.uhk.fimschedule.ui.theme.FimScheduleTheme
import kotlinx.coroutines.launch

/**
 * Výčet variant zobrazení rozvrhu.
 */
enum class ScreenVariant {
    LIST, TIMETABLE
}

/**
 * Vstupní bod obrazovky, který propojuje ViewModel s UI.
 * Použití ViewModelu jako parametru umožňuje snadné testování a oddělení logiky.
 */
@Composable
fun ScheduleScreen(viewModel: ScheduleViewModel) {
    // Sledujeme stavy z ViewModelu. collectAsStateWithLifecycle zajistí,
    // že se UI nebude překreslovat, pokud je aplikace na pozadí.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val roomCode by viewModel.roomCode.collectAsStateWithLifecycle()

    // Voláme čistý Composable pro zobrazení, abychom mohli snadněji dělat Preview.
    ScheduleScreenContent(
        uiState = uiState,
        roomCode = roomCode,
        onRoomCodeChange = { viewModel.onRoomCodeChange(it) },
        onFetchClick = { viewModel.fetchSchedule() }
    )
}

/**
 * "Bezestavový" (stateless) Composable, který definuje vizuální strukturu obrazovky.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreenContent(
    uiState: ScheduleUiState,
    roomCode: String,
    onRoomCodeChange: (String) -> Unit,
    onFetchClick: () -> Unit
) {
    // Stav bočního menu (otevřeno/zavřeno)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    // Scope pro spouštění animací (otevření/zavření menu)
    val scope = rememberCoroutineScope()
    
    // rememberSaveable zajistí, že si Compose zapamatuje variantu i po otočení displeje.
    var currentVariant by rememberSaveable { mutableStateOf(ScreenVariant.LIST) }

    // Boční navigační menu
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text(stringResource(R.string.variant_list)) },
                    selected = currentVariant == ScreenVariant.LIST,
                    onClick = {
                        currentVariant = ScreenVariant.LIST
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.TableChart, contentDescription = null) },
                    label = { Text(stringResource(R.string.variant_timetable)) },
                    selected = currentVariant == ScreenVariant.TIMETABLE,
                    onClick = {
                        currentVariant = ScreenVariant.TIMETABLE
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        // Scaffold poskytuje základní rozvržení (TopBar, BottomBar, Content)
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.app_title), fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.menu_content_description))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = FimBlue,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // Sekce pro zadávání kódu místnosti
                InputSection(
                    roomCode = roomCode,
                    onRoomCodeChange = onRoomCodeChange,
                    onFetchClick = onFetchClick
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                // Reakce na různé stavy načítání (Pattern matching v Kotlinu)
                when (uiState) {
                    is ScheduleUiState.Idle -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.idle_message))
                        }
                    }
                    is ScheduleUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = FimBlue)
                        }
                    }
                    is ScheduleUiState.Success -> {
                        // Přepínání mezi Seznamem a Tabulkou
                        if (currentVariant == ScreenVariant.LIST) {
                            ScheduleList(uiState.items)
                        } else {
                            ScheduleTimetable(uiState.items)
                        }
                    }
                    is ScheduleUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.error_loading), 
                                    color = MaterialTheme.colorScheme.error, 
                                    fontWeight = FontWeight.Bold
                                )
                                Text(uiState.message, style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onFetchClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = FimBlue)
                                ) {
                                    Text(stringResource(R.string.retry_button))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Komponenta pro vstupní pole a tlačítko načtení.
 */
@Composable
fun InputSection(
    roomCode: String,
    onRoomCodeChange: (String) -> Unit,
    onFetchClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = roomCode,
            onValueChange = onRoomCodeChange,
            label = { Text(stringResource(R.string.room_code_label)) },
            placeholder = { Text(stringResource(R.string.room_code_placeholder)) },
            modifier = Modifier.weight(1f),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FimBlue,
                focusedLabelColor = FimBlue
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onFetchClick,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = FimBlue
            )
        ) {
            Text(stringResource(R.string.load_button))
        }
    }
}

/**
 * Preview umožňuje vidět vzhled UI přímo v Android Studiu bez spouštění emulátoru.
 */
@Preview(showBackground = true)
@Composable
fun ScheduleScreenPreview() {
    FimScheduleTheme {
        ScheduleScreenContent(
            uiState = ScheduleUiState.Success(
                items = listOf(
                    StagItem(
                        predmet = "ALG1",
                        nazev = "Algoritmy 1",
                        den = "Po",
                        hodinaOd = StagValue("8:00"),
                        hodinaDo = StagValue("9:35"),
                        typAkce = "Přednáška",
                        tydenZkr = "K"
                    ),
                    StagItem(
                        predmet = "MAT1",
                        nazev = "Matematika 1",
                        den = "Út",
                        hodinaOd = StagValue("10:45"),
                        hodinaDo = StagValue("12:20"),
                        typAkce = "Cvičení",
                        tydenZkr = "K"
                    )
                )
            ),
            roomCode = "J1",
            onRoomCodeChange = {},
            onFetchClick = {}
        )
    }
}
