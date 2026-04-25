package com.localreading.app.ui.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.localreading.app.data.local.database.dao.CheckInDao
import com.localreading.app.data.local.database.dao.LearningProgressDao
import com.localreading.app.data.local.database.entity.CheckInEntity
import com.localreading.app.util.FileUtils
import com.localreading.app.util.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LearningRecordViewModel @Inject constructor(
    private val checkInDao: CheckInDao,
    private val learningProgressDao: LearningProgressDao
) : ViewModel() {

    val checkIns = checkInDao.getAllCheckIns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProgress = learningProgressDao.getAllProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun checkIn() {
        viewModelScope.launch {
            val today = TimeUtils.todayDateString()
            val existing = checkInDao.getCheckInByDate(today)
            if (existing == null) {
                checkInDao.insertCheckIn(
                    CheckInEntity(
                        id = FileUtils.generateId(),
                        date = today,
                        checkInAt = TimeUtils.currentTimeMillis()
                    )
                )
            }
        }
    }
}
