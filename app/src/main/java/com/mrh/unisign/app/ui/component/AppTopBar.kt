@file:Suppress("DEPRECATION")

package com.mrh.unisign.app.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.mrh.unisign.app.R
import com.mrh.unisign.app.home.CourseItem
import com.mrh.unisign.app.model.Course
import com.razaghimahdi.compose_persian_date.bottom_sheet.DatePickerLinearModalBottomSheet
import com.razaghimahdi.compose_persian_date.core.components.PersianDatePickerController
import com.razaghimahdi.compose_persian_date.core.components.rememberDialogDatePicker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    date: Date?,
    title: String?,
    onDateChanged: (Date) -> Unit,
    onOpenDrawer: () -> Unit,
    query: String,
    expanded: Boolean,
    onQueryChange: (String) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    courses: LazyPagingItems<Course>,
    onClickCourse: (Int, String) -> Unit,
    isCheckedAll: Boolean,
    onCheckChange: (Boolean) -> Unit,
    coroutine: CoroutineScope = rememberCoroutineScope(),
    persianDatePicker: PersianDatePickerController = rememberDialogDatePicker().apply {
        updateMinYear(1404)
        updateMaxYear(1420)
    },
    bottomSheetState: SheetState = rememberModalBottomSheetState(),
) {

    val animateAngle by animateFloatAsState(targetValue = if (bottomSheetState.isVisible) 180f else 0f)
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(date) {
        date?.let { parsedDate ->
            persianDatePicker.updateDate(parsedDate)
        }
    }

    if (bottomSheetState.isVisible) {
        DatePickerLinearModalBottomSheet(
            modifier = Modifier.wrapContentSize(),
            sheetState = bottomSheetState,
            controller = persianDatePicker,
            onDismissRequest = {
                coroutine.launch { bottomSheetState.hide() }
            },
            onDateChanged = { year, month, day ->
                persianDatePicker.updateDate(year, month, day)
                onDateChanged(persianDatePicker.getGregorianDate()!!)
            }
        )
    }
    val hintColor = MaterialTheme.colorScheme.secondary
    if (expanded) {
        SearchBar(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = { onExpandedChange(false) },
            active = expanded,
            onActiveChange = { onExpandedChange(it) },
            placeholder = { Text(text = stringResource(R.string.search_hint), color = hintColor) },
            leadingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onExpandedChange(false) }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowForward,
                            contentDescription = stringResource(R.string.close)
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_hint),
                        tint = hintColor
                    )
                }
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.cleaning)
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            colors = SearchBarDefaults.colors(
                containerColor = MaterialTheme.colorScheme.background
            )
        ) {
            if (
                courses.loadState.refresh is LoadState.NotLoading &&
                courses.itemCount == 0 && query.isNotEmpty()
            )
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.not_found),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(16.dp),
                state = rememberLazyListState()
            ) {
                items(courses.itemCount) { index ->
                    courses[index]?.let { course ->
                        CourseItem(
                            course,
                            onClickCourse = { courseId, courseName ->
                                onClickCourse(courseId, courseName)
                            }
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
    } else
        CenterAlignedTopAppBar(
            modifier = Modifier.fillMaxWidth(),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                navigationIconContentColor = Color.White,
                titleContentColor = Color.White,
                actionIconContentColor = Color.White
            ),
            navigationIcon = {
                IconButton(onClick = onOpenDrawer) {
                    Icon(imageVector = Icons.Default.Menu, contentDescription = null)
                }
            },
            title = {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { coroutine.launch { bottomSheetState.show() } }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = (if (date == null) title else persianDatePicker.getPersianFullDate()).toString())
                    Icon(
                        modifier = Modifier.rotate(animateAngle),
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            },
            actions = {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu"
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = .1f))
                ) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.all)) },
                        leadingIcon = {
                            Checkbox(
                                checked = isCheckedAll,
                                onCheckedChange = {
                                    onCheckChange(it)
                                    showMenu = false
                                }
                            )
                        },
                        onClick = {
                            onCheckChange(!isCheckedAll)
                            showMenu = false
                        }
                    )

                    HorizontalDivider()

                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = stringResource(R.string.search),
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(text = stringResource(R.string.search))
                            }
                        },
                        onClick = {
                            showMenu = false
                            onExpandedChange(true)
                        }
                    )
                }

            }
        )
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
@Composable
fun DetailTopBar(
    title: String,
    onBackClick: () -> Unit,
) {

    CenterAlignedTopAppBar(
        modifier = Modifier.fillMaxWidth(),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "بازگشت"
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }
    )
}