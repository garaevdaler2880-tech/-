package com.chesstheory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

private val Navy = Color(0xFF101A2B)
private val Panel = Color(0xFF1B2940)
private val Gold = Color(0xFFD8B46A)
private val LightSquare = Color(0xFFE7DCC7)
private val DarkSquare = Color(0xFF71816F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChessTheoryApp() }
    }
}

@Composable
private fun ChessTheoryApp() {
    val language = LocalConfiguration.current.locales[0].language
    val ru = language == "ru"
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Navy, surface = Panel)) {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf(if (ru) "Игра" else "Play", if (ru) "Дебюты" else "Openings").forEachIndexed { index, title ->
                        NavigationBarItem(selected = tab == index, onClick = { tab = index },
                            icon = { Text(if (index == 0) "♟" else "♜", fontSize = 20.sp) }, label = { Text(title) })
                    }
                }
            }
        ) { padding ->
            if (tab == 0) GameScreen(ru, Modifier.padding(padding)) else OpeningsScreen(ru, Modifier.padding(padding))
        }
    }
}

@Composable
private fun GameScreen(ru: Boolean, modifier: Modifier = Modifier) {
    val board = remember { Board() }
    var revision by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Square?>(null) }
    var flipped by remember { mutableStateOf(false) }
    val legalMoves = remember(revision) { board.legalMoves() }
    val files = if (flipped) listOf('h','g','f','e','d','c','b','a') else listOf('a','b','c','d','e','f','g','h')
    val ranks = if (flipped) (1..8).toList() else (8 downTo 1).toList()
    val pieceSymbols = mapOf(
        "WHITE_KING" to "♔", "WHITE_QUEEN" to "♕", "WHITE_ROOK" to "♖", "WHITE_BISHOP" to "♗", "WHITE_KNIGHT" to "♘", "WHITE_PAWN" to "♙",
        "BLACK_KING" to "♚", "BLACK_QUEEN" to "♛", "BLACK_ROOK" to "♜", "BLACK_BISHOP" to "♝", "BLACK_KNIGHT" to "♞", "BLACK_PAWN" to "♟"
    )
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("CHESS THEORY", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(if (ru) "Тренируй понимание." else "Train your understanding.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = { flipped = !flipped }) { Text(if (ru) "ПЕРЕВОРОТ" else "FLIP", color = Gold) }
        }
        Spacer(Modifier.height(14.dp))
        val boardWidth = (LocalConfiguration.current.screenWidthDp - 32).coerceAtMost(520).dp
        Column(Modifier.width(boardWidth).aspectRatio(1f)) {
            ranks.forEachIndexed { rowIndex, rank ->
                Row(Modifier.weight(1f)) {
                    files.forEachIndexed { colIndex, file ->
                        val square = Square.valueOf("${file.uppercaseChar()}$rank")
                        val piece = board.getPiece(square).toString()
                        val possible = selected != null && legalMoves.any { it.from == selected && it.to == square }
                        val isSelected = selected == square
                        val color = when {
                            isSelected -> Gold
                            possible -> Color(0xFF8DA37A)
                            (rowIndex + colIndex) % 2 == 0 -> LightSquare
                            else -> DarkSquare
                        }
                        Box(Modifier.weight(1f).fillMaxHeight().background(color).clickable {
                            val from = selected
                            if (from != null) {
                                val move = legalMoves.firstOrNull { it.from == from && it.to == square }
                                if (move != null && board.doMove(move)) { revision++; selected = null }
                                else selected = if (piece != "NONE") square else null
                            } else if (piece != "NONE") selected = square
                        }, contentAlignment = Alignment.Center) {
                            if (piece != "NONE") Text(pieceSymbols[piece] ?: "", fontSize = (boardWidth.value / 10).sp, color = if (piece.startsWith("WHITE")) Color.White else Color(0xFF17202A))
                            if (possible && piece == "NONE") Box(Modifier.size(10.dp).background(Color(0x77602F12), RoundedCornerShape(50)))
                            if (colIndex == 0) Text(rank.toString(), Modifier.align(Alignment.TopStart).padding(2.dp), color = Color(0xAA202020), fontSize = 9.sp)
                            if (rowIndex == 7) Text(file.toString(), Modifier.align(Alignment.BottomEnd).padding(2.dp), color = Color(0xAA202020), fontSize = 9.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val status = when {
            board.isMated() -> if (ru) "Мат" else "Checkmate"
            board.isKingAttacked() -> if (ru) "Шах" else "Check"
            else -> if (ru) "Ход по правилам — выберите фигуру" else "Legal moves enabled — select a piece"
        }
        Text(status, color = Gold, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { if (board.undoMove()) { revision++; selected = null } }) { Text(if (ru) "Отменить ход" else "Undo move") }
            Button(onClick = { board.reset(); revision++; selected = null }) { Text(if (ru) "Новая партия" else "New game") }
        }
        Spacer(Modifier.height(8.dp))
        Text(if (ru) "FEN позиции" else "Position FEN", color = Color.LightGray, fontSize = 12.sp)
        Text(board.fen, color = Color.LightGray, fontSize = 10.sp, lineHeight = 13.sp)
    }
}

private data class Opening(val ru: String, val en: String, val family: String)
private val openings = listOf(
    Opening("Испанская партия", "Ruy Lopez", "e4 e5"), Opening("Итальянская партия", "Italian Game", "e4 e5"),
    Opening("Сицилианская защита", "Sicilian Defense", "e4 c5"), Opening("Французская защита", "French Defense", "e4 e6"),
    Opening("Защита Каро — Канн", "Caro-Kann Defense", "e4 c6"), Opening("Ферзевый гамбит", "Queen's Gambit", "d4 d5"),
    Opening("Славянская защита", "Slav Defense", "d4 d5"), Opening("Староиндийская защита", "King's Indian Defense", "d4 Nf6"),
    Opening("Защита Пирца", "Pirc Defense", "e4 d6"), Opening("Дебют четырёх коней", "Four Knights Game", "e4 e5"),
    Opening("Английское начало", "English Opening", "c4"), Opening("Дебют Рети", "Réti Opening", "Nf3"),
    Opening("Дебют Берда", "Bird Opening", "f4"), Opening("Защита Грюнфельда", "Grünfeld Defense", "d4 Nf6"),
    Opening("Нимцо-индийская защита", "Nimzo-Indian Defense", "d4 Nf6"), Opening("Каталонское начало", "Catalan Opening", "d4 Nf6"),
    Opening("Голландская защита", "Dutch Defense", "d4 f5"), Opening("Будапештский гамбит", "Budapest Gambit", "d4 Nf6"),
    Opening("Королевский гамбит", "King's Gambit", "e4 e5"), Opening("Венская партия", "Vienna Game", "e4 e5")
)

@Composable
private fun OpeningsScreen(ru: Boolean, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    val filtered = openings.filter { (if (ru) it.ru else it.en).contains(query, ignoreCase = true) }
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text(if (ru) "Дебютная библиотека" else "Opening library", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(if (ru) "20 классических дебютов" else "20 classic openings", color = Color.LightGray)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text(if (ru) "Поиск дебютов" else "Search openings") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { opening ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("♟", color = Gold, fontSize = 22.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(if (ru) opening.ru else opening.en, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(opening.family, color = Color.LightGray, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
