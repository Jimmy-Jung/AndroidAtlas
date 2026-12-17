// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun Classroom(
    lecture: Lecture,
    notes: NoteStore,
    desk: QuestionDesk,
    switchTo: (String) -> Unit,
    target: Note?,
    onArrived: () -> Unit,
    review: (Note) -> Unit,
) {
    Text("강의 상세  ·  ID ${lecture.id}", style = MaterialTheme.typography.titleMedium)
    Text(lecture.title, style = MaterialTheme.typography.headlineSmall)
    val player = rememberLecturePlayer(lecture.id)
    LaunchedEffect(target) {
        if (target != null && target.lectureId == lecture.id) {
            player.pauseAt(target.positionMs)
            onArrived()
        }
    }
    VideoPanel(player)
    NotePanel(lecture.id, player, notes, review)
    QuestionPanel(lecture.id, desk, switchTo)
}
