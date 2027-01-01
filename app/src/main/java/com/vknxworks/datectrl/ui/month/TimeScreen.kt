package com.vknxworks.datectrl.ui.month

import com.vknxworks.datectrl.ui.common.CalendarUnreadable
import com.vknxworks.datectrl.ui.common.rememberCalendarRead
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.vknxworks.datectrl.R
import com.vknxworks.datectrl.container
import com.vknxworks.datectrl.data.calendar.Instance
import com.vknxworks.datectrl.data.settings.CalendarView
import com.vknxworks.datectrl.ui.common.asColor
import com.vknxworks.datectrl.ui.common.dateLong
import com.vknxworks.datectrl.ui.common.dayShort
import com.vknxworks.datectrl.ui.common.dayTimes
import com.vknxworks.datectrl.ui.common.firstDay
import com.vknxworks.datectrl.ui.common.monthName
import com.vknxworks.datectrl.ui.common.relativeDay
import com.vknxworks.datectrl.ui.common.rememberToday
import com.vknxworks.datectrl.ui.common.timeText
import com.vknxworks.datectrl.ui.common.weekNumber
import com.vknxworks.datectrl.ui.components.CtrlSquareButton
import com.vknxworks.datectrl.ui.components.LocalBottomClearance
import com.vknxworks.datectrl.ui.components.TabTitle
import com.vknxworks.datectrl.ui.event.QuickAddSheet
import com.vknxworks.datectrl.ui.event.newDraft
import com.vknxworks.datectrl.ui.nav.EditRoute
import com.vknxworks.datectrl.ui.nav.EventRoute
import com.vknxworks.datectrl.ui.nav.LocalNavigator
import com.vknxworks.datectrl.ui.nav.MonthRoute
import com.vknxworks.datectrl.ui.nav.ScrollToTopOnReselect
import com.vknxworks.datectrl.ui.theme.CtrlColors
import com.vknxworks.datectrl.ui.theme.CtrlShapes
import com.vknxworks.datectrl.ui.theme.CtrlType
import com.vknxworks.datectrl.ui.theme.Gutter
import com.vknxworks.datectrl.ui.theme.glassFill
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

private const val TIME_PAGES = 10_001
private const val TIME_CENTER = 5_000

/** Lower than this (a phone on its side), the title, the switch and the buttons share one row, so the hours keep their place. */
private val LOW = 520.dp

/** Month, Week or Day: what the first tab shows. Remembered. */
@Composable
fun ViewSwitch(modifier: Modifier = Modifier) {
    val c = LocalContext.current.container
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Row(modifier.clip(CtrlShapes.Chip).background(glassFill).padding(3.dp).selectableGroup()) {
        CalendarView.entries.forEach { v ->
            val on = settings.view == v
            Box(
                Modifier.weight(1f).heightIn(min = 42.dp).clip(CtrlShapes.Chip).background(if (on) CtrlColors.Accent else androidx.compose.ui.graphics.Color.Transparent)
                    .selectable(selected = on, role = Role.Tab) { scope.launch { c.settings.update { it.copy(view = v) } } }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                // A long word gets smaller instead of ending in "…".
                val style = MaterialTheme.typography.labelLarge
                BasicText(
                    stringResource(v.label), style = style.copy(color = if (on) CtrlColors.OnAccent else CtrlColors.Muted), maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = style.fontSize, stepSize = 0.5.sp),
                )
            }
        }
    }
}

