// ProxySource.h — Fast, lightweight multi-source MTProto fetch with cache fallback.
#pragma once
#include <windows.h>
#include <wininet.h>
#include <string>
#include <fstream>
#include <sstream>
#include <cctype>
#include "Config.h"
#pragma comment(lib, "wininet.lib")

namespace ProxySource {
    enum class FetchOrigin { PrimaryUrl, FallbackUrl, Cache, None };
    struct FetchResult { bool success = false; FetchOrigin origin = FetchOrigin::None; std::string rawText; std::wstring errorDetail; };

    constexpr DWORD kConnectTimeoutMs = 4500;
    constexpr DWORD kReadTimeoutMs    = 6000;

    inline bool ContainsProxyLinks(const std::string& text) {
        if (text.size() < 20) return false;
        std::string low; low.reserve(text.size());
        for (unsigned char c : text) low.push_back((char)std::tolower(c));
        return low.find("proxy?") != std::string::npos && low.find("server=") != std::string::npos && low.find("port=") != std::string::npos;
    }

    inline bool HttpGet(const std::wstring& url, std::string& outText) {
        HINTERNET hI = InternetOpenW(L"Mozilla/5.0 OryxProxy/3.3.3", INTERNET_OPEN_TYPE_PRECONFIG, nullptr, nullptr, 0);
        if (!hI) return false;
        InternetSetOptionW(hI, INTERNET_OPTION_CONNECT_TIMEOUT, (LPVOID)&kConnectTimeoutMs, sizeof(DWORD));
        InternetSetOptionW(hI, INTERNET_OPTION_RECEIVE_TIMEOUT, (LPVOID)&kReadTimeoutMs, sizeof(DWORD));
        InternetSetOptionW(hI, INTERNET_OPTION_SEND_TIMEOUT, (LPVOID)&kReadTimeoutMs, sizeof(DWORD));
        DWORD flags = INTERNET_FLAG_RELOAD | INTERNET_FLAG_NO_CACHE_WRITE | (url.rfind(L"https://", 0) == 0 ? INTERNET_FLAG_SECURE : 0);
        HINTERNET hU = InternetOpenUrlW(hI, url.c_str(), nullptr, 0, flags, 0);
        if (!hU) { InternetCloseHandle(hI); return false; }
        DWORD sc = 0, ss = sizeof(sc);
        HttpQueryInfoW(hU, HTTP_QUERY_FLAG_NUMBER | HTTP_QUERY_STATUS_CODE, &sc, &ss, nullptr);
        if (sc < 200 || sc >= 300) { InternetCloseHandle(hU); InternetCloseHandle(hI); return false; }
        char buf[4096]; DWORD br = 0; std::string res; res.reserve(1 << 15);
        while (InternetReadFile(hU, buf, sizeof(buf), &br) && br > 0) { res.append(buf, br); if (res.size() > 1024 * 1024) break; }
        InternetCloseHandle(hU); InternetCloseHandle(hI);
        if (res.empty()) return false;
        outText = std::move(res);
        return true;
    }

    inline bool ReadCache(std::string& outText) {
        std::ifstream f(Config::CacheFilePath().c_str(), std::ios::binary);
        if (!f.is_open()) return false;
        std::ostringstream ss; ss << f.rdbuf(); outText = ss.str();
        return ContainsProxyLinks(outText);
    }

    inline void WriteCache(const std::string& text) {
        std::ofstream f(Config::CacheFilePath().c_str(), std::ios::binary | std::ios::trunc);
        if (f.is_open()) f << text;
    }

    inline FetchResult Fetch() {
        FetchResult res;
        std::string combined; int used = 0; bool prim = false;
        for (size_t i = 0; i < Config::ProxySourceUrls.size(); ++i) {
            std::string t;
            if (HttpGet(Config::ProxySourceUrls[i], t) && ContainsProxyLinks(t)) {
                if (!combined.empty()) combined.push_back('\n');
                combined.append(t);
                if (i == 0) prim = true;
                if (++used >= 2) break; // 2 working sources = fast & light!
            }
        }
        if (used > 0) {
            res.success = true; res.origin = prim ? FetchOrigin::PrimaryUrl : FetchOrigin::FallbackUrl;
            res.rawText = std::move(combined); WriteCache(res.rawText); return res;
        }
        std::string c;
        if (ReadCache(c)) { res.success = true; res.origin = FetchOrigin::Cache; res.rawText = std::move(c); return res; }
        res.success = false; res.origin = FetchOrigin::None; res.errorDetail = L"Sources unreachable."; return res;
    }
}
