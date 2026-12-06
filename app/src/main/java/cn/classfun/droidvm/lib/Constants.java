// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright DroidVM contributors
// Additional permissions apply; see ADDITIONAL-PERMISSIONS in the repository root.
package cn.classfun.droidvm.lib;

import static cn.classfun.droidvm.lib.utils.StringUtils.fmt;
import static cn.classfun.droidvm.lib.utils.StringUtils.pathJoin;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Process;

import androidx.annotation.NonNull;

import cn.classfun.droidvm.BuildConfig;

@SuppressLint("SdCardPath")
public final class Constants {
    public static final int PER_USER_RANGE = 100000;
    public static final String APEX_VIRT_PATH = "/apex/com.android.virt";
    public static final String LEGACY_DATA_DIR = fmt("/data/data/%s", BuildConfig.APPLICATION_ID);
    public static final String DATA_DIR = resolveDefaultDataDir();
    private static volatile String sDataDir = DATA_DIR;
    public static final String PATH_MICRODROID_KERNEL = pathJoin(APEX_VIRT_PATH, "/etc/fs/microdroid_kernel");
    public static final String PATH_MICRODROID_INITRD = pathJoin(APEX_VIRT_PATH, "/etc/microdroid_initrd_normal.img");
    public static final String PATH_MICRODROID_INITRD_DEBUG = pathJoin(APEX_VIRT_PATH, "/etc/microdroid_initrd_debuggable.img");
    public static final String PATH_BUILTIN_KERNEL = pathJoin(DATA_DIR, "/usr/share/droidvm/vmlinuz");
    public static final String PATH_BUILTIN_INITRD = pathJoin(DATA_DIR, "/usr/share/droidvm/initramfs.img");
    public static final String PATH_EDK2_FIRMWARE = pathJoin(DATA_DIR, "/usr/share/droidvm/edk2-gunyah.fd");
    public static final String PATH_EDK2_QEMU_FIRMWARE = pathJoin(DATA_DIR, "/usr/share/droidvm/edk2-qemu.fd");
    public static final String PATH_EDK2_VARS = pathJoin(DATA_DIR, "/usr/share/droidvm/edk2-gunyah.vars.fd");

    public static int getUserId() {
        try {
            return Process.myUid() / PER_USER_RANGE;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    @NonNull
    private static String resolveDefaultDataDir() {
        int userId = getUserId();
        if (userId > 0)
            return fmt("/data/user/%d/%s", userId, BuildConfig.APPLICATION_ID);
        return LEGACY_DATA_DIR;
    }

    public static void init(@NonNull Context context) {
        var dir = context.getDataDir();
        if (dir != null) {
            var path = dir.getAbsolutePath();
            if (!path.isEmpty()) sDataDir = path;
        }
    }

    @NonNull
    public static String getDataDir() {
        return sDataDir;
    }

    @NonNull
    public static String getBuiltinKernelPath() {
        return pathJoin(getDataDir(), "/usr/share/droidvm/vmlinuz");
    }

    @NonNull
    public static String getBuiltinInitrdPath() {
        return pathJoin(getDataDir(), "/usr/share/droidvm/initramfs.img");
    }

    @NonNull
    public static String getEdk2FirmwarePath() {
        return pathJoin(getDataDir(), "/usr/share/droidvm/edk2-gunyah.fd");
    }

    @NonNull
    public static String getEdk2QemuFirmwarePath() {
        return pathJoin(getDataDir(), "/usr/share/droidvm/edk2-qemu.fd");
    }

    @NonNull
    public static String getEdk2VarsPath() {
        return pathJoin(getDataDir(), "/usr/share/droidvm/edk2-gunyah.vars.fd");
    }

    public static boolean isAppBuiltinPath(@NonNull String path, @NonNull String suffix) {
        if (path.equals(pathJoin(getDataDir(), suffix)) || path.equals(pathJoin(LEGACY_DATA_DIR, suffix)))
            return true;
        final String userPrefix = "/data/user/";
        final String tail = "/" + BuildConfig.APPLICATION_ID + (suffix.startsWith("/") ? suffix : "/" + suffix);
        if (!path.startsWith(userPrefix) || !path.endsWith(tail)) return false;
        int start = userPrefix.length();
        int end = path.length() - tail.length();
        if (end <= start) return false;
        for (int i = start; i < end; i++) {
            char c = path.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
    /** crosvm arm64 pflash window: AARCH64_PLATFORM_MMIO_SIZE (8 MiB). */
    public static final long PFLASH_MAX_SIZE = 8L * 1024 * 1024;
    public static final String GITHUB_ISSUE_URL = "https://github.com/Droid-VM/DroidVM/issues";
    // droidvm + daemon launcher + native droidvmd are CMake-built APK assets. The
    // third-party daemons (gvswitch/pbridge/bridgedhcp/netbox) and lbx now
    // arrive via the prebuilt tar.xz, extracted to DATA/bin/<name>.
    public static final String[] BINARIES_BUILT = {"droidvm", "daemon", "droidvmd"};
    /**
     * IFA_RT_PRIORITY magic that pbridge tags its ND/ARP-offload proxy
     * addresses with (its --offload-workaround-magic). Host-IP discovery
     * excludes addresses carrying this metric: they are guest addresses
     * pbridge parks on the uplink, not the phone's own addresses.
     */
    public static final long PBRIDGE_OFFLOAD_MAGIC = 4243672773L;

    private Constants() {
    }
}
