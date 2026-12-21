// 정준영 · 2026-12-21
#include "bounds.h"
#include <array>
#include <cassert>
#include <chrono>
#include <cmath>
#include <cstdio>
#include <cstring>

extern "C" int32_t rust_bounds(const float *, size_t, float *);
using Box = std::array<float, 4>;
using Measure = decltype(&atlas_bounds);
const float strokes[] = {184, 180, 226, 222, 296, 140, 540, 395, 620, 395, 620, 300};
const Box both{184, 140, 620, 395}, sun{184, 140, 296, 222};

int invalid_pair() {
    float *sample = new float[1]{184};
    Box out = both;
    int status = rust_bounds(sample, 1, out.data());
    delete[] sample;
    assert(out == both);
    return status;
}

void verify(Measure measure) {
    Box out{};
    assert(measure(strokes, 6, out.data()) == 0 && out == sun);
    assert(measure(strokes, 12, out.data()) == 0 && out == both);
    assert(measure(nullptr, 0, out.data()) == 1 && out == both);
    const float invalid[] = {NAN, 42};
    assert(measure(invalid, 2, out.data()) == 2 && out == both);
    assert(measure(strokes, 1, out.data()) == 2 && out == both);
    assert(measure(nullptr, 2, out.data()) == 2 && out == both);
    assert(measure(strokes, 12, nullptr) == 2);
}

double sample_ns(Measure measure, int count) {
    Box out{};
    int failures = 0;
    using Clock = std::chrono::steady_clock;
    const auto start = Clock::now();
    for (int i = 0; i < count; ++i) failures += measure(strokes, 12, out.data());
    const auto elapsed = Clock::now() - start;
    assert(failures == 0 && out == both);
    return std::chrono::duration<double, std::nano>(elapsed).count() / count;
}

int main(int argc, char **argv) {
    const int status = invalid_pair();
    assert(status == 2);
    if (argc == 2 && !std::strcmp(argv[1], "--invalid")) return status;
    verify(atlas_bounds);
    verify(rust_bounds);
    std::puts("checks passed; ns/call: C++ Rust");
    sample_ns(atlas_bounds, 10000);
    sample_ns(rust_bounds, 10000);
    for (int i = 0; i < 9; ++i) {
        double ns[2];
        for (int j : {i % 2, 1 - i % 2})
            ns[j] = sample_ns(j == 0 ? atlas_bounds : rust_bounds, 100000);
        std::printf("%.2f %.2f\n", ns[0], ns[1]);
    }
}
