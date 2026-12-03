/* The program's entry point, which MinGW's or Microsoft's C runtime would otherwise provide. */
#include <windows.h>
int wWinMain(HINSTANCE, HINSTANCE, PWSTR, int);
void start(void) { ExitProcess((UINT) wWinMain(NULL, NULL, NULL, 0)); }
