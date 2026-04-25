#!/usr/bin/env bash
# ============================================================
#  Java OOP Practice — Build & Run Script
#  Requires: Java 17+ (for records, pattern matching)
#  Check version: java -version
# ============================================================

echo "╔═══════════════════════════════════════════════╗"
echo "║  Java OOP Practice — Build & Run             ║"
echo "╚═══════════════════════════════════════════════╝"
echo ""

ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/out"
mkdir -p "$OUT"

compile() {
  echo "📦 Compiling: $1"
  javac -d "$OUT" "$ROOT/$1"
  if [ $? -ne 0 ]; then echo "❌ Compile error: $1"; exit 1; fi
}

run() {
  echo ""
  echo "▶️  Running: $1"
  echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
  java -cp "$OUT" "$1"
  echo ""
}

# Compile all
compile "encapsulation/BankAccountDemo.java"
compile "encapsulation/MoneyDemo.java"
compile "inheritance/AnimalHierarchyDemo.java"
compile "inheritance/CompositionVsInheritanceDemo.java"
compile "polymorphism/PolymorphismDemo.java"
compile "abstraction/AbstractionDemo.java"
compile "AllPillarsCombinedDemo.java"

echo ""
echo "✅ All files compiled to ./out/"
echo ""

# Run all
run "encapsulation.BankAccountDemo"
run "encapsulation.MoneyDemo"
run "inheritance.AnimalHierarchyDemo"
run "inheritance.CompositionVsInheritanceDemo"
run "polymorphism.PolymorphismDemo"
run "abstraction.AbstractionDemo"
run "AllPillarsCombinedDemo"

echo "🎉 All demos complete!"
