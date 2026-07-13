package br.com.wallmeter.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class WallWithOpenings(
    @Embedded val wall: WallEntity,
    @Relation(parentColumn = "id", entityColumn = "wallMeasurementId")
    val openings: List<OpeningEntity>,
)

data class FullProjectRelation(
    @Embedded val project: ProjectEntity,
    @Relation(entity = WallEntity::class, parentColumn = "id", entityColumn = "projectId")
    val walls: List<WallWithOpenings>,
    @Relation(parentColumn = "id", entityColumn = "projectId")
    val materials: List<MaterialEntity>,
)
