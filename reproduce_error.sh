#!/bin/bash

echo "Reproducing the Registry access error..."
echo "Building the project first..."

# Build the project
./gradlew build

if [ $? -eq 0 ]; then
    echo "Build successful. Now running tests to trigger the error..."
    
    # Run tests that might trigger the early initialization
    ./gradlew test --info 2>&1 | grep -E "(Registry|LoadingState|CONFIGURATION_STORE_INITIALIZED|COMPONENTS_LOADED)" || echo "No Registry errors found in test output"
    
    echo "Checking for any Registry-related errors in the build output..."
    ./gradlew build --info 2>&1 | grep -E "(Registry|LoadingState|CONFIGURATION_STORE_INITIALIZED|COMPONENTS_LOADED)" || echo "No Registry errors found in build output"
    
else
    echo "Build failed. Error might be occurring during build process."
fi