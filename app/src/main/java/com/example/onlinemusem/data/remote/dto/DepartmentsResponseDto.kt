package com.example.onlinemusem.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DepartmentsResponseDto(
    val departments: List<DepartmentDto>
)

data class DepartmentDto(
    @SerializedName("departmentId")
    val departmentId: Int,
    @SerializedName("displayName")
    val displayName: String
)