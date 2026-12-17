**dakota\@emma**:**\~**$ D=10.0.0.131:5555 \
B="$HOME/.local/share/outremer/android/mustang/debloat-$(date +%Y%m%d-%H%M%S)" \
&#x20;\
mkdir -p "$B" \
&#x20;\
echo "=== ENABLED PACKAGES ===" \
adb -s "$D" shell pm list packages -e --user 0 \ \
&#x20;   | tr -d '\r' | sort | tee "$B/enabled.txt" \
&#x20;\
echo "=== DISABLED PACKAGES ===" \
adb -s "$D" shell pm list packages -d --user 0 \ \
&#x20;   | tr -d '\r' | sort | tee "$B/disabled.txt" \
&#x20;\
echo "=== RUNNING AMAZON PROCESSES ===" \
adb -s "$D" shell ps -A \ \
&#x20;   | grep -Ei 'amazon|kindle|alexa|goodreads' \
&#x20;\
echo "=== MEMORY BY PROCESS ===" \
adb -s "$D" shell dumpsys meminfo > "$B/meminfo-before.txt" \
&#x20;\
sed -n '/Total PSS by process\:/,/Total PSS by OOM adjustment:/p' \ \
&#x20;   "$B/meminfo-before.txt" | head -80 \
&#x20;\
echo "Baseline saved to $B" \
\=== ENABLED PACKAGES === \
package:amazon.fireos \
package:amazon.jackson19 \
package:amazon.speech.sim \
package:android \
package:android.amazon.perm \
package:android.ext.services \
package:android.ext.shared \
package:com.amazon.aca \
package:com.amazon.accessorynotifier \
package:com.amazon.adep \
package:com.amazon.advertisingidsettings \
package:com.amazon.afe.app \
package:com.amazon.alta.h2clientservice \
package:com.amazon.android.devicemodelinfo.resources \
package:com.amazon.android.marketplace \
package:com.amazon.appaccesskeyprovider \
package:com.amazon.application.compatibility.enforcer \
package:com.amazon.application.compatibility.enforcer.sdk.library \
package:com.amazon.appverification \
package:com.amazon.bioscope \
package:com.amazon.cardinal \
package:com.amazon.client.metrics \
package:com.amazon.client.metrics.api \
package:com.amazon.cloud9.contentservice \
package:com.amazon.cloud9.kids \
package:com.amazon.cloud9.systembrowserprovider \
package:com.amazon.comms.kids \
package:com.amazon.communication.discovery \
package:com.amazon.connectivitydiag \
package:com.amazon.csapp \
package:com.amazon.dcp \
package:com.amazon.dcp.contracts.framework.library \
package:com.amazon.dcp.contracts.library \
package:com.amazon.dcpms.client \
package:com.amazon.dcpms.fos.service \
package:com.amazon.device.backup \
package:com.amazon.device.backup.sdk.internal.library \
package:com.amazon.device.crashmanager \
package:com.amazon.device.logmanager \
package:com.amazon.device.messaging \
package:com.amazon.device.messaging.sdk.internal.library \
package:com.amazon.device.messaging.sdk.library \
package:com.amazon.device.metrics \
package:com.amazon.device.sale.service \
package:com.amazon.device.settings \
package:com.amazon.device.settings.sdk.internal.library \
package:com.amazon.device.software.ota \
package:com.amazon.device.software.ota.override \
package:com.amazon.device.sync \
package:com.amazon.device.sync.sdk.internal \
package:com.amazon.diode \
package:com.amazon.dp.contacts \
package:com.amazon.dp.fbcontacts \
package:com.amazon.dp.logger \
package:com.amazon.fireinputdevices \
package:com.amazon.firelauncher \
package:com.amazon.fireos.cirruscloud \
package:com.amazon.firespotlight \
package:com.amazon.frameworksettings \
package:com.amazon.geo.mapsv2 \
package:com.amazon.geo.mapsv3.resources \
package:com.amazon.geo.mapsv3.services \
package:com.amazon.glorialist \
package:com.amazon.h2settingsfortablet \
package:com.amazon.hybridadidservice \
package:com.amazon.identity.auth.device.authorization \
package:com.amazon.imp \
package:com.amazon.kindleautomatictimezone \
package:com.amazon.kindle.kso \
package:com.amazon.kindle.otter.oobe \
package:com.amazon.kindle.otter.oobe.forced.ota \
package:com.amazon.kindle.rdmdeviceadmin \
package:com.amazon.kindle.starsight \
package:com.amazon.kindle.unifiedSearch \
package:com.amazon.kor.demo \
package:com.amazon.legalsettings \
package:com.amazon.logan \
package:com.amazon.media.session.monitor \
package:com.amazon.minerva.client.api \
package:com.amazon.parentalcontrols \
package:com.amazon.platform \
package:com.amazon.platform.fdrw \
package:com.amazon.pm \
package:com.amazon.providers.contentsupport \
package:com.amazon.recess \
package:com.amazon.sanjayan \
package:com.amazon.securitysyncclient \
package:com.amazon.settings \
package:com.amazon.settings.systemupdates \
package:com.amazon.sharingservice.android.client.proxy \
package:com.amazon.shpm \
package:com.amazon.sneakpeek \
package:com.amazon.speakscreen \
package:com.amazon.ssmsys \
package:com.amazon.storagemanager \
package:com.amazon.switchaccess.root \
package:com.amazon.sync.provider.ipc \
package:com.amazon.sync.service \
package:com.amazon.tahoe \
package:com.amazon.tcomm \
package:com.amazon.tcomm.client \
package:com.amazon.tcomm.jackson \
package:com.amazon.tv.launcher \
package:com.amazon.tv.ottssocompanionapp \
package:com.amazon.venezia \
package:com.amazon.webview\.chromium \
package:com.amazon.whisperlink.activityview\.android \
package:com.amazon.whisperlink.core.android \
package:com.amazon.whisperplay.contracts \
package:com.amazon.wifilocker \
package:com.amazon.wirelessmetrics.service \
package:com.android.backupconfirm \
package:com.android.bips \
package:com.android.bluetooth \
package:com.android.bluetoothmidiservice \
package:com.android.bookmarkprovider \
package:com.android.calllogbackup \
package:com.android.captiveportallogin \
package:com.android.carrierconfig \
package:com.android.certinstaller \
package:com.android.companiondevicemanager \
package:com.android.cts.ctsshim \
package:com.android.cts.priv.ctsshim \
package:com.android.defcontainer \
package:com.android.documentsui \
package:com.android.externalstorage \
package:com.android.htmlviewer \
package:com.android.internal.display.cutout.emulation.corner \
package:com.android.internal.display.cutout.emulation.double \
package:com.android.internal.display.cutout.emulation.tall \
package:com.android.keychain \
package:com.android.launcher3 \
package:com.android.location.fused \
package:com.android.managedprovisioning \
package:com.android.mtp \
package:com.android.musicfx \
package:com.android.onetimeinitializer \
package:com.android.packageinstaller \
package:com.android.pacprocessor \
package:com.android.printservice.recommendation \
package:com.android.printspooler \
package:com.android.protips \
package:com.android.providers.calendar \
package:com.android.providers.contacts \
package:com.android.providers.downloads \
package:com.android.providers.downloads.ui \
package:com.android.providers.media \
package:com.android.providers.settings \
package:com.android.providers.telephony \
package:com.android.providers.userdictionary \
package:com.android.proxyhandler \
package:com.android.quicksearchbox \
package:com.android.se \
package:com.android.settings \
package:com.android.settings.intelligence \
package:com.android.sharedstoragebackup \
package:com.android.shell \
package:com.android.smspush \
package:com.android.statementservice \
package:com.android.stk \
package:com.android.storagemanager \
package:com.android.systemui \
package:com.android.systemui.theme.dark \
package:com.android.vpndialogs \
package:com.android.wallpaperbackup \
package:com.android.wallpapercropper \
package:com.android.wallpaperpicker \
package:com.baronkiko.launcherhijack \
package:com.fireos.arcus.proxy \
package:com.fireos.usagestats.proxy \
package:com.here.odnp.service \
package:com.ivona.orchestrator \
package:com.ivona.tts.oem \
package:com.llamalab.automate \
package:com.looker.droidify \
package:com.menny.android.anysoftkeyboard \
package:com.svox.pico \
package:com.teslacoilsw\.launcher \
package:io.element.android.x \
package:io.homeassistant.companion.android.minimal \
package:io.panelassistant.android \
package:is.shortcut \
package:jp.co.omronsoft.iwnnime.languagepack.kokr_az \
package:jp.co.omronsoft.iwnnime.languagepack.zhcn_az \
package:jp.co.omronsoft.iwnnime.languagepack.zhtw_az \
package:jp.co.omronsoft.iwnnime.mlaz \
package:me.raffy909.parentalcontrolhide \
package:org.fdroid.fdroid \
package:org.xbmc.kodi \
package:quest.outremer.ultramar.cuculus \
\=== DISABLED PACKAGES === \
package:com.amazon.ags.app \
package:com.amazon.alexa.multimodal.gemini \
package:com.amazon.avod \
package:com.amazon.cloud9 \
package:com.amazon.dee.app \
package:com.amazon.dpcclient \
package:com.amazon.geo.client.maps \
package:com.amazon.imdb.tv.mobile.app \
package:com.amazon.kindle \
package:com.amazon.mp3 \
package:com.amazon.ods.kindleconnect \
package:com.amazon.photos \
package:com.amazon.redstone \
package:com.amazon.smartgenie \
package:com.amazon.wallpaper \
package:com.amazon.weather \
package:com.amazon.webapp \
package:com.amazon.windowshop \
package:com.android.calculator2 \
package:com.android.calendar \
package:com.android.camera2 \
package:com.android.contacts \
package:com.android.deskclock \
package:com.android.email \
package:com.android.music \
package:com.audible.application.kindle \
package:com.goodreads.kindle \
package:com.kingsoft.office.amz \
\=== RUNNING AMAZON PROCESSES === \
system         305     1    9168   2076 0                   0 S fireos.hardware.**amazon**thermal\@1.0-service \
root           338     1   14196   2024 0                   0 S **amazon**filed \
u0_a101       1043   284  915808  32120 0                   0 S com.**amazon**.imp \
u0_a47        1500   284 1064972  46364 0                   0 S **amazon**.speech.sim \
u0_a127       1514   284  948272  32592 0                   0 S com.**amazon**.tcomm \
system       24248   284  953324  50756 0                   0 S com.**amazon**.device.services \
u0_a60       24337   284  963572  51120 0                   0 S com.**amazon**.whisperlink.core.android \
u0_a38       24358   284  977920  48008 0                   0 S com.**amazon**.client.metrics \
u0_a6        24783   284  917180  43788 0                   0 S com.**amazon**.platform \
u0_a163      25055   284  912324  43260 0                   0 S com.**amazon**.webview\.chromium:AWVArcusServiceProcess \
u0_a163      25100   284  911196  37324 0                   0 S com.**amazon**.webview\.chromium:AWVMetricsProcess \
u0_a92       25519   284  956420  43444 0                   0 S com.**amazon**.firelauncher \
u0_i2        25800   820 1464588 256556 0                   0 S com.**amazon**.webview\.chromium:sandboxed_process2 \
\=== MEMORY BY PROCESS === \
Total PSS by process: \
&#x20;   199,204K: com.amazon.webview\.chromium:sandboxed_process2 (pid 25800) \
&#x20;   150,597K: io.panelassistant.android (pid 23702 / activities) \
&#x20;    81,314K: system (pid 566) \
&#x20;    56,473K: com.android.systemui (pid 812) \
&#x20;    51,394K: surfaceflinger (pid 319) \
&#x20;    24,936K: io.homeassistant.companion.android.minimal (pid 25000) \
&#x20;    22,954K: com.menny.android.anysoftkeyboard (pid 24763) \
&#x20;    22,263K: amazon.speech.sim (pid 1500) \
&#x20;    21,497K: com.android.launcher3 (pid 24223 / activities) \
&#x20;    11,431K: com.amazon.firelauncher (pid 25519) \
&#x20;    11,218K: com.amazon.client.metrics (pid 24358) \
&#x20;    10,356K: android.hardware.graphics.composer\@2.1-service (pid 297) \
&#x20;    10,296K: com.amazon.whisperlink.core.android (pid 24337) \
&#x20;    10,241K: camerahalserver (pid 361) \
&#x20;     9,759K: com.llamalab.automate (pid 24841) \
&#x20;     9,120K: me.raffy909.parentalcontrolhide (pid 24884) \
&#x20;     8,528K: /init (pid 1) \
&#x20;     7,910K: com.amazon.device.services (pid 24248) \
&#x20;     7,741K: logd (pid 248) \
&#x20;     7,606K: com.amazon.tcomm (pid 1514) \
&#x20;     6,792K: com.android.bluetooth (pid 791) \
&#x20;     6,077K: com.amazon.imp (pid 1043) \
&#x20;     5,970K: com.amazon.platform (pid 24783) \
&#x20;     5,406K: com.here.odnp.service:remote (pid 24819) \
&#x20;     5,161K: android.ext.services (pid 24865) \
&#x20;     5,078K: com.amazon.webview\.chromium:AWVArcusServiceProcess (pid 25055) \
&#x20;     4,369K: webview_zygote (pid 820) \
&#x20;     4,220K: com.amazon.webview\.chromium:AWVMetricsProcess (pid 25100) \
&#x20;     4,070K: fireos.hardware.audio\@2.0-service (pid 306) \
&#x20;     3,187K: audioserver (pid 314) \
&#x20;     3,136K: com.android.se (pid 1532) \
&#x20;     2,771K: zygote (pid 284) \
&#x20;     2,161K: media.codec (pid 358) \
&#x20;     2,094K: media.extractor (pid 351) \
&#x20;     2,027K: mediaserver (pid 353) \
&#x20;     1,802K: netd (pid 283) \
&#x20;     1,767K: cameraserver (pid 337) \
&#x20;     1,668K: storaged (pid 355) \
&#x20;     1,598K: sleep (pid 26878) \
&#x20;     1,523K: drmserver (pid 346) \
&#x20;     1,497K: media.metrics (pid 352) \
&#x20;     1,443K: vendor.mediatek.hardware.power\@2.0-service (pid 312) \
&#x20;     1,368K: adbd (pid 23343) \
&#x20;     1,282K: sh (pid 389) \
&#x20;     1,233K: installd (pid 348) \
&#x20;     1,224K: hwservicemanager (pid 250) \
&#x20;     1,143K: android.hardware.graphics.allocator\@2.0-service (pid 296) \
&#x20;     1,123K: wpa_supplicant (pid 852) \
&#x20;     1,091K: vold (pid 255) \
&#x20;     1,088K: dumpsys (pid 26916) \
&#x20;     1,084K: android.hardware.wifi\@1.0-service-mediatek (pid 304) \
&#x20;     1,058K: vendor.mediatek.hardware.aal\@2.0-service (pid 370) \
&#x20;     1,054K: android.hardware.sensors\@1.0-service-mediatek (pid 360) \
&#x20;     1,017K: fireos.hardware.amazonthermal\@1.0-service (pid 305) \
&#x20;       987K: wificond (pid 356) \
&#x20;       985K: android.hardware.drm\@1.0-service (pid 292) \
&#x20;       970K: keystore (pid 349) \
&#x20;       919K: statsd (pid 354) \
&#x20;       862K: perfmonitord (pid 1243) \
&#x20;       850K: android.hardware.drm\@1.1-service.widevine (pid 294) \
&#x20;       832K: mediadrmserver (pid 350) \
&#x20;       808K: gatekeeperd (pid 373) \
&#x20;       778K: android.hardware.health\@2.0-service (pid 298) \
&#x20;       767K: ueventd (pid 228) \
&#x20;       756K: android.hardware.bluetooth\@1.0-service-mediatek (pid 289) \
&#x20;       753K: android.hardware.drm\@1.1-service.clearkey (pid 293) \
&#x20;       720K: android.hardware.keymaster\@3.0-service (pid 254) \
&#x20;       714K: android.hardware.configstore\@1.1-service (pid 291) \
&#x20;       713K: incidentd (pid 347) \
&#x20;       694K: amazonfiled (pid 338) \
&#x20;       693K: android.hardware.cas\@1.0-service (pid 290) \
&#x20;       685K: fireos.hardware.fireosdha\@1.0-service (pid 309) \
&#x20;       674K: /init (pid 226) \
&#x20;       672K: android.hardware.memtrack\@1.0-service (pid 301) \
&#x20;       671K: thermalserviced (pid 320) \
&#x20;       664K: android.hardware.light\@2.0-service-mediatek (pid 299) \
&#x20;       628K: servicemanager (pid 249) \
&#x20;       613K: netdagent (pid 385) \
&#x20;       608K: android.hardware.usb\@1.0-service (pid 302) \
Baseline saved to /home/dakota/.local/share/outremer/android/mustang/debloat-20261216-221236 \
**dakota\@emma**:**\~**$ \
&#x20;\
&#x20;&#x20;