package com.example.loantracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LoanDao {
    @Insert
    suspend fun insertLoan(loan: LoanEntity)

    @Query("SELECT * FROM loans")
    suspend fun getAllLoans(): List<LoanEntity>
}
