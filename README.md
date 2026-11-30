
# DoitMate

## Smart Student Budget Tracker

DoitMate is a native Android mobile budget tracking
application developed for the ICT602 Individual Assignment.

## Project Description

DoitMate helps students manage their monthly budget,
record daily expenses, monitor spending habits and
calculate their remaining balance through a simple
and user-friendly interface.

## Problem Statement

Students often face difficulties managing their money
and tracking daily expenses. Without proper financial
management, students may overspend their monthly budget.

DoitMate provides a convenient solution to help students
monitor their expenses and manage their finances more
effectively.

## Objectives

- Help students manage their monthly budget.
- Record and monitor daily expenses.
- Calculate total expenses and remaining balance.
- Display budget usage percentage.
- Provide budget status and spending warnings.
- Store financial records locally.
- Allow users to share their budget summary.

## Application Features

- Set monthly budget.
- Add expenses with category, description and amount.
- Calculate total expenses automatically.
- Calculate remaining balance automatically.
- Display budget usage percentage.
- Display colour-coded budget status.
- View expense history.
- Delete expenses with confirmation.
- Automatically refresh the dashboard.
- Validate user inputs.
- Save and retrieve data using SharedPreferences.
- Share budget summary using Android Share Intent.
- Display developer information and GitHub repository.
- Custom application launcher icon.
- Modern dark-themed user interface.
- Scrollable About Screen.

## Application Screens

### 1. Main Dashboard

Displays the monthly budget, total expenses,
remaining balance, budget usage and budget status.

### 2. Expense History

Displays saved expense records, including category,
description, amount and date.

Users can delete unwanted expense records through
a confirmation dialog.

### 3. About Screen

Displays application information, developer details,
GitHub repository link and copyright information.

## Input Requirements

| Input | Description |
|---|---|
| Monthly Budget | Monthly spending limit |
| Category | Expense category |
| Description | Details of the expense |
| Amount | Expense amount in Malaysian Ringgit |

## Input Validation

- Budget and expense amounts must be valid numbers.
- Minimum accepted amount is RM0.01.
- Maximum accepted amount is RM1,000,000.
- Amounts must not exceed two decimal places.
- Expense description must not be empty.
- Invalid inputs display appropriate error messages.
- Invalid expense records are not saved.

## Processing Rules

### Total Expenses

Total Expenses = Sum of all saved expense amounts

### Remaining Balance

Remaining Balance = Monthly Budget - Total Expenses

### Budget Usage

Budget Usage (%) = (Total Expenses / Monthly Budget) x 100

### Budget Status

| Budget Usage | Status | Colour |
|---|---|---|
| Below 80% | Good Budget | Green |
| 80% to 100% | Warning | Yellow |
| Above 100% | Over Budget | Red |

## Application Outputs

- Monthly budget.
- Total expenses.
- Remaining balance.
- Budget usage percentage.
- Budget status.
- Expense history.
- Total transaction count.
- Shareable budget summary.

## Local Data Storage

DoitMate uses Android SharedPreferences to store
the monthly budget and expense records locally.

Expense records are stored in JSON format.

Saved data can be retrieved when the application
is reopened without requiring an internet connection.

## Android Share Intent

DoitMate uses Android Share Intent to allow users
to share their budget summary with other applications.

The shared summary includes:

- Monthly budget.
- Total expenses.
- Remaining balance.
- Budget status and usage percentage.

## Technologies Used

- Android Studio
- Kotlin
- XML Layout
- SharedPreferences
- JSON
- Android Share Intent
- Android SDK
- Gradle
- Git
- GitHub

## Testing Results

The application was tested using normal, boundary,
invalid input and mobile functionality test cases.

| Test ID | Test Description | Result |
|---|---|---|
| TC01 | Good Budget | PASS |
| TC02 | Warning Budget | PASS |
| TC03 | Over Budget | PASS |
| TC04 | Delete Expense | PASS* |
| TC05 | Minimum Amount RM0.01 | PASS |
| TC06 | Budget Boundary 80% | PASS |
| TC07 | Invalid Decimal Amount | PASS |
| TC08 | Empty Description | PASS |
| TC09 | Local Data Storage | PASS |
| TC10 | Android Share Intent | PASS |
| TC11 | Two Screen Sizes | PASS |

*TC04: The confirmation dialog and updated dashboard
were verified through screenshots. Cancellation and
the updated transaction count were not independently
verified from the supplied screenshots.

Testing was conducted using a physical Android
device and an Android emulator.

## Installation

1. Clone this repository using:

   git clone https://github.com/EyyLiiM/DoitMate.git

2. Open the project in Android Studio.
3. Wait for Gradle synchronization to complete.
4. Connect an Android device or start an emulator.
5. Click Run to build and launch the application.

## How to Use

1. Launch DoitMate.
2. Select Set Budget to enter a monthly budget.
3. Select Add Expense to record an expense.
4. Enter the category, description and amount.
5. Save the expense.
6. Monitor the budget status on the dashboard.
7. Open Expense History to view or delete records.
8. Select Share Summary to share the budget summary.

## Current Limitations

- Financial records are stored locally on the device.
- Cloud synchronization is not implemented.
- Expense totals include all saved records.
- Automatic monthly expense filtering is not implemented.

## Future Improvements

- Monthly expense filtering.
- Expense category charts.
- Edit expense functionality.
- Monthly budget reports.
- Cloud backup and synchronization.
- Export expense records to PDF or CSV.

## Project Status

Core application development and functional testing
have been completed.

Final documentation and submission preparation
are in progress.

## Course Information

- Course: ICT602
- Project: Individual Assignment
- Application: DoitMate
- Application Type: Mobile Utility Application
- Version: 1.0
- Year: 2026

## GitHub Repository

https://github.com/EyyLiiM/DoitMate

## Copyright

Copyright © 2026 DoitMate.
All rights reserved.
