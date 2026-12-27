package cn.bit101.android.features.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.bit101.android.data.repo.DefaultLibCatalogRepo
import cn.bit101.android.data.school.LibCatalogLogic
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class LibCatalogViewModel @Inject constructor(
    private val catalogRepo: DefaultLibCatalogRepo,
) : ViewModel() {

    sealed interface SearchUi {
        data object Idle : SearchUi
        data object Loading : SearchUi
        data class Error(val message: String) : SearchUi
        data class Result(val data: LibCatalogLogic.SearchResult) : SearchUi
    }

    sealed interface CopiesUi {
        data object Loading : CopiesUi
        data class Ok(val items: List<LibCatalogLogic.CopyItem>) : CopiesUi
        data class Failed(val message: String) : CopiesUi
    }

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _fieldCode = MutableStateFlow("02")
    val fieldCode: StateFlow<String> = _fieldCode.asStateFlow()

    private val _ui = MutableStateFlow<SearchUi>(SearchUi.Idle)
    val ui: StateFlow<SearchUi> = _ui.asStateFlow()

    private val _expanded = MutableStateFlow<Set<Long>>(emptySet())
    val expanded: StateFlow<Set<Long>> = _expanded.asStateFlow()

    private val _copies = MutableStateFlow<Map<Long, CopiesUi>>(emptyMap())
    val copies: StateFlow<Map<Long, CopiesUi>> = _copies.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(v: String) {
        _query.value = v
    }

    fun onFieldChange(code: String) {
        _fieldCode.value = code
    }

    fun search() {
        val kw = _query.value.trim()
        if (!LibCatalogLogic.isValidKeyword(kw)) {
            _ui.value = SearchUi.Error("请输入 1~${LibCatalogLogic.MAX_KEYWORD_LEN} 字的关键词（不要带换行）")
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _ui.value = SearchUi.Loading
            _expanded.value = emptySet()
            try {
                val res = catalogRepo.search(kw, _fieldCode.value)
                _ui.value = SearchUi.Result(res)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _ui.value = SearchUi.Error(e.message ?: "检索失败，请稍后重试")
            }
        }
    }

    fun toggleBook(recordId: Long) {
        val cur = _expanded.value
        if (recordId in cur) {
            _expanded.value = cur - recordId
            return
        }
        _expanded.value = cur + recordId
        loadCopies(recordId)
    }

    fun loadCopies(recordId: Long) {
        if (_copies.value[recordId] is CopiesUi.Loading) return
        viewModelScope.launch {
            _copies.value = _copies.value + (recordId to CopiesUi.Loading)
            try {
                val list = catalogRepo.fetchCopies(recordId)
                _copies.value = _copies.value + (recordId to CopiesUi.Ok(list))
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _copies.value = _copies.value + (recordId to CopiesUi.Failed(e.message ?: "明细获取失败"))
            }
        }
    }
}
