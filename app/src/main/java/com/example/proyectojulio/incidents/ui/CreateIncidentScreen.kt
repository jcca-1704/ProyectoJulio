package com.example.proyectojulio.incidents.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectojulio.R
import com.example.proyectojulio.incidents.entities.IncidentCategory
import com.example.proyectojulio.incidents.entities.IncidentSeverity
import com.example.proyectojulio.incidents.viewmodels.IncidentsViewModel
import com.example.proyectojulio.weather.repositories.WeatherAndLocationRepository

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateIncidentScreen(
    viewModel: IncidentsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var reporterName by rememberSaveable { mutableStateOf("") }
    var latitudeText by rememberSaveable { mutableStateOf(WeatherAndLocationRepository.DEFAULT_LAT.toString()) }
    var longitudeText by rememberSaveable { mutableStateOf(WeatherAndLocationRepository.DEFAULT_LON.toString()) }
    var selectedCategory by rememberSaveable { mutableStateOf(IncidentCategory.POTHOLE) }
    var selectedSeverity by rememberSaveable { mutableStateOf(IncidentSeverity.MEDIUM) }
    var showValidationError by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.resolvedAddressSuggestion) {
        state.resolvedAddressSuggestion?.let { suggestion ->
            address = suggestion
            viewModel.clearResolvedAddressSuggestion()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.create_report_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    showValidationError = false
                },
                label = { Text(stringResource(R.string.field_title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    showValidationError = false
                },
                label = { Text(stringResource(R.string.field_description)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp)
            )

            Text(
                text = stringResource(R.string.field_category),
                style = MaterialTheme.typography.titleMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IncidentCategory.entries.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon(),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(stringResource(category.labelRes())) }
                    )
                }
            }

            Text(
                text = stringResource(R.string.field_severity),
                style = MaterialTheme.typography.titleMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IncidentSeverity.entries.forEach { severity ->
                    FilterChip(
                        selected = selectedSeverity == severity,
                        onClick = { selectedSeverity = severity },
                        label = { Text(stringResource(severity.labelRes())) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = latitudeText,
                    onValueChange = { latitudeText = it },
                    label = { Text(stringResource(R.string.field_latitude)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = longitudeText,
                    onValueChange = { longitudeText = it },
                    label = { Text(stringResource(R.string.field_longitude)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedButton(
                onClick = {
                    val lat = latitudeText.toDoubleOrNull() ?: WeatherAndLocationRepository.DEFAULT_LAT
                    val lon = longitudeText.toDoubleOrNull() ?: WeatherAndLocationRepository.DEFAULT_LON
                    viewModel.resolveAddressFromCoordinates(lat, lon)
                },
                enabled = !state.isGeocodingAddress,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isGeocodingAddress) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null)
                }
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.action_geocode))
            }

            OutlinedTextField(
                value = address,
                onValueChange = {
                    address = it
                    showValidationError = false
                },
                label = { Text(stringResource(R.string.field_address)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = reporterName,
                onValueChange = { reporterName = it },
                label = { Text(stringResource(R.string.field_reporter)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            if (showValidationError) {
                Text(
                    text = stringResource(R.string.validation_required),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    if (title.isBlank() || description.isBlank() || address.isBlank()) {
                        showValidationError = true
                    } else {
                        viewModel.createIncident(
                            title = title,
                            description = description,
                            category = selectedCategory,
                            severity = selectedSeverity,
                            address = address,
                            latitude = latitudeText.toDoubleOrNull() ?: WeatherAndLocationRepository.DEFAULT_LAT,
                            longitude = longitudeText.toDoubleOrNull() ?: WeatherAndLocationRepository.DEFAULT_LON,
                            reporterName = reporterName,
                            onCreated = { onNavigateBack() }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.action_submit_report))
            }
        }
    }
}
