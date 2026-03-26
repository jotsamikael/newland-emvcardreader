package com.example.reademv.data.local.user

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Upsert

/**
 * @author JOTSA MIKAEL
 * Interface that defines functions to perform actions on the db
 */
@Dao
interface UserDao {
    //Combination of insert and update will insert record if not present in db otherwise will update
    @Upsert
    suspend fun upsertUser(userEntity: UserEntity)

    @Delete
    suspend fun delete(userEntity: UserEntity)
}