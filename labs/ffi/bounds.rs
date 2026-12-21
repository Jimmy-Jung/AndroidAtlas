// 정준영 · 2026-12-21
/// # Safety
/// Nonempty input must contain count initialized floats in one allocation.
/// The caller retains both buffers and reserves four writable floats for out.
/// No concurrent mutation is permitted while the function reads the input.
#[unsafe(no_mangle)]
pub unsafe extern "C" fn rust_bounds(xy: *const f32, count: usize, out: *mut f32) -> i32 {
    if out.is_null() || count % 2 != 0 || count > isize::MAX as usize / size_of::<f32>() {
        return 2;
    }
    if count == 0 {
        return 1;
    }
    if xy.is_null() {
        return 2;
    }
    let points = unsafe { std::slice::from_raw_parts(xy, count) };
    let mut rect = [points[0], points[1], points[0], points[1]];
    for pair in points.chunks_exact(2) {
        let (x, y) = (pair[0], pair[1]);
        if !x.is_finite() || !y.is_finite() {
            return 2;
        }
        rect[0] = rect[0].min(x);
        rect[1] = rect[1].min(y);
        rect[2] = rect[2].max(x);
        rect[3] = rect[3].max(y);
    }
    unsafe { std::ptr::copy_nonoverlapping(rect.as_ptr(), out, 4) };
    0
}
