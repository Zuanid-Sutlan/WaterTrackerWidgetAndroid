package com.example.watertrackerwidgetandroid.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.watertrackerwidgetandroid.R

private val WATER_COUNT_KEY = intPreferencesKey("water_count")

object WaterTrackerWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WaterTrackerWidgetContent()
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WaterTrackerWidgetContent() {
    val prefs = currentState<Preferences>()
    val count = prefs[WATER_COUNT_KEY] ?: 0

    Column(
        modifier = GlanceModifier.fillMaxWidth().padding(14.dp)
            .background(GlanceTheme.colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Text(
            text = "Water Tracker",
            style = TextStyle(
                color = GlanceTheme.colors.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(12.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth().background(GlanceTheme.colors.surface)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                modifier = GlanceModifier.padding(10.dp).clickable(actionRunCallback<DecrementWaterAction>()),
                text = "-",
                style = TextStyle(
                    color = GlanceTheme.colors.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                )
            )

            Spacer(modifier = GlanceModifier.width(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "$count",
                    style = TextStyle(
                        color = GlanceTheme.colors.onBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp
                    )
                )

                Spacer(modifier = GlanceModifier.width(4.dp))

                Image(modifier = GlanceModifier.size(42.dp), provider = ImageProvider(R.drawable.ic_water_glass), contentDescription = "water")

            }

            Spacer(modifier = GlanceModifier.width(20.dp))

            Text(
                modifier = GlanceModifier.padding(10.dp).clickable(actionRunCallback<IncrementWaterAction>()),
                text = "+",
                style = TextStyle(
                    color = GlanceTheme.colors.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                )
            )
        }

    }
}

class IncrementWaterAction: ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(
            context = context,
            definition = PreferencesGlanceStateDefinition,
            glanceId = glanceId,
            updateState = { prefs ->
                prefs.toMutablePreferences().apply {
                    this[WATER_COUNT_KEY] = (this[WATER_COUNT_KEY] ?: 0) + 1
                }
            }
        )
        WaterTrackerWidget.update(context, glanceId)
    }

}

class DecrementWaterAction: ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(
            context = context,
            definition = PreferencesGlanceStateDefinition,
            glanceId = glanceId,
            updateState = { prefs ->
                prefs.toMutablePreferences().apply {
                    this[WATER_COUNT_KEY] = (this[WATER_COUNT_KEY] ?: 0) - 1
                }
            }
        )
        WaterTrackerWidget.update(context, glanceId)
    }

}

class WaterTrackerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WaterTrackerWidget
}