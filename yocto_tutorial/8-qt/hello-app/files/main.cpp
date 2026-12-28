#include <QApplication>
#include <QLabel>

int main(int argc, char *argv[])
{
    QApplication app(argc, argv);

    QLabel label("Hello World - BeagleBone Black (linuxfb)");
    label.setAlignment(Qt::AlignCenter);
    label.setStyleSheet("font-size: 32px; color: white; background-color: #1e293b;");
    label.resize(800, 480);
    label.show();

    return app.exec();
}
