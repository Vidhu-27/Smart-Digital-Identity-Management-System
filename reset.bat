@echo off
echo PREPARING TO FACTORY RESET THE ENTIRE DATABASE AND DOCUMENT VAULT...
pause

echo Wiping SQLite Database...
del /Q db\identity_system.db

echo Wiping all local documents from vault...
del /Q uploaded_docs\*.*

echo.
echo RESET COMPLETE! RUN run.bat TO ESTABLISH A FRESH ENVIRONMENT!
pause
