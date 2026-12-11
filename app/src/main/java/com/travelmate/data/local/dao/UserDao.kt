package com.travelmate.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.travelmate.data.local.entity.UserEntity

@Dao
interface UserDao {
    @Query("SELECT * FROM User WHERE id = :id")
    suspend fun getById(id: String): UserEntity?

    /** Insert on first sign-in, update the name and email afterwards. */
    @Upsert
    suspend fun upsert(user: UserEntity)

    /** Log out: removes the user and, through CASCADE, their trips and saved items. The catalog stays. */
    @Query("DELETE FROM User WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Sign-in: removes any other account's data that is still on the phone. */
    @Query("DELETE FROM User WHERE id != :keepId")
    suspend fun deleteAllExcept(keepId: String)

    /** Signed out: removes every user row and, through CASCADE, all trips and saved items. */
    @Query("DELETE FROM User")
    suspend fun deleteAll()
}
