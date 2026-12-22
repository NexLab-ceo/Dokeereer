cmake_minimum_required(VERSION 3.20)
project(FlightDeckBridge LANGUAGES CXX)

if(NOT WIN32)
  message(FATAL_ERROR "FlightDeckBridge currently targets Windows X-Plane 11 only.")
endif()
if(NOT DEFINED XPLANE_SDK)
  message(FATAL_ERROR "Set -DXPLANE_SDK to the X-Plane SDK CHeaders directory")
endif()
if(CMAKE_SIZEOF_VOID_P EQUAL 4)
  message(FATAL_ERROR "Build the X-Plane plugin as 64-bit (x64).")
endif()

# Use the tablet's LAN IPv4 address for reliable unicast delivery.
# Leave at 255.255.255.255 to use IPv4 broadcast (may be blocked by Wi-Fi APs).
set(FLIGHTDECK_TABLET_IP "255.255.255.255" CACHE STRING "Tablet IPv4 address")
add_library(FlightDeckBridge SHARED src/plugin.cpp)
target_include_directories(FlightDeckBridge PRIVATE "${XPLANE_SDK}/XPLM" "${CMAKE_CURRENT_SOURCE_DIR}/include")
target_compile_features(FlightDeckBridge PRIVATE cxx_std_17)
target_compile_definitions(FlightDeckBridge PRIVATE FLIGHTDECK_TABLET_IP="${FLIGHTDECK_TABLET_IP}")
target_link_libraries(FlightDeckBridge PRIVATE ws2_32)
set_target_properties(FlightDeckBridge PROPERTIES PREFIX "" SUFFIX ".xpl")
