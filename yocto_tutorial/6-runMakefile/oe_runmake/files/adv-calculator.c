#include <stdio.h>

extern int add (int a, int b);
extern int sub (int a, int b);
extern int multi (int a, int b);

int main(void)
{
    printf("12+30=%d", add(12,30));
    printf("12-30=%d", sub(12,30));
    printf("12*30=%d", multi(12,30));
}