// GalaxyBackground.h — Ultra-lightweight Win32/GDI+ cosmic backdrop.
// Pre-renders the deep space gradient + nebula clouds ONCE into a cached Bitmap
// (only rebuilt on resize or theme change), then draws ~50 lightweight twinkling
// stars at ~12 FPS -> near-zero CPU/GPU load!
#pragma once
#include <windows.h>
#include <gdiplus.h>
#include <string>
#include <vector>
#include <cmath>
#include <cstdlib>
#include <algorithm>

namespace GalaxyBg {
    struct AccentColors {
        Gdiplus::Color primary, secondary, bgCenter, nebA1, nebA2, nebB1, nebB2;
        BYTE starCols[3][3];
    };

    inline AccentColors GetAccentColors(const std::wstring& id) {
        using namespace Gdiplus;
        if (id == L"violet")  return { Color(255,0xA8,0x55,0xF7), Color(255,0x7A,0x5C,0xFF), Color(255,0x14,0x06,0x26), Color(62,0xA8,0x55,0xF7), Color(22,0x7A,0x5C,0xFF), Color(56,0x63,0x66,0xF1), Color(20,0xA8,0x55,0xF7), {{255,255,255},{220,185,255},{165,130,255}} };
        if (id == L"emerald") return { Color(255,0x34,0xD3,0x99), Color(255,0x10,0xB9,0x81), Color(255,0x04,0x19,0x13), Color(60,0x10,0xB9,0x81), Color(22,0x34,0xD3,0x99), Color(54,0x14,0xB8,0xA6), Color(20,0x10,0xB9,0x81), {{255,255,255},{180,255,220},{90,235,205}} };
        if (id == L"crimson") return { Color(255,0xFB,0x71,0x85), Color(255,0xF4,0x3F,0x5E), Color(255,0x1D,0x05,0x10), Color(62,0xF4,0x3F,0x5E), Color(22,0xFB,0x71,0x85), Color(54,0xA8,0x55,0xF7), Color(20,0xF4,0x3F,0x5E), {{255,255,255},{255,195,210},{251,113,133}} };
        return { Color(255,0x27,0xC8,0xFF), Color(255,0x19,0xE6,0xD2), Color(255,0x04,0x14,0x22), Color(62,0x19,0xE6,0xD2), Color(22,0x27,0xC8,0xFF), Color(56,0x27,0xC8,0xFF), Color(22,0x4E,0x5C,0xFF), {{255,255,255},{170,238,255},{95,225,210}} };
    }

    struct Star { float x, y, r, phase, speed; int colorIdx; };

    class Engine {
    public:
        ~Engine() { delete staticBg; }

        void Release() { delete staticBg; staticBg = nullptr; cachedW = cachedH = 0; }

        void Tick(float dtSec) {
            timeSec += dtSec;
        }

        void Render(Gdiplus::Graphics& g, int w, int h, const std::wstring& accentId, bool animate) {
            using namespace Gdiplus;
            if (w <= 0 || h <= 0) return;
            EnsureStaticCache(w, h, accentId);
            if (staticBg) g.DrawImage(staticBg, 0, 0, w, h);

            if (!animate) return;
            AccentColors ac = GetAccentColors(accentId);
            for (const auto& s : stars) {
                float sx = s.x * (float)w, sy = s.y * (float)h;
                float af = 0.30f + 0.70f * std::fabs(std::sin(s.phase + timeSec * s.speed));
                BYTE a = (BYTE)(std::max)(0, (std::min)(255, (int)(af * 255.0f)));
                const BYTE* rgb = ac.starCols[s.colorIdx];
                SolidBrush sb(Color(a, rgb[0], rgb[1], rgb[2]));
                g.FillEllipse(&sb, (REAL)(sx - s.r), (REAL)(sy - s.r), (REAL)(s.r * 2.0f), (REAL)(s.r * 2.0f));
                if (s.r > 1.45f) {
                    Pen cp(Color((BYTE)(a / 2), rgb[0], rgb[1], rgb[2]), 0.8f);
                    float arm = s.r * 4.2f;
                    g.DrawLine(&cp, (REAL)(sx - arm), (REAL)sy, (REAL)(sx + arm), (REAL)sy);
                    g.DrawLine(&cp, (REAL)sx, (REAL)(sy - arm), (REAL)sx, (REAL)(sy + arm));
                }
            }
        }

