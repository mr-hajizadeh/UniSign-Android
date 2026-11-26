package com.mrh.unisign.app.courseDetail

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import coil3.Bitmap
import com.mrh.unisign.app.COURSE_ID_ARG
import com.mrh.unisign.app.COURSE_NAME_ARG
import com.mrh.unisign.app.R
import com.mrh.unisign.app.model.Student
import com.mrh.unisign.app.network.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

data class DetailUiState(
    val loading: Boolean = false,
    val courseName: String = "",
    val studentId: Int? = null,
    val signatureState: SignatureState = SignatureState(),
)

data class SignatureState(
    val loading: Boolean = false,
    val status: String? = null,
    val signature: File? = null,
    val message: String? = null,
)

@OptIn(FlowPreview::class)
@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: DetailRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val courseId: Int? = savedStateHandle[COURSE_ID_ARG]
        ?: throw IllegalArgumentException("Course ID missing")
    private val courseName: String? =
        savedStateHandle[COURSE_NAME_ARG] ?: context.getString(R.string.non_course_name)

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState = _uiState.asStateFlow()

    val studentsPager: Flow<PagingData<Student>> = repository
        .getCourseStudent(courseId = courseId!!)
        .cachedIn(viewModelScope)

    init {
        _uiState.update { it.copy(courseName = courseName!!) }
    }


    fun saveSignature() {
        viewModelScope.launch {
            val studentId = _uiState.value.studentId!!
            val file = _uiState.value.signatureState.signature!!

            withContext(Dispatchers.IO) {
                repository.saveSignature(studentId, courseId!!, file)
                    .collect { result ->
                        when (result) {
                            is Result.Loading -> _uiState.update {
                                it.copy(signatureState = SignatureState(loading = true))
                            }

                            is Result.Success -> {
                                repository.invalidateStudentsPaging()
                                _uiState.update { currentState ->
                                    currentState.copy(
                                        studentId = null,
                                        signatureState = SignatureState(
                                            loading = false,
                                            signature = null,
                                            status = SUCCESS_STATUS,
                                            message = context.getString(R.string.successful_save_signature)
                                        ),
                                    )

                                }
                                file.delete()
                            }

                            is Result.Error -> _uiState.update {
                                it.copy(
                                    signatureState = SignatureState(
                                        loading = false,
                                        message = result.message
                                    )
                                )
                            }
                        }
                    }
            }
        }
    }

    fun prepareSignature(studentId: Int, bitmap: Bitmap?) {
        val file = bitmapToPngFile(context = context, bitmap!!, studentId.toString())
        _uiState.update {
            it.copy(studentId = studentId, signatureState = SignatureState(signature = file))
        }
    }

    fun clearSignature() {
        _uiState.update {
            it.copy(signatureState = SignatureState())
        }
    }

    private fun bitmapToPngFile(
        context: Context,
        bitmap: android.graphics.Bitmap,
        fileName: String,
    ): File {
        val file = File(context.cacheDir, "$fileName.png")
        val outputStream = FileOutputStream(file)
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, outputStream)
        outputStream.flush()
        outputStream.close()
        return file
    }
}

const val SUCCESS_STATUS = "success"