package ru.moirashody.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.moirashody.data.Category
import ru.moirashody.data.Expense
import ru.moirashody.data.ExpenseDao

class ExpenseViewModel(private val dao: ExpenseDao) : ViewModel() {

    val expenses: StateFlow<List<Expense>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthlyLimitKopecks = MutableStateFlow(120_000_00L)

    fun add(amountKopecks: Long, category: Category, comment: String, epochDay: Long) {
        viewModelScope.launch {
            dao.insert(
                Expense(
                    amountKopecks = amountKopecks,
                    category = category.name,
                    comment = comment,
                    epochDay = epochDay
                )
            )
        }
    }

    fun delete(expense: Expense) {
        viewModelScope.launch { dao.delete(expense) }
    }

    fun setLimit(limitKopecks: Long) {
        monthlyLimitKopecks.value = limitKopecks
    }
}

class ExpenseViewModelFactory(private val dao: ExpenseDao) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        ExpenseViewModel(dao) as T
}