/** A week or a single day with its hours: events stand at their time, next to each other where they overlap. */
@Composable
fun TimeScreen(week: Boolean) {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val selected by c.selectedDay.collectAsStateWithLifecycle()
    val today = rememberToday()
    val span = if (week) 7L else 1L
    val first = firstDay(settings.weekStart)
    /** Where [d]'s page starts. */
    fun startOf(d: LocalDate): LocalDate = if (week) d.minusDays(((d.dayOfWeek.value - first.value + 7) % 7).toLong()) else d
    val base = remember(week, first) { startOf(LocalDate.now()) }
    fun pageOf(d: LocalDate) = (TIME_CENTER + ChronoUnit.DAYS.between(base, startOf(d)) / span).coerceIn(0L, TIME_PAGES - 1L).toInt()
    fun startOfPage(page: Int): LocalDate = base.plusDays((page - TIME_CENTER) * span)
    val pager = rememberPagerState(initialPage = pageOf(selected)) { TIME_PAGES }
    val shown = startOfPage(pager.currentPage)

    // Picking a day turns the page; turning the page picks a day on it (the same weekday in another week).
    LaunchedEffect(selected, base) {
        val target = pageOf(selected)
        if (target != pager.currentPage) { if (kotlin.math.abs(target - pager.currentPage) > 3) pager.scrollToPage(target) else pager.animateScrollToPage(target) }
    }
    LaunchedEffect(pager, base) {
        snapshotFlow { pager.settledPage }.distinctUntilChanged().collect { page ->
            val day = c.selectedDay.value
            val start = startOfPage(page)
            if (startOf(day) != start) c.selectedDay.value = if (week) start.plusDays(ChronoUnit.DAYS.between(startOf(day), day)) else start
        }
    }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var quickAdd by rememberSaveable { mutableStateOf(false) }
    val hour = with(LocalDensity.current) { maxOf(56.dp, 34.sp.toDp()) }
    val scroll = rememberScrollState()
    ScrollToTopOnReselect(MonthRoute, scroll)

    fun newAt(day: LocalDate, minute: Int) {
        val start = day.atTime(LocalTime.of((minute / 60).coerceIn(0, 23), if (minute % 60 >= 30) 30 else 0)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        c.prefill = newDraft(settings, c.calendar.calendars.value, day).copy(start = start, end = start + settings.defaultDuration * 60_000L)
        nav.navigate(EditRoute(prefill = true))
    }

    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding()) {
        val low = maxHeight < LOW
        // Start where the day is: two hours before now, or at seven on other days.
        var placed by rememberSaveable(week) { mutableStateOf(false) }
        val hourPx = with(LocalDensity.current) { hour.toPx() }
        LaunchedEffect(week) {
            if (placed) return@LaunchedEffect
            placed = true
            val from = if (!today.isBefore(shown) && today.isBefore(shown.plusDays(span))) (LocalTime.now().hour - 2).coerceIn(0, 16) else 7
            snapshotFlow { scroll.maxValue }.collect { if (it in 1..<Int.MAX_VALUE) { scroll.scrollTo((from * hourPx).toInt()); throw kotlinx.coroutines.CancellationException() } }
        }
        val title = if (week) weekTitle(shown) else dateLong(shown)
        Column(Modifier.fillMaxSize()) {
            if (!low) TabTitle(
                title,
                label = if (week) stringResource(R.string.week_n, weekNumber(shown.plusDays(3))) else relativeDay(context, shown).uppercase(),
                trailing = {
                    CtrlSquareButton(Icons.Outlined.Today, stringResource(R.string.today), onClick = { c.selectedDay.value = LocalDate.now() })
                    CtrlSquareButton(Icons.Outlined.Bolt, stringResource(R.string.quick_add), onClick = { quickAdd = true })
                    CtrlSquareButton(Icons.Outlined.Add, stringResource(R.string.new_event), onClick = { nav.navigate(EditRoute(day = selected.toEpochDay())) })
                },
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (low) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = CtrlColors.Text, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    ViewSwitch(Modifier.width(240.dp))
                    Spacer(Modifier.width(8.dp))
                    CtrlSquareButton(Icons.Outlined.Today, stringResource(R.string.today), onClick = { c.selectedDay.value = LocalDate.now() }, size = 40.dp, tint = CtrlColors.Muted)
                    Spacer(Modifier.width(8.dp))
                    CtrlSquareButton(Icons.Outlined.Add, stringResource(R.string.new_event), onClick = { nav.navigate(EditRoute(day = selected.toEpochDay())) }, size = 40.dp, tint = CtrlColors.Muted)
                } else {
                    ViewSwitch(Modifier.weight(1f))
                }
                Spacer(Modifier.width(8.dp))
                CtrlSquareButton(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, stringResource(if (week) R.string.previous_week else R.string.previous_day), onClick = { c.selectedDay.value = selected.minusDays(span) }, size = 40.dp, tint = CtrlColors.Muted)
                Spacer(Modifier.width(8.dp))
                CtrlSquareButton(Icons.AutoMirrored.Outlined.KeyboardArrowRight, stringResource(if (week) R.string.next_week else R.string.next_day), onClick = { c.selectedDay.value = selected.plusDays(span) }, size = 40.dp, tint = CtrlColors.Muted)
            }
            HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.Top) { page ->
                TimePage(
                    startOfPage(page), span.toInt(), today, hour, scroll,
                    onDay = { d ->
                        c.selectedDay.value = d
                        scope.launch { c.settings.update { it.copy(view = CalendarView.DAY) } }
                    },
                    onEvent = { e -> nav.navigate(EventRoute(e.eventId, e.begin, e.end)) },
                    onNew = ::newAt,
                )
            }
        }
    }
    if (quickAdd) QuickAddSheet(onDismiss = { quickAdd = false }, day = selected)
}

