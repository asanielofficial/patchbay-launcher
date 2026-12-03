/*
 * Just enough of the Windows API for launcher.c and resources.rc, for building the .exe with
 * clang and lld where neither MinGW-w64 nor the Windows SDK is installed (see build.sh).
 * x64 only. Anything new that launcher.c uses has to be declared here and in the .def files.
 */
#ifndef NOSDK_WINDOWS_H
#define NOSDK_WINDOWS_H

/* resources.rc */
#define VOS_NT_WINDOWS32 0x00040004L
#define VFT_APP 0x00000001L
#define RT_MANIFEST 24

#ifndef RC_INVOKED
typedef __SIZE_TYPE__ size_t;
typedef __WCHAR_TYPE__ wchar_t;
#define NULL ((void *) 0)

typedef unsigned long DWORD;
typedef unsigned short WORD, LANGID;
typedef unsigned char BYTE;
typedef int BOOL;
typedef unsigned int UINT;
typedef void *HANDLE, *HINSTANCE, *HMODULE, *HWND;
typedef wchar_t *LPWSTR, *PWSTR;
typedef const wchar_t *LPCWSTR;

#define WINAPI
#define TRUE 1
#define FALSE 0
#define INVALID_HANDLE_VALUE ((HANDLE) (long long) -1)
#define INVALID_FILE_ATTRIBUTES ((DWORD) -1)
#define FILE_ATTRIBUTE_DIRECTORY 0x00000010
#define FILE_ATTRIBUTE_NORMAL 0x00000080
#define FILE_APPEND_DATA 0x00000004
#define FILE_SHARE_READ 0x00000001
#define FILE_SHARE_WRITE 0x00000002
#define OPEN_ALWAYS 4
#define STARTF_USESTDHANDLES 0x00000100
#define CREATE_NO_WINDOW 0x08000000
#define MB_OK 0x00000000
#define MB_ICONERROR 0x00000010
#define LANG_GERMAN 0x07
#define LANG_FRENCH 0x0c
#define LANG_POLISH 0x15
#define PRIMARYLANGID(l) ((WORD) (l) & 0x3ff)

typedef struct { DWORD nLength; void *lpSecurityDescriptor; BOOL bInheritHandle; } SECURITY_ATTRIBUTES;
typedef struct {
    DWORD cb;
    LPWSTR lpReserved, lpDesktop, lpTitle;
    DWORD dwX, dwY, dwXSize, dwYSize, dwXCountChars, dwYCountChars, dwFillAttribute, dwFlags;
    WORD wShowWindow, cbReserved2;
    BYTE *lpReserved2;
    HANDLE hStdInput, hStdOutput, hStdError;
} STARTUPINFOW;
typedef struct { HANDLE hProcess, hThread; DWORD dwProcessId, dwThreadId; } PROCESS_INFORMATION;

/* the sizes Windows expects on x64 */
_Static_assert(sizeof(DWORD) == 4 && sizeof(wchar_t) == 2, "basic types");
_Static_assert(sizeof(SECURITY_ATTRIBUTES) == 24, "SECURITY_ATTRIBUTES");
_Static_assert(sizeof(STARTUPINFOW) == 104, "STARTUPINFOW");
_Static_assert(sizeof(PROCESS_INFORMATION) == 24, "PROCESS_INFORMATION");

#define IMPORT __declspec(dllimport)
IMPORT DWORD GetFileAttributesW(LPCWSTR);
IMPORT LANGID GetUserDefaultUILanguage(void);
IMPORT DWORD GetEnvironmentVariableW(LPCWSTR, LPWSTR, DWORD);
IMPORT BOOL CreateDirectoryW(LPCWSTR, SECURITY_ATTRIBUTES *);
IMPORT HANDLE CreateFileW(LPCWSTR, DWORD, DWORD, SECURITY_ATTRIBUTES *, DWORD, DWORD, HANDLE);
IMPORT DWORD GetModuleFileNameW(HMODULE, LPWSTR, DWORD);
IMPORT BOOL CreateProcessW(LPCWSTR, LPWSTR, SECURITY_ATTRIBUTES *, SECURITY_ATTRIBUTES *, BOOL, DWORD, void *,
                           LPCWSTR, STARTUPINFOW *, PROCESS_INFORMATION *);
IMPORT DWORD GetLastError(void);
IMPORT BOOL CloseHandle(HANDLE);
IMPORT __declspec(noreturn) void ExitProcess(UINT);
IMPORT int MessageBoxW(HWND, LPCWSTR, LPCWSTR, UINT);

void *memset(void *, int, size_t);
#define ZeroMemory(p, n) memset((p), 0, (n))
#endif
#endif
