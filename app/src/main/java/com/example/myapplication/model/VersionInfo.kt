package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

data class VersionInfo(
    @SerializedName("version_code")
    val versionCode: Int,
    
    @SerializedName("version_name")
    val versionName: String,
    
    @SerializedName("update_url")
    val updateUrl: String,
    
    @SerializedName("is_force_update")
    val isForceUpdate: Boolean,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("md5")
    val md5: String
)
