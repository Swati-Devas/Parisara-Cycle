package com.mindmatrix.parisara_cycle.data.repository

import com.mindmatrix.parisara_cycle.data.db.dao.*
import com.mindmatrix.parisara_cycle.data.db.entities.*
import kotlinx.coroutines.flow.Flow

// ── SceneRepository ───────────────────────────────────────────────────────────
class SceneRepository(private val dao: SceneDao) {
    fun getScenesByPlay(playName: String): Flow<List<Scene>> = dao.getScenesByPlay(playName)
    fun getAllPlayNames(): Flow<List<String>>                 = dao.getAllPlayNames()
}

// ── PuppetRepository ──────────────────────────────────────────────────────────
class PuppetRepository(private val dao: PuppetDao) {
    fun getAllPuppets(): Flow<List<Puppet>>              = dao.getAllPuppets()
    suspend fun getPuppetById(id: Int): Puppet?         = dao.getPuppetById(id)
}

// ── WorkshopRepository ────────────────────────────────────────────────────────
class WorkshopRepository(private val dao: WorkshopBookingDao) {
    suspend fun submitBooking(booking: WorkshopBooking) = dao.insert(booking)
    fun getAllBookings(): Flow<List<WorkshopBooking>>    = dao.getAllBookings()
}

// ── CartRepository ────────────────────────────────────────────────────────────
class CartRepository(private val dao: CartItemDao) {
    fun getAllCartItems(): Flow<List<CartItem>>    = dao.getAllCartItems()
    fun getCartTotal(): Flow<Double?>             = dao.getCartTotal()
    suspend fun addToCart(item: CartItem)         = dao.upsert(item)
    suspend fun removeFromCart(item: CartItem)    = dao.delete(item)
    suspend fun clearCart()                       = dao.clearCart()
}

// ── VideoRepository ───────────────────────────────────────────────────────────
class VideoRepository(private val dao: VideoHistoryDao) {
    fun getAllVideos(): Flow<List<VideoHistory>> = dao.getAllVideos()
}
