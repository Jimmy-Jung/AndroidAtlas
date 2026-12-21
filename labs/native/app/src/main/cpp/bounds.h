// 정준영 · 2026-12-21
#pragma once
#include <stdint.h>
#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

// count는 좌표 성분 수입니다. out은 호출자가 준비한 float 네 칸입니다.
// 성공 0, 빈 입력 1, 잘못된 입력 2. 성공할 때만 out을 씁니다.
int32_t atlas_bounds(const float *xy, size_t count, float *out);

#ifdef __cplusplus
}
#endif
