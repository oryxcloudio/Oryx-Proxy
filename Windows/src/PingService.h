// PingService.h — Lightweight parallel TCP ping with Turbo Scan & 14-worker cap.
#pragma once
#include <winsock2.h>
#include <ws2tcpip.h>
#include <string>
#include <vector>
#include <thread>
#include <atomic>
#include <chrono>
#include <functional>
#include "ProxyItem.h"
#pragma comment(lib, "ws2_32.lib")

namespace PingService {
    constexpr int kTimeoutMs = 2000;
    constexpr int kMaxConcurrent = 14;

    inline std::string ToNarrow(const std::wstring& w) {
        if (w.empty()) return "";
        int len = WideCharToMultiByte(CP_UTF8, 0, w.c_str(), (int)w.size(), nullptr, 0, nullptr, nullptr);
        std::string out(len, '\0'); WideCharToMultiByte(CP_UTF8, 0, w.c_str(), (int)w.size(), &out[0], len, nullptr, nullptr); return out;
    }

    inline int PingOnce(const std::string& host, const std::string& port) {
        addrinfo hints = {}; hints.ai_family = AF_UNSPEC; hints.ai_socktype = SOCK_STREAM; addrinfo* res = nullptr;
        if (getaddrinfo(host.c_str(), port.c_str(), &hints, &res) != 0 || !res) return -1;
        SOCKET sock = socket(res->ai_family, res->ai_socktype, res->ai_protocol);
        if (sock == INVALID_SOCKET) { freeaddrinfo(res); return -1; }
        u_long mode = 1; ioctlsocket(sock, FIONBIO, &mode);
        auto start = std::chrono::steady_clock::now();
        connect(sock, res->ai_addr, (int)res->ai_addrlen); freeaddrinfo(res);
        fd_set ws; FD_ZERO(&ws); FD_SET(sock, &ws);
        timeval tv = { kTimeoutMs / 1000, (kTimeoutMs % 1000) * 1000 };
        int sel = select(0, nullptr, &ws, nullptr, &tv); int ms = -1;
        if (sel > 0 && FD_ISSET(sock, &ws)) {
            int err = 0, el = sizeof(err); getsockopt(sock, SOL_SOCKET, SO_ERROR, (char*)&err, &el);
            if (err == 0) {
                ms = (std::max)(1, (int)std::chrono::duration_cast<std::chrono::milliseconds>(std::chrono::steady_clock::now() - start).count());
            }
        }
        closesocket(sock); return ms;
    }

    inline void PingAll(std::vector<ProxyItem>& items, const std::function<void(size_t)>& onProgress = nullptr, bool turboScan = true) {
        WSADATA wsa; if (WSAStartup(MAKEWORD(2, 2), &wsa) != 0) return;
        std::atomic<size_t> nextIdx{0};
        std::atomic<int> fastCnt{0};
        size_t total = items.size();
        int wc = (std::min)((size_t)kMaxConcurrent, total);
        if (wc < 1) { WSACleanup(); return; }

        std::vector<std::thread> workers;
        for (int w = 0; w < wc; ++w) workers.emplace_back([&]() {
            size_t i;
            while ((i = nextIdx.fetch_add(1)) < total) {
                if (turboScan && fastCnt.load() >= 8) {
                    items[i].isScanned = true; items[i].pingMs = -1; continue;
                }
                int ms = PingOnce(ToNarrow(items[i].server), ToNarrow(items[i].port));
                items[i].pingMs = ms; items[i].isScanned = true;
                if (ms > 0 && ms < 150) fastCnt.fetch_add(1);
                if (onProgress) onProgress(i);
            }
        });
        for (auto& t : workers) t.join();
        WSACleanup();
    }
}
