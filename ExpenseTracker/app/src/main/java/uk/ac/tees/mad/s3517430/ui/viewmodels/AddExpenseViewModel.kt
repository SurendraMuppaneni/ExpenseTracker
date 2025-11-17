package uk.ac.tees.mad.s3517430.ui.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3517430.data.model.Expense
import uk.ac.tees.mad.s3517430.data.repository.ExpenseRepository
import javax.inject.Inject

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository
) : ViewModel() {
    
    suspend fun addExpense(
        expense: Expense,
        receiptUri: Uri?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                var finalExpense = expense
                
                // Upload receipt image if provided
                receiptUri?.let { uri ->
                    val imageUrl = repository.uploadReceiptImage(uri)
                    finalExpense = expense.copy(receiptImageUrl = imageUrl)
                }
                
                // Add expense to database
                repository.addExpense(finalExpense)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to add expense")
            }
        }
    }
}
