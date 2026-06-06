package com.mindmatrix.parisara_cycle.data.db.dao

import androidx.room.*
import com.mindmatrix.parisara_cycle.data.db.entities.*
import kotlinx.coroutines.flow.Flow

// ── SceneDao ──────────────────────────────────────────────────────────────────
@Dao
interface SceneDao {
    @Query("SELECT * FROM scene WHERE playName = :playName ORDER BY sceneNumber ASC")
    fun getScenesByPlay(playName: String): Flow<List<Scene>>

    @Query("SELECT DISTINCT playName FROM scene")
    fun getAllPlayNames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(scenes: List<Scene>)
}

// ── PuppetDao ─────────────────────────────────────────────────────────────────
@Dao
interface PuppetDao {
    @Query("SELECT * FROM puppet")
    fun getAllPuppets(): Flow<List<Puppet>>

    @Query("SELECT * FROM puppet WHERE id = :id")
    suspend fun getPuppetById(id: Int): Puppet?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(puppets: List<Puppet>)
}

// ── WorkshopBookingDao ────────────────────────────────────────────────────────
@Dao
interface WorkshopBookingDao {
    @Insert
    suspend fun insert(booking: WorkshopBooking)

    @Query("SELECT * FROM workshop_booking ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<WorkshopBooking>>
}

// ── CartItemDao ───────────────────────────────────────────────────────────────
@Dao
interface CartItemDao {
    @Query("SELECT * FROM cart_item")
    fun getAllCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItem)

    @Delete
    suspend fun delete(item: CartItem)

    @Query("DELETE FROM cart_item")
    suspend fun clearCart()

    @Query("SELECT SUM(quantity * price) FROM cart_item")
    fun getCartTotal(): Flow<Double?>
}

// ── VideoHistoryDao ───────────────────────────────────────────────────────────
@Dao
interface VideoHistoryDao {
    @Query("SELECT * FROM video_history ORDER BY id ASC")
    fun getAllVideos(): Flow<List<VideoHistory>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(videos: List<VideoHistory>)
}
