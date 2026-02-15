package com.example.loantracker

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loantracker.data.Loan
import com.example.loantracker.data.LoanDatabase
import com.example.loantracker.data.LoanEntity
import com.example.loantracker.data.asLoan
import com.example.loantracker.data.toLoanEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LoanViewModel(application: Application) : ViewModel() {

    private val loanDao = LoanDatabase.getDatabase(application).loanDao()

    val loans: StateFlow<List<Loan>> = loanDao.getAllLoans()
        .map { it.map(LoanEntity::asLoan) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    suspend fun getLoanById(loanId: Int): Loan? {
        return loanDao.getLoanById(loanId)?.asLoan()
    }

    fun insertLoan(loan: LoanEntity) {
        viewModelScope.launch {
            loanDao.insert(loan)
        }
    }

    fun updateLoan(loan: Loan) {
        viewModelScope.launch {
            loanDao.update(loan.toLoanEntity())
        }
    }

    fun updateCustomerName(oldName: String, newName: String) {
        viewModelScope.launch {
            loanDao.updateCustomerName(oldName, newName)
        }
    }

    fun deleteLoan(loanId: Int) {
        viewModelScope.launch {
            loanDao.deleteLoanById(loanId)
        }
    }

    fun deleteLoansForCustomer(customerName: String) {
        viewModelScope.launch {
            loanDao.deleteLoansByPersonName(customerName)
        }
    }

    fun markAsPaid(loanId: Int) {
        viewModelScope.launch {
            loanDao.markAsPaid(loanId)
        }
    }
}
