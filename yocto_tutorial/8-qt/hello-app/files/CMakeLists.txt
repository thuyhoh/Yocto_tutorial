cmake_minimum_required(VERSION 3.16)
project(my_qt_app LANGUAGES CXX)

find_package(Qt5 REQUIRED COMPONENTS Core Gui Quick)
add_executable(my_qt_app main.cpp qml.qrc)
target_link_libraries(my_qt_app PRIVATE Qt5::Core Qt5::Gui Qt5::Quick)

