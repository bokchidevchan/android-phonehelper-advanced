package com.example.phonehelper.domain

// 앱 목록을 달라는 약속. 어디서 어떻게 가져오는지는 data 폴더가 정합니다
interface AppRepository {
    suspend fun load(): List<AppItem>
}
