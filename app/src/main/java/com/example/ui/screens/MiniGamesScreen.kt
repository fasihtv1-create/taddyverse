package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine3d.Teddy3DView
import com.example.model.FashionTheme
import com.example.model.PhotoBackground
import com.example.model.TeddyPose
import com.example.ui.components.PastelActionButton
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.BorderPastel
import com.example.ui.theme.CocoaText
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintNeed
import com.example.ui.theme.PeachNeed
import com.example.ui.theme.PetalWhite
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBerry
import com.example.ui.theme.SkyNeed
import com.example.ui.theme.SoftPink
import com.example.viewmodel.TeddyUiState
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class MiniGameType(val title: String, val desc: String, val reward: String, val icon: ImageVector, val tint: Color, val bg: Color) {
    MEMORY("Memory Match", "Flip & match pastel teddy icons!", "Up to 80", Icons.Rounded.GridView, RoseBerry, Color(0xFFFFE2EE)),
    DRESS_UP("Dress-Up Quiz", "Style for the judge's theme!", "Up to 90", Icons.Rounded.Checkroom, LavenderDeep, Color(0xFFEDE2FA)),
    HEARTS("Collect Hearts", "Catch falling hearts & stars!", "Up to 100", Icons.Rounded.Favorite, Color(0xFFE0578A), Color(0xFFFFE6F0)),
    PUZZLE("Teddy Puzzle", "Slide tiles back into order!", "Up to 85", Icons.Rounded.Extension, Color(0xFF2B8669), Color(0xFFE0F5ED)),
    FASHION_COMP("Fashion Show", "Walk the runway vs 3 rivals!", "Up to 120", Icons.Rounded.EmojiEvents, Color(0xFFC27C10), Color(0xFFFFF2CF)),
    TOY_CATCH("Toy Catcher", "Tap bouncy plush toys fast!", "Up to 95", Icons.Rounded.Toys, Color(0xFF3174AD), Color(0xFFE2F1FC))
}

