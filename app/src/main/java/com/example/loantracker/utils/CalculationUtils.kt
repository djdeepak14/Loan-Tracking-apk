package com.example.loantracker.utils

import com.example.loantracker.data.LoanEntity

object CalculationUtils {
    fun totalGiven(loans: List<LoanEntity>): Double =
        loans.filter { it.type == "GIVEN" && !it.isPaid }.sumOf { it.amount }

    fun totalTaken(loans: List<LoanEntity>): Double =
        loans.filter { it.type == "TAKEN" && !it.isPaid }.sumOf { it.amount }

    fun netBalance(loans: List<LoanEntity>): Double =
        totalGiven(loans) - totalTaken(loans)
}
