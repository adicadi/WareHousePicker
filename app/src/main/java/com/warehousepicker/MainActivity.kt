package com.warehousepicker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.rememberScalingLazyListState
import com.warehousepicker.ui.screens.*
import com.warehousepicker.ui.theme.WearAppTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ExperimentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WearAppTheme {
                val uiState = viewModel.uiState.collectAsState()

                when (uiState.value.currentState) {
                    ExperimentState.SELECT_METHOD -> MethodSelectionScreen(viewModel)
                    ExperimentState.SHOW_TASK -> TaskScreen(viewModel)
                    ExperimentState.NAVIGATING -> NavigationScreen(viewModel)
                    ExperimentState.AT_STATION -> AtStationScreen(viewModel)
                    ExperimentState.ERROR_REPORT -> ErrorReportScreen(viewModel)
                    ExperimentState.SUMMARY -> SummaryScreen(viewModel)
                }
            }
        }
    }
}