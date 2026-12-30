package com.example.phonehelper;

// 서비스가 앱을 부르는 방향. oneway: 보내고 기다리지 않습니다
oneway interface IMemoryCallback {
    void onMemory(int usedPercent);
}
