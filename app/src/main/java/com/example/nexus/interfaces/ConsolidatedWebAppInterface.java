package com.example.nexus.interfaces;

import android.util.Base64;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import com.example.nexus.managers.AdbPairingManager;
import com.example.nexus.managers.AdbSingleton;
import com.example.nexus.managers.MyAdbManager;
import com.example.nexus.managers.CorpseFinderManager;
import com.example.nexus.managers.ToolActionManager;
import com.example.nexus.services.MockLocationService;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.app.AlertDialog;
import android.provider.Settings;
import android.net.Uri;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.regex.Pattern;

public class ConsolidatedWebAppInterface {
    // [FIX] Made TAG private static final
    private static final String TAG = "NexusInterface";

    // [FIX] Made fields final
    public final CommonInterface common;
    public final ShieldInterface shield;
    private final AppCompatActivity activity;
    private final ExecutorService executor;
    private final AdbPairingManager pairingManager;
    private final WebView webView;
    private final Context context;
    private final CorpseFinderManager corpseManager;
    private final ExecutorService iconExecutor = java.util.concurrent.Executors.newFixedThreadPool(3);

    public ConsolidatedWebAppInterface(AppCompatActivity activity, ExecutorService executor, WebView webView, AdbPairingManager pairingManager) {
        this.activity = activity;
        this.context = activity;
        this.executor = executor;
        this.webView = webView;
        this.pairingManager = pairingManager;
        this.common = new CommonInterface(activity);
        this.shield = new ShieldInterface(activity, common);
        this.corpseManager = new CorpseFinderManager(context, common);
    }

    // --- Standard Methods ---
    // Note: Methods annotated with @JavascriptInterface MUST be public.

    @JavascriptInterface
    public void scanForCorpses() {
        corpseManager.scanForCorpses();
    }

