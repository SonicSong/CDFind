package com.sonicsong.cdfind.data.local

import android.content.Context
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Delete
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.Relation
import androidx.room3.RoomDatabase
import androidx.room3.Upsert
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.flow.Flow

//Here goes database stuff regarding Room
//Refer to README.md how data is structured.
@Entity(
    indices = [Index(value = ["mbid"], unique = true)]
)
data class Album(
    @PrimaryKey val id: Int,
    val mbid: String,
    val title: String,
    val artist: String,
    val year: String, //TEXT as ISO8601 strings ("YYYY-MM-DD HH:MM:SS.SSS"). Just leave it at YYYY-MM-DD
    val coverUrl: String,
    val coverImage: String, //Storing images in database because why not
    val label: String,
    val barcode: String //Staying with string here to keep it universal
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Album::class,
            parentColumns = ["id"],
            childColumns = ["albumId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("albumId")]
)
data class Track(
    @PrimaryKey val trackId: Int,
    val albumId: Int,
    val number: Int,
    val title: String,
    val lengthMs: Int
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Album::class,
            parentColumns = ["id"],
            childColumns = ["albumId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("albumId")]
)
data class CollectionEntry(
    @PrimaryKey val collectionId: Int,
    val albumId: Int,
    val format: String,
    val condition: String,
    val rating: Int,
    val notes: String,
    val addedAt: String //Same as in Album -> year.
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Album::class,
            parentColumns = ["id"],
            childColumns = ["albumId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("albumId")]
)
data class WishlistEntry(
    @PrimaryKey val wishlistId: Int,
    val albumId: Int,
    val priority: Int,
    val targetPrice: Int,
    val notes: String,
    val addedAt: String
)

data class AlbumWithTracks(
    @Embedded val album: Album,
    @Relation(parentColumns = ["id"], entityColumns = ["albumId"])
    val tracks: List<Track>
)

data class AlbumWithCollectionEntry(
    @Embedded val album: Album,
    @Relation(parentColumns = ["id"], entityColumns = ["albumId"])
    val collectionEntries: List<CollectionEntry>
)

data class AlbumWithWishlistEntry(
    @Embedded val album: Album,
    @Relation(parentColumns = ["id"], entityColumns = ["albumId"])
    val wishlistEntries: List<WishlistEntry>
)

data class WishlistAlbum(
    val wishlistId: Int,
    val albumId: Int,
    val title: String,
    val coverImage: String,
    val artist: String,
    val year: String,
    val priority: Int,
    val targetPrice: Int,
    val notes: String,
    val addedAt: String
)

data class CollectionAlbum(
    val collectionId: Int,
    val albumId: Int,
    val title: String,
    val coverImage: String,
    val artist: String,
    val year: String,
    val format: String,
    val condition: String,
    val rating: Int,
    val notes: String,
    val addedAt: String
)

data class CollectionCsvRecord(
    val mbid: String,
    val title: String,
    val artist: String,
    val year: String,
    val coverUrl: String,
    val coverImage: String,
    val label: String,
    val barcode: String,
    val format: String,
    val condition: String,
    val rating: Int,
    val notes: String,
    val addedAt: String
)

data class WishlistCsvRecord(
    val mbid: String,
    val title: String,
    val artist: String,
    val year: String,
    val coverUrl: String,
    val coverImage: String,
    val label: String,
    val barcode: String,
    val priority: Int,
    val targetPrice: Int,
    val notes: String,
    val addedAt: String
)

@Dao
interface AlbumDao {
    @Query("SELECT * FROM Album")
    fun observeAlbums(): Flow<List<Album>>

    @Query("SELECT * FROM Album WHERE id = :id")
    suspend fun getAlbum(id: Int): Album?

    @Query("SELECT * FROM Album WHERE mbid = :mbid")
    suspend fun getAlbumByMbid(mbid: String): Album?

    @Query("SELECT COALESCE(MAX(id), 0) + 1 FROM Album")
    suspend fun nextId(): Int

    @Insert
    suspend fun insert(vararg album: Album)

    @Upsert
    suspend fun upsert(vararg album: Album)

    @Delete
    suspend fun delete(vararg album: Album)

    @Query("DELETE FROM Album WHERE id IN (:ids)")
    suspend fun delete(ids: List<Int>)
}

@Dao
interface TrackDao {
    @Query("SELECT * FROM Track")
    fun observeTracks(): Flow<List<Track>>

    @Query("SELECT * FROM Track WHERE trackId = :id")
    suspend fun getTrack(id: Int): Track?

    @Insert
    suspend fun insert(vararg track: Track)

    @Upsert
    suspend fun upsert(vararg track: Track)

    @Delete
    suspend fun delete(vararg track: Track)

    @Query("DELETE FROM Track WHERE trackId IN (:ids)")
    suspend fun delete(ids: List<Int>)
}

@Dao
interface CollectionEntryDao {
    @Query("SELECT * FROM CollectionEntry")
    fun observeCollection(): Flow<List<CollectionEntry>>

    @Query("SELECT COUNT(*) FROM CollectionEntry")
    fun observeCollectionCount(): Flow<Int>

    @Query(
        """
        SELECT c.collectionId, c.albumId, a.title, a.coverImage, a.artist, a.year,
               c.format, c.condition, c.rating, c.notes, c.addedAt
        FROM CollectionEntry AS c
        INNER JOIN Album AS a ON a.id = c.albumId
        ORDER BY c.addedAt DESC
        """
    )
    fun observeCollectionAlbums(): Flow<List<CollectionAlbum>>

    @Query(
        """
        SELECT a.mbid, a.title, a.artist, a.year, a.coverUrl, a.coverImage, a.label, a.barcode,
               c.format, c.condition, c.rating, c.notes, c.addedAt
        FROM CollectionEntry AS c
        INNER JOIN Album AS a ON a.id = c.albumId
        ORDER BY c.addedAt DESC
        """
    )
    suspend fun getCollectionCsvRecords(): List<CollectionCsvRecord>

    @Query("SELECT COALESCE(MAX(collectionId), 0) + 1 FROM CollectionEntry")
    suspend fun nextId(): Int

    @Query("SELECT * FROM CollectionEntry WHERE collectionId = :id")
    suspend fun getCollection(id: Int): CollectionEntry?

    @Insert
    suspend fun insert(vararg collectionEntry: CollectionEntry)

    @Upsert
    suspend fun upsert(vararg collectionEntry: CollectionEntry)

    @Delete
    suspend fun delete(vararg collectionEntry: CollectionEntry)

    @Query("DELETE FROM CollectionEntry WHERE collectionId IN (:ids)")
    suspend fun delete(ids: List<Int>)
}

@Dao
interface WishlistEntryDao {
    @Query("SELECT * FROM WishlistEntry")
    fun observeWishlist(): Flow<List<WishlistEntry>>

    @Query("SELECT COUNT(*) FROM WishlistEntry")
    fun observeWishlistCount(): Flow<Int>

    @Query(
        """
        SELECT w.wishlistId, w.albumId, a.title, a.coverImage, a.artist, a.year,
               w.priority, w.targetPrice, w.notes, w.addedAt
        FROM WishlistEntry AS w
        INNER JOIN Album AS a ON a.id = w.albumId
        ORDER BY w.addedAt DESC
        """
    )
    fun observeWishlistAlbums(): Flow<List<WishlistAlbum>>

    @Query(
        """
        SELECT a.mbid, a.title, a.artist, a.year, a.coverUrl, a.coverImage, a.label, a.barcode,
               w.priority, w.targetPrice, w.notes, w.addedAt
        FROM WishlistEntry AS w
        INNER JOIN Album AS a ON a.id = w.albumId
        ORDER BY w.addedAt DESC
        """
    )
    suspend fun getWishlistCsvRecords(): List<WishlistCsvRecord>

    @Query("SELECT * FROM WishlistEntry WHERE wishlistId = :id")
    suspend fun getWishlist(id: Int): WishlistEntry?

    @Query("SELECT COALESCE(MAX(wishlistId), 0) + 1 FROM WishlistEntry")
    suspend fun nextId(): Int

    @Insert
    suspend fun insert(vararg wishlistEntry: WishlistEntry)

    @Upsert
    suspend fun upsert(vararg wishlistEntry: WishlistEntry)

    @Delete
    suspend fun delete(vararg wishlistEntry: WishlistEntry)

    @Query("DELETE FROM WishlistEntry WHERE wishlistId IN (:ids)")
    suspend fun delete(ids: List<Int>)
}

@Database(
    entities = [
        Album::class,
        Track::class,
        CollectionEntry::class,
        WishlistEntry::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CdfDatabase : RoomDatabase() {
    abstract fun albumDao(): AlbumDao
    abstract fun trackDao(): TrackDao
    abstract fun collectionEntryDao(): CollectionEntryDao
    abstract fun wishlistEntryDao(): WishlistEntryDao

    companion object {
        @Volatile
        private var instance: CdfDatabase? = null

        fun getInstance(context: Context): CdfDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CdfDatabase::class.java,
                    "cdfind.db"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .build()
                    .also { instance = it }
            }
    }
}