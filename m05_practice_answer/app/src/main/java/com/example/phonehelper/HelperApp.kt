package com.example.phonehelper

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Hilt가 객체를 만들고 보관하는 출발점
@HiltAndroidApp
class HelperApp : Application()
