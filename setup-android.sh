#!/usr/bin/env bash
set -e
[ -d android ] || npx cap add android
npx cap sync android
PKG_DIR=android/app/src/main/java/com/adkiller/app
mkdir -p "$PKG_DIR"
cp native/AdBlockerPlugin.java "$PKG_DIR/AdBlockerPlugin.java"
cat > "$PKG_DIR/MainActivity.java" <<'JAVA'
package com.adkiller.app;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(AdBlockerPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
JAVA
echo "Android project ready."
