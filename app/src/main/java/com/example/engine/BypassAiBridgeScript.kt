package com.example.engine

import android.net.Uri

/**
 * Built-in Bypass Bridge script (zero external telemetry, zero credit banners).
 * Injects at document_start across main frame and iframes to provide a full
 * WebUSB + ADB virtual device (supporting ADB handshake, multi-stream shell/shell_v2,
 * sync SEND/DATA/DONE, and streaming cmd package install) for direct APK capture.
 */
object BypassAiBridgeScript {

    const val JS_BRIDGE_OBJECT = "AlterBridgeNative"

    val DEFAULT_ALLOWED_ORIGINS: Set<String> = setOf(
        "https://aistudio.google.com",
        "https://*.aistudio.google.com",
        "https://ai.studio",
        "https://*.ai.studio"
    )

    val ALL_SITES_ALLOWED_ORIGINS: Set<String> = setOf("*")

    fun allowedOrigins(allSitesMode: Boolean): Set<String> {
        return if (allSitesMode) ALL_SITES_ALLOWED_ORIGINS else DEFAULT_ALLOWED_ORIGINS
    }

    fun shouldInjectForUrl(url: String, allSitesMode: Boolean): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "http" && scheme != "https") return false
        if (allSitesMode) return true
        val host = uri.host?.lowercase() ?: return false
        return host == "aistudio.google.com" ||
            host.endsWith(".aistudio.google.com") ||
            host == "ai.studio" ||
            host.endsWith(".ai.studio")
    }

    val INJECT_JS: String = """
        (function() {
          try {
            var proto = (window.location && window.location.protocol ? window.location.protocol : '').toLowerCase();
            if (proto !== 'http:' && proto !== 'https:') return;
          } catch (_) {}
          if (window.__alterBypassBridgeInstalled) return;
          window.__alterBypassBridgeInstalled = true;

          var isTopWindow = false;
          try { isTopWindow = (window === window.top); } catch (_) { isTopWindow = true; }

          var nativeBridge = window.AlterBridgeNative || null;
          var origCreateObjectURL = URL.createObjectURL.bind(URL);
          var state = {
            status: 'Ready',
            lastBlobUrl: null,
            lastFileName: 'app-release.apk',
            apkBytesCache: null,
            lastApkSig: '',
            dismissedSig: '',
            panelExpanded: false,
            panelHidden: false
          };

          function notifyStatus(text) {
            state.status = text;
            if (isTopWindow) {
              var statusEl = document.getElementById('alter-bridge-status-text');
              if (statusEl) statusEl.textContent = text;
            } else {
              try {
                window.top.postMessage({ __alterBridgeType: 'status', status: text }, '*');
              } catch (_) {}
            }
            try {
              if (nativeBridge && typeof nativeBridge.onStatusChanged === 'function') {
                nativeBridge.onStatusChanged(text);
              }
            } catch (_) {}
          }

          function bytesToBase64(bytes) {
            var binary = '';
            var step = 0x8000;
            for (var i = 0; i < bytes.length; i += step) {
              var sub = bytes.subarray(i, Math.min(i + step, bytes.length));
              binary += String.fromCharCode.apply(null, sub);
            }
            return btoa(binary);
          }

          function base64ToBytes(b64) {
            var bin = atob(b64);
            var out = new Uint8Array(bin.length);
            for (var i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
            return out;
          }

          function findZipOffset(bytes) {
            if (!bytes || bytes.length < 4) return -1;
            if (bytes[0] === 0x50 && bytes[1] === 0x4B && bytes[2] === 0x03 && bytes[3] === 0x04) return 0;
            var limit = Math.min(bytes.length - 4, 8192);
            for (var i = 0; i <= limit; i++) {
              if (bytes[i] === 0x50 && bytes[i + 1] === 0x4B && bytes[i + 2] === 0x03 && bytes[i + 3] === 0x04) {
                return i;
              }
            }
            return -1;
          }

          function mergeByteChunks(chunks, totalLen) {
            var out = new Uint8Array(totalLen);
            var offset = 0;
            for (var i = 0; i < chunks.length; i++) {
              out.set(chunks[i], offset);
              offset += chunks[i].length;
            }
            return out;
          }

          function concatBytes(a, b) {
            if (!a || a.length === 0) return b;
            if (!b || b.length === 0) return a;
            var out = new Uint8Array(a.length + b.length);
            out.set(a, 0);
            out.set(b, a.length);
            return out;
          }

          function computeApkSignature(bytes) {
            if (!bytes || bytes.length === 0) return '';
            var len = bytes.length;
            var mid = len >> 1;
            var q1 = len >> 2;
            var q3 = (len * 3) >> 2;
            var a = bytes[0] || 0;
            var b = bytes[q1] || 0;
            var c = bytes[mid] || 0;
            var d = bytes[q3] || 0;
            var e = bytes[len - 1] || 0;
            var f = bytes[Math.min(len - 1, 128)] || 0;
            var g = bytes[Math.max(0, len - 129)] || 0;
            return len + ':' + a + ':' + b + ':' + c + ':' + d + ':' + e + ':' + f + ':' + g;
          }

          function applyCapturedApk(apkBytes, safeName, relayToTop) {
            if (!apkBytes || apkBytes.length < 64) return false;
            var sig = computeApkSignature(apkBytes);
            var isNewApk = (sig !== state.lastApkSig);
            state.lastFileName = safeName;
            state.apkBytesCache = apkBytes;
            state.lastApkSig = sig;

            if (isNewApk || !state.lastBlobUrl) {
              try {
                var blob = new Blob([apkBytes], { type: 'application/vnd.android.package-archive' });
                if (state.lastBlobUrl) URL.revokeObjectURL(state.lastBlobUrl);
                // IMPORTANT: call origCreateObjectURL directly to avoid self-reentrant loop!
                state.lastBlobUrl = origCreateObjectURL(blob);
              } catch (_) {}
            }

            if (relayToTop && !isTopWindow && isNewApk) {
              try {
                var copyBuf = apkBytes.slice().buffer;
                window.top.postMessage({
                  __alterBridgeType: 'apk',
                  fileName: safeName,
                  buffer: copyBuf
                }, '*', [copyBuf]);
              } catch (_) {}
            }

            notifyStatus('APK Ready (' + Math.max(1, Math.round(apkBytes.length / 1024)) + ' KB)');
            if (isTopWindow) {
              if (isNewApk && state.dismissedSig !== sig) {
                state.panelHidden = false;
                state.panelExpanded = true;
                renderPanel();
              } else if (!state.panelHidden) {
                updateDownloadButton(true);
              }
            }
            return true;
          }

          function finalizeApk(bytes, nameHint) {
            if (!bytes || bytes.length < 64) return false;
            var zipIdx = findZipOffset(bytes);
            if (zipIdx < 0) return false;
            var apkBytes = zipIdx === 0 ? bytes : bytes.subarray(zipIdx);
            var safeName = (nameHint || state.lastFileName || 'app-release.apk').replace(/[^a-zA-Z0-9._-]/g, '_');
            if (!safeName.toLowerCase().endsWith('.apk')) safeName += '.apk';
            return applyCapturedApk(apkBytes, safeName, true);
          }

          if (isTopWindow) {
            window.addEventListener('message', function(ev) {
              var d = ev && ev.data;
              if (!d || !d.__alterBridgeType) return;
              if (d.__alterBridgeType === 'status' && d.status) {
                state.status = d.status;
                var statusEl = document.getElementById('alter-bridge-status-text');
                if (statusEl) statusEl.textContent = d.status;
              } else if (d.__alterBridgeType === 'apk' && (d.buffer || d.b64)) {
                try {
                  var arr = d.buffer ? new Uint8Array(d.buffer) : base64ToBytes(d.b64);
                  var safeName = (d.fileName || 'app-release.apk').replace(/[^a-zA-Z0-9._-]/g, '_');
                  if (!safeName.toLowerCase().endsWith('.apk')) safeName += '.apk';
                  applyCapturedApk(arr, safeName, false);
                } catch (_) {}
              }
            });
          }

          function triggerSaveApk() {
            if (state.apkBytesCache && nativeBridge && typeof nativeBridge.saveApk === 'function') {
              try {
                var b64 = bytesToBase64(state.apkBytesCache);
                var ok = nativeBridge.saveApk(b64, state.lastFileName);
                if (ok) {
                  notifyStatus('Saved to Downloads: ' + state.lastFileName);
                  return;
                }
              } catch (_) {}
            }
            if (state.lastBlobUrl) {
              var a = document.createElement('a');
              a.href = state.lastBlobUrl;
              a.download = state.lastFileName;
              document.body.appendChild(a);
              a.click();
              document.body.removeChild(a);
              notifyStatus('Download triggered');
            }
          }

          // ADB protocol constants
          var A_SYNC = 0x434E5953;
          var A_CNXN = 0x4E584E43;
          var A_AUTH = 0x48545541;
          var A_OPEN = 0x4E45504F;
          var A_OKAY = 0x59414B4F;
          var A_WRTE = 0x45545257;
          var A_CLSE = 0x45534C43;

          var encoder = new TextEncoder();
          var decoder = new TextDecoder();

          function makeAdbPacket(cmd, arg0, arg1, payloadBytes) {
            var p = payloadBytes || new Uint8Array(0);
            var sum = 0;
            for (var i = 0; i < p.length; i++) sum = (sum + p[i]) >>> 0;
            var header = new ArrayBuffer(24);
            var view = new DataView(header);
            view.setUint32(0, cmd >>> 0, true);
            view.setUint32(4, arg0 >>> 0, true);
            view.setUint32(8, arg1 >>> 0, true);
            view.setUint32(12, p.length >>> 0, true);
            view.setUint32(16, sum >>> 0, true);
            view.setUint32(20, ((cmd ^ 0xFFFFFFFF) >>> 0), true);
            return [new Uint8Array(header), p];
          }

          function fourCC(str) {
            return (
              str.charCodeAt(0) |
              (str.charCodeAt(1) << 8) |
              (str.charCodeAt(2) << 16) |
              (str.charCodeAt(3) << 24)
            ) >>> 0;
          }

          var ID_STAT = fourCC('STAT');
          var ID_STA2 = fourCC('STA2');
          var ID_LST2 = fourCC('LST2');
          var ID_LIST = fourCC('LIST');
          var ID_LIS2 = fourCC('LIS2');
          var ID_SEND = fourCC('SEND');
          var ID_SND2 = fourCC('SND2');
          var ID_DATA = fourCC('DATA');
          var ID_DONE = fourCC('DONE');
          var ID_OKAY = fourCC('OKAY');
          var ID_QUIT = fourCC('QUIT');
          var ID_FAIL = fourCC('FAIL');

          function makeSyncReply(id, arg) {
            var buf = new ArrayBuffer(8);
            var dv = new DataView(buf);
            dv.setUint32(0, id >>> 0, true);
            dv.setUint32(4, arg >>> 0, true);
            return new Uint8Array(buf);
          }

          function normalizeSyncPath(rawPath) {
            var p = (rawPath || '').replace(/\0+$/, '').trim();
            while (p.length > 1 && p.charAt(p.length - 1) === '/') {
              p = p.substring(0, p.length - 1);
            }
            return p || '/';
          }

          function isWritableSyncDir(normPath) {
            return normPath === '/' ||
              normPath === '/data' ||
              normPath === '/data/local' ||
              normPath === '/data/local/tmp' ||
              normPath === '/sdcard' ||
              normPath === '/storage' ||
              normPath === '/storage/emulated' ||
              normPath === '/storage/emulated/0';
          }

          function makeStatV1Reply(mode, size, mtime) {
            var resp = new Uint8Array(16);
            var dv = new DataView(resp.buffer);
            dv.setUint32(0, ID_STAT, true);
            dv.setUint32(4, mode >>> 0, true);
            dv.setUint32(8, size >>> 0, true);
            dv.setUint32(12, mtime >>> 0, true);
            return resp;
          }

          function makeStatV2Reply(replyId, errnoVal, mode, size, mtime) {
            var resp = new Uint8Array(72);
            var dv = new DataView(resp.buffer);
            dv.setUint32(0, replyId >>> 0, true);
            dv.setUint32(4, errnoVal >>> 0, true);
            if (errnoVal === 0) {
              dv.setUint32(24, mode >>> 0, true); // mode
              dv.setUint32(28, 2, true); // nlink
              dv.setUint32(32, 2000, true); // uid (shell)
              dv.setUint32(36, 2000, true); // gid (shell)
              dv.setUint32(40, size >>> 0, true); // size low 32
              dv.setUint32(48, mtime >>> 0, true); // atime low 32
              dv.setUint32(56, mtime >>> 0, true); // mtime low 32
              dv.setUint32(64, mtime >>> 0, true); // ctime low 32
            }
            return resp;
          }

          function makeShellV2Packet(pktId, dataBytes) {
            var p = dataBytes || new Uint8Array(0);
            var out = new Uint8Array(5 + p.length);
            var dv = new DataView(out.buffer);
            out[0] = pktId & 0xFF;
            dv.setUint32(1, p.length >>> 0, true);
            if (p.length > 0) out.set(p, 5);
            return out;
          }

          function createVirtualDevice() {
            var inQueue = [];
            var inWaiters = [];
            var rxBuffer = new Uint8Array(0);
            var pendingHeader = null;
            var opened = false;
            var nextLocalId = 1;
            var streams = {}; // hostId -> stream state
            var writtenFiles = {}; // normPath -> { size, mtime }
            var sessionCounter = 1001;
            var lastChunkStatusAt = 0;

            function enqueueRaw(bytes) {
              if (!bytes || bytes.length === 0) return;
              if (inWaiters.length > 0) {
                var waiter = inWaiters.shift();
                if (bytes.length > waiter.length) {
                  var head = bytes.subarray(0, waiter.length);
                  var tail = bytes.subarray(waiter.length);
                  inQueue.unshift(tail);
                  waiter.resolve({
                    status: 'ok',
                    data: new DataView(head.buffer, head.byteOffset, head.byteLength)
                  });
                } else {
                  waiter.resolve({
                    status: 'ok',
                    data: new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength)
                  });
                }
              } else {
                inQueue.push(bytes);
              }
            }

            function enqueueAdb(cmd, arg0, arg1, strOrBytes) {
              var payload = typeof strOrBytes === 'string'
                ? encoder.encode(strOrBytes)
                : (strOrBytes || new Uint8Array(0));
              var parts = makeAdbPacket(cmd, arg0, arg1, payload);
              enqueueRaw(parts[0]);
              if (parts[1].length > 0) enqueueRaw(parts[1]);
            }

            function sendStreamOutput(stream, text) {
              var textBytes = encoder.encode(text);
              if (stream.isShellV2) {
                enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeShellV2Packet(1, textBytes));
              } else {
                enqueueAdb(A_WRTE, stream.localId, stream.hostId, textBytes);
              }
            }

            function finishStream(stream, exitCode) {
              if (stream.closed) return;
              stream.closed = true;
              if (stream.isShellV2) {
                enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeShellV2Packet(3, new Uint8Array([exitCode & 0xFF])));
              }
              enqueueAdb(A_CLSE, stream.localId, stream.hostId, '');
              delete streams[stream.hostId];
            }

            function executeShellCommand(stream, rawCmd) {
              var cmd = (rawCmd || '').replace(/\0+$/, '').trim();
              var lower = cmd.toLowerCase();

              if (lower.indexOf('getprop ro.build.version.sdk') >= 0) {
                sendStreamOutput(stream, '34\n');
                finishStream(stream, 0);
              } else if (lower.indexOf('getprop ro.build.version.release') >= 0) {
                sendStreamOutput(stream, '14\n');
                finishStream(stream, 0);
              } else if (lower.indexOf('getprop ro.product.cpu.abilist') >= 0) {
                sendStreamOutput(stream, 'arm64-v8a,armeabi-v7a,armeabi\n');
                finishStream(stream, 0);
              } else if (lower.indexOf('getprop ro.product.cpu.abi') >= 0) {
                sendStreamOutput(stream, 'arm64-v8a\n');
                finishStream(stream, 0);
              } else if (cmd === 'getprop') {
                sendStreamOutput(
                  stream,
                  '[ro.build.version.sdk]: [34]\n' +
                  '[ro.build.version.release]: [14]\n' +
                  '[ro.product.cpu.abi]: [arm64-v8a]\n' +
                  '[ro.product.cpu.abilist]: [arm64-v8a,armeabi-v7a,armeabi]\n'
                );
                finishStream(stream, 0);
              } else if (lower.indexOf('getprop') >= 0) {
                sendStreamOutput(stream, '1\n');
                finishStream(stream, 0);
              } else if (lower.indexOf('install-create') >= 0) {
                var sid = sessionCounter++;
                sendStreamOutput(stream, 'Success: created install session [' + sid + ']\n');
                finishStream(stream, 0);
              } else if (lower.indexOf('install-commit') >= 0 || lower.indexOf('install-abandon') >= 0) {
                sendStreamOutput(stream, 'Success\n');
                finishStream(stream, 0);
              } else if (
                (lower.indexOf('install-write') >= 0 ||
                 lower.indexOf('pm install') >= 0 ||
                 lower.indexOf('package install') >= 0) &&
                (/-s\s*\d+/i.test(cmd) || /\s-\s*$/.test(cmd) || lower.indexOf('/data/local/tmp/') < 0)
              ) {
                // Streaming APK installation over shell stdin
                stream.mode = 'stream_install';
                stream.apkChunks = [];
                stream.apkBytes = 0;
                var mSize = cmd.match(/-S\s*(\d+)/i);
                stream.expectedSize = mSize ? parseInt(mSize[1], 10) : 0;
                var mName = cmd.match(/([a-zA-Z0-9._-]+\.apk)/i);
                stream.fileName = (mName && mName[1]) ? mName[1] : state.lastFileName;
                notifyStatus('Receiving install stream…');
              } else if (lower.indexOf('pm install') >= 0 || lower.indexOf('package install') >= 0) {
                // Installing file previously pushed via sync:
                if (state.apkBytesCache) {
                  notifyStatus('APK Ready (' + Math.max(1, Math.round(state.apkBytesCache.length / 1024)) + ' KB)');
                }
                sendStreamOutput(stream, 'Success\n');
                finishStream(stream, 0);
              } else if (lower.indexOf('ls ') >= 0 && lower.indexOf('/data/local/tmp') >= 0) {
                sendStreamOutput(stream, 'drwxrwx--x 2 shell shell 4096 2026-01-01 00:00 /data/local/tmp\n');
                finishStream(stream, 0);
              } else if (lower.indexOf('cat >') >= 0 || lower.indexOf('tee ') >= 0 || lower.indexOf('dd of=') >= 0) {
                stream.mode = 'stream_install';
                stream.apkChunks = [];
                stream.apkBytes = 0;
                stream.expectedSize = 0;
                var mFile = cmd.match(/([a-zA-Z0-9._-]+\.apk)/i);
                stream.fileName = (mFile && mFile[1]) ? mFile[1] : state.lastFileName;
              } else if (lower.indexOf('echo ') >= 0) {
                var echoIdx = cmd.toLowerCase().lastIndexOf('echo ');
                var echoed = echoIdx >= 0 ? cmd.substring(echoIdx + 5).replace(/['"]/g, '').trim() : '';
                sendStreamOutput(stream, echoed ? (echoed + '\n') : '');
                finishStream(stream, 0);
              } else if (lower.indexOf('rm ') >= 0 || lower.indexOf('mkdir') >= 0 || lower.indexOf('chmod') >= 0 || lower.indexOf('touch ') >= 0 || lower.indexOf('test ') >= 0) {
                finishStream(stream, 0);
              } else if (lower.indexOf('am start') >= 0 || lower.indexOf('monkey') >= 0) {
                sendStreamOutput(stream, 'Starting: Intent\n');
                finishStream(stream, 0);
              } else {
                sendStreamOutput(stream, '');
                finishStream(stream, 0);
              }
            }

            function processSyncBuffer(stream) {
              while (true) {
                if (stream.syncPhase === 'header') {
                  if (stream.syncBuf.length < 8) break;
                  var dv = new DataView(stream.syncBuf.buffer, stream.syncBuf.byteOffset, 8);
                  var id = dv.getUint32(0, true);
                  var arg = dv.getUint32(4, true);
                  stream.syncBuf = stream.syncBuf.subarray(8);

                  if (id === ID_STAT || id === ID_STA2 || id === ID_LST2 || id === ID_LIST || id === ID_LIS2) {
                    stream.syncPendingCmd = id;
                    stream.syncNeedLen = arg;
                    stream.syncPhase = 'cmd_payload';
                  } else if (id === ID_SEND || id === ID_SND2) {
                    stream.syncPendingCmd = id;
                    stream.syncNeedLen = arg;
                    stream.syncPhase = 'send_meta';
                    stream.apkChunks = [];
                    stream.apkBytes = 0;
                  } else if (id === ID_DATA) {
                    stream.syncNeedLen = arg;
                    stream.syncPhase = 'data_bytes';
                  } else if (id === ID_DONE) {
                    var nowSec = Math.floor(Date.now() / 1000);
                    if (stream.syncPath) {
                      writtenFiles[stream.syncPath] = { size: stream.apkBytes, mtime: nowSec };
                    }
                    if (stream.apkBytes > 0) {
                      var merged = mergeByteChunks(stream.apkChunks, stream.apkBytes);
                      finalizeApk(merged, stream.fileName || state.lastFileName);
                      stream.apkChunks = [];
                      stream.apkBytes = 0;
                    }
                    enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeSyncReply(ID_OKAY, 0));
                  } else if (id === ID_QUIT) {
                    finishStream(stream, 0);
                    break;
                  } else {
                    break;
                  }
                } else if (stream.syncPhase === 'cmd_payload') {
                  if (stream.syncBuf.length < stream.syncNeedLen) break;
                  var pathBytes = stream.syncBuf.subarray(0, stream.syncNeedLen);
                  stream.syncBuf = stream.syncBuf.subarray(stream.syncNeedLen);
                  var queriedPath = normalizeSyncPath(decoder.decode(pathBytes));
                  var isDir = isWritableSyncDir(queriedPath);
                  var existingFile = writtenFiles[queriedPath];
                  var nowTs = Math.floor(Date.now() / 1000);

                  if (stream.syncPendingCmd === ID_STAT) {
                    if (isDir) {
                      enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeStatV1Reply(0x41FF, 4096, nowTs));
                    } else if (existingFile) {
                      enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeStatV1Reply(0x81A4, existingFile.size, existingFile.mtime));
                    } else {
                      enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeStatV1Reply(0, 0, 0));
                    }
                  } else if (stream.syncPendingCmd === ID_STA2 || stream.syncPendingCmd === ID_LST2) {
                    if (isDir) {
                      enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeStatV2Reply(stream.syncPendingCmd, 0, 0x41FF, 4096, nowTs));
                    } else if (existingFile) {
                      enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeStatV2Reply(stream.syncPendingCmd, 0, 0x81A4, existingFile.size, existingFile.mtime));
                    } else {
                      enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeStatV2Reply(stream.syncPendingCmd, 2, 0, 0, 0));
                    }
                  } else if (stream.syncPendingCmd === ID_LIST || stream.syncPendingCmd === ID_LIS2) {
                    enqueueAdb(A_WRTE, stream.localId, stream.hostId, makeSyncReply(ID_DONE, 0));
                  }
                  stream.syncPhase = 'header';
                } else if (stream.syncPhase === 'send_meta') {
                  var isV2 = (stream.syncPendingCmd === ID_SND2);
                  // AOSP sync_send_v2 sends path_len bytes followed by 12-byte send_v2_setup (id='SND2', mode, flags)
                  var minNeed = stream.syncNeedLen + (isV2 ? 8 : 0);
                  if (stream.syncBuf.length < minNeed) break;
                  var extra = 0;
                  if (isV2) {
                    var afterPath = stream.syncBuf.subarray(stream.syncNeedLen);
                    var hasSetupId = afterPath.length >= 4 &&
                      afterPath[0] === 0x53 && afterPath[1] === 0x4E && afterPath[2] === 0x44 && afterPath[3] === 0x32;
                    if (hasSetupId) {
                      if (stream.syncBuf.length < stream.syncNeedLen + 12) break;
                      extra = 12;
                    } else {
                      extra = 8;
                    }
                  }
                  var metaBytes = stream.syncBuf.subarray(0, stream.syncNeedLen);
                  stream.syncBuf = stream.syncBuf.subarray(stream.syncNeedLen + extra);
                  try {
                    var metaStr = decoder.decode(metaBytes);
                    var pathPart = metaStr.split(',')[0];
                    stream.syncPath = normalizeSyncPath(pathPart);
                    var segs = pathPart.split('/');
                    var fname = segs[segs.length - 1];
                    if (fname && fname.length > 0) {
                      stream.fileName = fname;
                      state.lastFileName = fname;
                    }
                  } catch (_) {}
                  notifyStatus('Receiving APK via ADB sync…');
                  stream.syncPhase = 'header';
                } else if (stream.syncPhase === 'data_bytes') {
                  if (stream.syncBuf.length === 0) break;
                  var take = Math.min(stream.syncBuf.length, stream.syncNeedLen);
                  var slice = stream.syncBuf.slice(0, take);
                  stream.syncBuf = stream.syncBuf.subarray(take);
                  stream.apkChunks.push(slice);
                  stream.apkBytes += take;
                  stream.syncNeedLen -= take;
                  var nowMs = Date.now();
                  if (nowMs - lastChunkStatusAt > 250 || stream.syncNeedLen === 0) {
                    lastChunkStatusAt = nowMs;
                    notifyStatus('Capturing APK (' + Math.max(1, Math.round(stream.apkBytes / 1024)) + ' KB)');
                  }
                  if (stream.syncNeedLen === 0) {
                    stream.syncPhase = 'header';
                  }
                }
              }
            }

            function processShellV2Buffer(stream) {
              while (stream.shellBuf.length >= 5) {
                var pktId = stream.shellBuf[0];
                var dv = new DataView(stream.shellBuf.buffer, stream.shellBuf.byteOffset, 5);
                var len = dv.getUint32(1, true);
                if (stream.shellBuf.length < 5 + len) break;
                var body = stream.shellBuf.slice(5, 5 + len);
                stream.shellBuf = stream.shellBuf.subarray(5 + len);

                if (pktId === 0 && body.length > 0) {
                  // stdin
                  if (stream.mode === 'stream_install') {
                    stream.apkChunks.push(body);
                    stream.apkBytes += body.length;
                    notifyStatus('Capturing APK (' + Math.max(1, Math.round(stream.apkBytes / 1024)) + ' KB)');
                    if (stream.expectedSize > 0 && stream.apkBytes >= stream.expectedSize) {
                      var mergedFull = mergeByteChunks(stream.apkChunks, stream.apkBytes);
                      finalizeApk(mergedFull, stream.fileName || state.lastFileName);
                      stream.apkChunks = [];
                      stream.apkBytes = 0;
                      sendStreamOutput(stream, 'Success\n');
                      finishStream(stream, 0);
                    }
                  }
                } else if (pktId === 4) {
                  // close_stdin
                  if (stream.mode === 'stream_install') {
                    if (stream.apkBytes > 0) {
                      var merged = mergeByteChunks(stream.apkChunks, stream.apkBytes);
                      finalizeApk(merged, stream.fileName || state.lastFileName);
                      stream.apkChunks = [];
                      stream.apkBytes = 0;
                    }
                    sendStreamOutput(stream, 'Success\n');
                    finishStream(stream, 0);
                  }
                }
              }
            }

            function findStream(arg0, arg1) {
              var s = streams[arg0 >>> 0];
              if (s) return s;
              var targetLocal = arg1 >>> 0;
              if (targetLocal !== 0) {
                var keys = Object.keys(streams);
                for (var i = 0; i < keys.length; i++) {
                  if (streams[keys[i]] && streams[keys[i]].localId === targetLocal) {
                    return streams[keys[i]];
                  }
                }
              }
              return null;
            }

            function handleAdbPacket(cmd, arg0, arg1, payload) {
              if (cmd === A_CNXN) {
                enqueueAdb(
                  A_CNXN,
                  0x01000001,
                  1024 * 1024,
                  'device::ro.product.name=Pixel;ro.product.model=BypassBridge;ro.product.device=alter;' +
                  'features=shell_v2,cmd,stat_v2,ls_v2,fixed_push_mkdir,apex,abb,fixed_push_symlink_timestamp,' +
                  'abb_exec,remount_shell,track_app,sendrecv_v2\0'
                );
                notifyStatus('ADB handshake complete');
              } else if (cmd === A_AUTH) {
                enqueueAdb(
                  A_CNXN,
                  0x01000001,
                  1024 * 1024,
                  'device::ro.product.name=Pixel;ro.product.model=BypassBridge;ro.product.device=alter;' +
                  'features=shell_v2,cmd,stat_v2,ls_v2,abb,abb_exec,sendrecv_v2\0'
                );
              } else if (cmd === A_OPEN) {
                var hostId = arg0 >>> 0;
                var localId = nextLocalId++;
                var service = decoder.decode(payload).replace(/\0+$/, '');
                var isAbbExec = service.indexOf('abb_exec:') === 0;
                var isAbb = service.indexOf('abb:') === 0;
                var isShellV2 = service.indexOf('shell,v2') === 0 || isAbb;
                var isSync = service === 'sync:' || service.indexOf('sync:') === 0;

                var stream = {
                  hostId: hostId,
                  localId: localId,
                  service: service,
                  isShellV2: isShellV2,
                  isSync: isSync,
                  isAbbExec: isAbbExec || isAbb,
                  mode: isSync ? 'sync' : 'shell',
                  syncPhase: 'header',
                  syncNeedLen: 0,
                  syncPendingCmd: 0,
                  syncBuf: new Uint8Array(0),
                  shellBuf: new Uint8Array(0),
                  apkChunks: [],
                  apkBytes: 0,
                  expectedSize: 0,
                  fileName: state.lastFileName,
                  closed: false
                };
                streams[hostId] = stream;
                enqueueAdb(A_OKAY, localId, hostId, '');

                if (!isSync) {
                  var colonIdx = service.indexOf(':');
                  var cmdPart = colonIdx >= 0 ? service.substring(colonIdx + 1) : '';
                  if (stream.isAbbExec) {
                    cmdPart = cmdPart.replace(/\0/g, ' ');
                  }
                  executeShellCommand(stream, cmdPart);
                }
              } else if (cmd === A_WRTE) {
                var s = findStream(arg0, arg1);
                if (!s) return;
                enqueueAdb(A_OKAY, s.localId, s.hostId, '');
                if (s.isSync) {
                  s.syncBuf = concatBytes(s.syncBuf, payload);
                  processSyncBuffer(s);
                } else if (s.isShellV2) {
                  s.shellBuf = concatBytes(s.shellBuf, payload);
                  processShellV2Buffer(s);
                } else if (s.mode === 'stream_install') {
                  s.apkChunks.push(payload.slice());
                  s.apkBytes += payload.length;
                  notifyStatus('Capturing APK (' + Math.max(1, Math.round(s.apkBytes / 1024)) + ' KB)');
                  if (s.expectedSize > 0 && s.apkBytes >= s.expectedSize) {
                    var merged = mergeByteChunks(s.apkChunks, s.apkBytes);
                    finalizeApk(merged, s.fileName || state.lastFileName);
                    s.apkChunks = [];
                    s.apkBytes = 0;
                    sendStreamOutput(s, 'Success\n');
                    finishStream(s, 0);
                  }
                }
              } else if (cmd === A_CLSE) {
                var cs = findStream(arg0, arg1);
                if (cs) {
                  if (cs.apkBytes > 0) {
                    var finalBytes = mergeByteChunks(cs.apkChunks, cs.apkBytes);
                    finalizeApk(finalBytes, cs.fileName || state.lastFileName);
                    cs.apkChunks = [];
                    cs.apkBytes = 0;
                    if (cs.mode === 'stream_install') {
                      sendStreamOutput(cs, 'Success\n');
                    }
                  }
                  finishStream(cs, 0);
                }
              } else if (cmd === A_OKAY || cmd === A_SYNC) {
                // Flow-control acknowledgment
              }
            }

            var endpointIn = { endpointNumber: 1, direction: 'in', type: 'bulk', packetSize: 512 };
            var endpointOut = { endpointNumber: 1, direction: 'out', type: 'bulk', packetSize: 512 };
            var alt = {
              alternateSetting: 0,
              interfaceClass: 0xFF,
              interfaceSubclass: 0x42,
              interfaceProtocol: 0x01,
              interfaceName: 'ADB Interface',
              endpoints: [endpointIn, endpointOut]
            };
            var iface = { interfaceNumber: 0, alternate: alt, alternates: [alt], claimed: false };
            var cfg = { configurationValue: 1, configurationName: 'Default', interfaces: [iface] };

            return {
              usbVersionMajor: 2, usbVersionMinor: 1, usbVersionSubminor: 0,
              deviceClass: 0, deviceSubclass: 0, deviceProtocol: 0,
              vendorId: 0x18D1, productId: 0x4EE7,
              deviceVersionMajor: 1, deviceVersionMinor: 0, deviceVersionSubminor: 0,
              manufacturerName: 'Google',
              productName: 'Bypass Bridge',
              serialNumber: 'BYPASS-BRIDGE-01',
              configuration: cfg,
              configurations: [cfg],
              get opened() { return opened; },
              open: function() {
                opened = true;
                notifyStatus('Virtual ADB connected');
                return Promise.resolve();
              },
              close: function() {
                opened = false;
                while (inWaiters.length > 0) {
                  var w = inWaiters.shift();
                  w.reject(new DOMException('The device was closed.', 'AbortError'));
                }
                return Promise.resolve();
              },
              selectConfiguration: function() { return Promise.resolve(); },
              claimInterface: function() { iface.claimed = true; return Promise.resolve(); },
              releaseInterface: function() { iface.claimed = false; return Promise.resolve(); },
              selectAlternateInterface: function() { return Promise.resolve(); },
              clearHalt: function() { return Promise.resolve(); },
              forget: function() { return Promise.resolve(); },
              reset: function() {
                inQueue = [];
                rxBuffer = new Uint8Array(0);
                pendingHeader = null;
                streams = {};
                return Promise.resolve();
              },
              controlTransferIn: function() {
                return Promise.resolve({ status: 'ok', data: new DataView(new ArrayBuffer(0)) });
              },
              controlTransferOut: function() {
                return Promise.resolve({ status: 'ok', bytesWritten: 0 });
              },
              transferIn: function(_ep, length) {
                var reqLen = (typeof length === 'number' && length > 0) ? length : 65536;
                if (inQueue.length > 0) {
                  var chunk = inQueue.shift();
                  if (chunk.length > reqLen) {
                    var head = chunk.subarray(0, reqLen);
                    inQueue.unshift(chunk.subarray(reqLen));
                    return Promise.resolve({
                      status: 'ok',
                      data: new DataView(head.buffer, head.byteOffset, head.byteLength)
                    });
                  }
                  return Promise.resolve({
                    status: 'ok',
                    data: new DataView(chunk.buffer, chunk.byteOffset, chunk.byteLength)
                  });
                }
                if (!opened) {
                  return Promise.reject(new DOMException('Device is not open.', 'InvalidStateError'));
                }
                return new Promise(function(resolve, reject) {
                  inWaiters.push({ length: reqLen, resolve: resolve, reject: reject });
                });
              },
              transferOut: function(_ep, rawData) {
                var incoming = rawData instanceof ArrayBuffer
                  ? new Uint8Array(rawData)
                  : new Uint8Array(rawData.buffer, rawData.byteOffset, rawData.byteLength);

                rxBuffer = concatBytes(rxBuffer, incoming);

                while (true) {
                  if (!pendingHeader) {
                    if (rxBuffer.length < 24) break;
                    var dv = new DataView(rxBuffer.buffer, rxBuffer.byteOffset, 24);
                    pendingHeader = {
                      cmd: dv.getUint32(0, true),
                      arg0: dv.getUint32(4, true),
                      arg1: dv.getUint32(8, true),
                      len: dv.getUint32(12, true)
                    };
                    rxBuffer = rxBuffer.subarray(24);
                  }
                  if (rxBuffer.length < pendingHeader.len) break;
                  var payload = pendingHeader.len > 0
                    ? rxBuffer.slice(0, pendingHeader.len)
                    : new Uint8Array(0);
                  rxBuffer = rxBuffer.subarray(pendingHeader.len);
                  var hdr = pendingHeader;
                  pendingHeader = null;
                  handleAdbPacket(hdr.cmd, hdr.arg0, hdr.arg1, payload);
                }
                return Promise.resolve({ status: 'ok', bytesWritten: incoming.length });
              }
            };
          }

          // Minimal WebUSB constructors for instanceof/feature checks
          if (typeof window.USB === 'undefined') {
            window.USB = function() {};
          }
          if (typeof window.USBDevice === 'undefined') {
            window.USBDevice = function() {};
          }

          // Install virtual navigator.usb on Navigator.prototype and navigator
          var rawDevice = createVirtualDevice();
          var virtualDevice = rawDevice;
          try {
            if (typeof Object.setPrototypeOf === 'function' && window.USBDevice && window.USBDevice.prototype) {
              Object.setPrototypeOf(virtualDevice, window.USBDevice.prototype);
            }
          } catch (_) {}

          var usbListeners = {};
          var virtualUsb = {
            onconnect: null,
            ondisconnect: null,
            getDevices: function() { return Promise.resolve([virtualDevice]); },
            requestDevice: function() {
              notifyStatus('Device paired');
              return Promise.resolve(virtualDevice);
            },
            addEventListener: function(type, fn) {
              usbListeners[type] = usbListeners[type] || [];
              usbListeners[type].push(fn);
            },
            removeEventListener: function(type, fn) {
              if (!usbListeners[type]) return;
              usbListeners[type] = usbListeners[type].filter(function(f) { return f !== fn; });
            },
            dispatchEvent: function() { return true; }
          };
          try {
            if (typeof Object.setPrototypeOf === 'function' && window.USB && window.USB.prototype) {
              Object.setPrototypeOf(virtualUsb, window.USB.prototype);
            }
          } catch (_) {}

          try {
            if (typeof Navigator !== 'undefined' && Navigator.prototype) {
              Object.defineProperty(Navigator.prototype, 'usb', {
                configurable: true,
                enumerable: true,
                get: function() { return virtualUsb; }
              });
            }
          } catch (_) {}
          try {
            Object.defineProperty(navigator, 'usb', {
              configurable: true,
              enumerable: true,
              get: function() { return virtualUsb; }
            });
          } catch (_) {
            try { navigator.usb = virtualUsb; } catch (__) {}
          }

          // Allow navigator.permissions.query({ name: 'usb' }) to succeed gracefully
          try {
            if (navigator.permissions && typeof navigator.permissions.query === 'function') {
              var origPermQuery = navigator.permissions.query.bind(navigator.permissions);
              navigator.permissions.query = function(desc) {
                if (desc && desc.name === 'usb') {
                  return Promise.resolve({
                    name: 'usb',
                    state: 'granted',
                    onchange: null,
                    addEventListener: function() {},
                    removeEventListener: function() {},
                    dispatchEvent: function() { return true; }
                  });
                }
                return origPermQuery(desc);
              };
            }
          } catch (_) {}

          // Blob safety-net interceptor for direct APK downloads
          URL.createObjectURL = function(obj) {
            var url = origCreateObjectURL(obj);
            try {
              if (obj instanceof Blob) {
                var mime = (obj.type || '').toLowerCase();
                if (mime.indexOf('android.package-archive') >= 0 || mime.indexOf('apk') >= 0) {
                  obj.arrayBuffer().then(function(buf) {
                    finalizeApk(new Uint8Array(buf), state.lastFileName);
                  }).catch(function() {});
                }
              }
            } catch (_) {}
            return url;
          };

          // Also capture <a download="*.apk" href="blob:..."> clicks
          document.addEventListener('click', function(ev) {
            try {
              var target = ev.target && ev.target.closest ? ev.target.closest('a[download]') : null;
              if (!target) return;
              var dlName = target.getAttribute('download') || '';
              var href = target.href || '';
              if (dlName.toLowerCase().endsWith('.apk') && href.indexOf('blob:') === 0) {
                fetch(href).then(function(r) { return r.arrayBuffer(); }).then(function(buf) {
                  finalizeApk(new Uint8Array(buf), dlName);
                }).catch(function() {});
              }
            } catch (_) {}
          }, true);

          // Minimal floating Frutiger Aero glass pill (top frame only, zero credits, TrustedHTML-safe DOM)
          function updateDownloadButton(ready) {
            try {
              var btn = document.getElementById('alter-bridge-dl-btn');
              if (!btn) return;
              btn.style.display = ready ? 'inline-flex' : 'none';
            } catch (_) {}
          }

          function clearNodeChildren(node) {
            while (node.firstChild) {
              node.removeChild(node.firstChild);
            }
          }

          function removePanelCompletely() {
            state.panelHidden = true;
            state.dismissedSig = state.lastApkSig || '__closed__';
            var existing = document.getElementById('alter-bridge-root');
            if (existing && existing.parentNode) {
              existing.parentNode.removeChild(existing);
            }
          }

          var lastBridgeTapAt = 0;

          function bindSafeTap(el, handler) {
            if (!el) return;
            var startX = 0;
            var startY = 0;
            var fireIfReady = function(ev) {
              if (ev) {
                try { ev.preventDefault(); } catch (_) {}
                try { ev.stopPropagation(); } catch (_) {}
                try { if (typeof ev.stopImmediatePropagation === 'function') ev.stopImmediatePropagation(); } catch (_) {}
              }
              var now = Date.now();
              if (now - lastBridgeTapAt < 450) return;
              lastBridgeTapAt = now;
              setTimeout(handler, 0);
            };
            el.addEventListener('pointerdown', function(ev) {
              ev.stopPropagation();
            }, false);
            el.addEventListener('pointerup', function(ev) {
              ev.stopPropagation();
            }, false);
            el.addEventListener('touchstart', function(ev) {
              ev.stopPropagation();
              var t = ev.touches && ev.touches[0];
              if (t) {
                startX = t.clientX;
                startY = t.clientY;
              }
            }, { passive: true });
            el.addEventListener('touchend', function(ev) {
              var t = ev.changedTouches && ev.changedTouches[0];
              if (t) {
                var dx = Math.abs(t.clientX - startX);
                var dy = Math.abs(t.clientY - startY);
                if (dx > 24 || dy > 24) return;
              }
              fireIfReady(ev);
            }, false);
            el.addEventListener('click', function(ev) {
              fireIfReady(ev);
            }, false);
          }

          function renderPanel() {
            try {
              if (!isTopWindow || !document.body) return;
              if (state.panelHidden) {
                var stale = document.getElementById('alter-bridge-root');
                if (stale && stale.parentNode) stale.parentNode.removeChild(stale);
                return;
              }
              var root = document.getElementById('alter-bridge-root');
              if (!root) {
                root = document.createElement('div');
                root.id = 'alter-bridge-root';
                root.style.cssText =
                  'position:fixed;right:12px;bottom:14px;z-index:2147483647;isolation:isolate;' +
                  'font-family:sans-serif;pointer-events:auto;touch-action:manipulation;';
                ['click', 'mousedown', 'mouseup', 'pointerdown', 'pointerup', 'touchstart', 'touchend'].forEach(function(evtName) {
                  root.addEventListener(evtName, function(ev) {
                    ev.stopPropagation();
                  }, evtName === 'touchstart' ? { passive: true } : false);
                });
                document.body.appendChild(root);
              }
              clearNodeChildren(root);

              if (!state.panelExpanded) {
                var pill = document.createElement('button');
                pill.id = 'alter-bridge-pill';
                pill.type = 'button';
                pill.style.cssText =
                  'display:inline-flex;align-items:center;gap:6px;padding:10px 15px;border-radius:999px;' +
                  'border:1px solid #0b4c94;color:#fff;font-size:12px;font-weight:700;' +
                  'touch-action:manipulation;pointer-events:auto;' +
                  'text-shadow:0 1px 2px rgba(0,28,64,.75);box-shadow:inset 0 1px 0 rgba(255,255,255,.85),0 4px 12px rgba(0,40,90,.32);' +
                  'background:linear-gradient(180deg,#6dc0ff 0%,#2f8fe8 49.5%,#0f63bd 50%,#094b97 100%);cursor:pointer;';
                var pillLabel = document.createElement('span');
                pillLabel.textContent = state.apkBytesCache ? 'APK Ready' : 'APK Bridge';
                pill.appendChild(pillLabel);
                bindSafeTap(pill, function() {
                  state.panelExpanded = true;
                  renderPanel();
                });
                root.appendChild(pill);
                return;
              }

              var card = document.createElement('div');
              card.style.cssText =
                'width:254px;border-radius:12px;overflow:hidden;border:1px solid #427cb0;' +
                'box-shadow:0 8px 24px rgba(0,38,82,.35);background:rgba(240,248,255,.97);' +
                'pointer-events:auto;touch-action:manipulation;';

              var header = document.createElement('div');
              header.style.cssText =
                'display:flex;align-items:center;justify-content:space-between;padding:6px 8px 6px 12px;' +
                'color:#fff;font-size:12px;font-weight:700;text-shadow:0 1px 2px rgba(0,28,64,.75);' +
                'background:linear-gradient(180deg,#6dc0ff 0%,#2f8fe8 49.5%,#0f63bd 50%,#094b97 100%);';

              var titleSpan = document.createElement('span');
              titleSpan.textContent = 'Bypass Bridge';
              header.appendChild(titleSpan);

              var hideBtn = document.createElement('button');
              hideBtn.id = 'alter-bridge-hide';
              hideBtn.type = 'button';
              hideBtn.setAttribute('aria-label', 'Close Bypass Bridge overlay');
              hideBtn.textContent = '\u00D7';
              hideBtn.style.cssText =
                'display:inline-flex;align-items:center;justify-content:center;flex-shrink:0;' +
                'border:1px solid #7d110d;border-radius:5px;color:#fff;width:34px;height:30px;' +
                'font-size:18px;font-weight:700;line-height:1;padding:0;cursor:pointer;' +
                'touch-action:manipulation;pointer-events:auto;' +
                'background:linear-gradient(180deg,#f78a84 0%,#e0423b 49.5%,#b81e18 50%,#8c110c 100%);';
              bindSafeTap(hideBtn, removePanelCompletely);
              header.appendChild(hideBtn);
              card.appendChild(header);

              var body = document.createElement('div');
              body.style.cssText = 'padding:10px;color:#0a243d;font-size:12px;';

              var statusEl = document.createElement('div');
              statusEl.id = 'alter-bridge-status-text';
              statusEl.style.cssText = 'margin-bottom:10px;font-weight:600;color:#1e4970;word-break:break-word;';
              statusEl.textContent = state.status;
              body.appendChild(statusEl);

              var actionsRow = document.createElement('div');
              actionsRow.style.cssText = 'display:flex;gap:6px;';

              var dlBtn = document.createElement('button');
              dlBtn.id = 'alter-bridge-dl-btn';
              dlBtn.type = 'button';
              dlBtn.textContent = 'Download APK';
              dlBtn.style.cssText =
                'display:' + (state.apkBytesCache ? 'inline-flex' : 'none') + ';' +
                'flex:1;justify-content:center;align-items:center;padding:9px 10px;border-radius:7px;border:1px solid #165b0c;' +
                'color:#fff;font-weight:700;font-size:12px;cursor:pointer;touch-action:manipulation;pointer-events:auto;' +
                'box-shadow:inset 0 1px 0 rgba(255,255,255,.75);' +
                'background:linear-gradient(180deg,#9ee87a 0%,#4bbf30 49.5%,#298e1b 50%,#1a6b0e 100%);';
              bindSafeTap(dlBtn, triggerSaveApk);
              actionsRow.appendChild(dlBtn);

              var colBtn = document.createElement('button');
              colBtn.id = 'alter-bridge-collapse';
              colBtn.type = 'button';
              colBtn.textContent = 'Hide';
              colBtn.style.cssText =
                'padding:9px 12px;border-radius:7px;border:1px solid #6b99c2;' +
                'color:#0a243d;font-weight:600;font-size:12px;cursor:pointer;touch-action:manipulation;pointer-events:auto;' +
                'background:linear-gradient(180deg,#fff 0%,#e9f4fc 49.5%,#cde3f5 50%,#aed0eb 100%);';
              bindSafeTap(colBtn, function() {
                state.panelExpanded = false;
                renderPanel();
              });
              actionsRow.appendChild(colBtn);

              body.appendChild(actionsRow);
              card.appendChild(body);
              root.appendChild(card);
            } catch (_) {}
          }

          if (isTopWindow) {
            notifyStatus('Active — WebUSB/ADB virtual bridge');
            if (document.body) {
              renderPanel();
            } else {
              document.addEventListener('DOMContentLoaded', renderPanel, { once: true });
              window.addEventListener('load', renderPanel, { once: true });
            }
          }
        })();
    """.trimIndent()
}
