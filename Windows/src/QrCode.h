// QrCode.h — Pure C++17 ISO-18004 QR Code encoder (Versions 1..10, Byte mode, ECC-L).
#pragma once
#include <string>
#include <vector>
#include <cstdint>
#include <algorithm>
#include <cmath>

namespace QrCode {
    struct Matrix {
        int size = 0;
        std::vector<uint8_t> modules;
        bool Get(int r, int c) const {
            if (r < 0 || c < 0 || r >= size || c >= size) return false;
            return modules[(size_t)r * (size_t)size + (size_t)c] != 0;
        }
    };
    namespace detail {
        struct Spec { int totalDc, ecPerBlk, nb1, dc1, nb2, dc2, alignCount, aligns[3]; };
        inline const Spec kSpecs[10] = {
            { 19,  7, 1,  19, 0,  0, 0, {0,  0,  0} }, { 34, 10, 1,  34, 0,  0, 2, {6, 18,  0} },
            { 55, 15, 1,  55, 0,  0, 2, {6, 22,  0} }, { 80, 20, 1,  80, 0,  0, 2, {6, 26,  0} },
            {108, 26, 1, 108, 0,  0, 2, {6, 30,  0} }, {136, 18, 2,  68, 0,  0, 2, {6, 34,  0} },
            {156, 20, 2,  78, 0,  0, 3, {6, 22, 38} }, {194, 24, 2,  97, 0,  0, 3, {6, 24, 42} },
            {232, 30, 2, 116, 0,  0, 3, {6, 26, 46} }, {274, 18, 2,  68, 2, 69, 3, {6, 28, 50} },
        };
        inline int VersionInfoBits(int v) { return v==7?0x07C94:v==8?0x085BC:v==9?0x09A99:v==10?0x0A4D3:0; }
        inline int GfMul(int a, int b) { int r=0; while(b>0){ if(b&1) r^=a; a<<=1; if(a&0x100) a^=0x11D; b>>=1; } return r; }
        inline std::vector<int> RsGen(int deg) {
            std::vector<int> p={1}; int root=1;
            for(int d=0;d<deg;++d){ std::vector<int> n(p.size()+1,0); for(size_t i=0;i<p.size();++i){ n[i]^=p[i]; n[i+1]^=GfMul(p[i],root); } p=std::move(n); root=GfMul(root,2); }
            return p;
        }
        inline std::vector<int> RsRem(const std::vector<int>& data, int deg) {
            auto g=RsGen(deg); std::vector<int> rem((size_t)deg,0);
            for(int b:data){ int f=b^rem[0]; for(int i=0;i<deg-1;++i) rem[(size_t)i]=rem[(size_t)(i+1)]; rem[(size_t)(deg-1)]=0; if(f) for(int i=0;i<deg;++i) rem[(size_t)i]^=GfMul(g[(size_t)(i+1)],f); }
            return rem;
        }
    }
    inline Matrix Encode(const std::string& utf8) {
        std::string raw = utf8; if (raw.size() > 270) raw.resize(270);
        int n = (int)raw.size(), ver = 10;
        for (int v = 1; v <= 10; ++v) if ((4 + (v <= 9 ? 8 : 16)) + n * 8 <= detail::kSpecs[v-1].totalDc * 8) { ver = v; break; }
        const auto& sp = detail::kSpecs[ver - 1];
        std::vector<int> bits; bits.reserve((size_t)sp.totalDc * 8);
        auto push = [&](int val, int len){ for (int i=len-1;i>=0;--i) bits.push_back((val>>i)&1); };
        push(4, 4); push(n, ver <= 9 ? 8 : 16);
        for (unsigned char c : raw) push((int)c, 8);
        push(0, (std::min)(4, (std::max)(0, sp.totalDc * 8 - (int)bits.size())));
        while (bits.size() % 8 != 0) bits.push_back(0);
        std::vector<int> dc;
        for (size_t i=0;i<bits.size();i+=8){ int v=0; for(size_t j=0;j<8;++j) v=(v<<1)|bits[i+j]; dc.push_back(v); }
        const int pad[2]={0xEC,0x11}; int pi=0;
        while ((int)dc.size() < sp.totalDc) dc.push_back(pad[(pi++) & 1]);
        std::vector<std::vector<int>> blks, ecs; size_t pos = 0;
        for (int b=0;b<sp.nb1;++b){ std::vector<int> bk(dc.begin()+(ptrdiff_t)pos, dc.begin()+(ptrdiff_t)(pos+sp.dc1)); pos+=(size_t)sp.dc1; ecs.push_back(detail::RsRem(bk,sp.ecPerBlk)); blks.push_back(std::move(bk)); }
        for (int b=0;b<sp.nb2;++b){ std::vector<int> bk(dc.begin()+(ptrdiff_t)pos, dc.begin()+(ptrdiff_t)(pos+sp.dc2)); pos+=(size_t)sp.dc2; ecs.push_back(detail::RsRem(bk,sp.ecPerBlk)); blks.push_back(std::move(bk)); }
        std::vector<int> fcw; size_t maxD=0; for(auto& b:blks) maxD=(std::max)(maxD,b.size());
        for(size_t c=0;c<maxD;++c) for(auto& b:blks) if(c<b.size()) fcw.push_back(b[c]);
        for(int c=0;c<sp.ecPerBlk;++c) for(auto& e:ecs) fcw.push_back(e[(size_t)c]);
        int sz = ver * 4 + 17; Matrix out; out.size = sz; out.modules.assign((size_t)sz*sz, 0);
        std::vector<uint8_t> fn((size_t)sz*sz, 0);
        auto sf = [&](int r, int c, bool d){ if(r>=0&&c>=0&&r<sz&&c<sz){ out.modules[(size_t)r*sz+c]=d?1:0; fn[(size_t)r*sz+c]=1; } };
        const int fnd[3][2]={{0,0},{0,sz-7},{sz-7,0}};
        for(int f=0;f<3;++f) for(int dr=-1;dr<=7;++dr) for(int dc2=-1;dc2<=7;++dc2)
            sf(fnd[f][0]+dr, fnd[f][1]+dc2, (dr>=0&&dr<=6&&dc2>=0&&dc2<=6)&&(dr==0||dr==6||dc2==0||dc2==6||(dr>=2&&dr<=4&&dc2>=2&&dc2<=4)));
        for(int i=8;i<sz-8;++i){ sf(6,i,(i%2)==0); sf(i,6,(i%2)==0); }
        for(int a=0;a<sp.alignCount;++a) for(int b=0;b<sp.alignCount;++b){
            int r0=sp.aligns[a], c0=sp.aligns[b], la=sp.aligns[sp.alignCount-1];
            if((r0==6&&c0==6)||(r0==6&&c0==la)||(r0==la&&c0==6)) continue;
            for(int dr=-2;dr<=2;++dr) for(int dc2=-2;dc2<=2;++dc2) sf(r0+dr,c0+dc2,(std::max)(std::abs(dr),std::abs(dc2))!=1);
        }
        for(int i=0;i<=8;++i) if(i!=6){ sf(8,i,false); sf(i,8,false); }
        for(int i=0;i<8;++i){ sf(8,sz-1-i,false); sf(sz-1-i,8,false); }
        sf(sz-8,8,true);
        if(ver>=7){ int vi=detail::VersionInfoBits(ver); for(int i=0;i<18;++i){ bool bt=((vi>>i)&1)==1; int a=sz-11+(i%3), b=i/3; sf(a,b,bt); sf(b,a,bt); } }
        size_t bi=0, tb=fcw.size()*8; bool up=true; int col=sz-1;
        while(col>0){
            if(col==6) --col;
            for(int st=0;st<sz;++st){ int r=up?(sz-1-st):st; for(int k=0;k<2;++k){ int c=col-k; if(!fn[(size_t)r*sz+c]){ bool d=false; if(bi<tb){ d=((fcw[bi>>3]>>(7-(bi&7)))&1)==1; ++bi; } if(((r+c)%2)==0) d=!d; out.modules[(size_t)r*sz+c]=d?1:0; } } }
            col-=2; up=!up;
        }
        const int fmt=0x77C4; auto put=[&](int r,int c,bool d){ out.modules[(size_t)r*sz+c]=d?1:0; };
        for(int i=0;i<6;++i) put(8,i,((fmt>>(14-i))&1)==1);
        put(8,7,((fmt>>8)&1)==1); put(8,8,((fmt>>7)&1)==1); put(7,8,((fmt>>6)&1)==1);
        for(int i=0;i<6;++i) put(5-i,8,((fmt>>(5-i))&1)==1);
        for(int i=0;i<7;++i) put(sz-1-i,8,((fmt>>(14-i))&1)==1);
        for(int i=0;i<8;++i) put(8,sz-8+i,((fmt>>(7-i))&1)==1);
        return out;
    }
}
