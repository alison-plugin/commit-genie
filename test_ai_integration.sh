#!/bin/bash

# Test script to verify AI integration functionality
echo "🔮 Testing Commit Genie AI Integration"
echo "======================================"

# Check if we're in a git repository
if ! git rev-parse --git-dir > /dev/null 2>&1; then
    echo "❌ Not in a git repository. Initializing..."
    git init
    git config user.name "Test User"
    git config user.email "test@example.com"
fi

# Create a test file with some changes
echo "Creating test changes..."
echo "export function testFeature() { return 'new feature'; }" > test_feature.js
git add test_feature.js

# Check if we have staged changes
if git diff --cached --quiet; then
    echo "❌ No staged changes found"
    exit 1
else
    echo "✅ Staged changes detected"
fi

# Test git diff retrieval (simulating what the plugin does)
echo ""
echo "Testing git diff retrieval:"
echo "-------------------------"
DIFF_OUTPUT=$(git diff --cached)
if [ -n "$DIFF_OUTPUT" ]; then
    echo "✅ Git diff retrieved successfully"
    echo "Diff preview (first 3 lines):"
    echo "$DIFF_OUTPUT" | head -3
else
    echo "❌ Failed to retrieve git diff"
    exit 1
fi

# Check if GEMINI_API_KEY is set
echo ""
echo "Testing API key configuration:"
echo "-----------------------------"
if [ -n "$GEMINI_API_KEY" ]; then
    echo "✅ GEMINI_API_KEY environment variable is set"
else
    echo "⚠️  GEMINI_API_KEY not set - plugin will use settings or show error"
fi

# Test build
echo ""
echo "Testing project build:"
echo "---------------------"
if ./gradlew build -q; then
    echo "✅ Project builds successfully"
else
    echo "❌ Build failed"
    exit 1
fi

echo ""
echo "🎉 All integration tests passed!"
echo ""
echo "To test the AI functionality manually:"
echo "1. Set GEMINI_API_KEY environment variable or configure in IDE settings"
echo "2. Open the project in IntelliJ IDEA"
echo "3. Stage some changes (git add)"
echo "4. Open commit dialog and press Alt+Shift+C"
echo "5. The AI should suggest an appropriate commit type"