    @JavascriptInterface
    @SuppressWarnings("unused")
    public void setFakeLocation(double lat, double lon) {
        if (!isMockLocationEnabled()) {
            activity.runOnUiThread(() -> {
                new AlertDialog.Builder(activity)
                        .setTitle("GPS Mocking Service Required")
                        .setMessage("To spoof your location, Nexus must be selected as the 'Mock location app' in Developer Options.\n\n1. Open Settings\n2. Go to Developer Options\n3. Tap 'Select mock location app'\n4. Select 'Nexus'")
                        .setPositiveButton("Open Dev Options", (d, w) -> {
                            try {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
                                activity.startActivity(intent);
                            } catch (Exception e) {
                                common.showToast("Enable Developer Options in System Settings first.");
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
            return;
        }

        try {
            Intent intent = new Intent(context, MockLocationService.class);
            intent.setAction(MockLocationService.ACTION_START);
            intent.putExtra(MockLocationService.EXTRA_LAT, lat);
            intent.putExtra(MockLocationService.EXTRA_LON, lon);
            context.startService(intent);
            common.showToast("Location Spoofing Started");
        } catch (Exception e) {
            Log.e(TAG, "Error starting fake location", e);
            common.showToast("GPS Error: " + e.getMessage());
        }
    }

    private boolean isMockLocationEnabled() {
        try {
            // Android 6.0+ Check
            android.app.AppOpsManager opsManager = (android.app.AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
            return (opsManager.checkOp(android.app.AppOpsManager.OPSTR_MOCK_LOCATION, android.os.Process.myUid(), context.getPackageName()) == android.app.AppOpsManager.MODE_ALLOWED);
        } catch (Exception e) {
            return false;
        }
    }

    @JavascriptInterface
    @SuppressWarnings("unused")
    public void stopFakeLocation() {
        try {
            Intent intent = new Intent(context, MockLocationService.class);
            intent.setAction(MockLocationService.ACTION_STOP);
            context.startService(intent);
            Toast.makeText(context, "Fake GPS Stopped", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error stopping fake location", e);
        }
    }

    @JavascriptInterface @SuppressWarnings("unused") public String getNativeCoreVersion() { return common.getNativeCoreVersion(); }
    @JavascriptInterface @SuppressWarnings("unused") public void hapticFeedback(String type) { common.hapticFeedback(type); }

    // [FIX] Parameters t and c are used in delegation
    @JavascriptInterface @SuppressWarnings("unused") public void showToast(String toast) { common.showToast(toast); }
    @JavascriptInterface public void shareText(String t, String c) { common.shareText(t, c); }

    @JavascriptInterface public void pairAdb(String ip, String p, String c) { pairingManager.pairAdb(ip, p, c); }

    // [FIX] Parameter p is used in delegation
    @JavascriptInterface public boolean connectAdb(String ip, String p) { pairingManager.connectAdb(ip, p); return true; }

    @JavascriptInterface @SuppressWarnings("unused") public void startMdnsDiscovery() { pairingManager.startMdnsDiscovery(); }
    @JavascriptInterface @SuppressWarnings("unused") public void stopMdnsDiscovery() { pairingManager.stopMdnsDiscovery(); }
    @JavascriptInterface public void retrieveConnectionInfo() { pairingManager.retrieveConnectionInfo(); }

    @JavascriptInterface
    public void getAppPermissions(String pkg) {
        executor.execute(() -> {
            try {
                MyAdbManager m = AdbSingleton.getInstance().getAdbManager();
                if (m == null || !m.isConnected()) {
                    activity.runOnUiThread(() -> webView.evaluateJavascript("if(window.receivePermissions) window.receivePermissions('[]');", null));
                    return;
                }

                String output = m.runShellCommand("dumpsys package " + pkg);
                JSONArray permissions = new JSONArray();

                // 1. Extract ALL requested permissions first
                Set<String> requested = new HashSet<>();
                String[] lines = output.split("\n");
                boolean inRequestedBlock = false;

                for (String line : lines) {
                    String trimmed = line.trim();
                    if (trimmed.equals("requested permissions:")) {
                        inRequestedBlock = true;
                        continue;
                    }
                    if (inRequestedBlock) {
                        if (trimmed.isEmpty() || (trimmed.contains(":") && !trimmed.contains("android.permission"))) {
                            inRequestedBlock = false;
                            continue;
                        }
                        if (trimmed.contains("android.permission.")) {
                            String p = trimmed.split(":")[0].replace("- ", "").trim();
                            requested.add(p);
                        }
                    }
                }

                // 2. Cross-reference with granted status in the same output
                for (String perm : requested) {
                    JSONObject pObj = new JSONObject();
                    pObj.put("name", perm);
                    // A permission is granted if it appears with granted=true anywhere in the dump
                    pObj.put("granted", output.contains(perm + ": granted=true"));
                    permissions.put(pObj);
                }

                final String result = permissions.toString();
                activity.runOnUiThread(() -> webView.evaluateJavascript("if(window.receivePermissions) window.receivePermissions('" + result + "');", null));

            } catch (Exception e) {
                Log.e(TAG, "Failed to get permissions", e);
                activity.runOnUiThread(() -> webView.evaluateJavascript("if(window.receivePermissions) window.receivePermissions('[]');", null));
            }
        });
    }

    @JavascriptInterface
    public void revokeAllPermissions(String pkg) {
        executor.execute(() -> {
            try {
                MyAdbManager m = AdbSingleton.getInstance().getAdbManager();
                if (m == null || !m.isConnected()) return;

                // We need the list of permissions first to revoke them
                String output = m.runShellCommand("dumpsys package " + pkg);
                String[] lines = output.split("\n");
                for (String line : lines) {
                    String trimmed = line.trim();
                    if (trimmed.contains("android.permission.") && trimmed.contains("granted=true")) {
                        String perm = trimmed.split(":")[0].replace("- ", "").trim();
                        m.runShellCommand("pm revoke " + pkg + " " + perm);
                    }
                }
                common.showToast("All permissions revoked for " + pkg);
                getAppPermissions(pkg); // Refresh
            } catch (Exception e) {
                Log.e(TAG, "Failed to revoke all", e);
            }
        });
    }

    @JavascriptInterface
    public void changePermission(String pkg, String perm, boolean grant) {
        executor.execute(() -> {
            try {
                MyAdbManager m = AdbSingleton.getInstance().getAdbManager();
                if (m == null || !m.isConnected()) return;

                String cmd = (grant ? "pm grant " : "pm revoke ") + pkg + " " + perm;
                m.runShellCommand(cmd);
                common.showToast((grant ? "Granted: " : "Revoked: ") + perm.replace("android.permission.", ""));
                
                // Refresh list
                getAppPermissions(pkg);
            } catch (Exception e) {
                Log.e(TAG, "Failed to change permission", e);
                common.showToast("Permission Error: " + e.getMessage());
            }
        });
    }

    @JavascriptInterface public void startVpn() { shield.startVpn(); }
    @JavascriptInterface public void stopVpn() { shield.stopVpn(); }
    @JavascriptInterface public boolean getVpnStatus() { return shield.getVpnStatus(); }

    // [FIX] Removed conflicting executeCommand(String cmd). Use executeShell(String cmd) instead.
    @JavascriptInterface
    public void executeCommand(String action, String pkg, int userId) {
        executeCommandInternal(action, pkg, userId);
    }

    @JavascriptInterface
    public void checkConnectionStatus() {
        executor.execute(() -> {
            MyAdbManager m = AdbSingleton.getInstance().getAdbManager();
            boolean isConnected = (m != null && m.isConnected());

            activity.runOnUiThread(() -> {
                if (isConnected) {
                    webView.evaluateJavascript("window.adbStatus('Connected');", null);
                    fetchRealPackageListInternal();
                } else {
                    webView.evaluateJavascript("window.adbStatus('Disconnected');", null);
                }
            });
        });
    }

    @JavascriptInterface
    public void startZeroTouchPairing() {
        activity.runOnUiThread(() -> {
            if (activity instanceof com.example.nexus.UserMainActivity) {
                ((com.example.nexus.UserMainActivity) activity).startZeroTouchPairing();
            }
        });
    }

    @JavascriptInterface
    @SuppressWarnings("unused")
    public void startPairingNotificationMode() {
        startZeroTouchPairing();
        common.showToast("Notification ready. Go to Settings!");
    }

    @JavascriptInterface public void getInstalledPackages() { fetchRealPackageListInternal(); }
    @JavascriptInterface @SuppressWarnings("unused") public void getUsers() { fetchUsersInternal(); }

    @JavascriptInterface
    public void fetchToolStats() {
        executor.execute(() -> {
            MyAdbManager manager = AdbSingleton.getInstance().getAdbManager();
            if (manager == null || !manager.isConnected()) return;

            ToolActionManager toolManagerLocal = new ToolActionManager(manager, common);
            String json = toolManagerLocal.getToolStats();

            activity.runOnUiThread(() ->
                    webView.evaluateJavascript("if(window.updateToolStats) window.updateToolStats('" + json + "');", null)
            );
        });
    }

    @JavascriptInterface
    public void executeShell(String cmd) {
        executor.execute(() -> {
            MyAdbManager manager = AdbSingleton.getInstance().getAdbManager();

            if (manager == null || !manager.isConnected()) {
                common.showToast("Error: ADB Not Connected");
                return;
            }

            if (cmd == null || cmd.trim().isEmpty()) return;

            ToolActionManager toolManagerLocal = new ToolActionManager(manager, common);
            boolean handled = toolManagerLocal.handleCommand(cmd);

            if (!handled) {
                try {
                    String output = manager.runShellCommand(cmd);
                    if (!output.isEmpty()) {
                        common.showToast(output);
                    } else {
                        common.showToast("Command Executed");
                    }
                } catch (Exception e) {
                    // [FIX] Log specific exception
                    Log.e(TAG, "Shell execution error", e);
                    common.showToast("Error: " + e.getMessage());
                }
            }
        });
    }

    private void executeCommandInternal(String action, String pkg, int userId) {
        executor.execute(() -> {
            try {
                // Security: Validate package name to prevent shell injection
                if (pkg == null || !Pattern.matches("^[a-zA-Z0-9_.]+$", pkg)) {
                    Log.w(TAG, "Security Alert: Invalid package name rejected -> " + pkg);
                    common.showToast("Security: Invalid Package Name");
                    return;
                }

                MyAdbManager m = AdbSingleton.getInstance().getAdbManager();
                if (m == null || !m.isConnected()) return;

                String cmd = "";
                if ("uninstall".equals(action)) cmd = "pm uninstall --user " + userId + " " + pkg;
                else if ("disable".equals(action)) cmd = "pm disable-user --user " + userId + " " + pkg;
                else if ("enable".equals(action)) cmd = "pm enable --user " + userId + " " + pkg;
                else if ("restore".equals(action)) cmd = "cmd package install-existing --user " + userId + " " + pkg;
                else if ("wipe".equals(action)) cmd = "pm clear --user " + userId + " " + pkg;

                if (!cmd.isEmpty()) {
                    m.runShellCommand(cmd);
                    common.showToast(action + " Done");
                    fetchRealPackageListInternal();
                }
            } catch(Exception e) {
                Log.e(TAG, "executeCommandInternal failed", e);
                common.showToast("Error: " + e.getMessage());
            }
        });
    }

    private void fetchUsersInternal() {
        executor.execute(() -> {
            try {
                MyAdbManager m = AdbSingleton.getInstance().getAdbManager();
                if (m != null && m.isConnected()) {
                    String raw = m.runShellCommand("pm list users");
                    String b64 = Base64.encodeToString(raw.getBytes(), Base64.NO_WRAP);
                    activity.runOnUiThread(() -> webView.evaluateJavascript("if(window.receiveUsers) window.receiveUsers('" + b64 + "');", null));
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to fetch users", e);
            }
        });
    }

    private void fetchRealPackageListInternal() {
        executor.execute(() -> {
            String base64Data = "";
            try {
                MyAdbManager m = AdbSingleton.getInstance().getAdbManager();
                PackageManager pm = context.getPackageManager();

                // 1. Get ALL packages via PackageManager (ensure visibility of apps like WhatsApp)
                List<PackageInfo> installedPackages = pm.getInstalledPackages(0);
                Set<String> installedPackageNames = new HashSet<>();
                for (PackageInfo info : installedPackages) {
                    installedPackageNames.add(info.packageName);
                }
                
                // 2. Get ADB status sets for additional info
                Set<String> disabledAdb = new HashSet<>();
                Set<String> uninstalledAdb = new HashSet<>();
                Set<String> systemAdb = new HashSet<>();

                if (m != null && m.isConnected()) {
                    disabledAdb = fetchPackageSet(m, "pm list packages -d");
                    uninstalledAdb = fetchPackageSet(m, "pm list packages -u");
                    systemAdb = fetchPackageSet(m, "pm list packages -s");
                }

                JSONArray jsonArray = new JSONArray();
                
                // Add installed packages
                for (PackageInfo info : installedPackages) {
                    JSONObject obj = new JSONObject();
                    String pkg = info.packageName;
                    
                    obj.put("pkg", pkg);
                    boolean isSystem = (info.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0;
                    obj.put("type", isSystem ? "System" : "User");

                    String status = "Enabled";
                    if (!info.applicationInfo.enabled) status = "Disabled";
                    // NO ADB CALLS INSIDE LOOP!
                    
                    obj.put("status", status);

                    // Fetch App Label
                    String label = info.applicationInfo.loadLabel(pm).toString();
                    obj.put("name", label);

                    // Check if Launchable (Priority indicator)
                    boolean isLaunchable = pm.getLaunchIntentForPackage(pkg) != null;
                    obj.put("launchable", isLaunchable);

                    jsonArray.put(obj);
                }

                // 3. Add uninstalled packages (those in ADB -u but NOT in installedPackages)
                for (String pkg : uninstalledAdb) {
                    if (!installedPackageNames.contains(pkg)) {
                        JSONObject obj = new JSONObject();
                        obj.put("pkg", pkg);
                        obj.put("type", systemAdb.contains(pkg) ? "System" : "User");
                        obj.put("status", "Uninstalled");
                        obj.put("name", pkg); // Label not easily available for uninstalled
                        obj.put("launchable", false);
                        jsonArray.put(obj);
                    }
                }

                base64Data = Base64.encodeToString(jsonArray.toString().getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);

            } catch (Exception e) {
                Log.e(TAG, "Fetch Error", e);
            }

            if (base64Data == null || base64Data.isEmpty()) {
                base64Data = Base64.encodeToString("[]".getBytes(), Base64.NO_WRAP);
            }
            final String finalData = base64Data;
            activity.runOnUiThread(() -> webView.evaluateJavascript("if(window.receiveAppList) window.receiveAppList('" + finalData + "');", null));
        });
    }

    @JavascriptInterface
    public void getAppIcon(String pkg) {
        iconExecutor.execute(() -> {
            try {
                PackageManager pm = context.getPackageManager();
                android.content.pm.ApplicationInfo appInfo = pm.getApplicationInfo(pkg, 0);
                String base64 = getIconBase64(pm, appInfo);
                activity.runOnUiThread(() -> webView.evaluateJavascript(
                        String.format("if(window.onIconLoaded) window.onIconLoaded('%s', '%s');", pkg, base64), null));
            } catch (Exception e) {
                Log.e(TAG, "Failed to load icon for " + pkg, e);
            }
        });
    }

    private String getIconBase64(PackageManager pm, android.content.pm.ApplicationInfo appInfo) {
        try {
            Drawable icon = appInfo.loadIcon(pm);
            Bitmap bitmap;
            if (icon instanceof android.graphics.drawable.BitmapDrawable) {
                bitmap = ((android.graphics.drawable.BitmapDrawable) icon).getBitmap();
            } else {
                bitmap = Bitmap.createBitmap(icon.getIntrinsicWidth(), icon.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                icon.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                icon.draw(canvas);
            }
            
            // Resize even smaller for performance
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 64, 64, true);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.PNG, 70, outputStream);
            return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private Set<String> fetchPackageSet(MyAdbManager m, String cmd) {
        Set<String> set = new HashSet<>();
        try {
            String out = m.runShellCommand(cmd);
            if (out != null) {
                for (String line : out.split("\n")) {
                    line = line.trim();
                    if (line.startsWith("package:")) set.add(line.substring(8).trim());
                    else if (!line.isEmpty()) set.add(line);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to fetch package set for: " + cmd, e);
        }
        return set;
    }
}
