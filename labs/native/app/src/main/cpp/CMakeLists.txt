# 정준영 · 2026-12-21
cmake_minimum_required(VERSION 3.22.1)
project(ink LANGUAGES CXX)
add_library(ink SHARED bounds.cpp bridge.cpp)
target_compile_features(ink PRIVATE cxx_std_17)
target_compile_options(ink PRIVATE -Wall -Wextra -Werror)
