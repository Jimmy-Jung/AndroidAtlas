// 정준영 · 2026-12-21
#include "bounds.h"
#include <algorithm>
#include <cmath>

extern "C" int32_t atlas_bounds(const float *xy, size_t count, float *out) {
    if (!out || count % 2 != 0 || (count && !xy)) return 2;
    if (!count) return 1;
    float left = xy[0], right = xy[0], top = xy[1], bottom = xy[1];
    for (size_t i = 0; i < count; i += 2) {
        const float x = xy[i], y = xy[i + 1];
        if (!std::isfinite(x) || !std::isfinite(y)) return 2;
        left = std::min(left, x);
        top = std::min(top, y);
        right = std::max(right, x);
        bottom = std::max(bottom, y);
    }
    out[0] = left;
    out[1] = top;
    out[2] = right;
    out[3] = bottom;
    return 0;
}
