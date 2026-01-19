# Legacy Code - Archive

This directory contains the old Java/MVP implementation that was used before the modernization to Kotlin/Jetpack Compose.

## Contents

- **adapter/** - Old RecyclerView adapters
- **background_task/** - Deprecated AsyncTask implementations
- **cep_mvp/** - Old MVP implementation for CEP search
- **detalhes_mvp/** - Old MVP implementation for details screen
- **endereco_mvp/** - Old MVP implementation for address search
- **injection/** - Old Dagger injection configuration
- **main_mvp/** - Old main activity MVP implementation

## Why moved here?

These files were moved out of the source tree because:

1. They use deprecated Android libraries (AsyncTask, old Fragment API, etc.)
2. They use ButterKnife which is incompatible with JDK 11+
3. They conflict with the new Kotlin/Compose architecture
4. Keeping them for reference only

## New Implementation

The new implementation uses:
- **Kotlin** instead of Java
- **Jetpack Compose** instead of XML layouts
- **MVVM** instead of MVP
- **Coroutines** instead of AsyncTask
- **StateFlow** instead of LiveData
- **Room Database** for local storage
- **Material 3** design

## Files Location

The new implementation is in:
- `ui/compose/` - All Compose UI components
- `ui/viewmodel/` - ViewModels with StateFlow
- `data/` - Repository and data sources
- `data/db/` - Room database entities and DAOs

---

**Note**: These files are kept for reference but are NOT compiled into the app.

**Date Archived**: January 19, 2026
