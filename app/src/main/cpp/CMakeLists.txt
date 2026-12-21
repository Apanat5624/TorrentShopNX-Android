cmake_minimum_required(VERSION 3.22.1)
project(tsnx_android LANGUAGES C CXX)

add_library(tsnx_android SHARED native_bridge.cpp)
find_library(log-lib log)
target_link_libraries(tsnx_android PRIVATE ${log-lib})
target_compile_features(tsnx_android PRIVATE cxx_std_20)
