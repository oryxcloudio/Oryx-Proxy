// Storage.h — Lightweight persistent favorites storage.
#pragma once
#include <string>
#include <unordered_set>
#include <fstream>
#include "Config.h"

namespace Storage {
    inline std::wstring FavoritesFilePath() { return Config::GetAppDataDir() + L"\\favorites.txt"; }

    inline std::unordered_set<std::wstring> LoadFavoriteKeys() {
        std::unordered_set<std::wstring> keys;
        std::wifstream f(FavoritesFilePath().c_str());
        std::wstring line;
        while (std::getline(f, line)) {
            if (!line.empty() && line.back() == L'\r') line.pop_back();
            if (!line.empty()) keys.insert(line);
        }
        return keys;
    }

    inline void SaveFavoriteKeys(const std::unordered_set<std::wstring>& keys) {
        std::wofstream f(FavoritesFilePath().c_str(), std::ios::trunc);
        for (const auto& k : keys) f << k << L"\n";
    }
}
