QT += widgets
CONFIG += c++17

TARGET = hello-qt
TEMPLATE = app

SOURCES += \
    main.cpp

target.path = /usr/bin
INSTALLS += target