@Composable
fun MiniGamesScreen(
    state: TeddyUiState,
    onBack: () -> Unit,
    onOpenFashion: () -> Unit,
    onRewardEarned: (gameName: String, coins: Int, isWin: Boolean) -> Unit
) {
    var activeGame by remember { mutableStateOf<MiniGameType?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PetalWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding()
    ) {
        StudioTopBar(
            title = activeGame?.title ?: "Mini Games",
            coins = state.coins,
            onBack = {
                if (activeGame != null) activeGame = null else onBack()
            }
        )

        when (activeGame) {
            null -> {
                Text(
                    text = "Play games to earn coins & unlock clothes and rooms!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(MiniGameType.entries) { game ->
                        Surface(
                            onClick = { activeGame = game },
                            shape = RoundedCornerShape(24.dp),
                            color = PureWhite,
                            border = BorderStroke(1.2.dp, BorderPastel),
                            shadowElevation = 4.dp,
                            modifier = Modifier.height(176.dp).testTag("game_${game.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(game.bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(game.icon, contentDescription = game.title, tint = game.tint, modifier = Modifier.size(28.dp))
                                }
                                Column {
                                    Text(game.title, style = MaterialTheme.typography.titleMedium, color = CocoaText)
                                    Text(game.desc, style = MaterialTheme.typography.labelSmall, color = PlumMuted, maxLines = 2)
                                }
                                Surface(shape = RoundedCornerShape(50), color = GoldSoft) {
                                    Text(
                                        "${game.reward} coins",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CocoaText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            MiniGameType.MEMORY -> MemoryMatchGame(onWin = { coins ->
                onRewardEarned("Memory Match", coins, true)
            })
            MiniGameType.DRESS_UP -> DressUpChallengeGame(state, onOpenFashion, onFinish = { coins, win ->
                onRewardEarned("Dress-Up Challenge", coins, win)
            })
            MiniGameType.HEARTS -> CollectHeartsGame(onFinish = { coins ->
                onRewardEarned("Collect Hearts", coins, coins >= 25)
            })
            MiniGameType.PUZZLE -> SlidingPuzzleGame(onWin = { coins ->
                onRewardEarned("Teddy Puzzle", coins, true)
            })
            MiniGameType.FASHION_COMP -> FashionCompetitionGame(state, onOpenFashion, onFinish = { coins, win ->
                onRewardEarned("Fashion Show", coins, win)
            })
            MiniGameType.TOY_CATCH -> ToyCatchGame(onFinish = { coins ->
                onRewardEarned("Toy Catcher", coins, coins >= 25)
            })
        }
    }
}

// 1. TEDDY MEMORY MATCH
private data class MemoryCard(val id: Int, val symbolIndex: Int, val revealed: Boolean = false, val matched: Boolean = false)

@Composable
private fun MemoryMatchGame(onWin: (Int) -> Unit) {
    val icons = listOf(Icons.Rounded.Favorite, Icons.Rounded.Star, Icons.Rounded.Cake, Icons.Rounded.Pets, Icons.Rounded.Toys, Icons.Rounded.AutoAwesome)
    val colors = listOf(RoseBerry, GoldCoin, PeachNeed, MintNeed, SkyNeed, LavenderPrimary)

    fun newDeck(): List<MemoryCard> =
        (0..5).flatMap { sym -> listOf(sym, sym) }.shuffled().mapIndexed { i, sym -> MemoryCard(i, sym) }

    var deck by remember { mutableStateOf(newDeck()) }
    var firstIdx by remember { mutableStateOf<Int?>(null) }
    var locked by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    LaunchedEffect(deck) {
        if (!won && deck.all { it.matched }) {
            won = true
            val coins = (95 - moves * 2).coerceIn(35, 80)
            onWin(coins)
        }
    }

    var pendingMismatch by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    LaunchedEffect(pendingMismatch) {
        val pair = pendingMismatch ?: return@LaunchedEffect
        delay(650L)
        deck = deck.mapIndexed { idx, c ->
            if (idx == pair.first || idx == pair.second) c.copy(revealed = false) else c
        }
        pendingMismatch = null
        locked = false
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Moves: $moves", style = MaterialTheme.typography.titleLarge, color = CocoaText)
            PastelActionButton("New Deck", {
                deck = newDeck(); firstIdx = null; locked = false; moves = 0; won = false
            }, containerColor = LavenderPrimary)
        }
        Spacer(modifier = Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(deck.size) { index ->
                val card = deck[index]
                val open = card.revealed || card.matched
                Surface(
                    onClick = {
                        if (locked || open || won) return@Surface
                        deck = deck.mapIndexed { i, c -> if (i == index) c.copy(revealed = true) else c }
                        val first = firstIdx
                        if (first == null) {
                            firstIdx = index
                        } else {
                            moves++
                            firstIdx = null
                            if (deck[first].symbolIndex == card.symbolIndex) {
                                deck = deck.mapIndexed { i, c ->
                                    if (i == first || i == index) c.copy(matched = true) else c
                                }
                            } else {
                                locked = true
                                pendingMismatch = first to index
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = when {
                        card.matched -> SoftPink
                        open -> PureWhite
                        else -> LavenderSoft
                    },
                    border = BorderStroke(2.dp, if (card.matched) RoseBerry else BorderPastel),
                    shadowElevation = 3.dp,
                    modifier = Modifier.aspectRatio(0.9f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (open) {
                            Icon(
                                icons[card.symbolIndex],
                                contentDescription = "Match symbol",
                                tint = colors[card.symbolIndex],
                                modifier = Modifier.size(40.dp)
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Pets,
                                contentDescription = "Hidden card",
                                tint = LavenderPrimary.copy(alpha = 0.55f),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }
        if (won) {
            Surface(shape = RoundedCornerShape(20.dp), color = GoldSoft, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Yay! Matched all pairs in $moves moves!",
                    style = MaterialTheme.typography.titleMedium,
                    color = CocoaText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

// 2. DRESS-UP CHALLENGE
@Composable
private fun DressUpChallengeGame(
    state: TeddyUiState,
    onOpenFashion: () -> Unit,
    onFinish: (Int, Boolean) -> Unit
) {
    var theme by remember { mutableStateOf(FashionTheme.entries.random()) }
    var judgedScore by remember { mutableStateOf<Int?>(null) }
    val stars = judgedScore?.let { s -> when { s >= 70 -> 3; s >= 45 -> 2; else -> 1 } } ?: 0

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = LavenderSoft, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Theme: ${theme.label}", style = MaterialTheme.typography.headlineMedium, color = LavenderDeep)
                Text(theme.description, style = MaterialTheme.typography.bodyMedium, color = CocoaText)
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(24.dp))) {
            Teddy3DView(
                appearance = state.appearance,
                outfit = state.outfit,
                pose = if (judgedScore != null) TeddyPose.JUMP else TeddyPose.RUNWAY,
                background = PhotoBackground.RUNWAY,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (judgedScore != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(3) { i ->
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (i < stars) GoldCoin else BorderPastel,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text("Score: $judgedScore / 100", style = MaterialTheme.typography.titleLarge, color = CocoaText)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            PastelActionButton("Change Outfit", onOpenFashion, containerColor = LavenderPrimary, modifier = Modifier.weight(1f))
            PastelActionButton(
                if (judgedScore == null) "Judge Look!" else "Next Theme",
                onClick = {
                    if (judgedScore == null) {
                        val score = state.outfit.scoreForTheme(theme)
                        judgedScore = score
                        val coins = (score * 0.9f).roundToInt().coerceIn(20, 90)
                        onFinish(coins, score >= 45)
                    } else {
                        theme = FashionTheme.entries.random()
                        judgedScore = null
                    }
                },
                containerColor = RoseBerry,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// 3. COLLECT THE HEARTS
private data class FallingItem(val id: Long, val xFrac: Float, val yFrac: Float, val isGold: Boolean)

@Composable
private fun CollectHeartsGame(onFinish: (Int) -> Unit) {
    var playing by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(20) }
    var basketX by remember { mutableFloatStateOf(0.5f) }
    val items = remember { mutableStateListOf<FallingItem>() }
    var nextId by remember { mutableStateOf(1L) }

    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        score = 0; timeLeft = 20; items.clear()
        val startMs = System.currentTimeMillis()
        var lastSpawn = 0L
        while (playing) {
            delay(32L)
            val now = System.currentTimeMillis()
            val rem = 20 - ((now - startMs) / 1000L).toInt()
            timeLeft = rem.coerceAtLeast(0)
            if (rem <= 0) {
                playing = false
                onFinish((score * 4).coerceIn(15, 100))
                break
            }
            if (now - lastSpawn > 520L) {
                lastSpawn = now
                items.add(FallingItem(nextId++, Random.nextFloat() * 0.84f + 0.08f, 0f, Random.nextFloat() < 0.22f))
            }
            val updated = mutableListOf<FallingItem>()
            for (it in items) {
                val ny = it.yFrac + (if (it.isGold) 0.032f else 0.025f)
                if (ny in 0.80f..0.94f && abs(it.xFrac - basketX) < 0.14f) {
                    score += if (it.isGold) 3 else 1
                } else if (ny < 1.02f) {
                    updated.add(it.copy(yFrac = ny))
                }
            }
            items.clear()
            items.addAll(updated)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score", style = MaterialTheme.typography.titleLarge, color = RoseBerry)
            Text("Time: ${timeLeft}s", style = MaterialTheme.typography.titleLarge, color = LavenderDeep)
        }
        Spacer(modifier = Modifier.height(10.dp))
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFDE4EF), Color(0xFFEDE2FA), Color(0xFFFFF8F2))))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        basketX = (basketX + dragAmount / size.width.toFloat()).coerceIn(0.10f, 0.90f)
                    }
                }
        ) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()

            items.forEach { f ->
                Icon(
                    imageVector = if (f.isGold) Icons.Rounded.Star else Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = if (f.isGold) GoldCoin else RoseBerry,
                    modifier = Modifier
                        .offset { IntOffset((f.xFrac * wPx - 20f).roundToInt(), (f.yFrac * hPx - 20f).roundToInt()) }
                        .size(34.dp)
                )
            }

            // Player Teddy Catcher Basket
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(3.dp, RoseBerry),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .offset { IntOffset((basketX * wPx - 48.dp.toPx()).roundToInt(), (hPx - 78.dp.toPx()).roundToInt()) }
                    .width(96.dp)
                    .height(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Pets, contentDescription = null, tint = RoseBerry, modifier = Modifier.size(22.dp))
                        Text("Catch", style = MaterialTheme.typography.labelLarge, color = CocoaText)
                    }
                }
            }

            if (!playing) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite.copy(alpha = 0.95f),
                    border = BorderStroke(2.dp, BorderPastel),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(if (score > 0) "Scored $score!" else "Collect Hearts", style = MaterialTheme.typography.headlineMedium, color = CocoaText)
                        Text("Slide left & right to catch falling hearts & gold stars!", style = MaterialTheme.typography.bodyMedium, color = PlumMuted, textAlign = TextAlign.Center)
                        PastelActionButton(if (score > 0) "Play Again" else "Start!", { playing = true }, icon = Icons.Rounded.PlayArrow)
                    }
                }
            }
        }
    }
}

// 4. TEDDY 3x3 SLIDING PUZZLE
@Composable
private fun SlidingPuzzleGame(onWin: (Int) -> Unit) {
    val goal = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)
    fun shuffled(): List<Int> {
        val list = goal.toMutableList()
        var empty = 8
        repeat(45) {
            val r = empty / 3; val c = empty % 3
            val neighbors = listOfNotNull(
                if (r > 0) empty - 3 else null,
                if (r < 2) empty + 3 else null,
                if (c > 0) empty - 1 else null,
                if (c < 2) empty + 1 else null
            )
            val swap = neighbors.random()
            val tmp = list[swap]; list[swap] = list[empty]; list[empty] = tmp
            empty = swap
        }
        return list
    }

    var tiles by remember { mutableStateOf(shuffled()) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    val tileColors = listOf(
        Color.Transparent, Color(0xFFFAD8E6), Color(0xFFEAE0FA), Color(0xFFFFF0CF),
        Color(0xFFD8F3E8), Color(0xFFDDEEFF), Color(0xFFFFE1D4), Color(0xFFF6D9EE), Color(0xFFE4E0FA)
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Moves: $moves", style = MaterialTheme.typography.titleLarge, color = CocoaText)
            PastelActionButton("Shuffle", { tiles = shuffled(); moves = 0; won = false }, containerColor = LavenderPrimary)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text("Tap tiles next to the empty space to order 1–8!", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = LavenderSoft,
            border = BorderStroke(2.dp, BorderPastel),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(6.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0..2) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0..2) {
                            val idx = r * 3 + c
                            val v = tiles[idx]
                            if (v == 0) {
                                Box(modifier = Modifier.weight(1f).fillMaxSize())
                            } else {
                                Surface(
                                    onClick = {
                                        if (won) return@Surface
                                        val emptyIdx = tiles.indexOf(0)
                                        val er = emptyIdx / 3; val ec = emptyIdx % 3
                                        if (abs(er - r) + abs(ec - c) == 1) {
                                            val next = tiles.toMutableList()
                                            next[emptyIdx] = v; next[idx] = 0
                                            tiles = next; moves++
                                            if (next == goal) {
                                                won = true
                                                onWin((95 - moves).coerceIn(40, 85))
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = tileColors[v],
                                    border = BorderStroke(1.5.dp, PureWhite),
                                    shadowElevation = 3.dp,
                                    modifier = Modifier.weight(1f).fillMaxSize()
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            v.toString(),
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CocoaText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (won) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(18.dp), color = GoldSoft) {
                Text("Puzzle Solved in $moves moves!", style = MaterialTheme.typography.titleMedium, color = CocoaText, modifier = Modifier.padding(14.dp))
            }
        }
    }
}

// 5. FASHION COMPETITION
@Composable
private fun FashionCompetitionGame(
    state: TeddyUiState,
    onOpenFashion: () -> Unit,
    onFinish: (Int, Boolean) -> Unit
) {
    var theme by remember { mutableStateOf(FashionTheme.entries.random()) }
    var results by remember { mutableStateOf<List<Pair<String, Int>>?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = GoldSoft, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Runway Theme: ${theme.label}", style = MaterialTheme.typography.headlineMedium, color = CocoaText)
                Text("Compete against Honey, Lulu & Pip!", style = MaterialTheme.typography.bodyMedium, color = PlumMuted)
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(24.dp))) {
            Teddy3DView(
                appearance = state.appearance,
                outfit = state.outfit,
                pose = TeddyPose.RUNWAY,
                background = PhotoBackground.RUNWAY,
                modifier = Modifier.fillMaxSize()
            )
        }
        results?.let { list ->
            Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, border = BorderStroke(1.dp, BorderPastel), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    list.forEachIndexed { idx, (name, score) ->
                        val isMe = name == state.appearance.name
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("#${idx + 1} $name${if (isMe) " (You!)" else ""}", style = MaterialTheme.typography.titleMedium, color = if (isMe) RoseBerry else CocoaText)
                            Text("$score pts", style = MaterialTheme.typography.labelLarge, color = LavenderDeep)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            PastelActionButton("Style First", onOpenFashion, containerColor = LavenderPrimary, modifier = Modifier.weight(1f))
            PastelActionButton(
                if (results == null) "Walk Runway!" else "New Show",
                onClick = {
                    if (results == null) {
                        val myScore = state.outfit.scoreForTheme(theme)
                        val rivals = listOf(
                            state.appearance.name to myScore,
                            "Honey" to Random.nextInt(42, 78),
                            "Lulu" to Random.nextInt(38, 72),
                            "Pip" to Random.nextInt(35, 68)
                        ).sortedByDescending { it.second }
                        results = rivals
                        val rank = rivals.indexOfFirst { it.first == state.appearance.name } + 1
                        val coins = when (rank) { 1 -> 120; 2 -> 80; 3 -> 55; else -> 30 }
                        onFinish(coins, rank == 1)
                    } else {
                        theme = FashionTheme.entries.random()
                        results = null
                    }
                },
                containerColor = RoseBerry,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// 6. TOY CATCHING GAME
@Composable
private fun ToyCatchGame(onFinish: (Int) -> Unit) {
    var playing by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(18) }
    var activeSlot by remember { mutableIntStateOf(-1) }
    var isGolden by remember { mutableStateOf(false) }

    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        score = 0; timeLeft = 18
        val endMs = System.currentTimeMillis() + 18_000L
        while (playing) {
            val rem = ((endMs - System.currentTimeMillis()) / 1000L).toInt()
            if (rem <= 0) {
                playing = false; activeSlot = -1
                onFinish((score * 5).coerceIn(20, 95))
                break
            }
            timeLeft = rem
            activeSlot = Random.nextInt(9)
            isGolden = Random.nextFloat() < 0.25f
            delay(720L)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Caught: $score", style = MaterialTheme.typography.titleLarge, color = SkyNeed)
            Text("Time: ${timeLeft}s", style = MaterialTheme.typography.titleLarge, color = RoseBerry)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0..2) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0..2) {
                        val slot = r * 3 + c
                        val lit = slot == activeSlot && playing
                        val popScale by animateFloatAsState(if (lit) 1.06f else 1f, label = "toy")
                        Surface(
                            onClick = {
                                if (lit) {
                                    score += if (isGolden) 3 else 1
                                    activeSlot = -1
                                }
                            },
                            shape = RoundedCornerShape(22.dp),
                            color = when {
                                lit && isGolden -> GoldSoft
                                lit -> SoftPink
                                else -> PureWhite
                            },
                            border = BorderStroke(2.dp, if (lit) RoseBerry else BorderPastel),
                            shadowElevation = if (lit) 6.dp else 1.dp,
                            modifier = Modifier.weight(1f).fillMaxSize().scale(popScale)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (lit) {
                                    Icon(
                                        if (isGolden) Icons.Rounded.Star else Icons.Rounded.Toys,
                                        contentDescription = "Catch toy",
                                        tint = if (isGolden) GoldCoin else RoseBerry,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (!playing) {
            PastelActionButton(
                if (score > 0) "Play Again (Last: $score)" else "Start Catching!",
                onClick = { playing = true },
                icon = Icons.Rounded.PlayArrow,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
