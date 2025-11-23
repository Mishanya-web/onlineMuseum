package com.example.onlinemusem.data.mapper

import com.example.onlinemusem.data.remote.dto.DepartmentDto
import com.example.onlinemusem.domain.model.Department

object DepartmentMapper {
    fun dtoToDomain(dto: DepartmentDto): Department {
        return Department(
            id = dto.departmentId,
            name = dto.displayName
        )
    }
}