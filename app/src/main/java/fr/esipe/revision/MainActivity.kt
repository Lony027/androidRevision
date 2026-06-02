package fr.esipe.revision

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.esipe.revision.ui.theme.RevisionTheme
import kotlinx.coroutines.delay

// we want a view model if we dont want the landscape to reset everything
//class GameViewModel : ViewModel() {
//    // These variables live here and are 100% immune to phone rotation!
//    var proposedCodeList by mutableStateOf(listOf<List<Int>>())
//    var elapsedSeconds by mutableIntStateOf(0)
//}

data class Context(val base: Int = 16, val fontSize: TextUnit = 40.sp)

enum class GameStatus { ONGOING, WIN, LOOSE }

val LocalContext = compositionLocalOf { Context() }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RevisionTheme {
                GameManager()
            }
        }
    }
}

fun pickSecretCode(n: Int, base: Int): List<Int> {
    // like throw illegal argument exception
    require(base >= 1 && n in 1..base)
    val picked = (0 until base).shuffled().take(n)
//    return picked.fold(0) { acc, i ->
//        acc * 10 + i;
//    }
    return picked
}

@Composable
fun GameManager(modifier: Modifier = Modifier) {
    // if I want update when I modify only one number
    //val myList = remember { mutableStateListOf(1, 2, 3) }

    var sessionId by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf(GameStatus.ONGOING) }

    var secondElapsed  = 0

    val context = Context()
    CompositionLocalProvider(LocalContext provides context) {
        Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
            if (status == GameStatus.ONGOING) {
                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    GameGrid(sessionId = sessionId, codeLength = 4) { hasWin, elapsedTime ->
                        status = if (hasWin) {
                            GameStatus.WIN
                        } else {
                            GameStatus.LOOSE
                        }
                        secondElapsed = elapsedTime
                    }
                }
            } else {
                EndScreen(
                    isWin = (status == GameStatus.WIN),
                    secondElapsed = secondElapsed
                ) {
                    sessionId++
                    status = GameStatus.ONGOING
                }
            }
        }
    }
}

@Composable
fun EndScreen(isWin: Boolean, secondElapsed: Int, onClick: () -> Unit) {
    val image = if (isWin) painterResource(R.drawable.win) else painterResource(R.drawable.loose)
    val text = if (isWin) "Congratulations!" else "You lost"
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxHeight > maxWidth) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(image, "", modifier = Modifier.fillMaxWidth())
                EndScreenTextBox(text, secondElapsed, Modifier.weight(1f))
                Button(onClick = onClick) { Text("Play Again") }
            }
        } else {
            Column {
                Row(modifier = Modifier.weight(1f)) {
                    Image(image, "", modifier = Modifier.fillMaxHeight())
                    EndScreenTextBox(text, secondElapsed, Modifier.fillMaxHeight())
                }
                Button(
                    onClick = onClick, modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { Text("Play Again") }
            }
        }
    }
}

@Composable
fun EndScreenTextBox(text: String, secondElapsed: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text, fontSize = 25.sp)
            Text("proposition were made")
            Text("in $secondElapsed second")
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
fun EndScreenPreview() {
    EndScreen(false, 100) {}
}


@Preview(showBackground = true)
@Composable
fun EndScreenPreview2() {
    EndScreen(true, 100) {}
}


@Composable
fun GameGrid(sessionId: Int, codeLength: Int, onEnd: (Boolean, Int) -> Unit) {
    val base = LocalContext.current.base
    // [0, 0, 0, 0]
    val initialGuess = List(codeLength) { 0 }
    var proposedCodeList by remember(sessionId) { mutableStateOf(listOf(initialGuess)) }
    val validatedList = remember(sessionId) { mutableStateListOf(false) }
    val referenceCode = remember(sessionId) { pickSecretCode(codeLength, base) }
    var elapsedSeconds by remember(sessionId) { mutableIntStateOf(0) }

    Log.e("SOLUTION", referenceCode.toString())

    //LaunchedEffect(Unit) { // unitNever changes
    LaunchedEffect(sessionId) { // relaunch when session id change
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    LazyColumn(modifier = Modifier.padding(horizontal = 5.dp)) { // a modifier should be passed but didn't want to change signature
        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${elapsedSeconds}s", fontSize = LocalContext.current.fontSize
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = {
                    onEnd(false, elapsedSeconds)
                }) {
                    Text("give up")
                }
            }
        }
        itemsIndexed(proposedCodeList) { index, code ->
            CodeProposer(
                referenceCode = referenceCode,
                proposedCode = code,
                validated = validatedList.getOrElse(index) { false },
                { newCode ->
                    val newProposedCodeList = proposedCodeList.toMutableList()
                    newProposedCodeList[index] = newCode
                    proposedCodeList = newProposedCodeList.toList()
                }) { bullsAndCow ->
                //if (index < validatedList.size) {
                validatedList[index] = true
                //}

                if (bullsAndCow.bulls == codeLength) {
                    onEnd(true, elapsedSeconds)
                } else {
                    val newProposedCodeList = proposedCodeList.toMutableList()
                    newProposedCodeList.add(proposedCodeList[index])
                    proposedCodeList = newProposedCodeList.toList()

                    validatedList += false
                }
            }
        }
    }
}


