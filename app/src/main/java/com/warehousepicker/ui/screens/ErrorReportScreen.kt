package com.warehousepicker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text
import com.warehousepicker.ErrorType
import com.warehousepicker.ExperimentViewModel

@Composable
fun ErrorReportScreen(viewModel: ExperimentViewModel) {
    val uiState = viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(8.dp),
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Report Error",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
        )

        Text(
            text = "Station: ${uiState.value.currentStation?.id}",
            fontSize = 10.sp,
            color = Color.Cyan,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        )

        Text(
            text = uiState.value.errorReportMessage,
            fontSize = 10.sp,
            color = Color.Yellow,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        )

        Button(
            onClick = { viewModel.reportError(ErrorType.BROKEN_BOX, context) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
        ) {
            Text(
                "Broken",
                fontSize = 10.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = { viewModel.reportError(ErrorType.MISSING_BOX, context) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
        ) {
            Text(
                "Missing",
                fontSize = 10.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = { viewModel.reportError(ErrorType.WRONG_STATION, context) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
        ) {
            Text(
                "Wrong Stn",
                fontSize = 10.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = { viewModel.continueAfterError(context) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Text(
                "Continue",
                fontSize = 10.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}