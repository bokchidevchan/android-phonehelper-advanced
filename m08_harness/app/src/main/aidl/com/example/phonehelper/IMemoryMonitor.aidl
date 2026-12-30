package com.example.phonehelper;

import com.example.phonehelper.IMemoryCallback;

// 앱이 서비스를 부르는 방향
interface IMemoryMonitor {
    int getPid();
    void register(IMemoryCallback callback);
    void unregister(IMemoryCallback callback);
}
