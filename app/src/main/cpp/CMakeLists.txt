cmake_minimum_required(VERSION 3.22.1)
project(fahmllm_jni LANGUAGES C CXX)

set(CMAKE_C_STANDARD 11)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Path to llama.cpp checkout at repository root (fetched in CI or cloned locally).
set(LLAMA_CPP_DIR "${CMAKE_CURRENT_LIST_DIR}/../../../../llama.cpp")
if(NOT EXISTS "${LLAMA_CPP_DIR}/CMakeLists.txt")
    message(FATAL_ERROR "llama.cpp not found at ${LLAMA_CPP_DIR}. Clone https://github.com/ggml-org/llama.cpp into repository root.")
endif()

add_subdirectory("${LLAMA_CPP_DIR}" "${CMAKE_BINARY_DIR}/llama.cpp")

add_library(fahmllm_jni SHARED fahmllm_jni.cpp)

target_include_directories(fahmllm_jni PRIVATE
    "${LLAMA_CPP_DIR}/include"
    "${LLAMA_CPP_DIR}/ggml/include"
)

# Enforce 16 KB ELF page alignment for Android 15/16 devices (e.g., Snapdragon 8 Gen 5).
target_link_options(fahmllm_jni PRIVATE "-Wl,-z,max-page-size=16384")

target_link_libraries(fahmllm_jni PRIVATE
    llama
    android
    log
)
