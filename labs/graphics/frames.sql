-- 정준영 · 2026-12-21
-- 디스플레이와 구분해 앱의 완료된 FrameTimeline 구간만 집계한다.
SELECT count(*) AS frames,
       sum(a.jank_type LIKE '%App Deadline Missed%') AS missed,
       sum(a.jank_type = 'None') AS no_jank
FROM actual_frame_timeline_slice a
JOIN process p USING (upid)
WHERE p.name = 'org.androidatlas.frame' AND a.dur > 0;

SELECT s.name, count(*) AS slices,
       round(sum(s.dur) / 1e6, 3) AS total_ms,
       round(max(s.dur) / 1e6, 3) AS max_ms
FROM slice s
JOIN thread_track tt ON tt.id = s.track_id
JOIN thread t USING (utid)
JOIN process p USING (upid)
WHERE p.name = 'org.androidatlas.frame'
  AND s.name IN ('Compose:recompose', 'Compose:applyChanges', 'MeterCommit')
  AND s.dur >= 0
GROUP BY s.name;

SELECT a.surface_frame_token, a.display_frame_token,
       round((e.ts + e.dur - a.ts) / 1e6, 3) AS expected_end_ms,
       round(a.dur / 1e6, 3) AS actual_end_ms,
       a.jank_type, a.present_type
FROM actual_frame_timeline_slice a
JOIN process p USING (upid)
JOIN expected_frame_timeline_slice e
  ON e.upid = a.upid AND e.surface_frame_token = a.surface_frame_token
WHERE p.name = 'org.androidatlas.frame' AND a.dur > 0 AND e.dur > 0
ORDER BY a.ts;