@Composable
fun CodeProposer(
    referenceCode: List<Int>,
    proposedCode: List<Int>,
    validated: Boolean,
    onProposedCodeChange: (newValue: List<Int>) -> Unit,
    onValidation: (result: BullsAndCows) -> Unit
) {
    val bullsAndCows = computeBullsAndCows(referenceCode, proposedCode)
    val questionMark = "?".repeat(referenceCode.size)

    val clickableModifier = Modifier.clickable {
        if (!validated) {
            onValidation(bullsAndCows)
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        if (validated) {
            CodeSelector(proposedCode) {}
            Spacer(modifier = Modifier.weight(1f))
            Row(modifier = clickableModifier) {
                Text(text = bullsAndCows.text(), fontSize = LocalContext.current.fontSize)
            }
        } else {
            CodeSelector(proposedCode, onProposedCodeChange)
            Spacer(modifier = Modifier.weight(1f))
            Row(modifier = clickableModifier) {
                Text(text = questionMark, fontSize = LocalContext.current.fontSize)
            }
        }
    }
}

@Composable
fun CodeSelector(
    code: List<Int>, onChange: (newValue: List<Int>) -> Unit
) {
    Row {
        code.forEachIndexed { index, value ->
            DigitSelector(value) { newValue ->
                val newCode = code.toMutableList()
                newCode[index] = newValue
                onChange(newCode.toList())
            }
        }
    }
}

@Composable
fun DigitSelector(
    value: Int, onChange: (newValue: Int) -> Unit
) {
    val base = LocalContext.current.base
    val modifier = Modifier.clickable(onClick = { onChange((value + 1) % base) })

//    // 1. On récupère le "scope" pour pouvoir lancer notre tâche en arrière-plan
//    val coroutineScope = rememberCoroutineScope()
//
//    // 2. On s'assure que la coroutine lira toujours les valeurs les plus récentes
//    val currentValue by rememberUpdatedState(value)
//    val currentBase by rememberUpdatedState(base)
//    val currentOnChange by rememberUpdatedState(onChange)
//
//    // 3. Le Modifier qui gère le temps et les événements tactiles
//    val modifier = Modifier.pointerInput(Unit) {
//        detectTapGestures(
//            onPress = {
//                // --- ÉTAPE A : Le contact ---
//                // Incrémentation immédiate pour le clic rapide
//                currentOnChange((currentValue + 1) % currentBase)
//
//                // On démarre l'assistant en arrière-plan pour l'appui long
//                val job = coroutineScope.launch {
//                    delay(400) // Petit délai d'attente (UX standard) avant que le défilement s'emballe
//
//                    while (isActive) { // Tant que la tâche n'est pas annulée
//                        currentOnChange((currentValue + 1) % currentBase)
//                        delay(100) // Vitesse de défilement (100ms entre chaque chiffre)
//                    }
//                }
//
//                // --- ÉTAPE B : L'attente ---
//                // Le code se met en pause ici jusqu'au relâchement
//                tryAwaitRelease()
//
//                // --- ÉTAPE C : Le relâchement ---
//                // L'utilisateur lève le doigt, on tue la tâche en arrière-plan
//                job.cancel()
//            }
//        )
//    }
    DigitDisplayer(value, modifier)
}

@Composable
fun DigitDisplayer(value: Int, modifier: Modifier = Modifier) {
    if (value !in 0..15) {
        throw IllegalArgumentException()
    }
    val bgColor = digitColor(value)
    val valAsFloat = value.toFloat() / 15
    Row(modifier = modifier.height(IntrinsicSize.Max)) {
        AmountBar(valAsFloat, Modifier.fillMaxHeight())
        Text(
            text = "%x".format(value),
            color = Color.Black,
            fontSize = LocalContext.current.fontSize,
            modifier = Modifier
                .background(bgColor)
                .padding(1.dp)
                .fillMaxHeight()
        )
        AmountBar(valAsFloat, Modifier.fillMaxHeight())
    }
}


@Composable
fun AmountBar(value: Float, modifier: Modifier = Modifier) {
    if (value !in 0.0..1.0) {
        throw IllegalArgumentException()
    }
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .background(Color.White)
            .width(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight(value)
                .fillMaxWidth()
                .background(Color.Black)
        ) {}
    }
}


private fun digitColor(value: Int): Color {
    return when (value) {
        0 -> Color(0xFF91D2F0)
        1 -> Color(0xFFD0EFA2)
        2 -> Color(0xFFFBC389)
        3 -> Color(0xFF9CA7E8)
        4 -> Color(0xFFE6A6DD)
        5 -> Color(0xFFEE8ED2)
        6 -> Color(0xFFBBC4EF)
        7 -> Color(0xFF9592D3)
        8 -> Color(0xFF98F1CB)
        9 -> Color(0xFFDBBBA2)
        10 -> Color(0xFF889CF5)
        11 -> Color(0xFFE8EBCB)
        12 -> Color(0xFFC9FCCB)
        13 -> Color(0xFFF7FCA7)
        14 -> Color(0xFFEDBED1)
        15 -> Color(0xFFFCBDE5)
        else -> {
            throw IllegalArgumentException()
        }
    }

}

@Preview(showBackground = true)
@Composable
fun GameManagerPreview() {
    GameManager()
}

//@Preview
//@Composable
//fun AmountBarTest() {
//    Row(
//        Modifier
//            .fillMaxHeight()
//            .background(Color.Green)
//    ) {
//        repeat(17) {
//            AmountBar(
//                it / 16f, Modifier
//                    .fillMaxHeight()
//                    .weight(1f / 16f)
//                    .padding(5.dp)
//            )
//        }
//    }
//}
//
//@Preview
//@Composable
//fun DigitDisplayerTest() {
//    Column {
//        repeat(2) {
//            Row { (0..15).forEach { DigitDisplayer(it) } }
//        }
//    }
//}

//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Hello $name!", modifier = modifier
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    RevisionTheme {
//        Greeting("Android")
//    }
//}

