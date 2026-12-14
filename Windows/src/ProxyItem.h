// ProxyItem.h — Data model for a parsed MTProto proxy (v3.3.3).
#pragma once
#include <string>

enum class SecretType { Standard = 0, DD = 1, FakeTls = 2 };

struct ProxyItem {
    int          id = 0;
    std::wstring server;
    std::wstring port;
    std::wstring secret;
    std::wstring link;
    int          pingMs = -1;
    bool         isScanned = false;
    bool         isFavorite = false;
    bool         isForDownload = false;
    bool         isRussian = false;
    SecretType   secretType = SecretType::Standard;
    std::wstring coverDomain;
    std::wstring countryCode;
    bool         isVerified = false;

    bool IsAlive() const { return isScanned && pingMs >= 0; }
    std::wstring Key() const { return server + L":" + port; }
    std::wstring Subnet24() const {
        size_t d1 = server.find(L'.'); if (d1 == std::wstring::npos) return server;
        size_t d2 = server.find(L'.', d1 + 1); if (d2 == std::wstring::npos) return server;
        size_t d3 = server.find(L'.', d2 + 1); if (d3 == std::wstring::npos) return server;
        return server.substr(0, d3);
    }
};
