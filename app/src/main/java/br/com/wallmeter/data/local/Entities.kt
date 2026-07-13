package br.com.wallmeter.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val clientName: String,
    val projectName: String,
    val roomName: String,
    val createdAt: Long,
)

@Entity(
    tableName = "walls",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("projectId")],
)
data class WallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val widthMeters: Double,
    val heightMeters: Double,
    val createdAt: Long,
)

@Entity(
    tableName = "openings",
    foreignKeys = [
        ForeignKey(
            entity = WallEntity::class,
            parentColumns = ["id"],
            childColumns = ["wallMeasurementId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("wallMeasurementId")],
)
data class OpeningEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val wallMeasurementId: Long,
    val type: String,
    val widthMeters: Double,
    val heightMeters: Double,
)

@Entity(
    tableName = "materials",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("projectId")],
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val brand: String?,
    val productName: String?,
    val coverageSquareMetersPerLiter: Double,
    val packageSizesCsv: String,
    val pricePerLiter: Double?,
    val coats: Int,
    val wastePercentage: Double,
)
