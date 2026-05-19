# Distributed File Storage CLI

A small plain Java command-line application that simulates a Google Drive-like storage system with:

- file upload and download
- sharing and permissions
- folder management
- file version tracking
- per-user storage limit tracking

## Project Layout

```text
src/
  com/example/drivestorage/
    App.java
    model/
    service/
```

## Run It

Compile and run with the JDK:

```powershell
mkdir out
javac -d out src\com\example\drivestorage\model\*.java src\com\example\drivestorage\service\*.java src\com\example\drivestorage\App.java
java -cp out com.example.drivestorage.App
```

## Notes

- Data is stored in memory only.
- The implementation is intentionally simple so you can extend it later.
- The current demo in `App` shows registration, folder creation, file upload, sharing, version updates, and a download check.