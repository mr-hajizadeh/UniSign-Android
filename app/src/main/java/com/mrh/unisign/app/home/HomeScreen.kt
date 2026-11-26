@file:Suppress("DEPRECATION")

package com.mrh.unisign.app.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.mrh.unisign.app.R
import com.mrh.unisign.app.model.Course
import com.mrh.unisign.app.model.Overall
import com.mrh.unisign.app.ui.component.HomeTopBar
import com.mrh.unisign.app.ui.theme.Green
import com.mrh.unisign.app.ui.utils.HorizontalDivider
import kotlinx.coroutines.flow.retry
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isExpandSearchBar: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onClickCourse: (Int, String) -> Unit,
    onOpenDrawer: () -> Unit,
    refresh: Boolean = false,
    viewModel: HomeViewModel = hiltViewModel(),
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val courses = viewModel.courses.collectAsLazyPagingItems()
    val searchResponse = viewModel.searchResponse.collectAsLazyPagingItems()
    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    val showFab by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 50
        }
    }

    LaunchedEffect(refresh) {
        courses.refresh()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AnimatedVisibility(
                visible = !uiState.loading,
                enter = slideInVertically(initialOffsetY = { -it }),
                exit = slideOutVertically(targetOffsetY = { -it })
            ) {
                HomeTopBar(
                    date = viewModel.parseDate(uiState.date),
                    title = viewModel.getAllFilterText(uiState.date),
                    onOpenDrawer = onOpenDrawer,
                    query = viewModel.searchQuery.collectAsState().value,
                    expanded = isExpandSearchBar,
                    courses = searchResponse,
                    onClickCourse = { courseId, courseName -> onClickCourse(courseId, courseName) },
                    isCheckedAll = uiState.date.contains(FILTER_STATE_ALL_KEY),
                    onCheckChange = {
                        if (it) viewModel.setDateFilter(FILTER_STATE_ALL_KEY)
                        else viewModel.setDateFilter(viewModel.getTodayDate())
                    },
                    onQueryChange = { viewModel.changeQuery(it) },
                    onExpandedChange = { onExpandedChange(it) },
                    onDateChanged = { date -> viewModel.setDateFilter(viewModel.formatDate(date)) }
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(visible = showFab) {
                FloatingActionButton(
                    modifier = Modifier.size(40.dp),
                    onClick = {
                        coroutineScope.launch {
                            lazyListState.animateScrollToItem(0)
                        }
                    },
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.KeyboardArrowUp, contentDescription = null)
                }
            }
        }
    ) { paddingValue ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValue)
        ) {

            AnimatedVisibility(
                visible = (!uiState.loading),
                enter = slideInVertically(initialOffsetY = { -it }),
                exit = slideOutVertically(targetOffsetY = { -it })
            ) {
                CoursesSection(
                    courses = courses,
                    overall = uiState.overall,
                    lazyListState = lazyListState,
                    onClickCourse = { courseId, courseName -> onClickCourse(courseId, courseName) }
                )
            }
            when (courses.loadState.refresh) {
                LoadState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is LoadState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.error_loading_information))
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { courses.retry() }) {
                            Text(stringResource(R.string.try_again))
                        }
                    }
                }

                else -> {}
            }
        }
    }

}

@Composable
fun SummerySection(
    overall: Overall,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onSecondary
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.book_open_text), contentDescription = null,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = .8f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(4.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.course_count, overall.totalCourses),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.absences, overall.totalAbsent),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
fun CoursesSection(
    courses: LazyPagingItems<Course>,
    overall: Overall,
    lazyListState: LazyListState,
    onClickCourse: (Int, String) -> Unit,
) {

    if (
        courses.loadState.refresh is LoadState.NotLoading &&
        courses.itemCount == 0
    )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                modifier = Modifier.size(200.dp),
                painter = painterResource(R.drawable.no_exam_schedule),
                contentDescription = null
            )
            Text(
                text = stringResource(R.string.no_exam_scheduled_message),
                style = MaterialTheme.typography.bodyLarge
            )
        }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val width = size.width

                val arcHeight = width / 6f
                val gradientBrush = Brush.verticalGradient(
                    colors = listOf(Green, Green.copy(alpha = .2f))
                )

                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(0f, arcHeight)
                    quadraticTo(
                        width / 2f, arcHeight * 1.8f,
                        width, arcHeight
                    )
                    lineTo(width, 0f)
                    close()
                }

                drawPath(
                    path = path,
                    brush = gradientBrush
                )
            },
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        state = lazyListState
    ) {

        item {
            SummerySection(overall)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.List, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    modifier = Modifier.fillMaxSize(),
                    text = stringResource(R.string.course_list),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        items(courses.itemCount) { index ->
            courses[index]?.let { course ->
                CourseItem(
                    course,
                    onClickCourse = { courseId, courseName -> onClickCourse(courseId, courseName) }
                )
            }
        }

        courses.apply {
            when (loadState.append) {
                is LoadState.Loading -> item {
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
                        Button(onClick = { courses.retry() }) {
                            Text(stringResource(R.string.try_again))
                        }
                    }
                }

                else -> {}
            }
        }
    }
}

@Composable
fun CourseItem(
    course: Course,
    onClickCourse: (Int, String) -> Unit,
) {
    var expanded by rememberSaveable(course.id) { mutableStateOf(false) }
    Card(
        onClick = { onClickCourse(course.id, course.courseName) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSecondary),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = course.courseName,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = stringResource(
                        R.string.exam_time,
                        course.examDate ?: stringResource(R.string.uncertain)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Text(
                    modifier = Modifier.weight(.5f),
                    text = stringResource(
                        R.string.total_students,
                        course.attendanceStats.totalStudents
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    modifier = Modifier.weight(.5f),
                    text = stringResource(R.string.absences, course.attendanceStats.absentStudents),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (expanded) {
                HorizontalDivider(stringResource(R.string.more_info))
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Text(
                        modifier = Modifier.weight(.5f),
                        text = stringResource(R.string.professor, course.teacher),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        modifier = Modifier.weight(.5f),
                        text = stringResource(R.string.group_info, course.groupCode),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        val rotateAngle by animateFloatAsState(if (expanded) 180f else 0f)
        IconButton(
            onClick = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .rotate(rotateAngle),
        ) {
            Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null)
        }
    }
}
