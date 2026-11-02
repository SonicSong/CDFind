package com.sonicsong.cdfind.logic

import android.content.Context
import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Delete
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.Relation
import androidx.room3.Upsert
import androidx.sqlite.driver.AndroidSQLiteDriver

//Here goes database stuff regarding Room
//Refer to README.md how data is structured.
@Entity
data class Album(
    @PrimaryKey val mbid: Int,
    val title: String,
    val artist: String,
    val year: String, //TEXT as ISO8601 strings ("YYYY-MM-DD HH:MM:SS.SSS"). Just leave it at YYYY-MM-DD
    val coverUrl: String,
    val coverImage: String, //Storing images in database because why not
    val label: String,
    val barcode: String //Staying with string here to keep it universal
)

@Entity
data class Track(
    @PrimaryKey val trackId: Int,
    val albumId: Int,
    @Relation(parentColumns = ["mbid"], entityColumns = ["albumId"])
    val number: Int,
    val title: String,
    val lengthMs: Int
)

@Entity
data class CollectionEntry(
    @PrimaryKey val collectionId: Int,
    val albumId: Int,
    @Relation(parentColumns = ["mbid"], entityColumns = ["albumId"])
    val format: String,
    val condition: String,
    val rating: Int,
    val notes: String,
    val addedAt: String //Same as in Album -> year.
)

@Entity
data class WishlistEntry(
    @PrimaryKey val wishlistId: Int,
    val albumId: Int,
    @Relation(parentColumns = ["mbid"], entityColumns = ["albumId"])
    val priority: Int,
    val targetPrice: Int,
    val notes: String,
    val addedAt: String
)

@Dao
interface AlbumDao {
    @Query("SELECT * FROM Album")
    fun getAlbum(): List<Album>

    @Query("SELECT * FROM Album WHERE mbid = :id")
    fun getAlbum(id: Int): List<Album>

    @Insert
    fun insert(vararg album: Album)

    @Upsert
    fun upsert(vararg album: Album)

    @Delete
    fun delete(vararg album: Album)

    @Query("DELETE FROM Album WHERE mbid IN (:ids)")
    fun delete(ids: List<String>)
}

@Dao
interface TrackDao {
    @Query("SELECT * FROM Track")
    fun getTrack(): List<Track>

    @Query("SELECT * FROM Track WHERE trackId = :id")
    fun getTrack(id: Int): List<Track>

    @Insert
    fun inset(vararg track: Track)

    @Upsert
    fun upsert(vararg track: Track)

    @Delete
    fun delete(vararg track: Track)

    @Query("DELETE FROM Track WHERE trackId IN (:ids)")
    fun delete(ids: List<String>)
}

@Dao
interface CollectionEntryDao {
    @Query("SELECT * FROM CollectionEntry")
    fun getCollection(): List<CollectionEntry>

    @Query("SELECT * FROM CollectionEntry WHERE collectionId = :id")
    fun getTrack(id: Int): List<CollectionEntry>

    @Insert
    fun inset(vararg collectionEntry: CollectionEntry)

    @Upsert
    fun upsert(vararg collectionEntry: CollectionEntry)

    @Delete
    fun delete(vararg collectionEntry: CollectionEntry)

    @Query("DELETE FROM CollectionEntry WHERE collectionId IN (:ids)")
    fun delete(ids: List<String>)
}

@Dao
interface WishlistEntryDao {
    @Query("SELECT * FROM WishlistEntry")
    fun getCollection(): List<WishlistEntry>

    @Query("SELECT * FROM WishlistEntry WHERE wishlistId = :id")
    fun getTrack(id: Int): List<WishlistEntry>

    @Insert
    fun inset(vararg wishlistEntry: WishlistEntry)

    @Upsert
    fun upsert(vararg wishlistEntry: WishlistEntry)

    @Delete
    fun delete(vararg wishlistEntry: WishlistEntry)

    @Query("DELETE FROM WishlistEntry WHERE wishlistId IN (:ids)")
    fun delete(ids: List<String>)
}