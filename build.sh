#!/bin/bash
# ============================================================
# build.sh - Script untuk kompilasi dan menjalankan aplikasi
# Sistem Manajemen Toko Buku Digital (Java Modular)
# ============================================================

set -e

ROOT=$(dirname "$0")
OUT="$ROOT/out"

rm -rf "$OUT"
mkdir -p "$OUT/app.data" "$OUT/app.logic" "$OUT/app.ui"

javac -d "$OUT/app.data" \
    "$ROOT/app.data/src/module-info.java" \
    "$ROOT/app.data/src/app/data/Kategori.java" \
    "$ROOT/app.data/src/app/data/Buku.java" \
    "$ROOT/app.data/src/app/data/Database.java" \
    "$ROOT/app.data/src/app/data/DataService.java"


javac --module-path "$OUT" \
    -d "$OUT/app.logic" \
    "$ROOT/app.logic/src/module-info.java" \
    "$ROOT/app.logic/src/app/logic/ItemKeranjang.java" \
    "$ROOT/app.logic/src/app/logic/LogicService.java"

javac --module-path "$OUT" \
    -d "$OUT/app.ui" \
    "$ROOT/app.ui/src/module-info.java" \
    "$ROOT/app.ui/src/app/ui/MainApp.java"

echo ""
echo "============================================================"
echo " Kompilasi selesai! Menjalankan aplikasi..."
echo "============================================================"
echo ""

java --module-path "$OUT" \
    --module app.ui/app.ui.MainApp