/** "December 2026", or "December 2026 – January 2027" for a week in two months. */
private fun weekTitle(start: LocalDate): String {
    val end = start.plusDays(6)
    val a = monthName(start.year, start.monthValue)
    return when {
        start.month == end.month -> "$a ${start.year}"
        start.year == end.year -> "$a – ${monthName(end.year, end.monthValue)} ${end.year}"
        else -> "$a ${start.year} – ${monthName(end.year, end.monthValue)} ${end.year}"
    }
}

/** The minute of the day, kept right while the screen shows; read only where the line for "now" is drawn. */
@Composable
private fun rememberMinute(): androidx.compose.runtime.IntState {
    val minute = remember { mutableIntStateOf(LocalTime.now().let { it.hour * 60 + it.minute }) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val now = LocalTime.now()
                minute.intValue = now.hour * 60 + now.minute
                delay(60_000L - now.second * 1000L - now.nano / 1_000_000L + 50L)
            }
        }
    }
    return minute
}

@Composable
private fun TimePage(
    start: LocalDate,
    days: Int,
    today: LocalDate,
    hour: Dp,
    scroll: ScrollState,
    onDay: (LocalDate) -> Unit,
    onEvent: (Instance) -> Unit,
    onNew: (LocalDate, Int) -> Unit,
) {
    val context = LocalContext.current
    val c = context.container
    val version by c.calendar.version.collectAsStateWithLifecycle()
    val read = rememberCalendarRead(start to days, version) { c.calendar.instancesForDays(start, start.plusDays(days - 1L)) }
    val events = read.got.orEmpty()
    val dates = remember(start, days) { List(days) { start.plusDays(it.toLong()) } }
    val above = remember(events, dates) { dates.map { d -> events.filter { DayLayout.fillsDay(it, d) } } }
    val blocks = remember(events, dates) { dates.map { d -> DayLayout.of(events, d) } }
    val hours = with(LocalDensity.current) { 44.sp.toDp().coerceIn(44.dp, 72.dp) }
    val line = CtrlColors.Muted.copy(alpha = 0.22f)
    // The hours and the day names have a fixed place: they grow with the text size only as far as that place allows.
    val hourSize = with(LocalDensity.current) { 10.sp.toDp().coerceAtMost(15.dp).toSp() }
    val nameSize = with(LocalDensity.current) { 10.sp.toDp().coerceAtMost(13.dp).toSp() }

    Column(Modifier.fillMaxWidth().padding(end = Gutter - 4.dp, start = 6.dp)) {
        if (read.failed) CalendarUnreadable(nothingShown = false)
        if (days > 1) {
            Row(Modifier.fillMaxWidth().padding(start = hours)) {
                dates.forEach { d ->
                    Column(
                        Modifier.weight(1f).clip(CtrlShapes.Chip).clickable { onDay(d) }
                            .semantics(mergeDescendants = true) { contentDescription = dateLong(d); selected = d == today }.padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Column(Modifier.clearAndSetSemantics { }, horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(dayShort(d.dayOfWeek).trimEnd('.'), style = CtrlType.Data.copy(fontSize = nameSize), color = if (d == today) CtrlColors.AccentText else CtrlColors.Muted, maxLines = 1, softWrap = false)
                            Text(d.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, color = if (d == today) CtrlColors.AccentText else CtrlColors.Text, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
        if (above.any { it.isNotEmpty() }) {
            // At most three rows in the week view; the day view shows them all.
            val most = if (days > 1) 3 else Int.MAX_VALUE
            Row(Modifier.fillMaxWidth().padding(start = hours, top = 2.dp, bottom = 6.dp)) {
                above.forEachIndexed { i, list ->
                    Column(Modifier.weight(1f).padding(horizontal = 1.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        list.take(if (list.size > most) most - 1 else most).forEach { e -> EventBox(e, dates[i], days > 1, Modifier.fillMaxWidth().heightIn(min = if (days > 1) 22.dp else 40.dp)) { onEvent(e) } }
                        if (list.size > most) {
                            Text("+${list.size - most + 1}", style = CtrlType.Data.copy(fontSize = 10.sp), color = CtrlColors.Muted, textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.fillMaxWidth().clickable { onDay(dates[i]) }.padding(vertical = 3.dp))
                        }
                    }
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().height(hour * 24).drawBehind {
                    val x = hours.toPx()
                    for (h in 0..24) drawLine(line, Offset(x, h * hour.toPx()), Offset(size.width, h * hour.toPx()), 1f)
                    if (days > 1) for (d in 0..days) { val cx = x + (size.width - x) * d / days; drawLine(line, Offset(cx, 0f), Offset(cx, size.height), 1f) }
                },
            ) {
                Box(Modifier.width(hours).height(hour * 24).clearAndSetSemantics { }) {
                    for (h in 1..23) {
                        Text(
                            hourText(context, h), style = CtrlType.Data.copy(fontSize = hourSize), color = CtrlColors.Muted, maxLines = 1, softWrap = false, textAlign = TextAlign.End,
                            modifier = Modifier.width(hours - 6.dp).offset(y = hour * h - 8.dp),
                        )
                    }
                }
                dates.forEachIndexed { i, d -> DayColumn(d, d == today, blocks[i], hour, narrow = days > 1, onEvent, onNew) }
            }
            Spacer(Modifier.height(LocalBottomClearance.current + 24.dp))
        }
    }
}

@Composable
private fun RowScope.DayColumn(day: LocalDate, isToday: Boolean, blocks: List<DayBlock>, hour: Dp, narrow: Boolean, onEvent: (Instance) -> Unit, onNew: (LocalDate, Int) -> Unit) {
    val context = LocalContext.current
    val create by rememberUpdatedState(onNew)
    val hourPx = with(LocalDensity.current) { hour.toPx() }
    BoxWithConstraints(
        Modifier.weight(1f).height(hour * 24).pointerInput(day, hourPx) { detectTapGestures { p -> create(day, (p.y / hourPx * 60).toInt().coerceIn(0, DayLayout.DAY_MINUTES - 1)) } },
    ) {
        if (!narrow) {
            // For TalkBack: each hour can be opened on its own (a tap on the empty grid does the same).
            for (h in 0..23) {
                val at = stringResource(R.string.new_event_at, hourText(context, h))
                Box(Modifier.offset(y = hour * h).fillMaxWidth().height(hour).semantics { contentDescription = at; role = Role.Button; onClickAt { create(day, h * 60) } })
            }
        }
        val width = maxWidth
        blocks.forEach { b ->
            val w = width / b.columns
            EventBox(
                b.event, day, narrow,
                Modifier.offset(x = w * b.column, y = hour * (b.from / 60f)).width(w).height(hour * ((b.to - b.from) / 60f)).padding(horizontal = 1.dp, vertical = 1.dp),
            ) { onEvent(b.event) }
        }
        if (isToday) {
            val minute = rememberMinute()
            val accent = CtrlColors.AccentText
            Box(Modifier.fillMaxWidth().height(hour * 24).drawBehind {
                val y = minute.intValue / 60f * hourPx
                drawLine(accent, Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
                drawCircle(accent, 4.dp.toPx(), Offset(0f, y))
            })
        }
    }
}

private fun androidx.compose.ui.semantics.SemanticsPropertyReceiver.onClickAt(action: () -> Unit) {
    this[androidx.compose.ui.semantics.SemanticsActions.OnClick] = androidx.compose.ui.semantics.AccessibilityAction(null) { action(); true }
}

private var androidx.compose.ui.semantics.SemanticsPropertyReceiver.role: Role
    get() = throw UnsupportedOperationException()
    set(value) { this[androidx.compose.ui.semantics.SemanticsProperties.Role] = value }

/** One event: its colour at the side, on a tint of it. The name is read whole by TalkBack, however little fits. */
@Composable
private fun EventBox(e: Instance, day: LocalDate, narrow: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val context = LocalContext.current
    val color = e.color.asColor()
    val title = e.title.ifBlank { stringResource(R.string.no_title) }
    val times = dayTimes(context, e.begin, e.end, e.allDay, day)
    Box(
        modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(if (narrow) 6.dp else 10.dp)).background(glassFill).background(color.copy(alpha = if (e.declined) 0.12f else 0.32f))
            .drawBehind { drawRect(color.copy(alpha = if (e.declined) 0.4f else 1f), size = size.copy(width = (if (narrow) 2.dp else 4.dp).toPx())) }
            .clickable(onClick = onClick).semantics(mergeDescendants = true) { contentDescription = "$title, $times" },
    ) {
        BoxWithConstraints(Modifier.padding(start = if (narrow) 4.dp else 12.dp, end = 2.dp, top = if (narrow) 1.dp else 4.dp, bottom = 1.dp).clearAndSetSemantics { }) {
            val style = if (narrow) MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 12.sp) else MaterialTheme.typography.titleSmall
            val lineHeight = with(LocalDensity.current) { (if (style.lineHeight.isSp) style.lineHeight else 20.sp).toDp() }
            val lines = if (constraints.hasBoundedHeight) (maxHeight / lineHeight).toInt().coerceAtLeast(1) else 1
            val withTime = !narrow && !e.allDay && lines >= 2
            Column {
                Text(
                    title, style = style, color = if (e.declined) CtrlColors.Muted else CtrlColors.Text, textDecoration = if (e.declined) TextDecoration.LineThrough else null,
                    maxLines = if (withTime) (lines - 1).coerceAtMost(3) else lines.coerceAtMost(8), overflow = if (narrow) TextOverflow.Clip else TextOverflow.Ellipsis,
                )
                if (withTime) {
                    Text(listOf(times, e.location).filter { it.isNotBlank() }.joinToString(" · "), style = CtrlType.Data, color = CtrlColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** "09:00" or "9 AM", following the phone's 24-hour setting. */
private fun hourText(context: android.content.Context, h: Int): String {
    val pattern = if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h a"
    return LocalTime.of(h, 0).format(java.time.format.DateTimeFormatter.ofPattern(pattern, java.util.Locale.getDefault()))
}
