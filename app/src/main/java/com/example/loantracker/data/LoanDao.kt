package com.example.loantracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {

    // Write operations
    @Insert
    suspend fun insert(loan: LoanEntity)

    @Update
    suspend fun update(loan: LoanEntity)

    @Query("UPDATE loans SET personName = :newName WHERE personName = :oldName")
    suspend fun updateCustomerName(oldName: String, newName: String)

    @Delete
    suspend fun delete(loan: LoanEntity)

    @Query("DELETE FROM loans WHERE id = :loanId")
    suspend fun deleteLoanById(loanId: Int)

    @Query("DELETE FROM loans WHERE personName = :personName")
    suspend fun deleteLoansByPersonName(personName: String)

    @Query("UPDATE loans SET isPaid = 1 WHERE id = :loanId")
    suspend fun markAsPaid(loanId: Int)

    // Read operations
    @Query("SELECT * FROM loans ORDER BY date DESC")
    fun getAllLoans(): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans WHERE id = :loanId")
    suspend fun getLoanById(loanId: Int): LoanEntity?

    @Query("SELECT SUM(amount) FROM loans WHERE type = :loanType AND isPaid = 0")
    fun getTotalLoanType(loanType: String): Flow<Double?>
}
