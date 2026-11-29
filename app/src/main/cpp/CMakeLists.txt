cmake_minimum_required(VERSION 3.22.1)
project(nxforge_vulkan_probe LANGUAGES CXX)

add_library(nxforge_vulkan_probe SHARED vulkan_probe.cpp)
target_compile_features(nxforge_vulkan_probe PRIVATE cxx_std_17)
target_compile_options(nxforge_vulkan_probe PRIVATE -Wall -Wextra)

find_library(VULKAN_LIB vulkan)
if(NOT VULKAN_LIB)
    message(FATAL_ERROR "Android Vulkan loader library was not found in the NDK sysroot")
endif()

target_link_libraries(nxforge_vulkan_probe PRIVATE ${VULKAN_LIB})
