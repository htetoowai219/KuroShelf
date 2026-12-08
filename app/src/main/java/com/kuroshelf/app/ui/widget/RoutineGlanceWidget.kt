package com.kuroshelf.app.ui.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider as DayNightColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.kuroshelf.app.KuroShelfApp
import com.kuroshelf.app.MainActivity
import com.kuroshelf.app.R
import com.kuroshelf.app.domain.DaySchedule
import com.kuroshelf.app.domain.ReminderTimeCalculator
import com.kuroshelf.app.domain.RoutineLogic
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.domain.model.ThemeMode
import com.kuroshelf.app.ui.navigation.AppIntentExtras
import com.kuroshelf.app.ui.navigation.KuroTab
import com.kuroshelf.app.ui.theme.DarkKuroPalette
import com.kuroshelf.app.ui.theme.LightKuroPalette
import java.time.LocalDate
import java.time.LocalTime

private val OVERRIDE_PERIOD_KEY = stringPreferencesKey("override_period")
private val OVERRIDE_DATE_KEY = stringPreferencesKey("override_date")

private val STEP_ID_PARAM = ActionParameters.Key<Long>("step_id")
private val TARGET_PERIOD_PARAM = ActionParameters.Key<String>("target_period")

private data class WidgetStepItem(
    val id: Long,
    val title: String,
    val linkedProductName: String?,
    val isCheckedToday: Boolean
)

private fun widgetColor(
    themeMode: ThemeMode,
    light: Color,
    dark: Color
): ColorProvider = when (themeMode) {
    ThemeMode.SYSTEM -> DayNightColorProvider(day = light, night = dark)
    ThemeMode.LIGHT -> ColorProvider(light)
    ThemeMode.DARK -> ColorProvider(dark)
}

object WidgetUpdater {
    suspend fun refreshAll(context: Context) {
        RoutineGlanceWidget().updateAll(context.applicationContext)
    }
}

class RoutineGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RoutineGlanceWidget()
}

class RoutineGlanceWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as KuroShelfApp).container
        val repository = container.repository
        val themeMode = container.appearancePreferences.getThemeModeSnapshot()
        val today = LocalDate.now()
        val defaultPeriod = ReminderTimeCalculator.defaultWidgetPeriod(LocalTime.now())

        val productsById = repository.getShelfProductsSnapshot().associateBy { it.id }
        val periodSnapshots = RoutinePeriod.entries.associateWith { period ->
            repository.getRoutineStepsSnapshot(period)
        }
        val stepsByPeriod: Map<RoutinePeriod, List<WidgetStepItem>> = periodSnapshots.mapValues { (_, allSteps) ->
            allSteps
                .filter { DaySchedule.isScheduledOn(it.activeDaysMask, today.dayOfWeek) }
                .map { step ->
                    WidgetStepItem(
                        id = step.id,
                        title = step.title,
                        linkedProductName = step.linkedProductId?.let { productsById[it]?.name },
                        isCheckedToday = RoutineLogic.isCheckedToday(step.lastCheckedDate, today)
                    )
                }
        }
        val hasOffDayStepsByPeriod: Map<RoutinePeriod, Boolean> = periodSnapshots.mapValues { (period, allSteps) ->
            allSteps.isNotEmpty() && stepsByPeriod[period].orEmpty().isEmpty()
        }

        provideContent {
            val prefs = currentState<Preferences>()
            val overrideDate = prefs[OVERRIDE_DATE_KEY]
            val overridePeriodName = prefs[OVERRIDE_PERIOD_KEY]
            val activePeriod = if (overrideDate == today.toString()) {
                RoutinePeriod.entries.firstOrNull { it.name == overridePeriodName } ?: defaultPeriod
            } else {
                defaultPeriod
            }

            val steps = stepsByPeriod[activePeriod].orEmpty()
            val hasOffDaySteps = hasOffDayStepsByPeriod[activePeriod] == true
            RoutineWidgetContent(
                context = context,
                themeMode = themeMode,
                activePeriod = activePeriod,
                steps = steps,
                hasOffDaySteps = hasOffDaySteps
            )
        }
    }
}

