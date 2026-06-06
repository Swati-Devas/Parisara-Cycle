package com.mindmatrix.parisara_cycle.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// ── Scene ─────────────────────────────────────────────────────────────────────
/**
 * Represents one scene within a traditional play (Ramayana, Mahabharata, etc.)
 */
@Entity(tableName = "scene")
data class Scene(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playName    : String,   // e.g. "Ramayana"
    val sceneNumber : Int,
    val titleEn     : String,
    val titleKn     : String,
    val summaryEn   : String,
    val summaryKn   : String
)

// ── Puppet ────────────────────────────────────────────────────────────────────
/**
 * Represents one leather puppet character in the gallery.
 * imageResId and audioResId are Android drawable / raw resource IDs (Int).
 */
@Entity(tableName = "puppet")
data class Puppet(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameEn         : String,
    val nameKn         : String,
    val descriptionEn  : String,
    val descriptionKn  : String,
    val imageResId     : Int,    // R.drawable.*
    val audioResId     : Int,    // R.raw.*  (0 if none)
    val price          : Double  // Used in the shop screen
)

// ── WorkshopBooking ───────────────────────────────────────────────────────────
/**
 * Stores a user's workshop booking request locally.
 */
@Entity(tableName = "workshop_booking")
data class WorkshopBooking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name      : String,
    val email     : String,
    val phone     : String,
    val date      : String,
    val timestamp : Long = System.currentTimeMillis()
)

// ── CartItem ──────────────────────────────────────────────────────────────────
/**
 * Persists cart state between sessions.
 */
@Entity(tableName = "cart_item")
data class CartItem(
    @PrimaryKey val puppetId : Int,
    val quantity : Int,
    val price    : Double    // snapshot of price at time of adding
)

// ── VideoHistory ──────────────────────────────────────────────────────────────
/**
 * Represents one short documentary video in the History Feed.
 * videoResId maps to res/raw/*.mp4 placeholder.
 */
@Entity(tableName = "video_history")
data class VideoHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn       : String,
    val titleKn       : String,
    val descriptionEn : String,
    val descriptionKn : String,
    val videoResId    : Int     // R.raw.*
)
