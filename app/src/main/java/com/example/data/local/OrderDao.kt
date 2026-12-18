package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Query("SELECT * FROM orders WHERE status = 'LIVE' ORDER BY detectedAtMillis DESC")
    fun observeLiveOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE status != 'LIVE' ORDER BY updatedAtMillis DESC")
    fun observeHistoryOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY detectedAtMillis DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE status = 'LIVE'")
    suspend fun getLiveOrdersOnce(): List<OrderEntity>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Long): OrderEntity?

    @Query(
        "SELECT * FROM orders WHERE notificationKey = :notificationKey AND detectedAtMillis >= :sinceMillis LIMIT 1"
    )
    suspend fun findRecentDuplicate(notificationKey: String, sinceMillis: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Update
    suspend fun updateOrders(orders: List<OrderEntity>)

    @Query("UPDATE orders SET status = :status, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM orders WHERE status = 'LIVE'")
    suspend fun clearLiveOrders()
}
