// ProxyParser.h — Extracts MTProto proxy links & detects Fake-TLS / DD / cover domain.
#pragma once
#include <string>
#include <vector>
#include <regex>
#include <sstream>
#include <unordered_set>
#include <algorithm>
#include <cctype>
#include <cwctype>
#include "ProxyItem.h"

namespace ProxyParser {
    inline std::wstring UrlDecode(const std::wstring& in) {
        std::wstring out; out.reserve(in.size());
        for (size_t i = 0; i < in.size(); ++i) {
            if (in[i] == L'%' && i + 2 < in.size()) { try { out += (wchar_t)std::stoi(in.substr(i + 1, 2), nullptr, 16); i += 2; } catch (...) { out += in[i]; } }
            else if (in[i] == L'+') out += L' '; else out += in[i];
        }
        return out;
    }
    inline std::wstring GetQueryParam(const std::wstring& link, const std::wstring& key) {
        size_t q = link.find(L'?'); if (q == std::wstring::npos) return L"";
        std::wstring query = link.substr(q + 1); size_t pos = 0;
        while (pos < query.size()) {
            size_t amp = query.find(L'&', pos);
            std::wstring pair = query.substr(pos, amp == std::wstring::npos ? std::wstring::npos : amp - pos);
            size_t eq = pair.find(L'=');
            if (eq != std::wstring::npos && pair.substr(0, eq) == key) return UrlDecode(pair.substr(eq + 1));
            if (amp == std::wstring::npos) break; pos = amp + 1;
        }
        return L"";
    }
    inline std::wstring ToLowerCopy(std::wstring s) { std::transform(s.begin(), s.end(), s.begin(), [](wchar_t c) { return (wchar_t)std::towlower(c); }); return s; }
    inline bool ContainsCI(const std::wstring& h, const std::wstring& n) { return ToLowerCopy(h).find(ToLowerCopy(n)) != std::wstring::npos; }
    inline std::wstring NarrowToWide(const std::string& s) {
        if (s.empty()) return L"";
        int len = MultiByteToWideChar(CP_UTF8, 0, s.c_str(), (int)s.size(), nullptr, 0);
        std::wstring out(len, L'\0'); MultiByteToWideChar(CP_UTF8, 0, s.c_str(), (int)s.size(), &out[0], len); return out;
    }
    inline void AnalyzeSecret(const std::wstring& rawSecret, SecretType& outType, std::wstring& outDomain) {
        outType = SecretType::Standard; outDomain.clear();
        std::wstring s = ToLowerCopy(rawSecret);
        bool isHex = (s.size() >= 32);
        for (wchar_t c : s) if (!((c >= L'0' && c <= L'9') || (c >= L'a' && c <= L'f'))) { isHex = false; break; }
        if (isHex) {
            if (s.rfind(L"ee", 0) == 0 && s.size() > 34) {
                outType = SecretType::FakeTls;
                for (size_t i = 34; i + 1 < s.size() && outDomain.size() < 32; i += 2) {
                    try { int b = std::stoi(s.substr(i, 2), nullptr, 16); if (b >= 32 && b <= 126) outDomain.push_back((wchar_t)b); } catch (...) { break; }
                }
            } else if (s.rfind(L"dd", 0) == 0 && s.size() == 34) outType = SecretType::DD;
        } else if (s.size() > 24 && (s[0] == L'7' || s.find(L'-') != std::wstring::npos || s.find(L'_') != std::wstring::npos)) {
            outType = SecretType::FakeTls; outDomain = L"TLS";
        }
    }
    inline std::vector<ProxyItem> Parse(const std::string& rawTextUtf8, bool isVerified = false) {
        std::wstring rawText = NarrowToWide(rawTextUtf8); std::vector<ProxyItem> proxies; std::unordered_set<std::wstring> seen; int idC = 1;
        static const std::wregex kRx(LR"((tg://proxy\?[^\s"'<>]+|(?:https?://)?(?:t\.me|telegram\.me)/proxy\?[^\s"'<>]+))", std::regex_constants::ECMAScript | std::regex_constants::icase);
        auto tryAdd = [&](std::wstring rawLink, const std::wstring& ctx) {
            if (proxies.size() >= 120) return;
            while (!rawLink.empty() && (rawLink.back()==L'.'||rawLink.back()==L','||rawLink.back()==L')')) rawLink.pop_back();
            std::wstring low = ToLowerCopy(rawLink);
            if (low.rfind(L"t.me/", 0) == 0 || low.rfind(L"telegram.me/", 0) == 0) rawLink = L"https://" + rawLink;
            std::wstring sv = GetQueryParam(rawLink, L"server"), pt = GetQueryParam(rawLink, L"port"), sc = GetQueryParam(rawLink, L"secret");
            if (sv.empty() || pt.empty()) return; for (wchar_t c : pt) if (!iswdigit(c)) return;
            std::wstring key = sv + L":" + pt; if (seen.count(key)) return; seen.insert(key);
            ProxyItem it; it.id = idC++; it.server = sv; it.port = pt; it.secret = sc; it.link = rawLink; it.isVerified = isVerified;
            it.isForDownload = ContainsCI(ctx, L"\u2B50") || ContainsCI(ctx, L"\u2605") || ContainsCI(ctx, L"\u2728");
            it.isRussian = ContainsCI(ctx, L"#ru") || ContainsCI(ctx, L"#rus") || ContainsCI(ctx, L"#russia");
            AnalyzeSecret(sc, it.secretType, it.coverDomain);
            proxies.push_back(std::move(it));
        };
        std::wstringstream ss(rawText); std::wstring line;
        while (std::getline(ss, line)) {
            for (auto it = std::wsregex_iterator(line.begin(), line.end(), kRx), end = std::wsregex_iterator(); it != end; ++it) tryAdd(it->str(), line);
        }
        return proxies;
    }
}
