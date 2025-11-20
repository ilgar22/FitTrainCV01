package com.example.fittraincv_v01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitTrainCV_v01Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isRegistered by rememberSaveable { mutableStateOf(false) }

                    if (isRegistered) {
                        MainAppScreen()
                    } else {
                        RegistrationFlow(onRegistrationComplete = { isRegistered = true })
                    }
                }
            }
        }
    }
}

private val registrationSteps = listOf(
    "Имя и Пол",
    "Рост и Вес",
    "Цель и Опыт",
    "Питание и Ограничения"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationFlow(onRegistrationComplete: () -> Unit) {
    val navController = rememberNavController()
    var userData by remember { mutableStateOf(UserData()) }

    val currentStepRoute by navController.currentBackStackEntryAsState()
    val currentStepIndex = registrationSteps.indexOf(currentStepRoute?.destination?.route ?: registrationSteps.first())

    Scaffold(
        topBar = {
            RegistrationTopBar(
                steps = registrationSteps,
                currentStepIndex = currentStepIndex,
                navController = navController
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = registrationSteps.first(),
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            composable(registrationSteps[0]) {
                StepNameAndGender(
                    userData = userData,
                    onNext = { name, gender ->
                        userData = userData.copy(name = name, gender = gender)
                        navController.navigate(registrationSteps[1])
                    }
                )
            }
            composable(registrationSteps[1]) {
                StepHeightAndWeight(
                    userData = userData,
                    onNext = { height, weight ->
                        userData = userData.copy(height = height, weight = weight)
                        navController.navigate(registrationSteps[2])
                    }
                )
            }
            composable(registrationSteps[2]) {
                StepGoalAndExperience(
                    userData = userData,
                    onNext = { goal, experience ->
                        userData = userData.copy(goal = goal, experienceLevel = experience)
                        navController.navigate(registrationSteps[3])
                    }
                )
            }
            composable(registrationSteps[3]) {
                StepDietary(
                    userData = userData,
                    onComplete = { restrictions ->
                        userData = userData.copy(dietaryRestrictions = restrictions)
                        onRegistrationComplete()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationTopBar(steps: List<String>, currentStepIndex: Int, navController: NavController) {
    val progress = (currentStepIndex + 1).toFloat() / steps.size
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = { Text(steps[currentStepIndex], color = MaterialTheme.colorScheme.onSurface) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            navigationIcon = {
                if (currentStepIndex > 0) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        )
        LinearProgressIndicator(
            progress = animateFloatAsState(targetValue = progress, label = "progress").value,
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
        )
    }
}

@Composable
fun StepGoalAndExperience(userData: UserData, onNext: (String, String) -> Unit) {
    var goal by rememberSaveable { mutableStateOf(userData.goal.ifEmpty { "Набор массы" }) }
    var experience by rememberSaveable { mutableStateOf(userData.experienceLevel.ifEmpty { "Новичок" }) }

    RegistrationStepContainer(title = "Шаг 3: Ваши цели") {
        Text("Главная цель:", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            GoalButton("Набор массы", goal == "Набор массы") { goal = "Набор массы" }
            GoalButton("Похудение", goal == "Похудение") { goal = "Похудение" }
            GoalButton("Тонус", goal == "Тонус") { goal = "Тонус" }
        }

        Spacer(Modifier.height(32.dp))

        Text("Ваш уровень:", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            ExperienceButton("Новичок", experience == "Новичок") { experience = "Новичок" }
            ExperienceButton("Средний", experience == "Средний") { experience = "Средний" }
            ExperienceButton("Продвинутый", experience == "Продвинутый") { experience = "Продвинутый" }
        }

        Spacer(Modifier.weight(1f))

        Button(onClick = { onNext(goal, experience) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("Далее")
        }
    }
}

@Composable
fun GoalButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ExperienceButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun RegistrationStepContainer(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(32.dp))
        content()
    }
}

@Composable
fun StepNameAndGender(userData: UserData, onNext: (String, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(userData.name) }
    var gender by rememberSaveable { mutableStateOf(userData.gender.ifEmpty { "Мужской" }) }

    RegistrationStepContainer(title = "Шаг 1: Кто вы?") {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Имя") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(32.dp))

        Text("Пол:", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            GenderButton("Мужской", gender == "Мужской") { gender = "Мужской" }
            GenderButton("Женский", gender == "Женский") { gender = "Женский" }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { if (name.isNotBlank()) onNext(name, gender) },
            enabled = name.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Далее")
        }
    }
}

@Composable
fun GenderButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(text)
    }
}

private const val VISIBLE_ITEM_COUNT = 5
private val ITEM_HEIGHT_DP = 40.dp
private val PICKER_HEIGHT = ITEM_HEIGHT_DP * VISIBLE_ITEM_COUNT
private val CENTER_PADDING = (PICKER_HEIGHT - ITEM_HEIGHT_DP) / 2

@Composable
fun NumberPicker(
    modifier: Modifier = Modifier,
    range: IntRange,
    initialValue: Int,
    label: String,
    onValueChange: (Int) -> Unit
) {
    val items = range.toList()
    val initialIndex = items.indexOf(initialValue)
    val listState = rememberLazyListState(initialIndex)
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(key1 = Unit) {
        listState.scrollToItem(index = initialIndex, scrollOffset = 0)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier.height(PICKER_HEIGHT).width(80.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(ITEM_HEIGHT_DP).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            )

            val selectedIndex by remember {
                derivedStateOf {
                    val centerIndex = listState.firstVisibleItemIndex
                    val centerOffset = listState.firstVisibleItemScrollOffset
                    if (centerOffset > (ITEM_HEIGHT_DP.value * 1.5f)) {
                        (centerIndex + 1).coerceAtMost(items.size - 1)
                    } else {
                        centerIndex
                    }
                }
            }

            LaunchedEffect(selectedIndex) {
                if (selectedIndex in items.indices) {
                    onValueChange(items[selectedIndex])
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(vertical = CENTER_PADDING)
            ) {
                items(items.size) { index ->
                    val item = items[index]
                    val isSelected = index == selectedIndex

                    Text(
                        text = item.toString(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontSize = if (isSelected) MaterialTheme.typography.headlineSmall.fontSize else MaterialTheme.typography.titleLarge.fontSize
                        ),
                        modifier = Modifier.height(ITEM_HEIGHT_DP).wrapContentHeight(Alignment.CenterVertically).clickable {
                            onValueChange(item)
                            coroutineScope.launch {
                                listState.animateScrollToItem(index = index, scrollOffset = 0)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StepHeightAndWeight(userData: UserData, onNext: (Int, Float) -> Unit) {
    var height by rememberSaveable { mutableStateOf(userData.height.takeIf { it > 0 } ?: 175) }
    var weight by rememberSaveable { mutableStateOf(userData.weight.takeIf { it > 0f } ?: 70f) }

    RegistrationStepContainer(title = "Шаг 2: Физические данные") {
        Text("Выберите свой рост и вес", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
        Spacer(Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumberPicker(
                modifier = Modifier.weight(1f),
                range = 140..220,
                initialValue = height,
                label = "Рост (см)",
                onValueChange = { height = it }
            )
            NumberPicker(
                modifier = Modifier.weight(1f),
                range = 40..150,
                initialValue = weight.toInt(),
                label = "Вес (кг)",
                onValueChange = { weight = it.toFloat() }
            )
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onNext(height, weight) },
            enabled = height in 140..220 && weight >= 40f,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Далее")
        }
    }
}

@Composable
fun StepDietary(userData: UserData, onComplete: (String) -> Unit) {
    var restrictions by rememberSaveable { mutableStateOf(userData.dietaryRestrictions) }

    RegistrationStepContainer(title = "Шаг 4: Питание и Аллергии") {
        Text(
            "Эти данные нужны ИИ для составления безопасного и эффективного рациона.",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = restrictions,
            onValueChange = { restrictions = it },
            label = { Text("Ограничения (через запятую)") },
            placeholder = { Text("Например: 'Веган, аллергия на орехи'") },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, focusedLabelColor = MaterialTheme.colorScheme.primary, cursorColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().height(150.dp)
        )

        Spacer(Modifier.weight(1f))

        Button(onClick = { onComplete(restrictions) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("Завершить регистрацию")
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FitTrainCV_v01Theme {
        Greeting("Android")
    }
}

sealed class Screen(val route: String, val drawableId: Int, val label: String) {
    data object Training : Screen("training", R.drawable.ic_fitness, "Тренировка")
    data object Nutrition : Screen("nutrition", R.drawable.ic_apple, "Питание")
    data object Progress : Screen("progress", R.drawable.ic_chart, "Прогресс")
    data object Profile : Screen("profile", R.drawable.ic_user, "Профиль")
    data object Camera : Screen("camera_trainer", R.drawable.ic_fitness, "Камера CV")
}

data class UserData(
    val name: String = "",
    val gender: String = "",
    val height: Int = 0,
    val weight: Float = 0f,
    val goal: String = "",
    val experienceLevel: String = "",
    val dietaryRestrictions: String = ""
)

val items = listOf(Screen.Training, Screen.Nutrition, Screen.Progress, Screen.Profile)

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { screen ->
                    val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true

                    NavigationBarItem(
                        icon = { Icon(painter = painterResource(screen.drawableId), contentDescription = null) },
                        label = { Text(screen.label) },
                        selected = isSelected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Training.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(500)) },
            exitTransition = { fadeOut(animationSpec = tween(500)) }
        ) {
            composable(Screen.Training.route) { TrainingScreen(navController) }
            composable(Screen.Nutrition.route) { NutritionScreen() }
            composable(Screen.Progress.route) { ProgressScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }
            composable(Screen.Camera.route) { CameraTrainerScreen() }
        }
    }
}

@Composable
fun PulsingIcon(onClick: () -> Unit, label: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulsing_transition")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale_animation"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(
            painter = painterResource(R.drawable.ic_fitness),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp).scale(scale)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun ProgressScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Здесь будет запуск CameraX и ML Kit (fittrainCV)")
    }
}

@Composable
fun ProfileScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Здесь будет запуск CameraX и ML Kit (fittrainCV)")
    }
}

@Composable
fun TrainingScreen(navController: NavController) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Раздел Тренировка", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { navController.navigate("camera_trainer") }) {
            Text("Начать тренировку (Тест CV)")
        }
    }
}

@Composable
fun NutritionScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Ваш план питания 🍎",
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Здесь будет отображаться ваш персонализированный рацион, " +
                    "сгенерированный ИИ на основе ваших целей.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
