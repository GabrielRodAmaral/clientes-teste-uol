package com.amaral.gabriel.testeuol.data.remote

import com.amaral.gabriel.testeuol.core.config.USER_SERVICE_PATH
import com.amaral.gabriel.testeuol.data.remote.dto.CustomersResponseDto
import retrofit2.http.GET

interface UserApi {

    @GET(USER_SERVICE_PATH)
    suspend fun getUsers(): CustomersResponseDto

}
