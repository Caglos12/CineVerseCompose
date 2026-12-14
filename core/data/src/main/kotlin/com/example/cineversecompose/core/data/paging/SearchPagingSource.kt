package com.example.cineversecompose.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataErrorException
import com.example.cineversecompose.core.data.mapper.nextPageOrNull
import com.example.cineversecompose.core.data.mapper.toModel
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.network.TmdbNetworkDataSource

/** Búsqueda sólo en red. Filtra duplicados entre páginas (las keys de LazyGrid deben ser únicas). */
internal class SearchPagingSource(
    private val network: TmdbNetworkDataSource,
    private val type: MediaType,
    private val query: String,
) : PagingSource<Int, MediaItem>() {

    private val seenIds = mutableSetOf<Int>()

    override fun getRefreshKey(state: PagingState<Int, MediaItem>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MediaItem> {
        val page = params.key ?: 1
        return when (val result = network.search(type, query, page)) {
            is AppResult.Success -> LoadResult.Page(
                data = result.data.results
                    .filter { seenIds.add(it.id) }
                    .map { it.toModel(type) },
                prevKey = null,
                nextKey = result.data.nextPageOrNull(),
            )

            is AppResult.Error -> LoadResult.Error(DataErrorException(result.error))
        }
    }
}