@Composable
private fun RoutineWidgetContent(
    context: Context,
    themeMode: ThemeMode,
    activePeriod: RoutinePeriod,
    steps: List<WidgetStepItem>,
    hasOffDaySteps: Boolean
) {
    val completedCount = steps.count { it.isCheckedToday }
    val totalCount = steps.size
    val allDone = totalCount > 0 && completedCount == totalCount

    val openRoutinesIntent = Intent(context, MainActivity::class.java).apply {
        putExtra(AppIntentExtras.EXTRA_TARGET_TAB, KuroTab.ROUTINES.route)
        putExtra(AppIntentExtras.EXTRA_ROUTINE_PERIOD, activePeriod.name)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(widgetColor(themeMode, LightKuroPalette.background, DarkKuroPalette.background))
            .cornerRadius(20.dp)
            .padding(12.dp)
    ) {
        // Header: Cat mark + Title + Progress badge + AM/PM toggle
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(openRoutinesIntent)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_kuro_notification),
                    contentDescription = "KuroShelf",
                    colorFilter = ColorFilter.tint(
                        widgetColor(themeMode, LightKuroPalette.kuroBlack, DarkKuroPalette.primary)
                    ),
                    modifier = GlanceModifier.size(20.dp)
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = "KuroShelf",
                    style = TextStyle(
                        color = widgetColor(themeMode, LightKuroPalette.textPrimary, DarkKuroPalette.textPrimary),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (totalCount > 0) {
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Box(
                        modifier = GlanceModifier
                            .background(
                                if (allDone) {
                                    widgetColor(themeMode, LightKuroPalette.statusActiveBg, DarkKuroPalette.statusActiveBg)
                                } else {
                                    widgetColor(themeMode, LightKuroPalette.surfaceContainerLow, DarkKuroPalette.surfaceContainerLow)
                                }
                            )
                            .cornerRadius(99.dp)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (allDone) "Done" else "$completedCount/$totalCount",
                            style = TextStyle(
                                color = if (allDone) {
                                    widgetColor(themeMode, LightKuroPalette.statusActiveText, DarkKuroPalette.statusActiveText)
                                } else {
                                    widgetColor(themeMode, LightKuroPalette.primary, DarkKuroPalette.primary)
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            // AM | PM segmented pill
            Row(
                modifier = GlanceModifier
                    .background(widgetColor(themeMode, LightKuroPalette.surfaceContainerHigh, DarkKuroPalette.surfaceContainerHigh))
                    .cornerRadius(99.dp)
                    .padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoutinePeriod.entries.forEach { period ->
                    val selected = period == activePeriod
                    Box(
                        modifier = GlanceModifier
                            .background(
                                if (selected) {
                                    widgetColor(themeMode, LightKuroPalette.primary, DarkKuroPalette.primary)
                                } else {
                                    widgetColor(themeMode, LightKuroPalette.surfaceContainerHigh, DarkKuroPalette.surfaceContainerHigh)
                                }
                            )
                            .cornerRadius(99.dp)
                            .clickable(
                                actionRunCallback<SwitchWidgetPeriodAction>(
                                    actionParametersOf(TARGET_PERIOD_PARAM to period.name)
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.displayName,
                            style = TextStyle(
                                color = if (selected) {
                                    widgetColor(themeMode, LightKuroPalette.onPrimary, DarkKuroPalette.onPrimary)
                                } else {
                                    widgetColor(themeMode, LightKuroPalette.textSecondary, DarkKuroPalette.textSecondary)
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        if (steps.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(widgetColor(themeMode, LightKuroPalette.surfaceContainerLowest, DarkKuroPalette.surfaceContainerLowest))
                    .cornerRadius(12.dp)
                    .clickable(actionStartActivity(openRoutinesIntent))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (hasOffDaySteps) {
                        "No ${activePeriod.displayName} steps for today — tap to view"
                    } else {
                        "No ${activePeriod.displayName} steps yet — tap to add"
                    },
                    style = TextStyle(
                        color = widgetColor(themeMode, LightKuroPalette.textSecondary, DarkKuroPalette.textSecondary),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(steps, itemId = { it.id }) { step ->
                    Column(modifier = GlanceModifier.fillMaxWidth()) {
                        WidgetStepRow(step = step, themeMode = themeMode)
                        Spacer(modifier = GlanceModifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetStepRow(
    step: WidgetStepItem,
    themeMode: ThemeMode
) {
    val checked = step.isCheckedToday
    val rowBg = if (checked) {
        widgetColor(themeMode, LightKuroPalette.surfaceContainerLow, DarkKuroPalette.surfaceContainerLow)
    } else {
        widgetColor(themeMode, LightKuroPalette.surfaceContainerLowest, DarkKuroPalette.surfaceContainerLowest)
    }

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(rowBg)
            .cornerRadius(12.dp)
            .clickable(
                actionRunCallback<ToggleRoutineStepAction>(
                    actionParametersOf(STEP_ID_PARAM to step.id)
                )
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(22.dp)
                .background(
                    if (checked) {
                        widgetColor(themeMode, LightKuroPalette.primary, DarkKuroPalette.primary)
                    } else {
                        widgetColor(themeMode, LightKuroPalette.outline, DarkKuroPalette.outline)
                    }
                )
                .cornerRadius(99.dp),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text(
                    text = "✓",
                    style = TextStyle(
                        color = widgetColor(themeMode, LightKuroPalette.onPrimary, DarkKuroPalette.onPrimary),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            } else {
                Box(
                    modifier = GlanceModifier
                        .size(18.dp)
                        .background(widgetColor(themeMode, LightKuroPalette.surfaceContainerLowest, DarkKuroPalette.surfaceContainerLowest))
                        .cornerRadius(99.dp)
                ) {}
            }
        }

        Spacer(modifier = GlanceModifier.width(10.dp))

        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = step.title,
                maxLines = 1,
                style = TextStyle(
                    color = if (checked) {
                        widgetColor(themeMode, LightKuroPalette.textSecondary, DarkKuroPalette.textSecondary)
                    } else {
                        widgetColor(themeMode, LightKuroPalette.textPrimary, DarkKuroPalette.textPrimary)
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                )
            )
            if (!step.linkedProductName.isNullOrBlank()) {
                Text(
                    text = step.linkedProductName,
                    maxLines = 1,
                    style = TextStyle(
                        color = widgetColor(themeMode, LightKuroPalette.secondary, DarkKuroPalette.secondary),
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}

class ToggleRoutineStepAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val stepId = parameters[STEP_ID_PARAM] ?: return
        val repository = (context.applicationContext as KuroShelfApp).container.repository
        repository.toggleRoutineStep(stepId)
    }
}

class SwitchWidgetPeriodAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val periodName = parameters[TARGET_PERIOD_PARAM] ?: return
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[OVERRIDE_PERIOD_KEY] = periodName
                this[OVERRIDE_DATE_KEY] = LocalDate.now().toString()
            }
        }
        RoutineGlanceWidget().update(context, glanceId)
    }
}
