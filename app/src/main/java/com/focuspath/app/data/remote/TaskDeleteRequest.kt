package com.focuspath.app.data.remote

import com.google.gson.annotations.SerializedName

data class TaskDeleteRequest(
    @SerializedName("email") val email: String,
    @SerializedName("ids") val ids: List<Long>
)
