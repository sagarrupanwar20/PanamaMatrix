#include <math.h>
#include <stddef.h>

__declspec(dllexport) void apply_exp(double *values, size_t count) {
    for (size_t i = 0; i < count; i++) {
        values[i] = exp(values[i]);
    }
}