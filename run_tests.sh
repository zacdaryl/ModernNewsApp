#!/bin/bash

# Get the mode from the first argument, default to "unit" if not provided
MODE=${1:-"unit"}

# Function to run unit tests
run_unit_tests() {
    echo "Running unit tests..."
    ./gradlew testDebugUnitTest
    return $?
}

# Function to run connected Android (UI) tests
run_ui_tests() {
    echo "Running connected Android tests..."
    ./gradlew connectedAndroidTest
    return $?
}

# Check the mode and run appropriate tests
if [ "$MODE" == "unit" ]; then
    run_unit_tests
    TEST_RESULT=$?
    TEST_TYPE="Unit"
    # Unit test reports are usually in app/build/reports/tests/debug/index.html
    REPORT_PATH=$(find app/build/reports/tests -name "index.html" -print -quit)
elif [ "$MODE" == "ui" ]; then
    run_ui_tests
    TEST_RESULT=$?
    TEST_TYPE="UI"
    # UI test reports are in app/build/reports/androidTests/connected/<variant>/index.html
    REPORT_PATH=$(find app/build/reports/androidTests/connected -name "index.html" -print -quit)
else
    echo "Invalid mode: $MODE"
    echo "Usage: ./run_tests.sh [unit|ui]"
    exit 1
fi

# Check if tests passed
if [ $TEST_RESULT -eq 0 ]; then
    echo "$TEST_TYPE Tests completed successfully!"

    # Find and open the test report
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
