package com.example.cineversecompose.core.domain.repository

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.model.PersonDetail

interface PersonRepository {
    suspend fun getPersonDetail(id: Int): AppResult<PersonDetail, DataError.Network>
}
