#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/../.."
core=app/src/main/java/app/scamlens/android/core
mkdir -p build/bench
kotlinc "$core"/*.kt "$core"/upi/*.kt research/benchmark/Runner.kt -jvm-target 17 -include-runtime -d build/bench/runner.jar
