// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun Classroom(lecture: Lecture) {
    Text("강의 상세  ·  ID ${lecture.id}", style = MaterialTheme.typography.titleMedium)
    Text(lecture.title, style = MaterialTheme.typography.headlineSmall)
    val player = rememberLecturePlayer(lecture.id)
    VideoPanel(player)
}
