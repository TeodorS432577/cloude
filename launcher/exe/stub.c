/*
 * NonClient.exe – uruchamia launcher (plik JAR doklejony na końcu tego exe).
 * Szuka Javy: JAVA_HOME, PATH, Java pobrana przez oficjalny Minecraft Launcher, typowe foldery z Javą.
 */
#include <windows.h>
#include <shellapi.h>
#include <wchar.h>

static wchar_t found[MAX_PATH];

/* Szuka javaw.exe w folderze (rekurencyjnie, do 6 poziomów). */
static int search(const wchar_t *dir, int depth) {
    if (depth > 6) return 0;
    wchar_t pattern[MAX_PATH];
    WIN32_FIND_DATAW fd;
    _snwprintf(pattern, MAX_PATH, L"%s\\javaw.exe", dir);
    if (GetFileAttributesW(pattern) != INVALID_FILE_ATTRIBUTES) {
        wcsncpy(found, pattern, MAX_PATH);
        return 1;
    }
    _snwprintf(pattern, MAX_PATH, L"%s\\*", dir);
    HANDLE h = FindFirstFileW(pattern, &fd);
    if (h == INVALID_HANDLE_VALUE) return 0;
    int ok = 0;
    do {
        if ((fd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY) && wcscmp(fd.cFileName, L".") && wcscmp(fd.cFileName, L"..")) {
            wchar_t sub[MAX_PATH];
            _snwprintf(sub, MAX_PATH, L"%s\\%s", dir, fd.cFileName);
            if (search(sub, depth + 1)) { ok = 1; break; }
        }
    } while (FindNextFileW(h, &fd));
    FindClose(h);
    return ok;
}

static int searchEnv(const wchar_t *env, const wchar_t *suffix) {
    wchar_t base[MAX_PATH], dir[MAX_PATH];
    if (!GetEnvironmentVariableW(env, base, MAX_PATH)) return 0;
    _snwprintf(dir, MAX_PATH, L"%s%s", base, suffix);
    if (GetFileAttributesW(dir) == INVALID_FILE_ATTRIBUTES) return 0;
    return search(dir, 0);
}

static int findJava(void) {
    wchar_t buf[MAX_PATH];
    if (GetEnvironmentVariableW(L"JAVA_HOME", buf, MAX_PATH)) {
        wchar_t p[MAX_PATH];
        _snwprintf(p, MAX_PATH, L"%s\\bin\\javaw.exe", buf);
        if (GetFileAttributesW(p) != INVALID_FILE_ATTRIBUTES) { wcsncpy(found, p, MAX_PATH); return 1; }
    }
    if (SearchPathW(NULL, L"javaw.exe", NULL, MAX_PATH, found, NULL)) return 1;
    if (searchEnv(L"APPDATA", L"\\.minecraft\\runtime")) return 1;
    if (searchEnv(L"LOCALAPPDATA", L"\\Packages\\Microsoft.4297127D64EC6_8wekyb3d8bbwe\\LocalCache\\Local\\runtime")) return 1;
    if (searchEnv(L"ProgramFiles(x86)", L"\\Minecraft Launcher\\runtime")) return 1;
    if (searchEnv(L"ProgramFiles", L"\\Minecraft Launcher\\runtime")) return 1;
    if (GetFileAttributesW(L"C:\\XboxGames\\Minecraft Launcher\\Content\\runtime") != INVALID_FILE_ATTRIBUTES
        && search(L"C:\\XboxGames\\Minecraft Launcher\\Content\\runtime", 0)) return 1;
    if (searchEnv(L"ProgramFiles", L"\\Eclipse Adoptium")) return 1;
    if (searchEnv(L"ProgramFiles", L"\\Java")) return 1;
    if (searchEnv(L"ProgramFiles", L"\\Microsoft")) return 1;
    return 0;
}

int WINAPI wWinMain(HINSTANCE inst, HINSTANCE prev, PWSTR args, int show) {
    wchar_t self[MAX_PATH], cmd[2 * MAX_PATH + 64];
    GetModuleFileNameW(NULL, self, MAX_PATH);
    if (!findJava()) {
        int r = MessageBoxW(NULL,
            L"Nie znaleziono Javy.\n\nUruchom raz oficjalny Minecraft Launcher (pobiera Javę) albo zainstaluj Javę.\n\nOtworzyć stronę z Javą (adoptium.net)?",
            L"NonClient", MB_YESNO | MB_ICONWARNING);
        if (r == IDYES) ShellExecuteW(NULL, L"open", L"https://adoptium.net/", NULL, NULL, SW_SHOWNORMAL);
        return 1;
    }
    _snwprintf(cmd, sizeof(cmd) / sizeof(wchar_t), L"\"%s\" -jar \"%s\"", found, self);
    STARTUPINFOW si;
    PROCESS_INFORMATION pi;
    ZeroMemory(&si, sizeof(si));
    si.cb = sizeof(si);
    ZeroMemory(&pi, sizeof(pi));
    if (!CreateProcessW(NULL, cmd, NULL, NULL, FALSE, 0, NULL, NULL, &si, &pi)) {
        MessageBoxW(NULL, L"Nie udało się uruchomić Javy.", L"NonClient", MB_OK | MB_ICONERROR);
        return 1;
    }
    CloseHandle(pi.hThread);
    CloseHandle(pi.hProcess);
    return 0;
}
