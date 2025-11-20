package com.copsiitbhu.quidgametasks_android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.copsiitbhu.quidgametasks_android.DoDenyDeepLinkHandler
import com.copsiitbhu.quidgametasks_android.ui.components.TaskAlertDialog
import com.copsiitbhu.quidgametasks_android.ui.components.TaskItemCard
import com.copsiitbhu.quidgametasks_android.ui.screens.AddTaskDialog
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors
import com.copsiitbhu.quidgametasks_android.utils.SoundPlayer
import com.copsiitbhu.quidgametasks_android.vm.TaskViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(viewModel: TaskViewModel = viewModel(), onOpenStats: () -> Unit = {}) {
    // Tab state: 0 = Active, 1 = Completed, 2 = Eliminated
    var selectedTab by remember { mutableStateOf(0) }
    val tasks by viewModel.tasks.collectAsState()
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    // Task currently requested by deep-link Do/Deny modal
    val currentDoDenyTask = remember {
        mutableStateOf<com.copsiitbhu.quidgametasks_android.data.model.Task?>(null)
    }

    val ctx = LocalContext.current

    // handle deep link
    LaunchedEffect(Unit) {
        while (true) {
            val id = DoDenyDeepLinkHandler.showTaskId
            if (!id.isNullOrBlank()) {
                DoDenyDeepLinkHandler.showTaskId = null
                val task = viewModel.getTaskById(id)
                if (task != null) {
                    // show modal
                    scope.launch {
                        currentDoDenyTask.value = task
                    }
                }
            }
            delay(300L)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "THE  TASK  GAME",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = AppColors.white
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                colors = topAppBarColors(
                    containerColor = AppColors.background,
                    scrolledContainerColor = AppColors.background
                )
            )
        },
        bottomBar = {
            // custom bottom bar to exactly match dark bar with small uppercase labels
            Surface(
                color = AppColors.background,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { /* tasks tab selected already */ }) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Tasks",
                                tint = AppColors.hotPink
                            )
                        }
                        Text("TASKS", style = MaterialTheme.typography.labelLarge, color = AppColors.hotPink)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = onOpenStats) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Stats",
                                tint = Color(0xFF707070)
                            )
                        }
                        Text("STATS", style = MaterialTheme.typography.labelLarge, color = Color(0xFF707070))
                    }
                }
            }
        },
        floatingActionButton = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                ExtendedFloatingActionButton(
                    content = { Text("+ NEW TASK", style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp)) },
                    onClick = { if (!showAdd) showAdd = true }, // disable while dialog open
                    containerColor = AppColors.hotPink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = MaterialTheme.shapes.large
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(AppColors.background)
        ) {
            // Tab row mimic: top thin pink divider + uppercase small tab labels centered
            Divider(color = AppColors.hotPink, thickness = 2.dp)
            Spacer(Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = AppColors.background,
                indicator = { tabPositions ->
                    // custom thin pink indicator
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .height(3.dp)
                            .background(AppColors.hotPink)
                    )
                }
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("ACTIVE", modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp), style = MaterialTheme.typography.labelLarge, color = if (selectedTab == 0) AppColors.white else Color(0xFF777777))
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("COMPLETED", modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp), style = MaterialTheme.typography.labelLarge, color = if (selectedTab == 1) AppColors.white else Color(0xFF777777))
                }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                    Text("ELIMINATED", modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp), style = MaterialTheme.typography.labelLarge, color = if (selectedTab == 2) AppColors.white else Color(0xFF777777))
                }
            }

            Spacer(Modifier.height(8.dp))

            // filter list based on selectedTab
            val filtered = when (selectedTab) {
                0 -> tasks.filter { it.status == "active" || it.status == "in_progress" }
                1 -> tasks.filter { it.status == "completed" }
                else -> tasks.filter { it.status == "eliminated" }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(text = "No tasks", color = Color(0xFF777777), style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    items(filtered) { t ->
                        // TaskItemCard now expects (task, onFinish: (Task)->Unit, onClick: ((Task)->Unit)? = null)
                        TaskItemCard(
                            task = t,
                            onFinish = { task ->
                                // finish a running task (calls ViewModel complete
                                viewModel.complete(task)
                                SoundPlayer.playComplete(ctx)
                            },
                            onClick = { task ->
                                // optional: start Do (mark in_progress) when user taps the card — keep or remove as desired
                                viewModel.startDo(task)
                            }
                        )
                    }

                    // spacing so FAB doesn't overlap the last item
                    item { Spacer(modifier = Modifier.height(96.dp)) }
                }
            }
        }

        // show AddTaskDialog when FAB clicked
        if (showAdd) {
            AddTaskDialog(onAdd = { title, desc, deadline ->
                viewModel.addTask(title, desc, deadline)
                showAdd = false
            }, onDismiss = { showAdd = false })
        }
    }

    // show Do/Deny alert if deep link set
    currentDoDenyTask.value?.let { task ->
        TaskAlertDialog(
            task = task,
            percentElapsed = task.lastReminderPercent, // implement function or pass percent from notification
            onDo = { t ->
                // ensure UI state cleared, then call ViewModel
                currentDoDenyTask.value = null
                viewModel.startDo(t)
            },
            onDeny = { t ->
                currentDoDenyTask.value = null
                viewModel.deny(t)
            }
        )
    }
}
