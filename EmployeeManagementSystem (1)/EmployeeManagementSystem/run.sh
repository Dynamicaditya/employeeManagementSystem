#!/bin/bash
# ---- Compile and run the Employee Management System (Mac / Linux) ----
cd "$(dirname "$0")"

mkdir -p out

echo "Compiling Java files..."
javac -d out src/*.java || { echo "Compilation failed. Is the JDK installed? (javac -version)"; exit 1; }

echo "Starting server..."
# lib/* adds the MySQL connector jar to the classpath
java -cp "out:lib/*" Main
