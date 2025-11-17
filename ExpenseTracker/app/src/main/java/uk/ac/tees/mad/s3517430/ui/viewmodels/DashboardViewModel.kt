package uk.ac.tees.mad.s3517430.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3517430.data.model.Expense
import uk.ac.tees.mad.s3517430.data.model.User
import uk.ac.tees.mad.s3517430.data.repository.ExpenseRepository
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: ExpenseRepository
) : ViewModel() {
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    val recentExpenses: StateFlow<List<Expense>> = repository.getAllExpenses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    private val _totalExpenses = MutableStateFlow(0.0)
    val totalExpenses: StateFlow<Double> = _totalExpenses.asStateFlow()
    
    private val _monthlyExpenses = MutableStateFlow(0.0)
    val monthlyExpenses: StateFlow<Double> = _monthlyExpenses.asStateFlow()
    
    private val _categoryTotals = MutableStateFlow<Map<String, Double>>(emptyMap())
    val categoryTotals: StateFlow<Map<String, Double>> = _categoryTotals.asStateFlow()
    
    init {
        loadUserData()
        calculateTotals()
        calculateCategoryTotals()
    }
    
    private fun loadUserData() {
        viewModelScope.launch {
            repository.getUser()?.let { user ->
                _currentUser.value = user
            }
        }
    }
    
    private fun calculateTotals() {
        viewModelScope.launch {
            // Calculate total expenses
            _totalExpenses.value = repository.getTotalExpenses()
            
            // Calculate monthly expenses
            val calendar = Calendar.getInstance()
            val currentMonth = calendar.get(Calendar.MONTH)
            val currentYear = calendar.get(Calendar.YEAR)
            
            calendar.set(currentYear, currentMonth, 1, 0, 0, 0)
            val startOfMonth = calendar.time
            
            calendar.set(currentYear, currentMonth + 1, 1, 0, 0, 0)
            val endOfMonth = calendar.time
            
            repository.getExpensesByDateRange(startOfMonth, endOfMonth)
                .collect { expenses ->
                    _monthlyExpenses.value = expenses.sumOf { it.amount }
                }
        }
    }
    
    private fun calculateCategoryTotals() {
        viewModelScope.launch {
            recentExpenses.collect { expenses ->
                val totals = expenses.groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }
                    .toList()
                    .sortedByDescending { it.second }
                    .toMap()
                
                _categoryTotals.value = totals
            }
        }
    }
    
    fun refreshData() {
        viewModelScope.launch {
            repository.syncFromFirestore()
            loadUserData()
            calculateTotals()
        }
    }
}