    private:
        void EnsureStaticCache(int w, int h, const std::wstring& accentId) {
            using namespace Gdiplus;
            if (staticBg && cachedW == w && cachedH == h && cachedAccent == accentId) return;
            delete staticBg;
            staticBg = new Bitmap(w, h, PixelFormat32bppPARGB);
            cachedW = w; cachedH = h; cachedAccent = accentId;

            Graphics g(staticBg);
            g.SetSmoothingMode(SmoothingModeAntiAlias);
            AccentColors ac = GetAccentColors(accentId);

            SolidBrush blk(Color(255, 0x01, 0x04, 0x0A));
            g.FillRectangle(&blk, 0, 0, w, h);

            // Deep cosmic radial base
            {
                GraphicsPath p;
                float cx = (float)w * 0.5f, cy = (float)h * 0.42f, rx = (float)w * 0.85f, ry = (float)h * 0.72f;
                p.AddEllipse(cx - rx, cy - ry, rx * 2.0f, ry * 2.0f);
                PathGradientBrush pgb(&p);
                pgb.SetCenterPoint(PointF(cx, cy));
                pgb.SetCenterColor(ac.bgCenter);
                Color sur[1] = { Color(255, 0x01, 0x04, 0x0A) }; int cnt = 1;
                pgb.SetSurroundColors(sur, &cnt);
                g.FillEllipse(&pgb, cx - rx, cy - ry, rx * 2.0f, ry * 2.0f);
            }
            // Two soft nebulae (rendered ONCE into bitmap!)
            DrawNebula(g, (float)w * 0.16f, (float)h * 0.18f, (float)w * 0.65f, (float)h * 0.44f, ac.nebA1, ac.nebA2);
            DrawNebula(g, (float)w * 0.84f, (float)h * 0.82f, (float)w * 0.68f, (float)h * 0.46f, ac.nebB1, ac.nebB2);

            if (stars.empty()) {
                stars.reserve(52);
                unsigned int seed = 1337u;
                auto rnd = [&]() -> float { seed = seed * 1664525u + 1013904223u; return (float)((seed >> 8) & 0xFFFFFF) / (float)0x1000000; };
                for (int i = 0; i < 52; ++i) {
                    float u = rnd();
                    stars.push_back({ rnd(), rnd(), u * u * u * 1.7f + 0.55f, rnd() * 6.28318f, 0.55f + rnd() * 1.45f, (int)(rnd() * 3.0f) % 3 });
                }
            }
        }

        void DrawNebula(Gdiplus::Graphics& g, float cx, float cy, float rx, float ry, Gdiplus::Color c1, Gdiplus::Color c2) {
            using namespace Gdiplus;
            GraphicsPath p; p.AddEllipse(cx - rx, cy - ry, rx * 2.0f, ry * 2.0f);
            PathGradientBrush pgb(&p);
            pgb.SetCenterPoint(PointF(cx, cy));
            pgb.SetCenterColor(c1);
            Color cols[3] = { Color(0, 0, 0, 0), c2, c1 };
            REAL pos[3] = { 0.0f, 0.55f, 1.0f };
            pgb.SetInterpolationColors(cols, pos, 3);
            g.FillEllipse(&pgb, cx - rx, cy - ry, rx * 2.0f, ry * 2.0f);
        }

        Gdiplus::Bitmap* staticBg = nullptr;
        int cachedW = 0, cachedH = 0;
        std::wstring cachedAccent;
        float timeSec = 0.0f;
        std::vector<Star> stars;
    };
}
