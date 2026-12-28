#include "stdio.h"

int main(int argc, char *argv[])
{
    setvbuf(stdout, NULL, _IONBF, 0);
    printf("Hello World!\nMy example service");
    fflush(stdout);
    return 0;
}
