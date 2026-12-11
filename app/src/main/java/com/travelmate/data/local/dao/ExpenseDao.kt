package com.travelmate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.travelmate.data.local.entity.ExpenseEntity

@Dao
interface ExpenseDao {
    /** Edit Expenses: add a new expense or save changes to an existing one. */
    @Upsert
    suspend fun upsert(expense: ExpenseEntity)

    @Query("DELETE FROM Expense WHERE id = :expenseId")
    suspend fun deleteById(expenseId: String)

    @Insert
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM Expense WHERE tripId = :tripId")
    suspend fun deleteForTrip(tripId: String)
}
