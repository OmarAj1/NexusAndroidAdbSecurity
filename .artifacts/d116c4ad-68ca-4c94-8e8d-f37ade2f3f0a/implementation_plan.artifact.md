# Implementation Plan - App v3: Notification-Based ADB Pairing

This plan outlines the steps to transition the ADB pairing process from an Accessibility Service-based approach ("Zero-Touch") to a Notification-based approach. This removes the need for sensitive Accessibility permissions while still automating the IP/Port discovery in the background.

## User Review Required

> [!IMPORTANT]
> This change completely removes the Accessibility Service (`NexusAutomationService`). Users will no longer need to enable Accessibility for the app to function. Instead, they will be prompted to enter the 6-digit pairing code via a system notification after being redirected to the Wireless Debugging settings.

## Proposed Changes

### Core Logic & Services

#### [DELETE] [NexusAutomationService.java](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/java/com/example/nexus/services/NexusAutomationService.java)
Remove the accessibility service that was responsible for clicking buttons and reading screen text.

#### [DELETE] [accessibility_config.xml](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/res/xml/accessibility_config.xml)
Remove the configuration file for the accessibility service.

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/AndroidManifest.xml)
- Remove the `<service>` declaration for `NexusAutomationService`.
- Ensure all necessary permissions for notifications and background services are present.

### UI & UX (MainActivity)

#### [MODIFY] [UserMainActivity.java](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/java/com/example/nexus/UserMainActivity.java)
- **Refactor `startZeroTouchPairing()`**: Remove the check for Accessibility permissions. Instead, it will:
    1. Start NSD (Network Service Discovery) to find pairing services in the background.
    2. Show the pairing notification (which allows the user to enter the code).
    3. Open the Wireless Debugging settings activity.
- **Remove `isAccessibilityServiceEnabled()`**: This is no longer needed.
- **Cleanup `updateAutomationState()`**: Remove references to `NexusAutomationService`.
- **Enhance `onPairingServiceFound()`**: Optionally update the notification to indicate that a pairing service has been found and is ready for the code.

### Web Interface

#### [MODIFY] [ConsolidatedWebAppInterface.java](file:///C:/Users/bla/NexusAndroidAdbSecurity/app/src/main/java/com/example/nexus/interfaces/ConsolidatedWebAppInterface.java)
- **Update `startZeroTouchPairing()`**: Ensure it triggers the new notification-based flow.
- **Cleanup**: Remove or merge `startPairingNotificationMode()` if it becomes redundant.

## Verification Plan

### Manual Verification
1. **Remove Permissions**: Revoke Accessibility permissions for the app if previously granted.
2. **Trigger Pairing**: In the app's UI, click the "Pair" or "Zero-Touch" button.
3. **Check Notification**: Verify that a notification appears asking for the "6-digit Code" with an input field.
4. **Settings Redirect**: Verify that the app opens the system's "Wireless Debugging" settings.
5. **Pairing Flow**:
    - Tap "Pair device with pairing code" in System Settings.
    - Note the 6-digit code.
    - Enter the code in the app's notification.
    - Verify that the app successfully pairs (Toast message or UI update).
6. **Port Discovery**: Ensure the app correctly identifies the ADB port in the background (via NSD) and uses it for pairing without user input.
