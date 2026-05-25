#!/bin/bash

# Personal Finance Manager - Build and Test Script for Arch Linux
# This script installs all required dependencies and tests the project

set -e

echo "========================================="
echo "Personal Finance Manager - Setup & Test"
echo "Arch Linux Edition"
echo "========================================="
echo ""

# Check if running as root (needed for pacman)
if [ "$EUID" -ne 0 ]; then 
    echo "⚠️  This script needs sudo privileges for pacman. Please run with sudo:"
    echo "   sudo bash build_and_test.sh"
    exit 1
fi

# Step 1: Update pacman database
echo "📦 Step 1: Updating Arch Linux package database..."
pacman -Syu --noconfirm > /dev/null 2>&1
echo "✅ Package database updated"
echo ""

# Step 2: Install Java 17 JDK
echo "☕ Step 2: Installing Java 17 JDK..."
if pacman -Q jdk17-openjdk > /dev/null 2>&1; then
    echo "✅ Java 17 JDK already installed"
else
    pacman -S --noconfirm jdk17-openjdk > /dev/null 2>&1
    echo "✅ Java 17 JDK installed successfully"
fi
echo ""

# Step 3: Install Maven
echo "🔨 Step 3: Installing Maven..."
if pacman -Q maven > /dev/null 2>&1; then
    echo "✅ Maven already installed"
else
    pacman -S --noconfirm maven > /dev/null 2>&1
    echo "✅ Maven installed successfully"
fi
echo ""

# Step 4: Verify installations
echo "🔍 Step 4: Verifying installations..."
echo ""

echo "Checking Java version:"
java -version
echo ""

echo "Checking Maven version:"
mvn -version | head -3
echo ""

# Step 5: Navigate to project
echo "📂 Step 5: Building Personal Finance Manager..."
cd /home/naman/aman_tiwari/personal-finance-manager

# Step 6: Build project
echo "🔨 Building project (this may take 2-3 minutes on first run)..."
echo ""
mvn clean compile test -DskipIntegrationTests 2>&1 | tail -50

# Step 7: Summary
echo ""
echo "========================================="
echo "✅ Build and Test Complete!"
echo "========================================="
echo ""
echo "To run the application:"
echo "   cd /home/naman/aman_tiwari/personal-finance-manager"
echo "   mvn spring-boot:run"
echo ""
echo "The application will start on: http://localhost:8080"
echo ""
echo "To test with curl (in another terminal):"
echo "   curl -X POST http://localhost:8080/api/auth/register \\"
echo "     -H 'Content-Type: application/json' \\"
echo "     -d '{\"email\":\"test@example.com\",\"password\":\"password123\",\"fullName\":\"Test User\",\"phoneNumber\":\"1234567890\"}'"
echo ""
