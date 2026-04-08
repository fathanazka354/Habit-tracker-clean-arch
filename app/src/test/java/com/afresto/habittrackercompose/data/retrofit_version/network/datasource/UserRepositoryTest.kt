package com.afresto.habittrackercompose.data.retrofit_version.network.datasource

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserDto
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserRemoteDataSource
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class UserRepositoryTest {

    private val remoteDataSource: UserRemoteDataSource = mock()
    private val localDataSource: UserLocalDataSource = mock()
    private val repository = UserRepository(remoteDataSource, localDataSource)

    private val dummyUsers = listOf(
        UserDto(1, "Test User", "test@mail.com", null, null, "2023-01-01")
    )

    private val paginatedData = PaginatedData(
        items = dummyUsers,
        total = 1,
        currentPage = 1,
        lastPage = 1,
        hasNextPage = false
    )

    @Test
    fun `getUsers should emit Success when network call is successful`() = runBlocking {
        // Given
        whenever(localDataSource.getUsers()).doReturn(emptyList())
        whenever(remoteDataSource.getUsers()).doReturn(NetworkResult.Success(paginatedData))
        whenever(localDataSource.saveUsers(any())).doReturn(Unit)

        // When
        val results = repository.getUsers().toList()

        // Then
        assertTrue(results.last() is NetworkResult.Success)
        assertEquals(dummyUsers, (results.last() as NetworkResult.Success).data)
    }

    @Test
    fun `getUsers should emit Error when network call fails`() = runBlocking {
        // Given
        val errorMessage = "Server error"
        whenever(localDataSource.getUsers()).doReturn(emptyList())
        whenever(remoteDataSource.getUsers()).doReturn(NetworkResult.Error(500, errorMessage))

        // When
        val results = repository.getUsers().toList()

        // Then
        assertTrue(results.last() is NetworkResult.Error)
        assertEquals(errorMessage, (results.last() as NetworkResult.Error).message)
    }
}
