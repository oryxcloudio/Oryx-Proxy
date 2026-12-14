// Config.h — Lightweight settings persistence (%APPDATA%\OryxProxy\settings.ini).
#pragma once
#include <string>
#include <vector>
#include <windows.h>
#include <shlobj.h>

namespace Config {
    inline constexpr const wchar_t* AppVersion = L"3.3.3";
    inline const std::vector<std::wstring> ProxySourceUrls = {
        L"https://raw.githubusercontent.com/Iwanian/Sub/main/Proxy-Channel-%2540I_w_a_n_a.txt",
        L"https://raw.githubusercontent.com/SoliSpirit/mtproto/master/all_proxies.txt",
        L"https://raw.githubusercontent.com/ALIILAPRO/MTProtoProxy/main/mtproto.txt",
        L"https://raw.githubusercontent.com/yebekhe/MTProtoCollector/main/proxy/mtproto.txt",
        L"https://c-mamad.ir/proxies/proxy.txt"
    };

    struct AppSettings {
        std::wstring language   = L"en";
        std::wstring themeMode  = L"dark";
        std::wstring cosmicAccent = L"cyan";
        bool galaxyBgEnabled    = true;
        bool compactMode        = false;
        bool turboScan          = true;
        bool minimizeToTray     = true;
        bool startWithWindows   = false;
        bool autoScanEnabled    = false;
        int  autoScanIntervalS  = 20;
        bool bannerEnabled      = true;
    };

    inline std::wstring GetAppDataDir() {
        wchar_t path[MAX_PATH];
        if (SUCCEEDED(SHGetFolderPathW(nullptr, CSIDL_APPDATA, nullptr, 0, path))) {
            std::wstring d = std::wstring(path) + L"\\OryxProxy";
            CreateDirectoryW(d.c_str(), nullptr);
            return d;
        }
        return L".";
    }
    inline std::wstring SettingsFilePath() { return GetAppDataDir() + L"\\settings.ini"; }
    inline std::wstring CacheFilePath()    { return GetAppDataDir() + L"\\proxies_cache.txt"; }

    inline void ApplyStartWithWindows(bool enable) {
        HKEY hKey = nullptr;
        if (RegOpenKeyExW(HKEY_CURRENT_USER, L"Software\\Microsoft\\Windows\\CurrentVersion\\Run", 0, KEY_SET_VALUE, &hKey) == ERROR_SUCCESS) {
            if (enable) {
                wchar_t exe[MAX_PATH] = {}; GetModuleFileNameW(nullptr, exe, MAX_PATH);
                std::wstring q = L"\"" + std::wstring(exe) + L"\"";
                RegSetValueExW(hKey, L"OryxProxy", 0, REG_SZ, (const BYTE*)q.c_str(), (DWORD)((q.size()+1)*sizeof(wchar_t)));
            } else RegDeleteValueW(hKey, L"OryxProxy");
            RegCloseKey(hKey);
        }
    }

    inline AppSettings Load() {
        AppSettings s; std::wstring p = SettingsFilePath(); wchar_t buf[64];
        GetPrivateProfileStringW(L"App", L"Language", L"en", buf, 64, p.c_str()); s.language = buf;
        GetPrivateProfileStringW(L"App", L"Theme", L"dark", buf, 64, p.c_str()); s.themeMode = buf;
        GetPrivateProfileStringW(L"App", L"CosmicAccent", L"cyan", buf, 64, p.c_str()); s.cosmicAccent = buf;
        s.galaxyBgEnabled   = GetPrivateProfileIntW(L"App", L"GalaxyBgEnabled", 1, p.c_str()) != 0;
        s.compactMode       = GetPrivateProfileIntW(L"App", L"CompactMode", 0, p.c_str()) != 0;
        s.turboScan         = GetPrivateProfileIntW(L"App", L"TurboScan", 1, p.c_str()) != 0;
        s.minimizeToTray    = GetPrivateProfileIntW(L"App", L"MinimizeToTray", 1, p.c_str()) != 0;
        s.startWithWindows  = GetPrivateProfileIntW(L"App", L"StartWithWindows", 0, p.c_str()) != 0;
        s.autoScanEnabled   = GetPrivateProfileIntW(L"App", L"AutoScanEnabled", 0, p.c_str()) != 0;
        s.autoScanIntervalS = GetPrivateProfileIntW(L"App", L"AutoScanInterval", 20, p.c_str());
        s.bannerEnabled     = GetPrivateProfileIntW(L"App", L"BannerEnabled", 1, p.c_str()) != 0;
        return s;
    }

    inline void Save(const AppSettings& s) {
        std::wstring p = SettingsFilePath();
        WritePrivateProfileStringW(L"App", L"Language", s.language.c_str(), p.c_str());
        WritePrivateProfileStringW(L"App", L"Theme", s.themeMode.c_str(), p.c_str());
        WritePrivateProfileStringW(L"App", L"CosmicAccent", s.cosmicAccent.c_str(), p.c_str());
        WritePrivateProfileStringW(L"App", L"GalaxyBgEnabled", s.galaxyBgEnabled ? L"1" : L"0", p.c_str());
        WritePrivateProfileStringW(L"App", L"CompactMode", s.compactMode ? L"1" : L"0", p.c_str());
        WritePrivateProfileStringW(L"App", L"TurboScan", s.turboScan ? L"1" : L"0", p.c_str());
        WritePrivateProfileStringW(L"App", L"MinimizeToTray", s.minimizeToTray ? L"1" : L"0", p.c_str());
        WritePrivateProfileStringW(L"App", L"StartWithWindows", s.startWithWindows ? L"1" : L"0", p.c_str());
        WritePrivateProfileStringW(L"App", L"AutoScanEnabled", s.autoScanEnabled ? L"1" : L"0", p.c_str());
        WritePrivateProfileStringW(L"App", L"AutoScanInterval", std::to_wstring(s.autoScanIntervalS).c_str(), p.c_str());
        WritePrivateProfileStringW(L"App", L"BannerEnabled", s.bannerEnabled ? L"1" : L"0", p.c_str());
    }
}
