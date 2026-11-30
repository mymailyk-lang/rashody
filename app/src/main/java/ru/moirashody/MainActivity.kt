package ru.moirashody

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.moirashody.data.AppDatabase
import ru.moirashody.data.Category
import ru.moirashody.data.Expense
import ru.moirashody.ui.ExpenseViewModel
import ru.moirashody.ui.ExpenseViewModelFactory
import ru.moirashody.ui.theme.Black
import ru.moirashody.ui.theme.MoiRashodyTheme
import ru.moirashody.ui.theme.MutedText
import ru.moirashody.ui.theme.Orange
import ru.moirashody.ui.theme.Surface
import ru.moirashody.ui.theme.Turquoise
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.create(this).expenseDao()
        setContent {
            MoiRashodyTheme {
                val vm: ExpenseViewModel = viewModel(factory = ExpenseViewModelFactory(dao))
                AppRoot(vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(vm: ExpenseViewModel) {
    var tab by remember { mutableStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    val expenses by vm.expenses.collectAsState()
    val limit by vm.monthlyLimitKopecks.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = Surface) {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Главная") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                    label = { Text("Статистика") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = Orange, contentColor = Black) {
                Text("+", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (tab == 0) {
                HomeScreen(expenses, limit)
            } else {
                StatsScreen(expenses)
            }
        }
    }

    if (showAdd) {
        ModalBottomSheet(
            onDismissRequest = { showAdd = false },
            containerColor = Surface
        ) {
            AddExpenseSheet(
                onSave = { amount, category, comment ->
                    vm.add(amount, category, comment, LocalDate.now().toEpochDay())
                    showAdd = false
                }
            )
        }
    }
}

@Composable
fun HomeScreen(expenses: List<Expense>, limitKopecks: Long) {
    val today = LocalDate.now().toEpochDay()
    val monthStart = LocalDate.now().withDayOfMonth(1).toEpochDay()
    val monthTotal = expenses.filter { it.epochDay >= monthStart }.sumOf { it.amountKopecks }
    val progress = (monthTotal.toFloat() / limitKopecks).coerceIn(0f, 1f)
    val left = limitKopecks - monthTotal

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Мои расходы", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Surface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Потрачено за месяц", color = MutedText, fontSize = 13.sp)
                    Text(formatRub(monthTotal), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Orange)
                    Text("Лимит ${formatRub(limitKopecks)}", color = MutedText, fontSize = 13.sp)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = if (progress > 0.9f) Orange else Turquoise,
                        trackColor = Color(0xFF2A2A2A)
                    )
                    Text("Осталось ${formatRub(left)}", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                }
            }
        }
        item {
            Text("Последние операции", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        if (expenses.isEmpty()) {
            item { Text("Пока нет расходов. Нажмите «+», чтобы добавить первый.", color = MutedText) }
        }
        items(expenses.take(30), key = { it.id }) { e ->
            ExpenseRow(e)
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun ExpenseRow(e: Expense) {
    val category = Category.valueOf(e.category)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(18.dp)).padding(14.dp)
    ) {
        Box(
            Modifier.size(44.dp).background(Color(0xFF2A2A2A), CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(category.title.take(1), color = Orange, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(category.title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(
                if (e.comment.isBlank()) LocalDate.ofEpochDay(e.epochDay).toString() else e.comment,
                color = MutedText, fontSize = 12.sp
            )
        }
        Text("-${formatRub(e.amountKopecks)}", fontWeight = FontWeight.Bold, color = Turquoise)
    }
}

@Composable
fun StatsScreen(expenses: List<Expense>) {
    val monthStart = LocalDate.now().withDayOfMonth(1).toEpochDay()
    val month = expenses.filter { it.epochDay >= monthStart }
    val total = month.sumOf { it.amountKopecks }.coerceAtLeast(1L)
    val byCategory = month.groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amountKopecks } }
        .toList()
        .sortedByDescending { it.second }

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Статистика", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }
        item {
            Text("Доли категорий за месяц", color = MutedText, fontSize = 13.sp)
        }
        if (byCategory.isEmpty()) {
            item { Text("Данных пока нет.", color = MutedText) }
        }
        items(byCategory) { (cat, sum) ->
            val share = sum.toFloat() / total
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(Category.valueOf(cat).title, color = MaterialTheme.colorScheme.onBackground)
                    Text("${(share * 100).toInt()}%", fontWeight = FontWeight.Bold, color = Orange)
                }
                Box(Modifier.fillMaxWidth().height(10.dp).background(Color(0xFF2A2A2A), CircleShape)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(share).background(Turquoise, CircleShape))
                }
            }
        }
    }
}

@Composable
fun AddExpenseSheet(onSave: (Long, Category, String) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Category.PRODUCTS) }
    val amountKopecks = (amountText.replace(",", ".").toDoubleOrNull() ?: 0.0).let { (it * 100).toLong() }

    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Новый расход", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Сумма, ₽") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Category.entries.take(4).forEach { c ->
                FilterChip(
                    selected = category == c,
                    onClick = { category = c },
                    label = { Text(c.title) }
                )
            }
        }
        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Комментарий") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onSave(amountKopecks, category, comment) },
            enabled = amountKopecks > 0,
            colors = ButtonDefaults.buttonColors(containerColor = Turquoise, contentColor = Color(0xFF111111)),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("Сохранить расход", fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(16.dp))
    }
}

fun formatRub(kopecks: Long): String {
    val rub = kopecks / 100
    return "%,d ₽".format(rub).replace(',', ' ')
}
