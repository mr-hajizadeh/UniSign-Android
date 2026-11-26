package com.mrh.unisign.app.courseDetail

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.mrh.unisign.app.R
import com.mrh.unisign.app.SignaturePad
import com.mrh.unisign.app.model.Student
import com.mrh.unisign.app.ui.component.DetailTopBar
import com.mrh.unisign.app.ui.theme.Green
import com.mrh.unisign.app.ui.utils.StudentItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(
    onBackClick: () -> Unit,
    refreshCourse: (Boolean) -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val students = viewModel.studentsPager.collectAsLazyPagingItems()
    val sheetState = rememberModalBottomSheetState()
    val coroutineScope = rememberCoroutineScope()
    var currentStudent by remember { mutableStateOf<Student?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val lazyListState = rememberLazyListState()

    val savedIndex = remember { mutableIntStateOf(0) }
    val savedOffset = remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(snackbarData = data)
            }
        },
        topBar = {
            AnimatedVisibility(
                visible = !uiState.loading,
                enter = slideInVertically(initialOffsetY = { -it }),
                exit = slideOutVertically(targetOffsetY = { -it })
            ) {
                DetailTopBar(
                    title = uiState.courseName,
                    onBackClick = { onBackClick(); refreshCourse(false) },
                )
            }
        }
    ) { paddingValues ->

        Box(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(16.dp),
                state = lazyListState
            ) {
                items(students.itemCount) { index ->
                    val student = students[index]
                    if (student != null) {
                        StudentItem(student) {
                            currentStudent = it
                            coroutineScope.launch { sheetState.show() }
                        }
                    }
                }

                students.apply {
                    when (loadState.append) {
                        LoadState.Loading -> item {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        is LoadState.Error -> item {
                            Box(
                                Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    modifier = Modifier.align(Alignment.Center),
                                    onClick = { students.retry() }) {
                                    Text(stringResource(R.string.try_again))
                                }
                            }
                        }

                        else -> {}
                    }
                }
            }

            when (students.loadState.refresh) {
                LoadState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is LoadState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.error_loading_information))
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { students.retry() }) {
                                Text(stringResource(R.string.try_again))
                            }
                        }
                    }
                }

                else -> {}
            }

            if (currentStudent != null) {
                ModalBottomSheet(
                    sheetState = sheetState,
                    onDismissRequest = {
                        coroutineScope.launch { sheetState.hide() }
                        currentStudent = null
                    },
                ) {
                    StudentModalSheetContent(
                        student = currentStudent!!,
                        loading = viewModel.uiState.collectAsStateWithLifecycle().value.signatureState.loading,
                        onDismissRequest = {
                            coroutineScope.launch {
                                sheetState.hide()
                                currentStudent = null
                            }
                        },
                        onSignatureReady = { bitmap, studentId ->

                            savedIndex.intValue = lazyListState.firstVisibleItemIndex
                            savedOffset.intValue = lazyListState.firstVisibleItemScrollOffset

                            viewModel.prepareSignature(studentId, bitmap)
                            viewModel.saveSignature()
                        }
                    )
                }
            }
        }
    }

    LaunchedEffect(uiState.signatureState.status, uiState.signatureState.message) {
        val message = uiState.signatureState.message
        if (uiState.signatureState.status == SUCCESS_STATUS && message != null) {
            sheetState.hide()
            coroutineScope.launch {
                snackbarHostState.showSnackbar(message)
            }
            currentStudent = null
            viewModel.clearSignature()

            refreshCourse(true)
            snapshotFlow { students.loadState.refresh }.first { it is LoadState.NotLoading }

            lazyListState.scrollToItem(savedIndex.intValue, savedOffset.intValue)
        }
    }


}

@Composable
fun StudentModalSheetContent(
    student: Student,
    loading: Boolean,
    onDismissRequest: () -> Unit,
    onSignatureReady: (Bitmap?, Int) -> Unit,
) {
    var clearSignature by remember { mutableStateOf(false) }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val fullName = "${student.firstName} ${student.lastName}"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = student.photoUrl,
            contentDescription = fullName,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(width = 2.dp, color = Green, shape = CircleShape)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = fullName,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.student_number, student.studentNumber),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.national_id, student.nationalId),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        SignaturePad(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            clearRequest = clearSignature,
            onClearFinished = { clearSignature = false },
            onReadySignature = { bitmap -> imageBitmap = bitmap }
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { clearSignature = true; imageBitmap = null }
        ) {
            Text(text = stringResource(R.string.cleaning))
        }
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (loading)
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                else
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = imageBitmap != null,
                        onClick = {
                            imageBitmap?.let { bitmap ->
                                onSignatureReady(bitmap, student.id)
                            }
                        }
                    ) {
                        Text(text = stringResource(R.string.submit))
                    }
            }
            OutlinedButton(
                onClick = onDismissRequest
            ) {
                Text(text = stringResource(R.string.close))
            }
        }

    }
}
