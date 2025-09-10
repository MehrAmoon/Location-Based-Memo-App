package com.sap.codelab.view.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sap.codelab.model.Memo
import com.sap.codelab.repository.Repository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for matching ViewMemo view.
 */

@HiltViewModel
internal class ViewMemoViewModel @Inject constructor(
) : ViewModel() {

    private val _memo: MutableStateFlow<Memo?> = MutableStateFlow(null)
    val memo: StateFlow<Memo?> = _memo

    /**
     * Loads the memo whose id matches the given memoId from the database.
     */
    fun loadMemo(memoId: Long) {
        viewModelScope.launch(Dispatchers.Default) {
            _memo.value = Repository.getMemoById(memoId)
        }
    }

    /**
     * Marks the memo as done and reloads it to update the UI.
     */
    fun markMemoAsDone(memoId: Long) {
        viewModelScope.launch(Dispatchers.Default) {
            Repository.markMemoAsDone(memoId)
            // Reload the memo to update the UI
            _memo.value = Repository.getMemoById(memoId)
        }
    }
}