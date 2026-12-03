/* msvcrt.dll's part of <stdio.h>, <stdlib.h> and <string.h> that launcher.c uses. */
#include <windows.h>
typedef struct _iobuf FILE;
__declspec(dllimport) FILE *_wfopen(const wchar_t *, const wchar_t *);
__declspec(dllimport) char *fgets(char *, int, FILE *);
__declspec(dllimport) int fclose(FILE *);
__declspec(dllimport) int _snwprintf(wchar_t *, size_t, const wchar_t *, ...);
__declspec(dllimport) long strtol(const char *, char **, int);
__declspec(dllimport) size_t strlen(const char *);
__declspec(dllimport) int strncmp(const char *, const char *, size_t);
