// Oryx Proxy v3.3.3 — Windows Desktop Release Metadata
#include <string>

namespace OryxProxy {
    struct ReleaseInfo {
        const char* name;
        const char* version;
        const char* platform;
        const char* binary;
        const char* telegram;
        const char* youtube;
        const char* releasesUrl;
    };

    inline constexpr ReleaseInfo kWindowsRelease = {
        "Oryx Proxy",
        "3.3.3",
        "Windows (x64 Portable)",
        "OryxProxy-Windows-v3.3.3.exe",
        "https://t.me/Oryxpln",
        "https://www.youtube.com/@OryxCloud",
        "https://github.com/oryxcloudio/Oryx-Proxy/releases"
    };

    inline constexpr const char* kFeatures[] = {
        "Turbo Scan & Smart Connect",
        "Automatic Fake-TLS Detection",
        "Live Proxy Speed Analyzer",
        "Cosmic Galaxy UI & 4 Neon Themes",
        "System Tray & QR Code Share"
    };

    inline std::string GetReleaseSummary() {
        return std::string(kWindowsRelease.name) + " v" + kWindowsRelease.version + " (" + kWindowsRelease.platform + ")";
    }
}
