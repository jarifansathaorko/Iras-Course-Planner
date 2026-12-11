package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.domain.ConflictResult
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.ChangeSectionDialog
import com.example.ui.components.ConflictAlertDialog
import com.example.ui.components.ConfirmScheduleDialog
import com.example.ui.components.UpdateDataDialog
import com.example.ui.screens.CourseCatalogScreen
import com.example.ui.screens.SavedPlansScreen
import com.example.ui.screens.SelectedCoursesScreen
import com.example.ui.theme.StitchBackground
import com.example.ui.theme.StitchOutline
import com.example.ui.theme.StitchPrimary
import com.example.ui.theme.StitchPrimaryContainer
import com.example.ui.theme.StitchSurfaceLow
import com.example.ui.theme.StitchTertiary
import com.example.ui.theme.StitchTextMuted
import com.example.ui.viewmodel.CourseViewModel
import com.example.ui.viewmodel.UiMessage
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CourseSelectApp(
    viewModel: CourseViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Browse, 1: Schedule, 2: Plans
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    // Collect lifecycle-aware states from ViewModel
    val allCourses by viewModel.allCourses.collectAsStateWithLifecycle()
    val filteredCourses by viewModel.filteredCourses.collectAsStateWithLifecycle()
    val allCourseCodes by viewModel.allCourseCodes.collectAsStateWithLifecycle()
    val selectedCourses by viewModel.selectedCourses.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDept by viewModel.selectedDeptFilter.collectAsStateWithLifecycle()
    val selectedCourseCodeDropdown by viewModel.selectedCourseCodeDropdown.collectAsStateWithLifecycle()
    val selectedSectionDropdown by viewModel.selectedSectionDropdown.collectAsStateWithLifecycle()

    val pendingConflict by viewModel.pendingConflict.collectAsStateWithLifecycle()
    val courseToChange by viewModel.courseToChange.collectAsStateWithLifecycle()
    val showSavePlanDialog by viewModel.showSavePlanDialog.collectAsStateWithLifecycle()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()
    val showGitHubUpdateDialog by viewModel.showGitHubUpdateDialog.collectAsStateWithLifecycle()
    val githubRepoName by viewModel.githubRepoName.collectAsStateWithLifecycle()
    val githubCheckState by viewModel.githubCheckState.collectAsStateWithLifecycle()
    val githubDownloadState by viewModel.githubDownloadState.collectAsStateWithLifecycle()

    val activePlanTab by viewModel.activePlanTab.collectAsStateWithLifecycle()
    val allPlanMeta by viewModel.allPlanMeta.collectAsStateWithLifecycle()
    val plan1Courses by viewModel.plan1Courses.collectAsStateWithLifecycle()
    val plan2Courses by viewModel.plan2Courses.collectAsStateWithLifecycle()
    val plan3Courses by viewModel.plan3Courses.collectAsStateWithLifecycle()
    val plan4Courses by viewModel.plan4Courses.collectAsStateWithLifecycle()

    val sectionsForSelectedCode = remember(selectedCourseCodeDropdown, allCourses) {
        if (selectedCourseCodeDropdown.isNullOrBlank()) emptyList()
        else allCourses.filter { it.courseCode.equals(selectedCourseCodeDropdown, ignoreCase = true) }
    }

    // Listen to ViewModel events (Snackbars)
    LaunchedEffect(Unit) {
        viewModel.uiEvents.collectLatest { event ->
            when (event) {
                is UiMessage.Success -> snackbarHostState.showSnackbar(event.message)
                is UiMessage.Info -> snackbarHostState.showSnackbar(event.message)
                is UiMessage.Error -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = StitchBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val outlineColor = StitchOutline
            NavigationBar(
                containerColor = StitchSurfaceLow,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .testTag("bottom_navigation_bar")
                    .drawBehind {
                        // Stitch subtle top border on navigation bar
                        drawLine(
                            color = outlineColor,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
            ) {
                // Tab 1: Browse Courses
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("tab_browse"),
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "Browse Courses",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Browse",
                            fontWeight = if (selectedTab == 0) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = StitchPrimary,
                        selectedTextColor = StitchPrimary,
                        unselectedIconColor = StitchTextMuted,
                        unselectedTextColor = StitchTextMuted,
                        indicatorColor = StitchPrimaryContainer.copy(alpha = 0.22f)
                    )
                )

                // Tab 2: Selected Courses (with live badge)
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("tab_schedule"),
                    icon = {
                        if (selectedCourses.isNotEmpty()) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = StitchTertiary,
                                        contentColor = Color(0xFF003824)
                                    ) {
                                        Text(
                                            text = "${selectedCourses.size}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "My Schedule",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "My Schedule",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = "My Schedule",
                            fontWeight = if (selectedTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = StitchPrimary,
                        selectedTextColor = StitchPrimary,
                        unselectedIconColor = StitchTextMuted,
                        unselectedTextColor = StitchTextMuted,
                        indicatorColor = StitchPrimaryContainer.copy(alpha = 0.22f)
                    )
                )

                // Tab 3: Saved Plans
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.testTag("tab_plans"),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Saved Plans",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Saved Plans",
                            fontWeight = if (selectedTab == 2) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = StitchPrimary,
                        selectedTextColor = StitchPrimary,
                        unselectedIconColor = StitchTextMuted,
                        unselectedTextColor = StitchTextMuted,
                        indicatorColor = StitchPrimaryContainer.copy(alpha = 0.22f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StitchBackground)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    CourseCatalogScreen(
                        courses = filteredCourses,
                        allCourseCodes = allCourseCodes,
                        selectedCourses = selectedCourses,
                        searchQuery = searchQuery,
                        selectedDept = selectedDept,
                        selectedCourseCodeDropdown = selectedCourseCodeDropdown,
                        selectedSectionDropdown = selectedSectionDropdown,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onDeptSelect = viewModel::onDeptFilterChange,
                        onCourseCodeDropdownSelect = viewModel::onSelectCourseCodeDropdown,
                        onSectionDropdownSelect = viewModel::onSelectSectionDropdown,
                        onSelectCourse = viewModel::selectCourse,
                        onClearFilters = viewModel::clearSearchAndFilters,
                        onOpenAppUpdate = viewModel::openGitHubUpdateDialog,
                        sectionsForSelectedCode = sectionsForSelectedCode
                    )
                }
                1 -> {
                    SelectedCoursesScreen(
                        selectedCourses = selectedCourses,
                        onChangeSectionClick = viewModel::openChangeSectionDialog,
                        onDropCourseClick = viewModel::dropCourse,
                        onConfirmScheduleClick = viewModel::openSavePlanDialog,
                        onNavigateToCatalog = { selectedTab = 0 },
                        onClearAll = viewModel::clearAllSelected
                    )
                }
                2 -> {
                    SavedPlansScreen(
                        activePlanNumber = activePlanTab,
                        plan1Courses = plan1Courses,
                        plan2Courses = plan2Courses,
                        plan3Courses = plan3Courses,
                        plan4Courses = plan4Courses,
                        allPlanMeta = allPlanMeta,
                        onSelectPlanTab = viewModel::setActivePlanTab,
                        onSharePlan = viewModel::sharePlanSchedule,
                        onLoadPlanIntoSelection = { planNum ->
                            viewModel.loadPlanIntoCurrentSelection(planNum)
                            selectedTab = 1
                        },
                        onClearPlan = viewModel::clearPlan
                    )
                }
            }
        }

        // --- Dialogs ---

        // Conflict Alert Dialog
        pendingConflict?.let { alert ->
            ConflictAlertDialog(
                conflictAlert = alert,
                onDismiss = viewModel::dismissConflictDialog,
                onReplaceConflicting = {
                    val conflicting = when (val c = alert.conflict) {
                        is ConflictResult.SameCourse -> c.existing
                        is ConflictResult.TimeOverlap -> c.existing
                    }
                    viewModel.resolveConflictByReplacing(alert.candidate, conflicting)
                }
            )
        }

        // Change Section Dialog (from Tab 2)
        courseToChange?.let { course ->
            val allSectionsOfThisCode = remember(course.courseCode, allCourses) {
                allCourses.filter {
                    it.courseCode.equals(course.courseCode, ignoreCase = true)
                }
            }
            ChangeSectionDialog(
                currentCourse = course,
                allCoursesOfCode = allSectionsOfThisCode,
                selectedCourses = selectedCourses,
                onDismiss = viewModel::dismissChangeSectionDialog,
                onSelectNewSection = { newCandidate ->
                    viewModel.changeCourseSection(course, newCandidate)
                }
            )
        }

        // Confirm Schedule Dialog (from Tab 2)
        if (showSavePlanDialog) {
            ConfirmScheduleDialog(
                selectedCourses = selectedCourses,
                allPlanMeta = allPlanMeta,
                plan1Count = plan1Courses.size,
                plan2Count = plan2Courses.size,
                plan3Count = plan3Courses.size,
                plan4Count = plan4Courses.size,
                onDismiss = viewModel::dismissSavePlanDialog,
                onConfirm = { planNumber, planName ->
                    viewModel.confirmScheduleToPlan(planNumber, planName)
                }
            )
        }

        // Update Data Dialog
        UpdateDataDialog(
            showDialog = showUpdateDialog,
            onDismiss = viewModel::dismissUpdateDialog,
            onConfirm = viewModel::confirmUpdate
        )

        // Manual GitHub App Update Dialog
        AppUpdateDialog(
            showDialog = showGitHubUpdateDialog,
            currentVersion = BuildConfig.VERSION_NAME,
            repoName = githubRepoName,
            checkState = githubCheckState,
            downloadState = githubDownloadState,
            onDismiss = viewModel::dismissGitHubUpdateDialog,
            onCheckUpdate = viewModel::checkGitHubUpdates,
            onSaveRepo = viewModel::setGitHubRepo,
            onDownloadAndInstall = viewModel::downloadAndInstallUpdate,
            onInstallApk = viewModel::installDownloadedApk
        )
    }
}
