package com.vknxworks.datectrl.ui.common

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vknxworks.datectrl.R
import com.vknxworks.datectrl.data.calendar.readUntilAnswered
import com.vknxworks.datectrl.ui.theme.Gutter
import com.vknxworks.datectrl.ui.components.MessageView
import com.vknxworks.datectrl.ui.components.WarningCard

/**
 * What a page shows from the phone's calendar. [got] is the last answer for [what], null while there is none;
 * [failed]: the calendar can't be read now, and is tried again.
 */
data class CalendarRead<T : Any>(val what: Any?, val got: T?, val failed: Boolean) {
    /** After a read that failed: what was shown for the same thing stays, what belongs to another day doesn't. */
    fun failedFor(what: Any?): CalendarRead<T> = CalendarRead(what, if (this.what == what) got else null, true)
}

/** Reads [what] from the phone's calendar, again when one of [again] changes, and by itself while it can't be read. */
@Composable
fun <T : Any> rememberCalendarRead(what: Any?, vararg again: Any?, read: suspend () -> T?): CalendarRead<T> {
    val state by produceState(CalendarRead<T>(what, null, false), what, *again) {
        val answer = readUntilAnswered(failed = { value = value.failedFor(what) }, read = read)
        if (answer != null) value = CalendarRead(what, answer, false)
    }
    return state
}

/** Says that the calendar can't be read: in the place of the events when there are none to show, above them otherwise. */
@Composable
fun CalendarUnreadable(nothingShown: Boolean) {
    if (nothingShown) {
        MessageView(
            Icons.Outlined.EventBusy, stringResource(R.string.calendar_unreadable), stringResource(R.string.calendar_unreadable_body),
            modifier = Modifier.heightIn(min = 180.dp),
        )
    } else {
        WarningCard(stringResource(R.string.calendar_unreadable), Icons.Outlined.EventBusy, Modifier.padding(horizontal = Gutter, vertical = 4.dp))
    }
}
