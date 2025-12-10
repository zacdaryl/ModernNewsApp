#!/bin/bash

# Run connected Android tests
echo "Running connected Android tests..."
./gradlew connectedAndroidTest

# Check if tests passed
if [ $? -eq 0 ]; then
    echo "Tests completed successfully!"

    # Find and open the test report
    # Find and open the test report
    # Automatically find the index.html inside the connected directory (handles variants like 'debug')
    REPORT_PATH=$(find app/build/reports/androidTests/connected -name "index.html" -print -quit)

    if [ -n "$REPORT_PATH" ] && [ -f "$REPORT_PATH" ]; then
        echo "Opening test report..."
        open "$REPORT_PATH"
    else
        echo "Test report not found at $REPORT_PATH"
        echo "Available reports:"
        find app/build/reports -name "index.html" 2>/dev/null
    fi
else
    echo "Tests failed with exit code $?"
fi
