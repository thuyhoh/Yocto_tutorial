#include <stdio.h>

extern int add(int a, int b);
extern int sub_num(int a, int b);

int main(void) {
    int a = 55, b = 9;
    printf("Addition: %d\n", add_num(a, b));
    printf("Subtraction: %d\n", sub_num(a, b));
    return 0;
}