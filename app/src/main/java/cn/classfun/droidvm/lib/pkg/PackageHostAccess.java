// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright DroidVM contributors
// Additional permissions apply; see ADDITIONAL-PERMISSIONS in the repository root.
package cn.classfun.droidvm.lib.pkg;

import cn.classfun.droidvm.lib.Constants;

import androidx.annotation.NonNull;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cn.classfun.droidvm.lib.store.vm.VmHostAccess;

/**
 * The host access a VM package would bring in, as droidvmd's pkg::package_host_access sees it:
 * vm_import removes these options unless the request carries accept_host_access, so the import
 * screen asks with the same list in front of the user.
 */
public final class PackageHostAccess {
    // pkg::builtin_boot_file: files the app ships, which export leaves out of packages.
    private static final Set<String> APEX_BOOT_FILES = Set.of(
        "/apex/com.android.virt/etc/fs/microdroid_kernel",
        "/apex/com.android.virt/etc/microdroid_initrd_normal.img",
        "/apex/com.android.virt/etc/microdroid_initrd_debuggable.img");

    private static final String[] APP_BOOT_SUFFIXES = {
        "/usr/share/droidvm/vmlinuz",
        "/usr/share/droidvm/initramfs.img",
        "/usr/share/droidvm/edk2-gunyah.fd",
        "/usr/share/droidvm/edk2-gunyah.vars.fd",
        "/usr/share/droidvm/edk2-qemu.fd",
    };

    private static boolean isBuiltinBootFile(@NonNull String path) {
        if (APEX_BOOT_FILES.contains(path)) return true;
        for (var suffix : APP_BOOT_SUFFIXES) {
            if (Constants.isAppBuiltinPath(path, suffix)) return true;
        }
        return false;
    }

    private PackageHostAccess() {
    }

    @NonNull
    public static List<VmHostAccess.Finding> of(@NonNull PackageManifest manifest) throws JSONException {
        var vm = new JSONObject(manifest.vm.toJson().toString());
        // The import points these at the files extracted from the package.
        var supplied = new HashSet<String>();
        for (var boot : manifest.boots) if (boot.kind != null) supplied.add(boot.kind);
        var boot = vm.optJSONObject("boot");
        if (boot != null) {
            var uefi = boot.optJSONObject("uefi");
            var linux = boot.optJSONObject("linux");
            if (supplied.contains("uefi") && uefi != null) uefi.remove("firmware");
            if (supplied.contains("kernel") && linux != null) linux.remove("kernel");
            if (supplied.contains("initrd") && linux != null) linux.remove("initrd");
        }
        return VmHostAccess.findings(vm, PackageHostAccess::isBuiltinBootFile);
    }
}
