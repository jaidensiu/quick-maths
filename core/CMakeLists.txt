cmake_minimum_required(VERSION 3.22.1)
project(quickmaths_audio LANGUAGES C CXX)

include(FetchContent)
if(POLICY CMP0135)
    cmake_policy(SET CMP0135 NEW)
endif()
# Use the upstream 0.11.26 commit. Only its library sources are needed.
FetchContent_Declare(miniaudio
    URL https://codeload.github.com/mackron/miniaudio/tar.gz/877ea4a7c2601c7b0f2a44e83dfac42e6470fea6
    DOWNLOAD_NAME miniaudio-0.11.26.tar.gz
    TLS_VERIFY TRUE
    TIMEOUT 60
    SOURCE_SUBDIR quickmaths-unused
)
FetchContent_MakeAvailable(miniaudio)

# Embed the three small WAVs so Android and iOS use the same assets.
set(asset_header "${CMAKE_CURRENT_BINARY_DIR}/SoundAssets.inc")
set(asset_source "")
foreach(sound IN ITEMS tick correct pencil)
    set(wave "${CMAKE_CURRENT_SOURCE_DIR}/assets/${sound}.wav")
    set_property(DIRECTORY APPEND PROPERTY CMAKE_CONFIGURE_DEPENDS "${wave}")
    file(READ "${wave}" bytes HEX)
    string(REGEX REPLACE "(..)" "0x\\1,\n" bytes "${bytes}")
    string(APPEND asset_source "constexpr unsigned char ${sound}Wave[] = {\n${bytes}};\n")
endforeach()
file(CONFIGURE OUTPUT "${asset_header}" CONTENT "${asset_source}" @ONLY)

if(ANDROID)
    add_library(quickmaths_audio SHARED src/AndroidAudioJni.cpp)
    target_link_libraries(quickmaths_audio PRIVATE atomic dl m)
elseif(CMAKE_SYSTEM_NAME STREQUAL "iOS")
    enable_language(OBJC)
    set_source_files_properties("${miniaudio_SOURCE_DIR}/miniaudio.c" PROPERTIES LANGUAGE OBJC)
    add_library(quickmaths_audio STATIC)
    target_compile_definitions(quickmaths_audio PRIVATE QUICKMATHS_IOS)
else()
    message(FATAL_ERROR "Quick Maths audio supports Android and iOS")
endif()

target_sources(quickmaths_audio PRIVATE src/AudioEngine.cpp "${miniaudio_SOURCE_DIR}/miniaudio.c")
target_include_directories(quickmaths_audio PRIVATE include "${miniaudio_SOURCE_DIR}" "${CMAKE_CURRENT_BINARY_DIR}")
target_compile_features(quickmaths_audio PRIVATE cxx_std_17)
target_compile_definitions(quickmaths_audio PRIVATE MA_NO_NULL MA_NO_FLAC MA_NO_MP3 MA_NO_ENCODING)
set_target_properties(quickmaths_audio PROPERTIES
    C_VISIBILITY_PRESET hidden
    CXX_VISIBILITY_PRESET hidden
    OBJC_VISIBILITY_PRESET hidden
)
