package com.labs.taskflow.data

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName
import com.labs.domain.Task
import com.labs.domain.json
import com.labs.domain.parse
import org.json.JSONObject
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class ObjectMeta(
    val createdAt: Long,
    val changedAt: Long,
    val lastUpdatedBy: String
)

data class StorageObject(
    @SerializedName("id") val id: String,
    @SerializedName("payload") val payload: JsonElement,
    @SerializedName("created_at") val createdAt: Long,
    @SerializedName("changed_at") val changedAt: Long,
    @SerializedName("last_updated_by") val lastUpdatedBy: String
)

data class ObjectsResponse(
    @SerializedName("objects") val objects: List<StorageObject>,
    @SerializedName("revision") val revision: Long
)

data class ObjectResponse(
    @SerializedName("object") val element: StorageObject?,
    @SerializedName("revision") val revision: Long
)

data class SyncRequest(
    @SerializedName("objects") val objects: List<StorageObject>
)

data class PatchResultItem(
    @SerializedName("id") val id: String,
    @SerializedName("action") val action: String,
    @SerializedName("object") val obj: StorageObject?
)

data class SyncResponse(
    @SerializedName("results") val results: List<PatchResultItem>,
    @SerializedName("revision") val revision: Long
)

interface TodoApi {
    @GET("objects")
    suspend fun getAll(): ObjectsResponse

    @PATCH("objects")
    suspend fun sync(
        @Header("X-Last-Known-Revision") revision: Long,
        @Body changes: SyncRequest
    ): SyncResponse

    @POST("objects")
    suspend fun create(
        @Header("X-Last-Known-Revision") revision: Long,
        @Body item: StorageObject
    ): ObjectResponse

    @PUT("objects/{id}")
    suspend fun update(
        @Path("id") id: String,
        @Header("X-Last-Known-Revision") revision: Long,
        @Body item: StorageObject
    ): ObjectResponse

    @DELETE("objects/{id}")
    suspend fun delete(
        @Path("id") id: String,
        @Header("X-Last-Known-Revision") revision: Long
    ): ObjectResponse
}

fun Task.toStorageObject(meta: ObjectMeta): StorageObject = StorageObject(
    id = id,
    payload = JsonParser.parseString(json.toString()),
    createdAt = meta.createdAt,
    changedAt = meta.changedAt,
    lastUpdatedBy = meta.lastUpdatedBy
)

fun StorageObject.toTask(): Task? =
    Task.parse(JSONObject(payload.toString()))