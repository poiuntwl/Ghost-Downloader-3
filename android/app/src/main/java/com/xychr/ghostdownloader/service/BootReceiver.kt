package com.xychr.ghostdownloader.service

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

// 任何广播拉起进程都会启动 Engine 和前台服务，关闭时必须禁用 Receiver 本身，不能只在 onReceive 里判断
fun isStartOnBootEnabled(context: Context): Boolean =
    context.packageManager.getComponentEnabledSetting(ComponentName(context, BootReceiver::class.java)) ==
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED

fun setStartOnBoot(context: Context, isEnabled: Boolean) {
    context.packageManager.setComponentEnabledSetting(
        ComponentName(context, BootReceiver::class.java),
        if (isEnabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP,
    )
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // 开机和应用更新广播允许从后台启动前台服务；无需保活时服务会自行停止
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> startKeepAlive(context)
        }
    }
}
